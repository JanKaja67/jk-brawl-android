package com.jk.overlay;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import java.nio.ByteBuffer;

public class OverlayService extends Service implements JKMenu.PanelHost {

    public static final String ACTION_START = "com.jk.overlay.ACTION_START";
    public static final String EXTRA_RESULT_CODE = "result_code";
    public static final String EXTRA_RESULT_DATA = "result_data";
    private static final String CHANNEL_ID = "jk_overlay_channel";
    private static final int NOTIF_ID = 7331;

    private static boolean running = false;
    private WindowManager wm;
    private JKMenu.Controller ctrl;
    private JKMenu.VisualView visualView;
    private JKMenu.MenuPanelView menuView;
    private WindowManager.LayoutParams visualParams;
    private WindowManager.LayoutParams menuParams;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private MediaProjection mediaProjection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private Bitmap captureBitmap;
    private int captureW = 192;
    private int captureH = 108;

    public static boolean isRunning() {
        return running;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        createNotificationChannel();
        Notification notif = buildNotification();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        } else {
            startForeground(NOTIF_ID, notif);
        }
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        ctrl = new JKMenu.Controller(this, this);
        setupWindows();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                NotificationChannel ch = new NotificationChannel(
                        CHANNEL_ID, "JK Overlay", NotificationManager.IMPORTANCE_LOW);
                nm.createNotificationChannel(ch);
            }
        }
    }

    private Notification buildNotification() {
        Notification.Builder b = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        return b.setContentTitle("JK Overlay läuft")
                .setContentText("Overlay ist aktiv")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
    }

    private int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int overlayType() {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void setupWindows() {
        // Non-touchable full-screen visual overlay (crosshair, FOV, ESP, radar, HUD, watermark)
        visualView = ctrl.createVisualView();
        visualParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        visualParams.gravity = Gravity.TOP | Gravity.START;
        visualParams.x = 0;
        visualParams.y = 0;

        // Touchable menu window: small JK button when closed, full-screen when open
        menuView = ctrl.createMenuView();
        menuParams = new WindowManager.LayoutParams(
                dp(88), dp(44),
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        menuParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        menuParams.x = 0;
        menuParams.y = dp(10);

        try {
            wm.addView(visualView, visualParams);
            wm.addView(menuView, menuParams);
        } catch (Throwable t) {
            android.util.Log.e("JKOverlay", "addView failed", t);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_START.equals(intent.getAction())) {
            int resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0);
            Intent resultData = intent.getParcelableExtra(EXTRA_RESULT_DATA);
            if (resultData != null) {
                startProjection(resultCode, resultData);
            }
        }
        return START_STICKY;
    }

    private void startProjection(int resultCode, Intent resultData) {
        try {
            if (mediaProjection != null) return;
            MediaProjectionManager mpManager =
                    (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
            if (mpManager == null) return;
            mediaProjection = mpManager.getMediaProjection(resultCode, resultData);
            if (mediaProjection == null) return;

            mediaProjection.registerCallback(new MediaProjection.Callback() {
                @Override public void onStop() {
                    stopProjection();
                }
            }, mainHandler);

            captureBitmap = Bitmap.createBitmap(captureW, captureH, Bitmap.Config.ARGB_8888);
            imageReader = ImageReader.newInstance(captureW, captureH, PixelFormat.RGBA_8888, 2);
            int dpi = getResources().getDisplayMetrics().densityDpi;
            virtualDisplay = mediaProjection.createVirtualDisplay(
                    "JKScreen",
                    captureW, captureH, dpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    imageReader.getSurface(),
                    null,
                    mainHandler);

            imageReader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() {
                @Override public void onImageAvailable(ImageReader reader) {
                    try {
                        Image img = reader.acquireLatestImage();
                        if (img == null) return;
                        try {
                            Image.Plane plane = img.getPlanes()[0];
                            ByteBuffer buffer = plane.getBuffer();
                            buffer.rewind();
                            if (captureBitmap != null) {
                                captureBitmap.copyPixelsFromBuffer(buffer);
                                if (ctrl != null) ctrl.onFrame(captureBitmap);
                            }
                        } finally {
                            img.close();
                        }
                    } catch (Throwable ignored) {}
                }
            }, mainHandler);
        } catch (Throwable t) {
            android.util.Log.e("JKOverlay", "startProjection failed", t);
        }
    }

    private void stopProjection() {
        try {
            if (virtualDisplay != null) {
                virtualDisplay.release();
                virtualDisplay = null;
            }
            if (imageReader != null) {
                imageReader.close();
                imageReader = null;
            }
            if (mediaProjection != null) {
                mediaProjection.stop();
                mediaProjection = null;
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void onPanelStateChanged(boolean open) {
        if (menuView == null || wm == null) return;
        try {
            if (open) {
                menuParams.width = WindowManager.LayoutParams.MATCH_PARENT;
                menuParams.height = WindowManager.LayoutParams.MATCH_PARENT;
                menuParams.gravity = Gravity.TOP | Gravity.START;
                menuParams.x = 0;
                menuParams.y = 0;
            } else {
                menuParams.width = dp(88);
                menuParams.height = dp(44);
                menuParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                menuParams.x = 0;
                menuParams.y = dp(10);
            }
            wm.updateViewLayout(menuView, menuParams);
            menuView.requestLayout();
            menuView.invalidate();
        } catch (Throwable ignored) {}
    }

    @Override
    public void invalidateAll() {
        if (visualView != null) visualView.invalidate();
        if (menuView != null) menuView.invalidate();
    }

    @Override
    public void onDestroy() {
        running = false;
        stopProjection();
        try {
            if (wm != null) {
                if (visualView != null) wm.removeView(visualView);
                if (menuView != null) wm.removeView(menuView);
            }
        } catch (Throwable ignored) {}
        if (ctrl != null) ctrl.stop();
        super.onDestroy();
    }
}
