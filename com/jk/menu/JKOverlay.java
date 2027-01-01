package com.jk.menu;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JKOverlay {

    private static JKController gController;

    public static void attach(final Activity activity) {
        if (activity == null) return;
        try {
            final Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                private int tries = 0;

                @Override
                public void run() {
                    try {
                        if (gController != null) return;
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        Window win = activity.getWindow();
                        if (win == null) return;
                        View decor = win.getDecorView();
                        if (decor == null || !decor.isAttachedToWindow()) {
                            if (tries++ < 25) {
                                handler.postDelayed(this, 300);
                            }
                            return;
                        }
                        gController = new JKController(activity);
                        gController.attachToWindow();
                    } catch (Throwable t) {
                        android.util.Log.e("JKMenu", "attach retry failed", t);
                    }
                }
            }, 800);
        } catch (Throwable t) {
            android.util.Log.e("JKMenu", "attach failed", t);
        }
    }

    // ================= THEMES =================
    static class Theme {
        final int bg, panel, panel2, card, accent, accent2, text, sub, border, track, danger, ok;

        Theme(int bg, int panel, int panel2, int card, int accent, int accent2,
              int text, int sub, int border, int track, int danger, int ok) {
            this.bg = bg;
            this.panel = panel;
            this.panel2 = panel2;
            this.card = card;
            this.accent = accent;
            this.accent2 = accent2;
            this.text = text;
            this.sub = sub;
            this.border = border;
            this.track = track;
            this.danger = danger;
            this.ok = ok;
        }

        static Theme byKey(String k) {
            if ("midnight".equals(k)) {
                return new Theme(0xFF050914, 0xF50B1326, 0xF5111D38, 0xEB162444,
                        0xFF3A86FF, 0xFF00D4FF, 0xFFFFFFFF, 0xFF93A6C9,
                        0xFF22365F, 0xFF1B2D52, 0xFFFF4D6D, 0xFF2EE6A6);
            }
            if ("crimson".equals(k)) {
                return new Theme(0xFF0D0406, 0xF51A080D, 0xF5260C14, 0xEB35101B,
                        0xFFFF2E63, 0xFFFF7B54, 0xFFFFFFFF, 0xFFC99AA6,
                        0xFF4A1A29, 0xFF33121D, 0xFFFF4D6D, 0xFF4DFFB8);
            }
            if ("toxic".equals(k)) {
                return new Theme(0xFF050C07, 0xF50B1A0F, 0xF5102615, 0xEB16331D,
                        0xFF39FF88, 0xFFB6FF39, 0xFFFFFFFF, 0xFF97C9A5,
                        0xFF234A2D, 0xFF17331F, 0xFFFF4D6D, 0xFF39FF88);
            }
            if ("mono".equals(k)) {
                return new Theme(0xFF08080A, 0xF5121216, 0xF51B1B21, 0xEB23232B,
                        0xFFFFFFFF, 0xFFBFBFD0, 0xFFFFFFFF, 0xFFA5A5B5,
                        0xFF34343F, 0xFF24242C, 0xFFFF5C6C, 0xFF7CFFB2);
            }
            return new Theme(0xFF09060F, 0xF5130D1E, 0xF51B122B, 0xEB241738,
                    0xFF9B4DFF, 0xFFFF2E63, 0xFFFFFFFF, 0xFFA69BB8,
                    0xFF33234D, 0xFF271A3D, 0xFFFF3B5C, 0xFF4DFFB8);
        }
    }

    // ================= DATA =================
    static class Setting {
        final String key;
        final String titleKey;
        final String descKey;
        final int type; // 0=toggle, 1=slider, 2=choice
        float min, max, value;
        boolean boolValue;
        String[] choices;
        String choiceValue;
        String unit;

        Setting(String k, String t, String d, int type) {
            this.key = k;
            this.titleKey = t;
            this.descKey = d;
            this.type = type;
        }
    }

    static class Module {
        final String key;
        final String titleKey;
        final String descKey;
        final int icon;
        final String category;
        boolean enabled;
        final List<Setting> settings = new ArrayList<>();

        Module(String k, String t, String d, int icon, String cat, boolean on) {
            this.key = k;
            this.titleKey = t;
            this.descKey = d;
            this.icon = icon;
            this.category = cat;
            this.enabled = on;
        }
    }

    static class Store {
        final SharedPreferences prefs;
        final List<Module> modules = new ArrayList<>();
        String themeKey = "purple";
        String lang = "en";
        float guiScale = 1.0f;
        float guiOpacity = 0.98f;
        Theme theme = Theme.byKey("purple");

        Store(Context c) {
            prefs = c.getSharedPreferences("jk_menu_prefs", Context.MODE_PRIVATE);
            themeKey = prefs.getString("theme", "purple");
            lang = prefs.getString("lang", "en");
            guiScale = prefs.getFloat("scale", 1.0f);
            guiOpacity = prefs.getFloat("opacity", 0.98f);
            theme = Theme.byKey(themeKey);
            buildModules();
            loadValues();
        }

        Setting slider(String k, String t, String d, float mn, float mx, float def, String unit) {
            Setting s = new Setting(k, t, d, 1);
            s.min = mn;
            s.max = mx;
            s.value = def;
            s.unit = unit;
            return s;
        }

        Setting toggle(String k, String t, String d, boolean def) {
            Setting s = new Setting(k, t, d, 0);
            s.boolValue = def;
            return s;
        }

        Setting choice(String k, String t, String d, String[] ch, String def) {
            Setting s = new Setting(k, t, d, 2);
            s.choices = ch;
            s.choiceValue = def;
            return s;
        }

        void buildModules() {
            Module dodge = new Module("autododge", "mod_autododge", "mod_autododge_desc", 0, "combat", true);
            dodge.settings.add(slider("dodge_chance", "set_dodge_chance", "dodge_chance_desc", 0, 100, 100, "%"));
            dodge.settings.add(slider("dodge_react", "set_dodge_react", "dodge_react_desc", 0, 300, 0, " ms"));
            dodge.settings.add(slider("dodge_dist", "set_dodge_dist", "dodge_dist_desc", 10, 100, 65, "%"));
            dodge.settings.add(slider("dodge_strength", "set_dodge_strength", "dodge_strength_desc", 0, 100, 85, "%"));
            dodge.settings.add(slider("dodge_cd", "set_dodge_cd", "dodge_cd_desc", 0, 500, 80, " ms"));
            dodge.settings.add(toggle("dodge_team", "set_dodge_team", "dodge_team_desc", true));
            modules.add(dodge);

            Module aim = new Module("smartaim", "mod_smartaim", "mod_smartaim_desc", 1, "combat", true);
            aim.settings.add(slider("aim_chance", "set_aim_chance", "aim_chance_desc", 0, 100, 100, "%"));
            aim.settings.add(slider("aim_react", "set_aim_react", "aim_react_desc", 0, 300, 0, " ms"));
            aim.settings.add(slider("aim_strength", "set_aim_strength", "aim_strength_desc", 0, 100, 95, "%"));
            aim.settings.add(slider("aim_smooth", "set_aim_smooth", "aim_smooth_desc", 0, 100, 70, "%"));
            aim.settings.add(slider("aim_lead", "set_aim_lead", "aim_lead_desc", 0, 100, 45, "%"));
            aim.settings.add(slider("aim_fov", "set_aim_fov", "aim_fov_desc", 10, 100, 80, "%"));
            aim.settings.add(toggle("aim_fire", "set_aim_fire", "aim_fire_desc", true));
            modules.add(aim);

            Module silent = new Module("silentaim", "mod_silentaim", "mod_silentaim_desc", 1, "combat", true);
            silent.settings.add(slider("silent_chance", "set_silent_chance", "silent_chance_desc", 0, 100, 90, "%"));
            silent.settings.add(slider("silent_range", "set_silent_range", "silent_range_desc", 10, 100, 80, "%"));
            modules.add(silent);

            Module cross = new Module("crosshair", "mod_crosshair", "mod_crosshair_desc", 2, "visual", true);
            cross.settings.add(slider("cross_size", "set_cross_size", "set_cross_size_desc", 10, 100, 45, "%"));
            cross.settings.add(slider("cross_opacity", "set_cross_opacity", "set_cross_opacity_desc", 10, 100, 90, "%"));
            cross.settings.add(slider("cross_thick", "set_cross_thick", "set_cross_thick_desc", 1, 10, 2, " px"));
            cross.settings.add(toggle("cross_dot", "set_cross_dot", "set_cross_dot_desc", true));
            modules.add(cross);

            Module esp = new Module("esp", "mod_esp", "mod_esp_desc", 3, "visual", true);
            esp.settings.add(slider("esp_opacity", "set_esp_opacity", "set_esp_opacity_desc", 10, 100, 85, "%"));
            esp.settings.add(toggle("esp_dist", "set_esp_dist", "set_esp_dist_desc", true));
            esp.settings.add(toggle("esp_hp", "set_esp_hp", "set_esp_hp_desc", true));
            modules.add(esp);

            Module fov = new Module("fov", "mod_fov", "mod_fov_desc", 1, "visual", true);
            fov.settings.add(slider("fov_radius", "set_fov_radius", "set_fov_radius_desc", 10, 100, 80, "%"));
            fov.settings.add(slider("fov_opacity", "set_fov_opacity", "set_fov_opacity_desc", 10, 100, 60, "%"));
            modules.add(fov);

            Module trail = new Module("trail", "mod_trail", "mod_trail_desc", 4, "visual", true);
            trail.settings.add(slider("trail_opacity", "set_trail_opacity", "set_trail_opacity_desc", 10, 100, 85, "%"));
            trail.settings.add(slider("trail_dur", "set_trail_dur", "set_trail_dur_desc", 50, 500, 250, " ms"));
            modules.add(trail);

            Module radar = new Module("radar", "mod_radar", "mod_radar_desc", 5, "visual", false);
            radar.settings.add(slider("radar_size", "set_radar_size", "set_radar_size_desc", 80, 220, 140, " px"));
            radar.settings.add(slider("radar_opacity", "set_radar_opacity", "set_radar_opacity_desc", 10, 100, 80, "%"));
            modules.add(radar);

            Module hud = new Module("hud", "mod_hud", "mod_hud_desc", 6, "visual", true);
            hud.settings.add(toggle("hud_fps", "set_hud_fps", "set_hud_fps_desc", true));
            hud.settings.add(slider("hud_opacity", "set_hud_opacity", "set_hud_opacity_desc", 10, 100, 85, "%"));
            modules.add(hud);

            Module strafe = new Module("strafe", "mod_strafe", "mod_strafe_desc", 7, "utility", false);
            strafe.settings.add(slider("strafe_speed", "set_strafe_speed", "set_strafe_speed_desc", 10, 100, 55, "%"));
            modules.add(strafe);

            Module tap = new Module("tap", "mod_tap", "mod_tap_desc", 8, "utility", false);
            tap.settings.add(slider("tap_delay", "set_tap_delay", "set_tap_delay_desc", 0, 150, 0, " ms"));
            modules.add(tap);

            Module joy = new Module("joy", "mod_joy", "mod_joy_desc", 9, "utility", false);
            joy.settings.add(slider("joy_mult", "set_joy_mult", "set_joy_mult_desc", 50, 150, 100, "%"));
            modules.add(joy);

            Module cfg = new Module("config", "tab_settings", "", 10, "settings", true);
            cfg.settings.add(choice("language", "set_language", "", new String[]{"en", "de", "ru", "es", "fr"}, lang));
            cfg.settings.add(choice("theme", "set_theme", "", new String[]{"purple", "midnight", "crimson", "toxic", "mono"}, themeKey));
            cfg.settings.add(slider("gui_scale", "set_gui_scale", "", 70, 120, guiScale * 100f, "%"));
            cfg.settings.add(slider("gui_opacity", "set_gui_opacity", "", 50, 100, guiOpacity * 100f, "%"));
            modules.add(cfg);
        }

        void loadValues() {
            for (Module m : modules) {
                for (Setting s : m.settings) {
                    String k = "jk_" + s.key;
                    if (s.type == 1) s.value = prefs.getFloat(k, s.value);
                    else if (s.type == 0) s.boolValue = prefs.getBoolean(k, s.boolValue);
                    else if (s.type == 2) {
                        String v = prefs.getString(k, s.choiceValue);
                        if (v != null) s.choiceValue = v;
                    }
                }
            }
        }

        void save() {
            SharedPreferences.Editor e = prefs.edit();
            for (Module m : modules) {
                for (Setting s : m.settings) {
                    String k = "jk_" + s.key;
                    if (s.type == 1) e.putFloat(k, s.value);
                    else if (s.type == 0) e.putBoolean(k, s.boolValue);
                    else if (s.type == 2 && s.choiceValue != null) e.putString(k, s.choiceValue);
                }
            }
            e.putString("theme", themeKey);
            e.putString("lang", lang);
            e.putFloat("scale", guiScale);
            e.putFloat("opacity", guiOpacity);
            e.apply();
        }

        Module mod(String k) {
            for (Module m : modules) if (m.key.equals(k)) return m;
            return null;
        }

        Setting setting(String k) {
            for (Module m : modules) {
                for (Setting s : m.settings) {
                    if (s.key.equals(k)) return s;
                }
            }
            return null;
        }

        float val(String k) {
            Setting s = setting(k);
            return s != null ? s.value : 0f;
        }

        boolean bool(String k) {
            Setting s = setting(k);
            return s != null && s.boolValue;
        }

        void setLang(String code) {
            lang = code;
            Setting s = setting("language");
            if (s != null) s.choiceValue = code;
            save();
        }

        void setTheme(String key) {
            themeKey = key;
            theme = Theme.byKey(key);
            Setting s = setting("theme");
            if (s != null) s.choiceValue = key;
            save();
        }
    }

    // ================= LOCALIZATION =================
    static String tr(String code, String key) {
        String c = code != null ? code : "en";
        if ("de".equals(c)) {
            if ("app_name".equals(key)) return "JK MENU";
            if ("tagline".equals(key)) return "v1.0 • Android";
            if ("search".equals(key)) return "Features suchen";
            if ("tab_main".equals(key)) return "Main";
            if ("tab_combat".equals(key)) return "Kampf";
            if ("tab_visual".equals(key)) return "Visuell";
            if ("tab_utility".equals(key)) return "Utility";
            if ("tab_settings".equals(key)) return "Einstellungen";
            if ("on".equals(key)) return "An";
            if ("off".equals(key)) return "Aus";
            if ("mod_autododge".equals(key)) return "Auto Dodge";
            if ("mod_smartaim".equals(key)) return "Smart Aim";
            if ("mod_silentaim".equals(key)) return "Silent Aim";
            if ("mod_crosshair".equals(key)) return "Fadenkreuz";
            if ("mod_esp".equals(key)) return "Gegner ESP";
            if ("mod_fov".equals(key)) return "FOV Kreis";
            if ("mod_trail".equals(key)) return "Dodge Indikator";
            if ("mod_radar".equals(key)) return "Radar Overlay";
            if ("mod_hud".equals(key)) return "FPS HUD";
            if ("mod_strafe".equals(key)) return "Strafe Assist";
            if ("mod_tap".equals(key)) return "Tap Assist";
            if ("mod_joy".equals(key)) return "Joystick Boost";
            if ("set_dodge_chance".equals(key)) return "Ausweichchance";
            if ("set_dodge_react".equals(key)) return "Reaktionszeit";
            if ("set_dodge_dist".equals(key)) return "Ausweichdistanz";
            if ("set_dodge_strength".equals(key)) return "Ausweichstärke";
            if ("set_dodge_cd".equals(key)) return "Cooldown";
            if ("set_dodge_team".equals(key)) return "Teammates ignorieren";
            if ("set_aim_chance".equals(key)) return "Aim-Chance";
            if ("set_aim_react".equals(key)) return "Aim-Reaktion";
            if ("set_aim_strength".equals(key)) return "Aim-Stärke";
            if ("set_aim_smooth".equals(key)) return "Geschmeidigkeit";
            if ("set_aim_lead".equals(key)) return "Vorhaltung";
            if ("set_aim_fov".equals(key)) return "Aim-FOV";
            if ("set_aim_fire".equals(key)) return "Auto Fire";
            if ("set_language".equals(key)) return "Sprache";
            if ("set_theme".equals(key)) return "Theme";
            if ("set_gui_scale".equals(key)) return "GUI-Größe";
            if ("set_gui_opacity".equals(key)) return "GUI-Deckkraft";
            if ("lang_en".equals(key)) return "English";
            if ("lang_de".equals(key)) return "Deutsch";
            if ("lang_ru".equals(key)) return "Русский";
            if ("lang_es".equals(key)) return "Español";
            if ("lang_fr".equals(key)) return "Français";
            if ("theme_purple".equals(key)) return "Lila Rot";
            if ("theme_midnight".equals(key)) return "Midnight";
            if ("theme_crimson".equals(key)) return "Crimson";
            if ("theme_toxic".equals(key)) return "Toxic";
            if ("theme_mono".equals(key)) return "Mono";
        } else if ("ru".equals(c)) {
            if ("tab_main".equals(key)) return "Главная";
            if ("tab_combat".equals(key)) return "Бой";
            if ("tab_visual".equals(key)) return "Визуал";
            if ("tab_utility".equals(key)) return "Утилиты";
            if ("tab_settings".equals(key)) return "Настройки";
            if ("on".equals(key)) return "Вкл";
            if ("off".equals(key)) return "Выкл";
            if ("app_name".equals(key)) return "JK MENU";
            if ("tagline".equals(key)) return "v1.0 • Android";
            if ("search".equals(key)) return "Поиск";
        } else if ("es".equals(c)) {
            if ("tab_main".equals(key)) return "Main";
            if ("tab_combat".equals(key)) return "Combate";
            if ("tab_visual".equals(key)) return "Visual";
            if ("tab_utility".equals(key)) return "Utility";
            if ("tab_settings".equals(key)) return "Ajustes";
            if ("on".equals(key)) return "On";
            if ("off".equals(key)) return "Off";
            if ("app_name".equals(key)) return "JK MENU";
            if ("tagline".equals(key)) return "v1.0 • Android";
            if ("search".equals(key)) return "Buscar";
        } else if ("fr".equals(c)) {
            if ("tab_main".equals(key)) return "Main";
            if ("tab_combat".equals(key)) return "Combat";
            if ("tab_visual".equals(key)) return "Visuel";
            if ("tab_utility".equals(key)) return "Utilitaire";
            if ("tab_settings".equals(key)) return "Paramètres";
            if ("on".equals(key)) return "On";
            if ("off".equals(key)) return "Off";
            if ("app_name".equals(key)) return "JK MENU";
            if ("tagline".equals(key)) return "v1.0 • Android";
            if ("search".equals(key)) return "Rechercher";
        }

        // English default
        if ("app_name".equals(key)) return "JK MENU";
        if ("tagline".equals(key)) return "v1.0 • Android";
        if ("search".equals(key)) return "Search features";
        if ("tab_main".equals(key)) return "Main";
        if ("tab_combat".equals(key)) return "Combat";
        if ("tab_visual".equals(key)) return "Visual";
        if ("tab_utility".equals(key)) return "Utility";
        if ("tab_settings".equals(key)) return "Settings";
        if ("on".equals(key)) return "On";
        if ("off".equals(key)) return "Off";
        if ("mod_autododge".equals(key)) return "Auto Dodge";
        if ("mod_smartaim".equals(key)) return "Smart Aim";
        if ("mod_silentaim".equals(key)) return "Silent Aim";
        if ("mod_crosshair".equals(key)) return "Crosshair";
        if ("mod_esp".equals(key)) return "Enemy ESP";
        if ("mod_fov".equals(key)) return "FOV Circle";
        if ("mod_trail".equals(key)) return "Dodge Indicator";
        if ("mod_radar".equals(key)) return "Radar Overlay";
        if ("mod_hud".equals(key)) return "FPS HUD";
        if ("mod_strafe".equals(key)) return "Strafe Assist";
        if ("mod_tap".equals(key)) return "Tap Assist";
        if ("mod_joy".equals(key)) return "Joystick Boost";
        if ("set_dodge_chance".equals(key)) return "Dodge Chance";
        if ("set_dodge_react".equals(key)) return "Reaction Time";
        if ("set_dodge_dist".equals(key)) return "Dodge Distance";
        if ("set_dodge_strength".equals(key)) return "Dodge Strength";
        if ("set_dodge_cd".equals(key)) return "Dodge Cooldown";
        if ("set_dodge_team".equals(key)) return "Ignore Teammates";
        if ("set_aim_chance".equals(key)) return "Aim Chance";
        if ("set_aim_react".equals(key)) return "Aim Reaction";
        if ("set_aim_strength".equals(key)) return "Aim Strength";
        if ("set_aim_smooth".equals(key)) return "Smoothness";
        if ("set_aim_lead".equals(key)) return "Prediction Lead";
        if ("set_aim_fov".equals(key)) return "Aim FOV";
        if ("set_aim_fire".equals(key)) return "Auto Fire";
        if ("set_language".equals(key)) return "Language";
        if ("set_theme".equals(key)) return "Theme";
        if ("set_gui_scale".equals(key)) return "GUI Scale";
        if ("set_gui_opacity".equals(key)) return "GUI Opacity";
        if ("lang_en".equals(key)) return "English";
        if ("lang_de".equals(key)) return "Deutsch";
        if ("lang_ru".equals(key)) return "Русский";
        if ("lang_es".equals(key)) return "Español";
        if ("lang_fr".equals(key)) return "Français";
        if ("theme_purple".equals(key)) return "Purple Red";
        if ("theme_midnight".equals(key)) return "Midnight";
        if ("theme_crimson".equals(key)) return "Crimson";
        if ("theme_toxic".equals(key)) return "Toxic";
        if ("theme_mono".equals(key)) return "Mono";
        return key;
    }

    // ================= ENGINE =================
    static class Engine {
        final Handler handler = new Handler(Looper.getMainLooper());
        final List<float[]> enemies = new ArrayList<>();
        float[] dodgeFlash = null;
        long dodgeFlashUntil = 0L;
        float[] lastEnemy = null;
        long lastScan = 0L, lastAim = 0L, lastDodge = 0L;
        int fps = 60;
        long fpsTime = System.currentTimeMillis();
        int frames = 0;
        boolean running = false;
        boolean scanning = false;
        final JKController ctrl;

        Engine(JKController c) {
            ctrl = c;
        }

        void start() {
            if (running) return;
            running = true;
            handler.post(loop);
        }

        final Runnable loop = new Runnable() {
            @Override
            public void run() {
                if (!running || ctrl == null) return;
                try {
                    long now = System.currentTimeMillis();
                    frames++;
                    if (now - fpsTime >= 1000) {
                        fps = frames;
                        frames = 0;
                        fpsTime = now;
                    }
                    Store st = ctrl.store;
                    Module dm = st.mod("autododge");
                    Module am = st.mod("smartaim");
                    Module em = st.mod("esp");
                    Module sm = st.mod("silentaim");
                    boolean need = (dm != null && dm.enabled)
                            || (am != null && am.enabled)
                            || (em != null && em.enabled)
                            || (sm != null && sm.enabled);
                    if (need && !scanning && now - lastScan >= 100) {
                        lastScan = now;
                        ctrl.requestScan();
                    }
                    if (ctrl.view != null) ctrl.view.invalidate();
                } catch (Throwable ignored) {
                }
                handler.postDelayed(this, 33);
            }
        };

        void processBitmap(Bitmap bmp) {
            if (bmp == null) return;
            Store st = ctrl.store;
            enemies.clear();
            try {
                int w = bmp.getWidth();
                int h = bmp.getHeight();
                if (w > 0 && h > 0) {
                    int gw = 20, gh = 20;
                    int[][] cnt = new int[gh][gw];
                    int[] px = new int[w * h];
                    bmp.getPixels(px, 0, w, 0, 0, w, h);
                    for (int y = 0; y < h; y += 2) {
                        for (int x = 0; x < w; x += 2) {
                            int p = px[y * w + x];
                            int r = (p >> 16) & 255;
                            int g = (p >> 8) & 255;
                            int b = p & 255;
                            if (r > 185 && g < 80 && b < 85) {
                                int gx = x * gw / w;
                                int gy = y * gh / h;
                                if (gx >= 0 && gx < gw && gy >= 0 && gy < gh) {
                                    cnt[gy][gx]++;
                                }
                            }
                        }
                    }
                    for (int gy = 0; gy < gh; gy++) {
                        for (int gx = 0; gx < gw; gx++) {
                            if (cnt[gy][gx] >= 2) {
                                enemies.add(new float[]{(gx + 0.5f) / gw, (gy + 0.5f) / gh});
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
                return;
            }

            if (enemies.isEmpty()) return;
            long now = System.currentTimeMillis();

            Module dodgeM = st.mod("autododge");
            if (dodgeM != null && dodgeM.enabled) {
                long cd = (long) st.val("dodge_cd");
                if (now - lastDodge >= cd) {
                    float bestD = 999f;
                    float[] best = null;
                    for (float[] p : enemies) {
                        float d = (float) Math.hypot(p[0] - 0.5f, p[1] - 0.5f);
                        if (d < bestD) {
                            bestD = d;
                            best = p;
                        }
                    }
                    if (best != null && bestD < 0.24f) {
                        float chance = st.val("dodge_chance") / 100f;
                        if (chance >= 1f || Math.random() <= chance) {
                            lastDodge = now;
                            dodgeFlash = best;
                            dodgeFlashUntil = now + (long) st.val("trail_dur");
                            float dx = 0.5f - best[0];
                            float dy = 0.5f - best[1];
                            float len = (float) Math.hypot(dx, dy);
                            if (len < 0.01f) {
                                dx = 0.25f;
                                dy = -0.15f;
                                len = (float) Math.hypot(dx, dy);
                            }
                            dx /= len;
                            dy /= len;
                            float dist = st.val("dodge_dist") / 100f;
                            float str = st.val("dodge_strength") / 100f;
                            final float jx = 0.16f, jy = 0.80f;
                            final float tx = jx + dx * 0.12f * dist;
                            final float ty = jy + dy * 0.12f * dist;
                            final long dur = Math.max(35L, (long) (160 - 110 * str));
                            final long react = (long) st.val("dodge_react");
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    ctrl.dispatchSwipe(jx, jy, tx, ty, dur);
                                }
                            }, Math.max(0L, react));
                        }
                    }
                }
            }

            Module aimM = st.mod("smartaim");
            if (aimM != null && aimM.enabled && st.bool("aim_fire")) {
                long react = Math.max(80L, (long) st.val("aim_react"));
                if (now - lastAim >= react) {
                    float fov = st.val("aim_fov") / 100f;
                    float chance = st.val("aim_chance") / 100f;
                    float bestD = 999f;
                    float[] best = null;
                    for (float[] p : enemies) {
                        float d = (float) Math.hypot(p[0] - 0.5f, p[1] - 0.5f);
                        if (d < fov * 0.45f && d < bestD) {
                            bestD = d;
                            best = p;
                        }
                    }
                    if (best != null && (chance >= 1f || Math.random() <= chance)) {
                        lastAim = now;
                        float lead = st.val("aim_lead") / 100f;
                        float ax = best[0];
                        float ay = best[1];
                        if (lead > 0f && lastEnemy != null) {
                            ax += (best[0] - lastEnemy[0]) * lead * 3.5f;
                            ay += (best[1] - lastEnemy[1]) * lead * 3.5f;
                        }
                        lastEnemy = new float[]{best[0], best[1]};
                        float str = st.val("aim_strength") / 100f;
                        float jx = 0.82f, jy = 0.80f;
                        float dx = ax - jx;
                        float dy = ay - jy;
                        float len = (float) Math.hypot(dx, dy);
                        if (len < 0.01f) len = 1f;
                        dx /= len;
                        dy /= len;
                        final float tx = jx + dx * 0.12f * (0.4f + 0.6f * str);
                        final float ty = jy + dy * 0.12f * (0.4f + 0.6f * str);
                        final long dur = Math.max(40L, (long) (140 - 90 * (st.val("aim_smooth") / 100f)));
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                ctrl.dispatchSwipe(0.82f, 0.80f, tx, ty, dur);
                            }
                        }, react);
                    }
                }
            }
        }
    }

    // ================= CONTROLLER =================
    static class JKController {
        final Activity activity;
        final Store store;
        JKView view;
        final Engine engine;
        String tab = "combat";
        Module selected;
        String searchFilter = "";
        Bitmap captureBuf;

        JKController(Activity a) {
            activity = a;
            store = new Store(a);
            selected = store.mod("autododge");
            engine = new Engine(this);
        }

        void attachToWindow() {
            try {
                Window win = activity.getWindow();
                if (win == null) return;
                View decorView = win.getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                ViewGroup decor = (ViewGroup) decorView;
                if (view != null && view.getParent() == decor) return;
                view = new JKView(this);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
                decor.addView(view, lp);
                engine.start();
            } catch (Throwable t) {
                android.util.Log.e("JKMenu", "attachToWindow failed", t);
            }
        }

        View getGameView() {
            try {
                View content = activity.findViewById(android.R.id.content);
                if (content != null) return content;
                Window w = activity.getWindow();
                return w != null ? w.getDecorView() : null;
            } catch (Throwable t) {
                return null;
            }
        }

        void requestScan() {
            if (engine.scanning) return;
            try {
                Window win = activity.getWindow();
                if (win == null) return;
                final int sw = 96;
                final int sh = 54;
                if (captureBuf == null || captureBuf.getWidth() != sw || captureBuf.getHeight() != sh) {
                    captureBuf = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
                }
                engine.scanning = true;
                PixelCopy.request(win, captureBuf, new PixelCopy.OnPixelCopyFinishedListener() {
                    @Override
                    public void onPixelCopyFinished(int copyResult) {
                        engine.scanning = false;
                        if (copyResult == PixelCopy.SUCCESS) {
                            engine.processBitmap(captureBuf);
                        }
                    }
                }, engine.handler);
            } catch (Throwable t) {
                engine.scanning = false;
            }
        }

        void dispatchSwipe(final float nx1, final float ny1, final float nx2, final float ny2, final long durMs) {
            try {
                final View target = getGameView();
                if (target == null) return;
                final int w = target.getWidth();
                final int h = target.getHeight();
                if (w < 10 || h < 10) return;
                final long downTime = SystemClock.uptimeMillis();
                final float x1 = nx1 * w;
                final float y1 = ny1 * h;
                final float x2 = nx2 * w;
                final float y2 = ny2 * h;
                MotionEvent evDown = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x1, y1, 0);
                target.dispatchTouchEvent(evDown);
                evDown.recycle();
                final int steps = 5;
                for (int i = 1; i <= steps; i++) {
                    final float t = i / (float) steps;
                    final long delay = (long) (durMs * t);
                    engine.handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                long now = SystemClock.uptimeMillis();
                                float x = x1 + (x2 - x1) * t;
                                float y = y1 + (y2 - y1) * t;
                                MotionEvent ev = MotionEvent.obtain(downTime, now, MotionEvent.ACTION_MOVE, x, y, 0);
                                target.dispatchTouchEvent(ev);
                                ev.recycle();
                            } catch (Throwable ignored) {
                            }
                        }
                    }, delay);
                }
                engine.handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            long now = SystemClock.uptimeMillis();
                            MotionEvent ev = MotionEvent.obtain(downTime, now, MotionEvent.ACTION_UP, x2, y2, 0);
                            target.dispatchTouchEvent(ev);
                            ev.recycle();
                        } catch (Throwable ignored) {
                        }
                    }
                }, durMs + 10);
            } catch (Throwable ignored) {
            }
        }

        void showSearchDialog() {
            try {
                final EditText et = new EditText(activity);
                et.setInputType(InputType.TYPE_CLASS_TEXT);
                et.setText(searchFilter);
                new AlertDialog.Builder(activity)
                        .setTitle(tr(store.lang, "search"))
                        .setView(et)
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                searchFilter = et.getText().toString().toLowerCase(Locale.ROOT);
                                if (view != null) {
                                    view.rebuildLayout();
                                    view.invalidate();
                                }
                            }
                        })
                        .setNegativeButton("Clear", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                searchFilter = "";
                                if (view != null) {
                                    view.rebuildLayout();
                                    view.invalidate();
                                }
                            }
                        })
                        .show();
            } catch (Throwable ignored) {
            }
        }
    }

    // ================= CUSTOM CANVAS VIEW =================
    static class JKView extends View {
        final JKController ctrl;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float density;
        boolean panelOpen = true;
        final RectF panelRect = new RectF();
        final RectF reopenRect = new RectF();
        final RectF closeRect = new RectF();
        final RectF searchRect = new RectF();
        final RectF leftRect = new RectF();
        final RectF rightRect = new RectF();
        final RectF[] tabRects = new RectF[5];
        final List<Module> visibleModules = new ArrayList<>();
        final List<RectF> cardRects = new ArrayList<>();
        final List<RectF> toggleRects = new ArrayList<>();
        Module activeModule;
        final List<Setting> activeSettings = new ArrayList<>();
        final List<RectF> settingRects = new ArrayList<>();
        final List<RectF> controlRects = new ArrayList<>();

        Setting draggingSetting = null;
        int draggingIndex = -1;
        float scrollLeftY = 0f, scrollRightY = 0f;
        float lastTouchY = 0f;
        boolean scrollingLeft = false, scrollingRight = false;

        public JKView(JKController c) {
            super(c.activity);
            ctrl = c;
            density = getResources().getDisplayMetrics().density;
            for (int i = 0; i < 5; i++) tabRects[i] = new RectF();
        }

        float dp(float v) {
            return v * density;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            layoutUI();
        }

        void layoutUI() {
            int w = getWidth();
            int h = getHeight();
            if (w < 10 || h < 10) return;
            float scale = ctrl.store.guiScale;
            float maxW = Math.min(w * 0.92f, dp(1120));
            float maxH = Math.min(h * 0.80f, dp(720));
            float pw = Math.min(w - dp(20), maxW * scale);
            float ph = Math.min(h - dp(40), maxH * scale);
            panelRect.set((w - pw) / 2f, (h - ph) / 2f, (w + pw) / 2f, (h + ph) / 2f);

            reopenRect.set((w - dp(64)) / 2f, dp(16), (w + dp(64)) / 2f, dp(52));
            closeRect.set(panelRect.right - dp(46), panelRect.top + dp(18),
                    panelRect.right - dp(16), panelRect.top + dp(48));

            float headerH = dp(66);
            float tabsH = dp(44);
            searchRect.set(panelRect.left + dp(290), panelRect.top + dp(16),
                    Math.min(panelRect.left + dp(650), panelRect.right - dp(170)), panelRect.top + dp(50));
            if (searchRect.left > searchRect.right - dp(80)) {
                searchRect.set(panelRect.left + dp(210), panelRect.top + dp(16),
                        panelRect.right - dp(160), panelRect.top + dp(50));
            }

            float tabW = panelRect.width() / 5f;
            for (int i = 0; i < 5; i++) {
                tabRects[i].set(panelRect.left + i * tabW, panelRect.top + headerH,
                        panelRect.left + (i + 1) * tabW, panelRect.top + headerH + tabsH);
            }

            float contentTop = panelRect.top + headerH + tabsH + dp(1);
            float leftW = panelRect.width() * 0.62f;
            leftRect.set(panelRect.left, contentTop, panelRect.left + leftW, panelRect.bottom);
            rightRect.set(panelRect.left + leftW, contentTop, panelRect.right, panelRect.bottom);
            rebuildLayout();
        }

        void rebuildLayout() {
            Store st = ctrl.store;
            visibleModules.clear();
            if ("settings".equals(ctrl.tab)) {
                Module cfg = st.mod("config");
                if (cfg != null) visibleModules.add(cfg);
            } else {
                for (Module m : st.modules) {
                    if (m.category.equals(ctrl.tab)) {
                        if (ctrl.searchFilter.isEmpty()
                                || tr(st.lang, m.titleKey).toLowerCase(Locale.ROOT).contains(ctrl.searchFilter)) {
                            visibleModules.add(m);
                        }
                    }
                }
            }
            if (ctrl.selected == null || !visibleModules.contains(ctrl.selected)) {
                if (!visibleModules.isEmpty()) ctrl.selected = visibleModules.get(0);
            }
            activeModule = ctrl.selected;
            activeSettings.clear();
            if (activeModule != null) activeSettings.addAll(activeModule.settings);

            float pad = dp(14);
            float leftW = leftRect.width();
            float cardW = "settings".equals(ctrl.tab) ? (leftW - pad * 2f) : (leftW - pad * 3f) / 2f;
            float cardH = dp(64);
            cardRects.clear();
            toggleRects.clear();
            float startY = leftRect.top + dp(36) - scrollLeftY;
            for (int i = 0; i < visibleModules.size(); i++) {
                int col = "settings".equals(ctrl.tab) ? 0 : (i % 2);
                int row = "settings".equals(ctrl.tab) ? i : (i / 2);
                float x = leftRect.left + pad + col * (cardW + pad);
                float y = startY + row * (cardH + pad);
                RectF cr = new RectF(x, y, x + cardW, y + cardH);
                cardRects.add(cr);
                toggleRects.add(new RectF(cr.right - dp(62), cr.centerY() - dp(13),
                        cr.right - dp(14), cr.centerY() + dp(13)));
            }

            settingRects.clear();
            controlRects.clear();
            float rowW = rightRect.width() - dp(24);
            float rowH = dp(66);
            float sy = rightRect.top + dp(76) - scrollRightY;
            for (int i = 0; i < activeSettings.size(); i++) {
                RectF rr = new RectF(rightRect.left + dp(12), sy + i * (rowH + dp(8)),
                        rightRect.left + dp(12) + rowW, sy + i * (rowH + dp(8)) + rowH);
                settingRects.add(rr);
                controlRects.add(new RectF(rr.left + dp(12), rr.bottom - dp(26), rr.right - dp(12), rr.bottom - dp(6)));
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            try {
                Store st = ctrl.store;
                Theme t = st.theme;
                drawVisualOverlays(canvas, t);

                if (!panelOpen) {
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(t.panel2);
                    canvas.drawRoundRect(reopenRect, dp(14), dp(14), p);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(dp(1.5f));
                    p.setColor(t.accent);
                    canvas.drawRoundRect(reopenRect, dp(14), dp(14), p);
                    p.setStyle(Paint.Style.FILL);
                    drawTextCenter(canvas, "JK", reopenRect.centerX(), reopenRect.centerY() + dp(6), dp(16), t.text, true);
                    return;
                }

                p.setColor(t.bg);
                p.setAlpha((int) (255 * 0.45f * st.guiOpacity));
                canvas.drawRect(0, 0, getWidth(), getHeight(), p);

                p.setColor(t.panel);
                p.setAlpha((int) (255 * st.guiOpacity));
                canvas.drawRoundRect(panelRect, dp(20), dp(20), p);
                p.setAlpha(255);

                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(1.2f));
                p.setColor(t.border);
                canvas.drawRoundRect(panelRect, dp(20), dp(20), p);
                p.setStyle(Paint.Style.FILL);

                p.setColor(t.panel2);
                RectF headerR = new RectF(panelRect.left, panelRect.top, panelRect.right, panelRect.top + dp(66));
                canvas.save();
                Path clip = new Path();
                clip.addRoundRect(panelRect, dp(20), dp(20), Path.Direction.CW);
                canvas.clipPath(clip);
                canvas.drawRect(headerR, p);
                p.setColor(t.border);
                canvas.drawRect(panelRect.left, headerR.bottom, panelRect.right, headerR.bottom + dp(1), p);
                canvas.restore();

                drawText(canvas, "JK", panelRect.left + dp(20), panelRect.top + dp(42), dp(24), t.accent2, true);
                drawText(canvas, tr(st.lang, "app_name"), panelRect.left + dp(66), panelRect.top + dp(28), dp(18), t.text, true);
                drawText(canvas, tr(st.lang, "tagline"), panelRect.left + dp(66), panelRect.top + dp(47), dp(11), t.sub, false);

                p.setColor(t.bg);
                canvas.drawRoundRect(searchRect, dp(10), dp(10), p);
                p.setStyle(Paint.Style.STROKE);
                p.setColor(t.border);
                canvas.drawRoundRect(searchRect, dp(10), dp(10), p);
                p.setStyle(Paint.Style.FILL);
                String sq = ctrl.searchFilter.isEmpty() ? tr(st.lang, "search") : ctrl.searchFilter;
                drawText(canvas, sq, searchRect.left + dp(12), searchRect.centerY() + dp(4), dp(12),
                        ctrl.searchFilter.isEmpty() ? t.sub : t.text, false);

                p.setColor(t.danger);
                canvas.drawRoundRect(closeRect, dp(14), dp(14), p);
                drawTextCenter(canvas, "×", closeRect.centerX(), closeRect.centerY() + dp(7), dp(22), Color.WHITE, true);

                String[] tabs = {"main", "combat", "visual", "utility", "settings"};
                for (int i = 0; i < 5; i++) {
                    boolean sel = tabs[i].equals(ctrl.tab);
                    drawTextCenter(canvas, tr(st.lang, "tab_" + tabs[i]), tabRects[i].centerX(),
                            tabRects[i].centerY() + dp(4), dp(13), sel ? t.accent : t.sub, true);
                    if (sel) {
                        p.setColor(t.accent);
                        canvas.drawRoundRect(new RectF(tabRects[i].left + dp(16), tabRects[i].bottom - dp(4),
                                tabRects[i].right - dp(16), tabRects[i].bottom), dp(2), dp(2), p);
                    }
                }

                canvas.save();
                canvas.clipRect(leftRect);
                drawText(canvas, "FEATURES / " + visibleModules.size(), leftRect.left + dp(14),
                        leftRect.top + dp(20), dp(11), t.sub, true);
                for (int i = 0; i < visibleModules.size() && i < cardRects.size(); i++) {
                    Module m = visibleModules.get(i);
                    RectF cr = cardRects.get(i);
                    p.setColor(t.card);
                    canvas.drawRoundRect(cr, dp(14), dp(14), p);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(dp(m == activeModule ? 1.8f : 1f));
                    p.setColor(m == activeModule ? t.accent : t.border);
                    canvas.drawRoundRect(cr, dp(14), dp(14), p);
                    p.setStyle(Paint.Style.FILL);

                    drawModuleIcon(canvas, cr.left + dp(20), cr.top + dp(20), m.icon, t.accent);
                    drawText(canvas, tr(st.lang, m.titleKey), cr.left + dp(38), cr.top + dp(24), dp(13), t.text, true);
                    drawText(canvas, m.enabled ? tr(st.lang, "on") : tr(st.lang, "off"),
                            cr.left + dp(38), cr.top + dp(43), dp(11), m.enabled ? t.ok : t.sub, false);
                    drawToggle(canvas, toggleRects.get(i), m.enabled, t);
                }
                canvas.restore();

                p.setColor(t.panel2);
                canvas.drawRect(rightRect, p);
                p.setColor(t.border);
                canvas.drawRect(rightRect.left, rightRect.top, rightRect.left + dp(1), rightRect.bottom, p);

                canvas.save();
                canvas.clipRect(rightRect);
                if (activeModule != null) {
                    drawText(canvas, tr(st.lang, activeModule.titleKey), rightRect.left + dp(16),
                            rightRect.top + dp(28), dp(17), t.text, true);
                    String desc = tr(st.lang, activeModule.descKey);
                    drawText(canvas, desc, rightRect.left + dp(16), rightRect.top + dp(48), dp(11), t.sub, false);

                    for (int i = 0; i < activeSettings.size() && i < settingRects.size() && i < controlRects.size(); i++) {
                        Setting s = activeSettings.get(i);
                        RectF rr = settingRects.get(i);
                        if (rr.bottom < rightRect.top + dp(60) || rr.top > rightRect.bottom + dp(20)) continue;

                        p.setColor(t.card);
                        canvas.drawRoundRect(rr, dp(12), dp(12), p);

                        drawText(canvas, tr(st.lang, s.titleKey), rr.left + dp(12), rr.top + dp(20), dp(13), t.text, true);
                        String sd = tr(st.lang, s.descKey);
                        if (!sd.equals(s.descKey)) {
                            drawText(canvas, sd, rr.left + dp(12), rr.top + dp(35), dp(10), t.sub, false);
                        }

                        RectF ctrlR = controlRects.get(i);
                        if (s.type == 0) {
                            RectF tog = new RectF(rr.right - dp(60), rr.top + dp(16), rr.right - dp(12), rr.top + dp(42));
                            drawToggle(canvas, tog, s.boolValue, t);
                            controlRects.set(i, tog);
                        } else if (s.type == 1) {
                            drawSlider(canvas, ctrlR, s, t);
                        } else if (s.type == 2) {
                            drawChoices(canvas, ctrlR, s, t);
                        }
                    }
                }
                canvas.restore();
            } catch (Throwable ignored) {
            }
        }

        void drawVisualOverlays(Canvas canvas, Theme t) {
            Store st = ctrl.store;
            int w = getWidth();
            int h = getHeight();
            Engine eng = ctrl.engine;

            Module crossM = st.mod("crosshair");
            if (crossM != null && crossM.enabled) {
                float sz = dp(st.val("cross_size") * 0.8f);
                int alpha = (int) (255 * st.val("cross_opacity") / 100f);
                p.setColor(Color.argb(alpha, 255, 46, 99));
                p.setStrokeWidth(Math.max(dp(1.5f), st.val("cross_thick")));
                canvas.drawLine(w / 2f - sz, h / 2f, w / 2f - dp(4), h / 2f, p);
                canvas.drawLine(w / 2f + dp(4), h / 2f, w / 2f + sz, h / 2f, p);
                canvas.drawLine(w / 2f, h / 2f - sz, w / 2f, h / 2f - dp(4), p);
                canvas.drawLine(w / 2f, h / 2f + dp(4), w / 2f, h / 2f + sz, p);
                if (st.bool("cross_dot")) {
                    p.setColor(Color.YELLOW);
                    canvas.drawCircle(w / 2f, h / 2f, dp(2), p);
                }
            }

            Module fovM = st.mod("fov");
            if (fovM != null && fovM.enabled) {
                float rad = Math.min(w, h) * 0.42f * (st.val("fov_radius") / 100f);
                int alpha = (int) (255 * st.val("fov_opacity") / 100f);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(1.5f));
                p.setColor(Color.argb(alpha, Color.red(t.accent), Color.green(t.accent), Color.blue(t.accent)));
                canvas.drawCircle(w / 2f, h / 2f, rad, p);
                p.setStyle(Paint.Style.FILL);
            }

            Module espM = st.mod("esp");
            if (espM != null && espM.enabled && !eng.enemies.isEmpty()) {
                int alpha = (int) (255 * st.val("esp_opacity") / 100f);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(2));
                p.setColor(Color.argb(alpha, 255, 46, 99));
                for (float[] e : eng.enemies) {
                    float ex = e[0] * w;
                    float ey = e[1] * h;
                    canvas.drawRect(ex - dp(16), ey - dp(24), ex + dp(16), ey + dp(16), p);
                    if (st.bool("esp_dist")) {
                        float d = (float) Math.hypot(ex - w / 2f, ey - h / 2f) / dp(40);
                        drawText(canvas, String.format(Locale.US, "%.0fm", d), ex - dp(12), ey - dp(28),
                                dp(10), Color.WHITE, true);
                    }
                }
                p.setStyle(Paint.Style.FILL);
            }

            long now = System.currentTimeMillis();
            if (eng.dodgeFlash != null && now < eng.dodgeFlashUntil) {
                float fx = eng.dodgeFlash[0] * w;
                float fy = eng.dodgeFlash[1] * h;
                int alpha = (int) (255 * st.val("trail_opacity") / 100f);
                p.setColor(Color.argb(alpha, 255, 46, 99));
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(3));
                canvas.drawCircle(fx, fy, dp(18), p);
                p.setStyle(Paint.Style.FILL);
            }

            Module radM = st.mod("radar");
            if (radM != null && radM.enabled) {
                float rs = dp(st.val("radar_size") * 0.5f);
                float cx = dp(20) + rs;
                float cy = h * 0.25f;
                int alpha = (int) (255 * st.val("radar_opacity") / 100f);
                p.setColor(Color.argb((int) (alpha * 0.5f), 18, 13, 30));
                canvas.drawCircle(cx, cy, rs, p);
                p.setStyle(Paint.Style.STROKE);
                p.setColor(t.accent);
                canvas.drawCircle(cx, cy, rs, p);
                p.setStyle(Paint.Style.FILL);
                p.setColor(t.accent2);
                for (float[] e : eng.enemies) {
                    float rx = cx + (e[0] - 0.5f) * 2f * rs;
                    float ry = cy + (e[1] - 0.5f) * 2f * rs;
                    if (Math.hypot(rx - cx, ry - cy) <= rs) canvas.drawCircle(rx, ry, dp(3), p);
                }
            }

            Module hudM = st.mod("hud");
            if (hudM != null && hudM.enabled && st.bool("hud_fps")) {
                int alpha = (int) (255 * st.val("hud_opacity") / 100f);
                drawText(canvas, "JK • " + eng.fps + " FPS", dp(16), h - dp(18), dp(12),
                        Color.argb(alpha, 255, 255, 255), true);
            }
        }

        void drawToggle(Canvas canvas, RectF r, boolean on, Theme t) {
            p.setColor(on ? t.accent : t.track);
            canvas.drawRoundRect(r, r.height() / 2f, r.height() / 2f, p);
            float kd = r.height() - dp(6);
            float kx = on ? (r.right - kd - dp(3)) : (r.left + dp(3));
            p.setColor(Color.WHITE);
            canvas.drawCircle(kx + kd / 2f, r.centerY(), kd / 2f, p);
        }

        void drawSlider(Canvas canvas, RectF r, Setting s, Theme t) {
            float pct = (s.value - s.min) / Math.max(1f, (s.max - s.min));
            float trackH = dp(8);
            RectF bar = new RectF(r.left, r.centerY() - trackH / 2f, r.right - dp(56), r.centerY() + trackH / 2f);
            p.setColor(t.track);
            canvas.drawRoundRect(bar, trackH / 2f, trackH / 2f, p);
            p.setColor(t.accent);
            canvas.drawRoundRect(new RectF(bar.left, bar.top, bar.left + bar.width() * pct, bar.bottom),
                    trackH / 2f, trackH / 2f, p);
            float kx = bar.left + bar.width() * pct;
            p.setColor(Color.WHITE);
            canvas.drawCircle(kx, bar.centerY(), dp(9), p);
            String valStr = String.format(Locale.US, "%.0f%s", s.value, s.unit != null ? s.unit : "%");
            drawText(canvas, valStr, bar.right + dp(8), bar.centerY() + dp(4), dp(12), t.sub, true);
        }

        void drawChoices(Canvas canvas, RectF r, Setting s, Theme t) {
            if (s.choices == null || s.choices.length == 0) return;
            int n = s.choices.length;
            float cw = r.width() / n;
            for (int i = 0; i < n; i++) {
                String ch = s.choices[i];
                boolean sel = ch.equals(s.choiceValue);
                RectF br = new RectF(r.left + i * cw, r.top, r.left + (i + 1) * cw - dp(4), r.bottom);
                p.setColor(sel ? t.bg : t.track);
                canvas.drawRoundRect(br, dp(8), dp(8), p);
                String label = ch;
                if ("language".equals(s.key)) label = tr(ctrl.store.lang, "lang_" + ch);
                else if ("theme".equals(s.key)) label = tr(ctrl.store.lang, "theme_" + ch);
                drawTextCenter(canvas, label, br.centerX(), br.centerY() + dp(4), dp(10),
                        sel ? t.accent : t.sub, true);
            }
        }

        void drawModuleIcon(Canvas canvas, float cx, float cy, int type, int color) {
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(1.8f));
            if (type == 0) {
                canvas.drawCircle(cx, cy, dp(8), p);
            } else if (type == 1) {
                canvas.drawCircle(cx, cy, dp(8), p);
                canvas.drawLine(cx - dp(10), cy, cx + dp(10), cy, p);
                canvas.drawLine(cx, cy - dp(10), cx, cy + dp(10), p);
            } else if (type == 2) {
                canvas.drawLine(cx - dp(7), cy, cx + dp(7), cy, p);
                canvas.drawLine(cx, cy - dp(7), cx, cy + dp(7), p);
            } else {
                canvas.drawRect(cx - dp(7), cy - dp(7), cx + dp(7), cy + dp(7), p);
            }
            p.setStyle(Paint.Style.FILL);
        }

        void drawText(Canvas canvas, String text, float x, float y, float size, int color, boolean bold) {
            if (text == null) return;
            tp.setColor(color);
            tp.setTextSize(size);
            tp.setFakeBoldText(bold);
            tp.setTypeface(Typeface.create(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL));
            canvas.drawText(text, x, y, tp);
        }

        void drawTextCenter(Canvas canvas, String text, float cx, float y, float size, int color, boolean bold) {
            if (text == null) return;
            tp.setColor(color);
            tp.setTextSize(size);
            tp.setFakeBoldText(bold);
            tp.setTypeface(Typeface.create(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL));
            float tw = tp.measureText(text);
            canvas.drawText(text, cx - tw / 2f, y, tp);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            try {
                float x = ev.getX();
                float y = ev.getY();
                int action = ev.getActionMasked();
                Store st = ctrl.store;

                if (!panelOpen) {
                    if (action == MotionEvent.ACTION_DOWN && reopenRect.contains(x, y)) {
                        panelOpen = true;
                        layoutUI();
                        invalidate();
                        return true;
                    }
                    return false;
                }

                if (action == MotionEvent.ACTION_DOWN) {
                    if (closeRect.contains(x, y)) {
                        panelOpen = false;
                        invalidate();
                        return true;
                    }
                    if (searchRect.contains(x, y)) {
                        ctrl.showSearchDialog();
                        return true;
                    }
                    for (int i = 0; i < 5; i++) {
                        if (tabRects[i].contains(x, y)) {
                            String[] tabs = {"main", "combat", "visual", "utility", "settings"};
                            ctrl.tab = tabs[i];
                            scrollLeftY = 0f;
                            scrollRightY = 0f;
                            ctrl.selected = null;
                            rebuildLayout();
                            invalidate();
                            return true;
                        }
                    }
                    for (int i = 0; i < cardRects.size() && i < visibleModules.size() && i < toggleRects.size(); i++) {
                        if (cardRects.get(i).contains(x, y)) {
                            Module m = visibleModules.get(i);
                            if (toggleRects.get(i).contains(x, y)) {
                                m.enabled = !m.enabled;
                                st.save();
                            } else {
                                ctrl.selected = m;
                                scrollRightY = 0f;
                                rebuildLayout();
                            }
                            invalidate();
                            return true;
                        }
                    }
                    for (int i = 0; i < activeSettings.size() && i < settingRects.size() && i < controlRects.size(); i++) {
                        Setting s = activeSettings.get(i);
                        RectF rr = settingRects.get(i);
                        if (rr.bottom < rightRect.top + dp(60) || rr.top > rightRect.bottom) continue;
                        if (controlRects.get(i).contains(x, y)) {
                            if (s.type == 0) {
                                s.boolValue = !s.boolValue;
                                st.save();
                            } else if (s.type == 1) {
                                draggingSetting = s;
                                draggingIndex = i;
                                updateSlider(s, controlRects.get(i), x);
                            } else if (s.type == 2 && s.choices != null && s.choices.length > 0) {
                                int n = s.choices.length;
                                float cw = controlRects.get(i).width() / n;
                                int idx = (int) ((x - controlRects.get(i).left) / cw);
                                if (idx >= 0 && idx < n) {
                                    String ch = s.choices[idx];
                                    if ("language".equals(s.key)) st.setLang(ch);
                                    else if ("theme".equals(s.key)) st.setTheme(ch);
                                    else {
                                        s.choiceValue = ch;
                                        st.save();
                                    }
                                    rebuildLayout();
                                }
                            }
                            invalidate();
                            return true;
                        }
                    }
                    if (leftRect.contains(x, y)) {
                        scrollingLeft = true;
                        lastTouchY = y;
                        return true;
                    }
                    if (rightRect.contains(x, y)) {
                        scrollingRight = true;
                        lastTouchY = y;
                        return true;
                    }
                    return true;
                } else if (action == MotionEvent.ACTION_MOVE) {
                    if (draggingSetting != null && draggingIndex >= 0 && draggingIndex < controlRects.size()) {
                        updateSlider(draggingSetting, controlRects.get(draggingIndex), x);
                        invalidate();
                        return true;
                    }
                    if (scrollingLeft) {
                        scrollLeftY = Math.max(0f, scrollLeftY - (y - lastTouchY));
                        lastTouchY = y;
                        rebuildLayout();
                        invalidate();
                        return true;
                    }
                    if (scrollingRight) {
                        scrollRightY = Math.max(0f, scrollRightY - (y - lastTouchY));
                        lastTouchY = y;
                        rebuildLayout();
                        invalidate();
                        return true;
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    draggingSetting = null;
                    draggingIndex = -1;
                    scrollingLeft = false;
                    scrollingRight = false;
                }
                return true;
            } catch (Throwable t) {
                draggingSetting = null;
                draggingIndex = -1;
                scrollingLeft = false;
                scrollingRight = false;
                return false;
            }
        }

        void updateSlider(Setting s, RectF ctrlR, float x) {
            try {
                float barLeft = ctrlR.left;
                float barRight = ctrlR.right - dp(56);
                float pct = Math.max(0f, Math.min(1f, (x - barLeft) / Math.max(1f, barRight - barLeft)));
                s.value = s.min + pct * (s.max - s.min);
                if ("gui_scale".equals(s.key)) {
                    ctrl.store.guiScale = s.value / 100f;
                    layoutUI();
                } else if ("gui_opacity".equals(s.key)) {
                    ctrl.store.guiOpacity = s.value / 100f;
                }
                ctrl.store.save();
            } catch (Throwable ignored) {
            }
        }
    }
}
