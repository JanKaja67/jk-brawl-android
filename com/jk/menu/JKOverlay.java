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
import java.util.*;

public class JKOverlay {

    static String currentLang = "en";
    static final Map<String, String> DE = new HashMap<>();
    static final Map<String, String> RU = new HashMap<>();
    static final Map<String, String> ES = new HashMap<>();
    static final Map<String, String> FR = new HashMap<>();

    static {
        DE.put("JK MENU", "JK MENU");
        DE.put("v1.0 • Android", "v1.0 • Android");
        DE.put("Search features", "Features suchen");
        DE.put("Main", "Main");
        DE.put("Combat", "Kampf");
        DE.put("Visual", "Visuell");
        DE.put("Utility", "Utility");
        DE.put("Settings", "Einstellungen");
        DE.put("On", "An");
        DE.put("Off", "Aus");
        DE.put("FEATURES", "FEATURES");
        DE.put("General", "Allgemein");
        DE.put("Master Enable", "Master Switch");
        DE.put("Safe Mode", "Safe Mode");
        DE.put("Start Minimized", "Minimiert starten");
        DE.put("Show Menu on Start", "Menü beim Start zeigen");
        DE.put("Auto Dodge", "Auto Dodge");
        DE.put("Smart Aim", "Smart Aim");
        DE.put("Silent Aim", "Silent Aim");
        DE.put("Auto Attack", "Auto Attack");
        DE.put("Auto Super", "Auto Super");
        DE.put("Auto Gadget", "Auto Gadget");
        DE.put("Auto Hypercharge", "Auto Hypercharge");
        DE.put("Crosshair", "Fadenkreuz");
        DE.put("Enemy ESP", "Gegner ESP");
        DE.put("FOV Circle", "FOV Kreis");
        DE.put("Dodge Indicator", "Dodge Indikator");
        DE.put("Radar Overlay", "Radar Overlay");
        DE.put("FPS HUD", "FPS HUD");
        DE.put("Watermark", "Wasserzeichen");
        DE.put("Aim Line", "Aim Linie");
        DE.put("Strafe Assist", "Strafe Assist");
        DE.put("Tap Assist", "Tap Assist");
        DE.put("Auto Emote", "Auto Emote");
        DE.put("Language", "Sprache");
        DE.put("Theme", "Theme");
        DE.put("GUI Scale", "GUI-Größe");
        DE.put("GUI Opacity", "GUI-Deckkraft");
        DE.put("Reset All", "Alles zurücksetzen");
        DE.put("English", "English");
        DE.put("Deutsch", "Deutsch");
        DE.put("Русский", "Русский");
        DE.put("Español", "Español");
        DE.put("Français", "Français");
        DE.put("Purple Red", "Lila Rot");
        DE.put("Midnight", "Midnight");
        DE.put("Crimson", "Crimson");
        DE.put("Toxic", "Toxic");
        DE.put("Mono", "Mono");
        DE.put("Ocean", "Ocean");
        DE.put("Sunset", "Sunset");
        DE.put("Dodge Chance", "Ausweichchance");
        DE.put("Reaction Time", "Reaktionszeit");
        DE.put("Dodge Distance", "Ausweichdistanz");
        DE.put("Dodge Strength", "Ausweichstärke");
        DE.put("Dodge Cooldown", "Cooldown");
        DE.put("Ignore Teammates", "Teammates ignorieren");
        DE.put("Trigger Dist", "Trigger Distanz");
        DE.put("Min Dist", "Min Distanz");
        DE.put("Dodge Random", "Zufälliger Winkel");
        DE.put("Dodge Priority", "Priorität");
        DE.put("Dodge Only Low HP", "Nur bei wenig HP");
        DE.put("Dodge Smooth", "Geschmeidigkeit");
        DE.put("Aim Chance", "Aim-Chance");
        DE.put("Aim Reaction", "Aim-Reaktion");
        DE.put("Aim Strength", "Aim-Stärke");
        DE.put("Smoothness", "Geschmeidigkeit");
        DE.put("Prediction Lead", "Vorhaltung");
        DE.put("Aim FOV", "Aim-FOV");
        DE.put("Auto Fire", "Auto Fire");
        DE.put("Aim Priority", "Zielpriorität");
        DE.put("Prediction Mode", "Vorhersage");
        DE.put("Max Dist", "Max Distanz");
        DE.put("Double Tap", "Doppel-Tap");
        DE.put("Silent Chance", "Silent Chance");
        DE.put("Silent Range", "Silent Range");
        DE.put("Silent FOV", "Silent FOV");
        DE.put("Silent Priority", "Silent Priorität");
        DE.put("Attack Range", "Angriffsreichweite");
        DE.put("Attack Interval", "Angriffsintervall");
        DE.put("Attack Chance", "Angriffs-Chance");
        DE.put("Attack Delay", "Angriffs-Verzögerung");
        DE.put("Attack Priority", "Angriffs-Priorität");
        DE.put("Tap X", "Tap X");
        DE.put("Tap Y", "Tap Y");
        DE.put("Hold Time", "Haltezeit");
        DE.put("Super Range", "Super Reichweite");
        DE.put("Super Interval", "Super Intervall");
        DE.put("Super Cooldown", "Super Cooldown");
        DE.put("Super Chance", "Super Chance");
        DE.put("Min Enemies", "Min Gegner");
        DE.put("Gadget Interval", "Gadget Intervall");
        DE.put("Gadget Cooldown", "Gadget Cooldown");
        DE.put("Gadget Chance", "Gadget Chance");
        DE.put("Hyper Interval", "Hyper Intervall");
        DE.put("Hyper Cooldown", "Hyper Cooldown");
        DE.put("Hyper Chance", "Hyper Chance");
        DE.put("Crosshair Size", "Fadenkreuz-Größe");
        DE.put("Crosshair Opacity", "Fadenkreuz-Deckkraft");
        DE.put("Crosshair Thickness", "Fadenkreuz-Dicke");
        DE.put("Crosshair Dot", "Fadenkreuz-Punkt");
        DE.put("Crosshair Gap", "Fadenkreuz-Lücke");
        DE.put("Crosshair Outline", "Fadenkreuz-Outline");
        DE.put("Crosshair Color", "Fadenkreuz-Farbe");
        DE.put("ESP Opacity", "ESP-Deckkraft");
        DE.put("Show Distance", "Distanz anzeigen");
        DE.put("Show HP", "HP anzeigen");
        DE.put("ESP Box Size", "ESP-Box-Größe");
        DE.put("ESP Lines", "ESP Linien");
        DE.put("Show Team", "Team anzeigen");
        DE.put("ESP Color", "ESP-Farbe");
        DE.put("FOV Radius", "FOV-Radius");
        DE.put("FOV Opacity", "FOV-Deckkraft");
        DE.put("FOV Fill Opacity", "FOV-Füll-Deckkraft");
        DE.put("FOV Width", "FOV-Dicke");
        DE.put("FOV Color", "FOV-Farbe");
        DE.put("Trail Opacity", "Trail-Deckkraft");
        DE.put("Trail Duration", "Trail-Dauer");
        DE.put("Trail Size", "Trail-Größe");
        DE.put("Trail Color", "Trail-Farbe");
        DE.put("Radar Size", "Radar-Größe");
        DE.put("Radar Opacity", "Radar-Deckkraft");
        DE.put("Radar Dot Size", "Radar-Punkt-Größe");
        DE.put("Radar Show FOV", "Radar FOV");
        DE.put("Radar Center Dot", "Radar Mittelpunkt");
        DE.put("Radar Range", "Radar Reichweite");
        DE.put("Show FPS", "FPS anzeigen");
        DE.put("HUD Opacity", "HUD-Deckkraft");
        DE.put("Show Clock", "Uhr anzeigen");
        DE.put("HUD Position", "HUD Position");
        DE.put("HUD Font Size", "HUD Schriftgröße");
        DE.put("Watermark Text", "Wasserzeichen-Text");
        DE.put("Watermark Opacity", "Wasserzeichen-Deckkraft");
        DE.put("Watermark Position", "Wasserzeichen-Position");
        DE.put("Watermark Size", "Wasserzeichen-Größe");
        DE.put("Watermark Color", "Wasserzeichen-Farbe");
        DE.put("Aim Line Opacity", "Aim-Linie-Deckkraft");
        DE.put("Aim Line Width", "Aim-Linie-Dicke");
        DE.put("Aim Line Length", "Aim-Linie-Länge");
        DE.put("Aim Line Color", "Aim-Linie-Farbe");
        DE.put("Strafe Speed", "Strafe-Geschwindigkeit");
        DE.put("Strafe Interval", "Strafe-Intervall");
        DE.put("Strafe Distance", "Strafe-Distanz");
        DE.put("Strafe Mode", "Strafe-Modus");
        DE.put("Strafe Only Moving", "Nur bei Bewegung");
        DE.put("Tap Delay", "Tap-Verzögerung");
        DE.put("Tap Multiplier", "Tap-Multiplikator");
        DE.put("Tap Hold", "Tap-Haltezeit");
        DE.put("Tap Random Offset", "Tap-Zufalls-Offset");
        DE.put("Emote Interval", "Emote-Intervall");
        DE.put("Emote Chance", "Emote-Chance");
        DE.put("Emote X", "Emote X");
        DE.put("Emote Y", "Emote Y");

        RU.put("Main", "Главная"); RU.put("Combat", "Бой"); RU.put("Visual", "Визуал");
        RU.put("Utility", "Утилиты"); RU.put("Settings", "Настройки");
        RU.put("On", "Вкл"); RU.put("Off", "Выкл");
        RU.put("Search features", "Поиск"); RU.put("JK MENU", "JK MENU");
        RU.put("v1.0 • Android", "v1.0 • Android");
        RU.put("General", "Общее"); RU.put("Auto Dodge", "Auto Dodge");
        RU.put("Smart Aim", "Smart Aim"); RU.put("Silent Aim", "Silent Aim");
        RU.put("Auto Attack", "Auto Attack"); RU.put("Auto Super", "Auto Super");
        RU.put("Auto Gadget", "Auto Gadget"); RU.put("Auto Hypercharge", "Auto Hypercharge");
        RU.put("Crosshair", "Прицел"); RU.put("Enemy ESP", "ESP врагов");
        RU.put("FOV Circle", "FOV круг"); RU.put("Dodge Indicator", "Индикатор");
        RU.put("Radar Overlay", "Радар"); RU.put("FPS HUD", "FPS HUD");
        RU.put("Watermark", "Водяной знак"); RU.put("Aim Line", "Линия прицела");
        RU.put("Strafe Assist", "Strafe"); RU.put("Tap Assist", "Tap Assist");
        RU.put("Auto Emote", "Auto Emote");

        ES.put("Main", "Main"); ES.put("Combat", "Combate"); ES.put("Visual", "Visual");
        ES.put("Utility", "Utility"); ES.put("Settings", "Ajustes");
        ES.put("On", "On"); ES.put("Off", "Off");
        ES.put("Search features", "Buscar"); ES.put("JK MENU", "JK MENU");
        ES.put("v1.0 • Android", "v1.0 • Android");
        ES.put("General", "General"); ES.put("Auto Dodge", "Auto Dodge");
        ES.put("Smart Aim", "Smart Aim"); ES.put("Silent Aim", "Silent Aim");
        ES.put("Auto Attack", "Auto Attack"); ES.put("Auto Super", "Auto Super");
        ES.put("Auto Gadget", "Auto Gadget"); ES.put("Auto Hypercharge", "Auto Hypercharge");
        ES.put("Crosshair", "Mira"); ES.put("Enemy ESP", "ESP Enemigos");
        ES.put("FOV Circle", "Círculo FOV"); ES.put("Dodge Indicator", "Indicador");
        ES.put("Radar Overlay", "Radar"); ES.put("FPS HUD", "FPS HUD");
        ES.put("Watermark", "Marca de agua"); ES.put("Aim Line", "Línea de mira");
        ES.put("Strafe Assist", "Strafe"); ES.put("Tap Assist", "Tap Assist");
        ES.put("Auto Emote", "Auto Emote");

        FR.put("Main", "Main"); FR.put("Combat", "Combat"); FR.put("Visual", "Visuel");
        FR.put("Utility", "Utilitaire"); FR.put("Settings", "Paramètres");
        FR.put("On", "On"); FR.put("Off", "Off");
        FR.put("Search features", "Rechercher"); FR.put("JK MENU", "JK MENU");
        FR.put("v1.0 • Android", "v1.0 • Android");
        FR.put("General", "Général"); FR.put("Auto Dodge", "Auto Dodge");
        FR.put("Smart Aim", "Smart Aim"); FR.put("Silent Aim", "Silent Aim");
        FR.put("Auto Attack", "Auto Attack"); FR.put("Auto Super", "Auto Super");
        FR.put("Auto Gadget", "Auto Gadget"); FR.put("Auto Hypercharge", "Auto Hypercharge");
        FR.put("Crosshair", "Réticule"); FR.put("Enemy ESP", "ESP Ennemis");
        FR.put("FOV Circle", "Cercle FOV"); FR.put("Dodge Indicator", "Indicateur");
        FR.put("Radar Overlay", "Radar"); FR.put("FPS HUD", "FPS HUD");
        FR.put("Watermark", "Filigrane"); FR.put("Aim Line", "Ligne de visée");
        FR.put("Strafe Assist", "Strafe"); FR.put("Tap Assist", "Tap Assist");
        FR.put("Auto Emote", "Auto Emote");
    }

    static String tr(String s) {
        if (s == null) return "";
        Map<String, String> m = null;
        if ("de".equals(currentLang)) m = DE;
        else if ("ru".equals(currentLang)) m = RU;
        else if ("es".equals(currentLang)) m = ES;
        else if ("fr".equals(currentLang)) m = FR;
        if (m != null) {
            String t = m.get(s);
            if (t != null) return t;
        }
        return s;
    }

    static String keyOf(String s) {
        return s == null ? "x" : s.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "_");
    }

    private static JKController gController;

    public static void attach(final Activity activity) {
        if (activity == null) return;
        try {
            final Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                int tries = 0;
                @Override public void run() {
                    try {
                        if (gController != null) return;
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        Window win = activity.getWindow();
                        if (win == null) return;
                        View decor = win.getDecorView();
                        if (decor == null || !decor.isAttachedToWindow()) {
                            if (tries++ < 30) handler.postDelayed(this, 300);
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
        Theme(int bg,int panel,int panel2,int card,int accent,int accent2,
              int text,int sub,int border,int track,int danger,int ok) {
            this.bg=bg; this.panel=panel; this.panel2=panel2; this.card=card;
            this.accent=accent; this.accent2=accent2; this.text=text; this.sub=sub;
            this.border=border; this.track=track; this.danger=danger; this.ok=ok;
        }
        static Theme byKey(String k) {
            if ("midnight".equals(k)) return new Theme(0xFF050914,0xF50B1326,0xF5111D38,0xEB162444,0xFF3A86FF,0xFF00D4FF,0xFFFFFFFF,0xFF93A6C9,0xFF22365F,0xFF1B2D52,0xFFFF4D6D,0xFF2EE6A6);
            if ("crimson".equals(k)) return new Theme(0xFF0D0406,0xF51A080D,0xF5260C14,0xEB35101B,0xFFFF2E63,0xFFFF7B54,0xFFFFFFFF,0xFFC99AA6,0xFF4A1A29,0xFF33121D,0xFFFF4D6D,0xFF4DFFB8);
            if ("toxic".equals(k)) return new Theme(0xFF050C07,0xF50B1A0F,0xF5102615,0xEB16331D,0xFF39FF88,0xFFB6FF39,0xFFFFFFFF,0xFF97C9A5,0xFF234A2D,0xFF17331F,0xFFFF4D6D,0xFF39FF88);
            if ("mono".equals(k)) return new Theme(0xFF08080A,0xF5121216,0xF51B1B21,0xEB23232B,0xFFFFFFFF,0xFFBFBFD0,0xFFFFFFFF,0xFFA5A5B5,0xFF34343F,0xFF24242C,0xFFFF5C6C,0xFF7CFFB2);
            if ("ocean".equals(k)) return new Theme(0xFF031018,0xF5071E2B,0xF50A2A3A,0xEB0E3A4E,0xFF00B4D8,0xFF90E0EF,0xFFFFFFFF,0xFF9CC5D6,0xFF1A4E63,0xFF0F3547,0xFFFF5C6C,0xFF4DFFB8);
            if ("sunset".equals(k)) return new Theme(0xFF140804,0xF5260F08,0xF5331610,0xEB4A2318,0xFFFF7B2E,0xFFFFD166,0xFFFFFFFF,0xFFD5A58F,0xFF6B3520,0xFF3D1B0F,0xFFFF4D6D,0xFF4DFFB8);
            return new Theme(0xFF09060F,0xF5130D1E,0xF51B122B,0xEB241738,0xFF9B4DFF,0xFFFF2E63,0xFFFFFFFF,0xFFA69BB8,0xFF33234D,0xFF271A3D,0xFFFF3B5C,0xFF4DFFB8);
        }
    }

    // ================= DATA =================
    static class Setting {
        String key, title, desc, unit;
        int type;
        float min, max, value, defVal;
        boolean boolVal, defBool;
        String[] choices;
        String choiceVal, defChoice;
        Setting(String title, String desc, int type) {
            this.title = title; this.desc = desc; this.type = type; this.key = keyOf(title);
        }
    }

    static class Module {
        String key, title, desc, category;
        int icon;
        boolean enabled;
        List<Setting> settings = new ArrayList<>();
        Module(String k, String t, String d, int ic, String cat, boolean on) {
            key=k; title=t; desc=d; icon=ic; category=cat; enabled=on;
        }
    }

    static class Store {
        final SharedPreferences prefs;
        final List<Module> modules = new ArrayList<>();
        String themeKey = "purple";
        float guiScale = 1f, guiOpacity = 0.98f;
        Theme theme = Theme.byKey("purple");

        Store(Context c) {
            prefs = c.getSharedPreferences("jk_menu_prefs", Context.MODE_PRIVATE);
            themeKey = prefs.getString("theme", "purple");
            guiScale = prefs.getFloat("scale", 1f);
            guiOpacity = prefs.getFloat("opacity", 0.98f);
            currentLang = prefs.getString("lang", "en");
            if (currentLang == null) currentLang = "en";
            theme = Theme.byKey(themeKey);
            buildModules();
            loadValues();
        }

        Setting toggle(String title, String desc, boolean def) {
            Setting s = new Setting(title, desc, 0);
            s.boolVal = def; s.defBool = def;
            return s;
        }
        Setting slider(String title, String desc, float mn, float mx, float def, String unit) {
            Setting s = new Setting(title, desc, 1);
            s.min=mn; s.max=mx; s.value=def; s.defVal=def; s.unit=unit;
            return s;
        }
        Setting choice(String title, String desc, String[] ch, String def) {
            Setting s = new Setting(title, desc, 2);
            s.choices=ch; s.choiceVal=def; s.defChoice=def;
            return s;
        }

        Module add(String key, String title, String desc, int icon, String cat, boolean on) {
            Module m = new Module(key, title, desc, icon, cat, on);
            modules.add(m);
            return m;
        }

        void buildModules() {
            modules.clear();

            Module gen = add("general", "General", "", 10, "main", true);
            gen.settings.add(toggle("Master Enable", "Global switch", true));
            gen.settings.add(toggle("Safe Mode", "Reduces speed/chance", false));
            gen.settings.add(toggle("Start Minimized", "Menu starts closed", false));
            gen.settings.add(toggle("Show Menu on Start", "Open menu on launch", true));

            Module dodge = add("autododge", "Auto Dodge", "Dodges enemy shots", 0, "combat", true);
            dodge.settings.add(slider("Dodge Chance", "Probability", 0, 100, 100, "%"));
            dodge.settings.add(slider("Reaction Time", "Delay before dodge", 0, 300, 0, " ms"));
            dodge.settings.add(slider("Dodge Distance", "Swipe length", 10, 100, 65, "%"));
            dodge.settings.add(slider("Dodge Strength", "Swipe speed", 0, 100, 85, "%"));
            dodge.settings.add(slider("Dodge Cooldown", "Min time between dodges", 0, 500, 80, " ms"));
            dodge.settings.add(toggle("Ignore Teammates", "Never dodge team shots", true));
            dodge.settings.add(slider("Trigger Dist", "Threat distance to trigger", 0, 100, 25, "%"));
            dodge.settings.add(slider("Min Dist", "Minimum threat distance", 0, 100, 0, "%"));
            dodge.settings.add(toggle("Dodge Random", "Random dodge angle", false));
            dodge.settings.add(choice("Dodge Priority", "Target selection", new String[]{"closest","center","lowest_hp"}, "closest"));
            dodge.settings.add(toggle("Dodge Only Low HP", "Only dodge when HP low", false));
            dodge.settings.add(slider("Dodge Smooth", "Gesture smoothness", 0, 100, 50, "%"));

            Module aim = add("smartaim", "Smart Aim", "Aim correction at target", 1, "combat", true);
            aim.settings.add(slider("Aim Chance", "Probability", 0, 100, 100, "%"));
            aim.settings.add(slider("Aim Reaction", "Delay before aim", 0, 300, 0, " ms"));
            aim.settings.add(slider("Aim Strength", "Pull strength", 0, 100, 95, "%"));
            aim.settings.add(slider("Smoothness", "Lower = smoother", 0, 100, 70, "%"));
            aim.settings.add(slider("Prediction Lead", "Lead target movement", 0, 100, 45, "%"));
            aim.settings.add(slider("Aim FOV", "Detection radius", 10, 100, 80, "%"));
            aim.settings.add(toggle("Auto Fire", "Auto release shot", true));
            aim.settings.add(choice("Aim Priority", "Target selection", new String[]{"closest","center","lowest_hp"}, "closest"));
            aim.settings.add(choice("Prediction Mode", "Lead mode", new String[]{"none","linear"}, "linear"));
            aim.settings.add(slider("Max Dist", "Max target distance", 10, 100, 100, "%"));
            aim.settings.add(slider("Min Dist", "Min target distance", 0, 100, 0, "%"));
            aim.settings.add(toggle("Double Tap", "Fire twice", false));

            Module silent = add("silentaim", "Silent Aim", "Silent aim assist", 1, "combat", true);
            silent.settings.add(slider("Silent Chance", "Probability", 0, 100, 90, "%"));
            silent.settings.add(slider("Silent Range", "Max distance", 10, 100, 80, "%"));
            silent.settings.add(slider("Silent FOV", "Detection radius", 10, 100, 80, "%"));
            silent.settings.add(choice("Silent Priority", "Target selection", new String[]{"closest","lowest_hp"}, "closest"));

            Module atk = add("autoattack", "Auto Attack", "Taps attack button", 8, "combat", true);
            atk.settings.add(slider("Attack Range", "Max distance", 10, 100, 70, "%"));
            atk.settings.add(slider("Attack Interval", "Time between taps", 50, 500, 150, " ms"));
            atk.settings.add(slider("Attack Chance", "Probability", 0, 100, 100, "%"));
            atk.settings.add(slider("Attack Delay", "Delay before tap", 0, 500, 0, " ms"));
            atk.settings.add(choice("Attack Priority", "Target selection", new String[]{"closest","lowest_hp"}, "closest"));
            atk.settings.add(slider("Tap X", "Button X percent", 0, 100, 85, "%"));
            atk.settings.add(slider("Tap Y", "Button Y percent", 0, 100, 85, "%"));
            atk.settings.add(slider("Hold Time", "Tap hold duration", 10, 300, 50, " ms"));

            Module sup = add("autosuper", "Auto Super", "Taps super button", 6, "combat", true);
            sup.settings.add(slider("Super Range", "Max distance", 10, 100, 70, "%"));
            sup.settings.add(slider("Super Interval", "Time between taps", 100, 1000, 300, " ms"));
            sup.settings.add(slider("Super Cooldown", "Min time between taps", 0, 5000, 1000, " ms"));
            sup.settings.add(slider("Super Chance", "Probability", 0, 100, 100, "%"));
            sup.settings.add(slider("Min Enemies", "Min enemies in range", 1, 5, 1, ""));
            sup.settings.add(slider("Tap X", "Button X percent", 0, 100, 72, "%"));
            sup.settings.add(slider("Tap Y", "Button Y percent", 0, 100, 85, "%"));
            sup.settings.add(slider("Hold Time", "Tap hold duration", 10, 300, 50, " ms"));

            Module gad = add("autogadget", "Auto Gadget", "Taps gadget button", 9, "combat", true);
            gad.settings.add(slider("Gadget Interval", "Time between taps", 500, 5000, 1500, " ms"));
            gad.settings.add(slider("Gadget Cooldown", "Min time between taps", 0, 10000, 3000, " ms"));
            gad.settings.add(slider("Gadget Chance", "Probability", 0, 100, 50, "%"));
            gad.settings.add(slider("Min Enemies", "Min enemies", 1, 5, 1, ""));
            gad.settings.add(slider("Tap X", "Button X percent", 0, 100, 85, "%"));
            gad.settings.add(slider("Tap Y", "Button Y percent", 0, 100, 65, "%"));
            gad.settings.add(slider("Hold Time", "Tap hold duration", 10, 300, 50, " ms"));

            Module hyp = add("autohyper", "Auto Hypercharge", "Taps hypercharge button", 9, "combat", true);
            hyp.settings.add(slider("Hyper Interval", "Time between taps", 500, 5000, 2000, " ms"));
            hyp.settings.add(slider("Hyper Cooldown", "Min time between taps", 0, 10000, 5000, " ms"));
            hyp.settings.add(slider("Hyper Chance", "Probability", 0, 100, 100, "%"));
            hyp.settings.add(slider("Min Enemies", "Min enemies", 1, 5, 2, ""));
            hyp.settings.add(slider("Tap X", "Button X percent", 0, 100, 72, "%"));
            hyp.settings.add(slider("Tap Y", "Button Y percent", 0, 100, 65, "%"));
            hyp.settings.add(slider("Hold Time", "Tap hold duration", 10, 300, 50, " ms"));

            Module cross = add("crosshair", "Crosshair", "Custom center crosshair", 2, "visual", true);
            cross.settings.add(slider("Crosshair Size", "Size percent", 10, 100, 45, "%"));
            cross.settings.add(slider("Crosshair Opacity", "Opacity", 10, 100, 90, "%"));
            cross.settings.add(slider("Crosshair Thickness", "Line width", 1, 10, 2, " px"));
            cross.settings.add(toggle("Crosshair Dot", "Center dot", true));
            cross.settings.add(slider("Crosshair Gap", "Gap size", 0, 50, 4, " px"));
            cross.settings.add(toggle("Crosshair Outline", "Outline", false));
            cross.settings.add(choice("Crosshair Color", "Color", new String[]{"red","yellow","white","cyan","magenta","green"}, "red"));

            Module esp = add("esp", "Enemy ESP", "Draws boxes around enemies", 3, "visual", true);
            esp.settings.add(slider("ESP Opacity", "Opacity", 10, 100, 85, "%"));
            esp.settings.add(toggle("Show Distance", "Distance label", true));
            esp.settings.add(toggle("Show HP", "HP bar", true));
            esp.settings.add(slider("ESP Box Size", "Box size", 10, 100, 32, "%"));
            esp.settings.add(toggle("ESP Lines", "Lines to enemies", false));
            esp.settings.add(toggle("Show Team", "Also team", false));
            esp.settings.add(choice("ESP Color", "Box color", new String[]{"red","orange","magenta"}, "red"));

            Module fov = add("fov", "FOV Circle", "Aim FOV circle", 1, "visual", true);
            fov.settings.add(slider("FOV Radius", "Radius", 10, 100, 80, "%"));
            fov.settings.add(slider("FOV Opacity", "Border opacity", 10, 100, 60, "%"));
            fov.settings.add(slider("FOV Fill Opacity", "Fill opacity", 0, 100, 15, "%"));
            fov.settings.add(slider("FOV Width", "Border width", 1, 10, 2, " px"));
            fov.settings.add(choice("FOV Color", "Color", new String[]{"purple","red","cyan","white"}, "purple"));

            Module trail = add("trail", "Dodge Indicator", "Flash when dodging", 4, "visual", true);
            trail.settings.add(slider("Trail Opacity", "Opacity", 10, 100, 85, "%"));
            trail.settings.add(slider("Trail Duration", "Duration", 50, 500, 250, " ms"));
            trail.settings.add(slider("Trail Size", "Size", 10, 100, 18, " px"));
            trail.settings.add(choice("Trail Color", "Color", new String[]{"red","yellow","cyan"}, "red"));

            Module radar = add("radar", "Radar Overlay", "Radar of enemies", 5, "visual", false);
            radar.settings.add(slider("Radar Size", "Size", 80, 220, 140, " px"));
            radar.settings.add(slider("Radar Opacity", "Opacity", 10, 100, 80, "%"));
            radar.settings.add(slider("Radar Dot Size", "Dot size", 2, 10, 3, " px"));
            radar.settings.add(toggle("Radar Show FOV", "Show FOV wedge", true));
            radar.settings.add(toggle("Radar Center Dot", "Center dot", true));
            radar.settings.add(slider("Radar Range", "Range", 50, 100, 100, "%"));

            Module hud = add("hud", "FPS HUD", "FPS and clock overlay", 6, "visual", true);
            hud.settings.add(toggle("Show FPS", "FPS counter", true));
            hud.settings.add(slider("HUD Opacity", "Opacity", 10, 100, 85, "%"));
            hud.settings.add(toggle("Show Clock", "Clock", true));
            hud.settings.add(choice("HUD Position", "Screen corner", new String[]{"tl","tr","bl","br"}, "tl"));
            hud.settings.add(slider("HUD Font Size", "Font size", 8, 24, 12, " sp"));

            Module wm = add("watermark", "Watermark", "Watermark text", 7, "visual", true);
            wm.settings.add(choice("Watermark Text", "Text", new String[]{"JK MENU","JK V1","JK PRIVATE","Brawl JK"}, "JK MENU"));
            wm.settings.add(slider("Watermark Opacity", "Opacity", 10, 100, 80, "%"));
            wm.settings.add(choice("Watermark Position", "Corner", new String[]{"tl","tr","bl","br"}, "tr"));
            wm.settings.add(slider("Watermark Size", "Font size", 8, 24, 12, " sp"));
            wm.settings.add(choice("Watermark Color", "Color", new String[]{"white","purple","red"}, "white"));

            Module al = add("aimline", "Aim Line", "Line to target", 1, "visual", true);
            al.settings.add(slider("Aim Line Opacity", "Opacity", 10, 100, 60, "%"));
            al.settings.add(slider("Aim Line Width", "Width", 1, 10, 2, " px"));
            al.settings.add(slider("Aim Line Length", "Length", 10, 100, 100, "%"));
            al.settings.add(choice("Aim Line Color", "Color", new String[]{"red","cyan","yellow"}, "red"));

            Module strafe = add("strafe", "Strafe Assist", "Auto strafe movement", 7, "utility", false);
            strafe.settings.add(slider("Strafe Speed", "Speed", 10, 100, 55, "%"));
            strafe.settings.add(slider("Strafe Interval", "Interval", 50, 500, 150, " ms"));
            strafe.settings.add(slider("Strafe Distance", "Distance", 10, 100, 30, "%"));
            strafe.settings.add(choice("Strafe Mode", "Mode", new String[]{"lr","random"}, "lr"));
            strafe.settings.add(toggle("Strafe Only Moving", "Only when moving", false));

            Module tap = add("tapassist", "Tap Assist", "Modifies synthetic taps", 8, "utility", true);
            tap.settings.add(slider("Tap Delay", "Delay before tap", 0, 150, 0, " ms"));
            tap.settings.add(slider("Tap Multiplier", "Repeat taps", 1, 5, 1, "x"));
            tap.settings.add(slider("Tap Hold", "Hold duration", 10, 300, 50, " ms"));
            tap.settings.add(slider("Tap Random Offset", "Random offset", 0, 20, 0, " px"));

            Module emote = add("autoemote", "Auto Emote", "Periodically tap emote", 9, "utility", false);
            emote.settings.add(slider("Emote Interval", "Interval", 1000, 10000, 3000, " ms"));
            emote.settings.add(slider("Emote Chance", "Chance", 0, 100, 30, "%"));
            emote.settings.add(slider("Emote X", "Button X percent", 0, 100, 85, "%"));
            emote.settings.add(slider("Emote Y", "Button Y percent", 0, 100, 15, "%"));

            Module cfg = add("config", "Settings", "Language, theme, scale", 10, "settings", true);
            cfg.settings.add(choice("Language", "UI language", new String[]{"en","de","ru","es","fr"}, currentLang));
            cfg.settings.add(choice("Theme", "Menu theme", new String[]{"purple","midnight","crimson","toxic","mono","ocean","sunset"}, themeKey));
            cfg.settings.add(slider("GUI Scale", "Global scale", 70, 120, guiScale * 100f, "%"));
            cfg.settings.add(slider("GUI Opacity", "Global opacity", 50, 100, guiOpacity * 100f, "%"));
            cfg.settings.add(choice("Reset All", "Reset all settings", new String[]{"No","Yes"}, "No"));
        }

        void loadValues() {
            for (Module m : modules) {
                for (Setting s : m.settings) {
                    String k = "jk_" + s.key;
                    if (s.type == 1) s.value = prefs.getFloat(k, s.defVal);
                    else if (s.type == 0) s.boolVal = prefs.getBoolean(k, s.defBool);
                    else {
                        String v = prefs.getString(k, s.defChoice);
                        s.choiceVal = v != null ? v : s.defChoice;
                    }
                }
            }
            Setting ls = setting("Language");
            if (ls != null) ls.choiceVal = currentLang;
            Setting ts = setting("Theme");
            if (ts != null) ts.choiceVal = themeKey;
        }

        void save() {
            SharedPreferences.Editor e = prefs.edit();
            for (Module m : modules) {
                for (Setting s : m.settings) {
                    String k = "jk_" + s.key;
                    if (s.type == 1) e.putFloat(k, s.value);
                    else if (s.type == 0) e.putBoolean(k, s.boolVal);
                    else if (s.choiceVal != null) e.putString(k, s.choiceVal);
                }
            }
            e.putString("lang", currentLang);
            e.putString("theme", themeKey);
            e.putFloat("scale", guiScale);
            e.putFloat("opacity", guiOpacity);
            e.apply();
        }

        Module mod(String k) {
            for (Module m : modules) if (m.key.equals(k)) return m;
            return null;
        }

        Setting setting(String title) {
            String key = keyOf(title);
            for (Module m : modules) {
                for (Setting s : m.settings) {
                    if (s.key.equals(key)) return s;
                }
            }
            return null;
        }

        float val(String title) {
            Setting s = setting(title);
            return s != null ? s.value : 0f;
        }

        boolean bool(String title) {
            Setting s = setting(title);
            return s != null && s.boolVal;
        }

        void setLang(String code) {
            currentLang = code;
            Setting s = setting("Language");
            if (s != null) s.choiceVal = code;
            save();
        }

        void setTheme(String key) {
            themeKey = key;
            theme = Theme.byKey(key);
            Setting s = setting("Theme");
            if (s != null) s.choiceVal = key;
            save();
        }

        void resetAll() {
            prefs.edit().clear().apply();
            currentLang = "en";
            themeKey = "purple";
            guiScale = 1f;
            guiOpacity = 0.98f;
            theme = Theme.byKey(themeKey);
            for (Module m : modules) {
                for (Setting s : m.settings) {
                    if (s.type == 1) s.value = s.defVal;
                    else if (s.type == 0) s.boolVal = s.defBool;
                    else s.choiceVal = s.defChoice;
                }
            }
            Setting ls = setting("Language");
            if (ls != null) ls.choiceVal = currentLang;
            Setting ts = setting("Theme");
            if (ts != null) ts.choiceVal = themeKey;
            Setting gs = setting("GUI Scale");
            if (gs != null) gs.value = guiScale * 100f;
            Setting go = setting("GUI Opacity");
            if (go != null) go.value = guiOpacity * 100f;
            save();
        }

        List<Module> modulesInCategory(String cat) {
            List<Module> out = new ArrayList<>();
            for (Module m : modules) if (m.category.equals(cat)) out.add(m);
            return out;
        }
    }

    // ================= ENGINE =================
    static class Engine {
        final Handler handler = new Handler(Looper.getMainLooper());
        final List<float[]> enemies = new ArrayList<>();
        float[] dodgeFlash = null;
        long dodgeFlashUntil = 0L;
        float[] lastEnemy = null;
        long lastScan = 0L, lastAim = 0L, lastDodge = 0L, lastSilent = 0L;
        long lastAttack = 0L, lastSuper = 0L, lastGadget = 0L, lastHyper = 0L, lastStrafe = 0L, lastEmote = 0L;
        boolean strafeDir = false;
        int fps = 60;
        long fpsTime = System.currentTimeMillis();
        int frames = 0;
        boolean running = false, scanning = false;
        final JKController ctrl;

        Engine(JKController c) { ctrl = c; }

        void start() {
            if (running) return;
            running = true;
            handler.post(loop);
        }

        final Runnable loop = new Runnable() {
            @Override public void run() {
                if (!running || ctrl == null) return;
                try {
                    long now = System.currentTimeMillis();
                    frames++;
                    if (now - fpsTime >= 1000) {
                        fps = frames; frames = 0; fpsTime = now;
                    }
                    Store st = ctrl.store;
                    if (st.bool("Master Enable")) {
                        boolean need = false;
                        for (Module m : st.modules) {
                            if (m.category.equals("combat") || m.category.equals("utility")) {
                                if (m.enabled) { need = true; break; }
                            }
                        }
                        if (need && !scanning && now - lastScan >= 100) {
                            lastScan = now;
                            ctrl.requestScan();
                        }
                    }
                    if (ctrl.view != null) ctrl.view.invalidate();
                } catch (Throwable ignored) {}
                handler.postDelayed(this, 33);
            }
        };

        void processBitmap(Bitmap bmp) {
            if (bmp == null) return;
            Store st = ctrl.store;
            if (!st.bool("Master Enable")) return;
            enemies.clear();
            try {
                int w = bmp.getWidth(), h = bmp.getHeight();
                if (w > 0 && h > 0) {
                    int gw = 24, gh = 24;
                    int[][] cnt = new int[gh][gw];
                    int[] px = new int[w * h];
                    bmp.getPixels(px, 0, w, 0, 0, w, h);
                    for (int y = 0; y < h; y += 2) {
                        for (int x = 0; x < w; x += 2) {
                            int p = px[y * w + x];
                            int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
                            if (r > 185 && g < 80 && b < 85) {
                                int gx = x * gw / w, gy = y * gh / h;
                                if (gx >= 0 && gx < gw && gy >= 0 && gy < gh) cnt[gy][gx]++;
                            }
                        }
                    }
                    for (int gy = 0; gy < gh; gy++)
                        for (int gx = 0; gx < gw; gx++)
                            if (cnt[gy][gx] >= 2)
                                enemies.add(new float[]{(gx + 0.5f) / gw, (gy + 0.5f) / gh});
                }
            } catch (Throwable t) { return; }

            long now = System.currentTimeMillis();
            boolean safe = st.bool("Safe Mode");

            // Auto Dodge
            Module dm = st.mod("autododge");
            if (dm != null && dm.enabled && !enemies.isEmpty()) {
                long cd = (long) (safe ? st.val("Dodge Cooldown") * 1.5 : st.val("Dodge Cooldown"));
                if (now - lastDodge >= cd) {
                    float maxD = st.val("Trigger Dist") / 100f;
                    float minD = st.val("Min Dist") / 100f;
                    float[] best = null; float bestD = 999f;
                    for (float[] p : enemies) {
                        float d = (float) Math.hypot(p[0] - 0.5f, p[1] - 0.5f);
                        if (d >= minD && d <= maxD) {
                            if (d < bestD) { bestD = d; best = p; }
                        }
                    }
                    if (best != null) {
                        float chance = (st.val("Dodge Chance") / 100f) * (safe ? 0.5f : 1f);
                        if (chance >= 1f || Math.random() <= chance) {
                            lastDodge = now;
                            dodgeFlash = best;
                            dodgeFlashUntil = now + (long) st.val("Trail Duration");
                            float dx = 0.5f - best[0], dy = 0.5f - best[1];
                            float len = (float) Math.hypot(dx, dy);
                            if (len < 0.01f) { dx = 0.25f; dy = -0.15f; len = (float) Math.hypot(dx, dy); }
                            dx /= len; dy /= len;
                            if (st.bool("Dodge Random")) {
                                float ang = (float) (Math.random() * Math.PI * 2);
                                dx = (float) Math.cos(ang); dy = (float) Math.sin(ang);
                            }
                            float dist = st.val("Dodge Distance") / 100f;
                            float str = st.val("Dodge Strength") / 100f;
                            final float jx = 0.16f, jy = 0.80f;
                            final float tx = jx + dx * 0.12f * dist;
                            final float ty = jy + dy * 0.12f * dist;
                            final long dur = Math.max(35L, (long) (160 - 110 * str));
                            final long react = (long) (st.val("Reaction Time") * (safe ? 1.5 : 1));
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    ctrl.dispatchSwipe(jx, jy, tx, ty, dur);
                                }
                            }, Math.max(0L, react));
                        }
                    }
                }
            }

            // Smart Aim
            Module am = st.mod("smartaim");
            if (am != null && am.enabled && st.bool("Auto Fire") && !enemies.isEmpty()) {
                long react = Math.max(80L, (long) st.val("Aim Reaction"));
                if (now - lastAim >= react) {
                    float fov = st.val("Aim FOV") / 100f;
                    float maxD = st.val("Max Dist") / 100f;
                    float minD = st.val("Min Dist") / 100f;
                    float[] best = null; float bestD = 999f;
                    for (float[] p : enemies) {
                        float d = (float) Math.hypot(p[0] - 0.5f, p[1] - 0.5f);
                        if (d < fov * 0.45f && d >= minD && d <= maxD && d < bestD) { bestD = d; best = p; }
                    }
                    if (best != null) {
                        float chance = (st.val("Aim Chance") / 100f) * (safe ? 0.5f : 1f);
                        if (chance >= 1f || Math.random() <= chance) {
                            lastAim = now;
                            float lead = st.val("Prediction Lead") / 100f;
                            float ax = best[0], ay = best[1];
                            if (lead > 0f && lastEnemy != null) {
                                ax += (best[0] - lastEnemy[0]) * lead * 3.5f;
                                ay += (best[1] - lastEnemy[1]) * lead * 3.5f;
                            }
                            lastEnemy = new float[]{best[0], best[1]};
                            float str = st.val("Aim Strength") / 100f;
                            final float jx = 0.82f, jy = 0.80f;
                            float dx = ax - jx, dy = ay - jy;
                            float len = (float) Math.hypot(dx, dy);
                            if (len < 0.01f) len = 1f;
                            dx /= len; dy /= len;
                            final float tx = jx + dx * 0.12f * (0.4f + 0.6f * str);
                            final float ty = jy + dy * 0.12f * (0.4f + 0.6f * str);
                            final long dur = Math.max(40L, (long) (140 - 90 * (st.val("Smoothness") / 100f)));
                            final long reactFinal = react;
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    ctrl.dispatchSwipe(0.82f, 0.80f, tx, ty, dur);
                                }
                            }, Math.max(0L, reactFinal));
                            if (st.bool("Double Tap")) {
                                handler.postDelayed(new Runnable() {
                                    @Override public void run() {
                                        ctrl.dispatchSwipe(0.82f, 0.80f, tx, ty, dur);
                                    }
                                }, reactFinal + 120);
                            }
                        }
                    }
                }
            }

            // Silent Aim
            Module sm = st.mod("silentaim");
            if (sm != null && sm.enabled && !enemies.isEmpty()) {
                if (now - lastSilent >= 90) {
                    float range = st.val("Silent Range") / 100f;
                    float fov = st.val("Silent FOV") / 100f;
                    float[] best = null; float bestD = 999f;
                    for (float[] p : enemies) {
                        float d = (float) Math.hypot(p[0] - 0.5f, p[1] - 0.5f);
                        if (d < Math.min(range, fov) * 0.45f && d < bestD) { bestD = d; best = p; }
                    }
                    if (best != null) {
                        float chance = st.val("Silent Chance") / 100f;
                        if (chance >= 1f || Math.random() <= chance) {
                            lastSilent = now;
                            final float jx = 0.82f, jy = 0.80f;
                            float dx = best[0] - jx, dy = best[1] - jy;
                            float len = (float) Math.hypot(dx, dy);
                            if (len < 0.01f) len = 1f;
                            dx /= len; dy /= len;
                            final float tx = jx + dx * 0.12f * 0.7f;
                            final float ty = jy + dy * 0.12f * 0.7f;
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    ctrl.dispatchSwipe(0.82f, 0.80f, tx, ty, 120);
                                }
                            }, 0);
                        }
                    }
                }
            }

            // Auto Attack
            Module atk = st.mod("autoattack");
            if (atk != null && atk.enabled && !enemies.isEmpty()) {
                long interval = (long) st.val("Attack Interval");
                if (now - lastAttack >= interval) {
                    float range = st.val("Attack Range") / 100f;
                    float[] best = findBest(st, range);
                    if (best != null) {
                        float chance = (st.val("Attack Chance") / 100f) * (safe ? 0.5f : 1f);
                        if (chance >= 1f || Math.random() <= chance) {
                            lastAttack = now;
                            final long delay = (long) st.val("Attack Delay");
                            final float nx = st.val("Tap X") / 100f;
                            final float ny = st.val("Tap Y") / 100f;
                            final long hold = (long) st.val("Hold Time");
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    ctrl.performTap(nx, ny, hold);
                                }
                            }, Math.max(0L, delay));
                        }
                    }
                }
            }

            // Auto Super
            Module sup = st.mod("autosuper");
            if (sup != null && sup.enabled && !enemies.isEmpty()) {
                long cd = (long) st.val("Super Cooldown");
                if (now - lastSuper >= cd) {
                    float range = st.val("Super Range") / 100f;
                    int minE = (int) st.val("Min Enemies");
                    int cnt = countInRange(range);
                    if (cnt >= minE) {
                        float chance = st.val("Super Chance") / 100f;
                        if (chance >= 1f || Math.random() <= chance) {
                            lastSuper = now;
                            final float nx = st.val("Tap X") / 100f;
                            final float ny = st.val("Tap Y") / 100f;
                            final long hold = (long) st.val("Hold Time");
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    ctrl.performTap(nx, ny, hold);
                                }
                            }, 0);
                        }
                    }
                }
            }

            // Auto Gadget
            Module gad = st.mod("autogadget");
            if (gad != null && gad.enabled && !enemies.isEmpty()) {
                long cd = (long) st.val("Gadget Cooldown");
                if (now - lastGadget >= cd) {
                    int minE = (int) st.val("Min Enemies");
                    int cnt = countInRange(1f);
                    if (cnt >= minE) {
                        float chance = st.val("Gadget Chance") / 100f;
                        if (chance >= 1f || Math.random() <= chance) {
                            lastGadget = now;
                            final float nx = st.val("Tap X") / 100f;
                            final float ny = st.val("Tap Y") / 100f;
                            final long hold = (long) st.val("Hold Time");
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    ctrl.performTap(nx, ny, hold);
                                }
                            }, 0);
                        }
                    }
                }
            }

            // Auto Hypercharge
            Module hyp = st.mod("autohyper");
            if (hyp != null && hyp.enabled && !enemies.isEmpty()) {
                long cd = (long) st.val("Hyper Cooldown");
                if (now - lastHyper >= cd) {
                    int minE = (int) st.val("Min Enemies");
                    int cnt = countInRange(1f);
                    if (cnt >= minE) {
                        float chance = st.val("Hyper Chance") / 100f;
                        if (chance >= 1f || Math.random() <= chance) {
                            lastHyper = now;
                            final float nx = st.val("Tap X") / 100f;
                            final float ny = st.val("Tap Y") / 100f;
                            final long hold = (long) st.val("Hold Time");
                            handler.postDelayed(new Runnable() {
                                @Override public void run() {
                                    ctrl.performTap(nx, ny, hold);
                                }
                            }, 0);
                        }
                    }
                }
            }

            // Strafe
            Module strafe = st.mod("strafe");
            if (strafe != null && strafe.enabled) {
                long interval = (long) st.val("Strafe Interval");
                if (now - lastStrafe >= interval) {
                    lastStrafe = now;
                    float speed = st.val("Strafe Speed") / 100f;
                    float dist = st.val("Strafe Distance") / 100f;
                    final float jx = 0.16f, jy = 0.80f;
                    boolean left = strafeDir;
                    strafeDir = !strafeDir;
                    if ("random".equals(settingChoice(st, "Strafe Mode"))) left = Math.random() < 0.5;
                    float dx = left ? -1f : 1f;
                    final float tx = jx + dx * 0.12f * dist;
                    final float ty = jy;
                    final long dur = Math.max(40L, (long) (120 - 60 * speed));
                    handler.postDelayed(new Runnable() {
                        @Override public void run() {
                            ctrl.dispatchSwipe(jx, jy, tx, ty, dur);
                        }
                    }, 0);
                }
            }

            // Auto Emote
            Module emote = st.mod("autoemote");
            if (emote != null && emote.enabled) {
                long interval = (long) st.val("Emote Interval");
                if (now - lastEmote >= interval) {
                    float chance = st.val("Emote Chance") / 100f;
                    if (chance >= 1f || Math.random() <= chance) {
                        lastEmote = now;
                        final float nx = st.val("Emote X") / 100f;
                        final float ny = st.val("Emote Y") / 100f;
                        handler.postDelayed(new Runnable() {
                            @Override public void run() {
                                ctrl.performTap(nx, ny, 50);
                            }
                        }, 0);
                    }
                }
            }
        }

        String settingChoice(Store st, String title) {
            Setting s = st.setting(title);
            return s != null ? s.choiceVal : "";
        }

        float[] findBest(Store st, float range) {
            float[] best = null; float bestD = 999f;
            for (float[] p : enemies) {
                float d = (float) Math.hypot(p[0] - 0.5f, p[1] - 0.5f);
                if (d <= range * 0.45f && d < bestD) { bestD = d; best = p; }
            }
            return best;
        }

        int countInRange(float range) {
            int c = 0;
            for (float[] p : enemies) {
                float d = (float) Math.hypot(p[0] - 0.5f, p[1] - 0.5f);
                if (d <= range * 0.45f) c++;
            }
            return c;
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
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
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
            } catch (Throwable t) { return null; }
        }

        void requestScan() {
            if (engine.scanning) return;
            try {
                Window win = activity.getWindow();
                if (win == null) return;
                final int sw = 96, sh = 54;
                if (captureBuf == null || captureBuf.getWidth() != sw || captureBuf.getHeight() != sh)
                    captureBuf = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
                engine.scanning = true;
                PixelCopy.request(win, captureBuf, new PixelCopy.OnPixelCopyFinishedListener() {
                    @Override public void onPixelCopyFinished(int copyResult) {
                        engine.scanning = false;
                        if (copyResult == PixelCopy.SUCCESS) engine.processBitmap(captureBuf);
                    }
                }, engine.handler);
            } catch (Throwable t) { engine.scanning = false; }
        }

        void performTap(float nx, float ny, long holdMs) {
            try {
                Store st = store;
                Module tapM = st.mod("tapassist");
                long delayTmp = 0;
                long holdTmp = holdMs;
                int mult = 1;
                if (tapM != null && tapM.enabled) {
                    delayTmp = (long) st.val("Tap Delay");
                    mult = Math.max(1, (int) st.val("Tap Multiplier"));
                    holdTmp = (long) st.val("Tap Hold");
                }
                final long delay = delayTmp;
                final long hold = holdTmp;
                final View target = getGameView();
                if (target == null) return;
                final int w = target.getWidth(), h = target.getHeight();
                if (w < 10 || h < 10) return;
                final float x = nx * w, y = ny * h;
                final int count = Math.max(1, mult);
                for (int i = 0; i < count; i++) {
                    final long extra = i * 80L;
                    engine.handler.postDelayed(new Runnable() {
                        @Override public void run() {
                            try {
                                final long downTime = SystemClock.uptimeMillis();
                                MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0);
                                target.dispatchTouchEvent(down);
                                down.recycle();
                                engine.handler.postDelayed(new Runnable() {
                                    @Override public void run() {
                                        try {
                                            long now = SystemClock.uptimeMillis();
                                            MotionEvent up = MotionEvent.obtain(downTime, now, MotionEvent.ACTION_UP, x, y, 0);
                                            target.dispatchTouchEvent(up);
                                            up.recycle();
                                        } catch (Throwable ignored) {}
                                    }
                                }, hold);
                            } catch (Throwable ignored) {}
                        }
                    }, Math.max(0L, delay) + extra);
                }
            } catch (Throwable ignored) {}
        }

        void dispatchSwipe(final float nx1, final float ny1, final float nx2, final float ny2, final long durMs) {
            try {
                final View target = getGameView();
                if (target == null) return;
                final int w = target.getWidth(), h = target.getHeight();
                if (w < 10 || h < 10) return;
                final long downTime = SystemClock.uptimeMillis();
                final float x1 = nx1 * w, y1 = ny1 * h, x2 = nx2 * w, y2 = ny2 * h;
                MotionEvent evDown = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x1, y1, 0);
                target.dispatchTouchEvent(evDown); evDown.recycle();
                final int steps = 5;
                for (int i = 1; i <= steps; i++) {
                    final float t = i / (float) steps;
                    final long delay = (long) (durMs * t);
                    engine.handler.postDelayed(new Runnable() {
                        @Override public void run() {
                            try {
                                long now = SystemClock.uptimeMillis();
                                float x = x1 + (x2 - x1) * t;
                                float y = y1 + (y2 - y1) * t;
                                MotionEvent ev = MotionEvent.obtain(downTime, now, MotionEvent.ACTION_MOVE, x, y, 0);
                                target.dispatchTouchEvent(ev); ev.recycle();
                            } catch (Throwable ignored) {}
                        }
                    }, delay);
                }
                engine.handler.postDelayed(new Runnable() {
                    @Override public void run() {
                        try {
                            long now = SystemClock.uptimeMillis();
                            MotionEvent ev = MotionEvent.obtain(downTime, now, MotionEvent.ACTION_UP, x2, y2, 0);
                            target.dispatchTouchEvent(ev); ev.recycle();
                        } catch (Throwable ignored) {}
                    }
                }, durMs + 10);
            } catch (Throwable ignored) {}
        }

        void showSearchDialog() {
            try {
                final EditText et = new EditText(activity);
                et.setInputType(InputType.TYPE_CLASS_TEXT);
                et.setText(searchFilter);
                new AlertDialog.Builder(activity)
                        .setTitle(tr("Search features"))
                        .setView(et)
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                searchFilter = et.getText().toString().toLowerCase(Locale.ROOT);
                                if (view != null) { view.rebuildLayout(); view.invalidate(); }
                            }
                        })
                        .setNegativeButton("Clear", new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                searchFilter = "";
                                if (view != null) { view.rebuildLayout(); view.invalidate(); }
                            }
                        }).show();
            } catch (Throwable ignored) {}
        }
    }

    // ================= VIEW =================
    static class JKView extends View {
        final JKController ctrl;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float density;
        boolean panelOpen = true;
        final RectF panelRect = new RectF(), reopenRect = new RectF(), closeRect = new RectF(), searchRect = new RectF();
        final RectF leftRect = new RectF(), rightRect = new RectF();
        final RectF[] tabRects = new RectF[5];
        final List<Module> visibleModules = new ArrayList<>();
        final List<RectF> cardRects = new ArrayList<>(), toggleRects = new ArrayList<>();
        Module activeModule;
        final List<Setting> activeSettings = new ArrayList<>();
        final List<RectF> settingRects = new ArrayList<>(), controlRects = new ArrayList<>();
        Setting draggingSetting = null;
        int draggingIndex = -1;
        float scrollLeftY = 0f, scrollRightY = 0f, lastTouchY = 0f;
        boolean scrollingLeft = false, scrollingRight = false;

        public JKView(JKController c) {
            super(c.activity);
            ctrl = c;
            density = getResources().getDisplayMetrics().density;
            for (int i = 0; i < 5; i++) tabRects[i] = new RectF();
            Store st = c.store;
            panelOpen = st.bool("Show Menu on Start") && !st.bool("Start Minimized");
        }

        float dp(float v) { return v * density; }

        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            layoutUI();
        }

        void layoutUI() {
            int w = getWidth(), h = getHeight();
            if (w < 10 || h < 10) return;
            float scale = ctrl.store.guiScale;
            float maxW = Math.min(w * 0.92f, dp(1120));
            float maxH = Math.min(h * 0.80f, dp(720));
            float pw = Math.min(w - dp(20), maxW * scale);
            float ph = Math.min(h - dp(40), maxH * scale);
            panelRect.set((w - pw) / 2f, (h - ph) / 2f, (w + pw) / 2f, (h + ph) / 2f);
            reopenRect.set((w - dp(64)) / 2f, dp(16), (w + dp(64)) / 2f, dp(52));
            closeRect.set(panelRect.right - dp(46), panelRect.top + dp(18), panelRect.right - dp(16), panelRect.top + dp(48));
            float headerH = dp(66), tabsH = dp(44);
            searchRect.set(panelRect.left + dp(290), panelRect.top + dp(16),
                    Math.min(panelRect.left + dp(650), panelRect.right - dp(170)), panelRect.top + dp(50));
            if (searchRect.left > searchRect.right - dp(80))
                searchRect.set(panelRect.left + dp(210), panelRect.top + dp(16), panelRect.right - dp(160), panelRect.top + dp(50));
            float tabW = panelRect.width() / 5f;
            for (int i = 0; i < 5; i++)
                tabRects[i].set(panelRect.left + i * tabW, panelRect.top + headerH,
                        panelRect.left + (i + 1) * tabW, panelRect.top + headerH + tabsH);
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
            } else if ("main".equals(ctrl.tab)) {
                Module gen = st.mod("general");
                if (gen != null) visibleModules.add(gen);
            } else {
                for (Module m : st.modules) {
                    if (m.category.equals(ctrl.tab)) {
                        if (ctrl.searchFilter.isEmpty() || tr(m.title).toLowerCase(Locale.ROOT).contains(ctrl.searchFilter))
                            visibleModules.add(m);
                    }
                }
            }
            if (ctrl.selected == null || !visibleModules.contains(ctrl.selected)) {
                if (!visibleModules.isEmpty()) ctrl.selected = visibleModules.get(0);
            }
            activeModule = ctrl.selected;
            activeSettings.clear();
            if (activeModule != null) activeSettings.addAll(activeModule.settings);

            float pad = dp(14), leftW = leftRect.width();
            float cardW = ("settings".equals(ctrl.tab) || "main".equals(ctrl.tab)) ? (leftW - pad * 2f) : (leftW - pad * 3f) / 2f;
            float cardH = dp(64);
            cardRects.clear(); toggleRects.clear();
            float startY = leftRect.top + dp(36) - scrollLeftY;
            for (int i = 0; i < visibleModules.size(); i++) {
                int col = ("settings".equals(ctrl.tab) || "main".equals(ctrl.tab)) ? 0 : (i % 2);
                int row = ("settings".equals(ctrl.tab) || "main".equals(ctrl.tab)) ? i : (i / 2);
                float x = leftRect.left + pad + col * (cardW + pad);
                float y = startY + row * (cardH + pad);
                RectF cr = new RectF(x, y, x + cardW, y + cardH);
                cardRects.add(cr);
                toggleRects.add(new RectF(cr.right - dp(62), cr.centerY() - dp(13), cr.right - dp(14), cr.centerY() + dp(13)));
            }
            settingRects.clear(); controlRects.clear();
            float rowW = rightRect.width() - dp(24), rowH = dp(66);
            float sy = rightRect.top + dp(76) - scrollRightY;
            for (int i = 0; i < activeSettings.size(); i++) {
                RectF rr = new RectF(rightRect.left + dp(12), sy + i * (rowH + dp(8)),
                        rightRect.left + dp(12) + rowW, sy + i * (rowH + dp(8)) + rowH);
                settingRects.add(rr);
                controlRects.add(new RectF(rr.left + dp(12), rr.bottom - dp(26), rr.right - dp(12), rr.bottom - dp(6)));
            }
        }

        int colorOf(String name, int alpha) {
            if ("yellow".equals(name)) return Color.argb(alpha, 255, 230, 0);
            if ("white".equals(name)) return Color.argb(alpha, 255, 255, 255);
            if ("cyan".equals(name)) return Color.argb(alpha, 0, 230, 255);
            if ("magenta".equals(name)) return Color.argb(alpha, 255, 0, 200);
            if ("green".equals(name)) return Color.argb(alpha, 0, 255, 120);
            if ("orange".equals(name)) return Color.argb(alpha, 255, 140, 0);
            if ("purple".equals(name)) return Color.argb(alpha, 155, 77, 255);
            return Color.argb(alpha, 255, 46, 99);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            try {
                Store st = ctrl.store;
                Theme t = st.theme;
                if (st.bool("Master Enable")) drawVisualOverlays(canvas, t);

                if (!panelOpen) {
                    p.setStyle(Paint.Style.FILL); p.setColor(t.panel2);
                    canvas.drawRoundRect(reopenRect, dp(14), dp(14), p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.5f)); p.setColor(t.accent);
                    canvas.drawRoundRect(reopenRect, dp(14), dp(14), p);
                    p.setStyle(Paint.Style.FILL);
                    drawTextCenter(canvas, "JK", reopenRect.centerX(), reopenRect.centerY() + dp(6), dp(16), t.text, true);
                    return;
                }

                p.setColor(t.bg); p.setAlpha((int) (255 * 0.45f * st.guiOpacity));
                canvas.drawRect(0, 0, getWidth(), getHeight(), p);
                p.setColor(t.panel); p.setAlpha((int) (255 * st.guiOpacity));
                canvas.drawRoundRect(panelRect, dp(20), dp(20), p);
                p.setAlpha(255);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.2f)); p.setColor(t.border);
                canvas.drawRoundRect(panelRect, dp(20), dp(20), p);
                p.setStyle(Paint.Style.FILL);

                p.setColor(t.panel2);
                RectF headerR = new RectF(panelRect.left, panelRect.top, panelRect.right, panelRect.top + dp(66));
                canvas.save();
                Path clip = new Path(); clip.addRoundRect(panelRect, dp(20), dp(20), Path.Direction.CW);
                canvas.clipPath(clip);
                canvas.drawRect(headerR, p);
                p.setColor(t.border); canvas.drawRect(panelRect.left, headerR.bottom, panelRect.right, headerR.bottom + dp(1), p);
                canvas.restore();

                drawText(canvas, "JK", panelRect.left + dp(20), panelRect.top + dp(42), dp(24), t.accent2, true);
                drawText(canvas, tr("JK MENU"), panelRect.left + dp(66), panelRect.top + dp(28), dp(18), t.text, true);
                drawText(canvas, tr("v1.0 • Android"), panelRect.left + dp(66), panelRect.top + dp(47), dp(11), t.sub, false);

                p.setColor(t.bg); canvas.drawRoundRect(searchRect, dp(10), dp(10), p);
                p.setStyle(Paint.Style.STROKE); p.setColor(t.border); canvas.drawRoundRect(searchRect, dp(10), dp(10), p);
                p.setStyle(Paint.Style.FILL);
                String sq = ctrl.searchFilter.isEmpty() ? tr("Search features") : ctrl.searchFilter;
                drawText(canvas, sq, searchRect.left + dp(12), searchRect.centerY() + dp(4), dp(12),
                        ctrl.searchFilter.isEmpty() ? t.sub : t.text, false);

                p.setColor(t.danger); canvas.drawRoundRect(closeRect, dp(14), dp(14), p);
                drawTextCenter(canvas, "×", closeRect.centerX(), closeRect.centerY() + dp(7), dp(22), Color.WHITE, true);

                String[] tabs = {"main","combat","visual","utility","settings"};
                String[] tabTitles = {"Main","Combat","Visual","Utility","Settings"};
                for (int i = 0; i < 5; i++) {
                    boolean sel = tabs[i].equals(ctrl.tab);
                    drawTextCenter(canvas, tr(tabTitles[i]), tabRects[i].centerX(), tabRects[i].centerY() + dp(4),
                            dp(13), sel ? t.accent : t.sub, true);
                    if (sel) {
                        p.setColor(t.accent);
                        canvas.drawRoundRect(new RectF(tabRects[i].left + dp(16), tabRects[i].bottom - dp(4),
                                tabRects[i].right - dp(16), tabRects[i].bottom), dp(2), dp(2), p);
                    }
                }

                canvas.save(); canvas.clipRect(leftRect);
                drawText(canvas, tr("FEATURES") + " / " + visibleModules.size(), leftRect.left + dp(14),
                        leftRect.top + dp(20), dp(11), t.sub, true);
                for (int i = 0; i < visibleModules.size() && i < cardRects.size(); i++) {
                    Module m = visibleModules.get(i);
                    RectF cr = cardRects.get(i);
                    p.setColor(t.card); canvas.drawRoundRect(cr, dp(14), dp(14), p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(m == activeModule ? 1.8f : 1f));
                    p.setColor(m == activeModule ? t.accent : t.border); canvas.drawRoundRect(cr, dp(14), dp(14), p);
                    p.setStyle(Paint.Style.FILL);
                    drawModuleIcon(canvas, cr.left + dp(20), cr.top + dp(20), m.icon, t.accent);
                    drawText(canvas, tr(m.title), cr.left + dp(38), cr.top + dp(24), dp(13), t.text, true);
                    drawText(canvas, m.enabled ? tr("On") : tr("Off"), cr.left + dp(38), cr.top + dp(43), dp(11),
                            m.enabled ? t.ok : t.sub, false);
                    drawToggle(canvas, toggleRects.get(i), m.enabled, t);
                }
                canvas.restore();

                p.setColor(t.panel2); canvas.drawRect(rightRect, p);
                p.setColor(t.border); canvas.drawRect(rightRect.left, rightRect.top, rightRect.left + dp(1), rightRect.bottom, p);
                canvas.save(); canvas.clipRect(rightRect);
                if (activeModule != null) {
                    drawText(canvas, tr(activeModule.title), rightRect.left + dp(16), rightRect.top + dp(28), dp(17), t.text, true);
                    if (activeModule.desc != null && !activeModule.desc.isEmpty())
                        drawText(canvas, tr(activeModule.desc), rightRect.left + dp(16), rightRect.top + dp(48), dp(11), t.sub, false);
                    for (int i = 0; i < activeSettings.size() && i < settingRects.size() && i < controlRects.size(); i++) {
                        Setting s = activeSettings.get(i);
                        RectF rr = settingRects.get(i);
                        if (rr.bottom < rightRect.top + dp(60) || rr.top > rightRect.bottom + dp(20)) continue;
                        p.setColor(t.card); canvas.drawRoundRect(rr, dp(12), dp(12), p);
                        drawText(canvas, tr(s.title), rr.left + dp(12), rr.top + dp(20), dp(13), t.text, true);
                        if (s.desc != null && !s.desc.isEmpty())
                            drawText(canvas, tr(s.desc), rr.left + dp(12), rr.top + dp(35), dp(10), t.sub, false);
                        RectF ctrlR = controlRects.get(i);
                        if (s.type == 0) {
                            RectF tog = new RectF(rr.right - dp(60), rr.top + dp(16), rr.right - dp(12), rr.top + dp(42));
                            drawToggle(canvas, tog, s.boolVal, t);
                            controlRects.set(i, tog);
                        } else if (s.type == 1) drawSlider(canvas, ctrlR, s, t);
                        else if (s.type == 2) drawChoices(canvas, ctrlR, s, t);
                    }
                }
                canvas.restore();
            } catch (Throwable ignored) {}
        }

        void drawVisualOverlays(Canvas canvas, Theme t) {
            Store st = ctrl.store;
            int w = getWidth(), h = getHeight();
            Engine eng = ctrl.engine;

            Module crossM = st.mod("crosshair");
            if (crossM != null && crossM.enabled) {
                float sz = dp(st.val("Crosshair Size") * 0.8f);
                int alpha = (int) (255 * st.val("Crosshair Opacity") / 100f);
                int col = colorOf(settingChoice(st, "Crosshair Color"), alpha);
                p.setStrokeWidth(Math.max(dp(1.5f), st.val("Crosshair Thickness")));
                float gap = dp(st.val("Crosshair Gap"));
                if (st.bool("Crosshair Outline")) {
                    p.setColor(Color.argb(alpha, 0, 0, 0));
                    float off = dp(1.5f);
                    canvas.drawLine(w/2f - sz - off, h/2f, w/2f - gap - off, h/2f, p);
                    canvas.drawLine(w/2f + gap + off, h/2f, w/2f + sz + off, h/2f, p);
                    canvas.drawLine(w/2f, h/2f - sz - off, w/2f, h/2f - gap - off, p);
                    canvas.drawLine(w/2f, h/2f + gap + off, w/2f, h/2f + sz + off, p);
                }
                p.setColor(col);
                canvas.drawLine(w/2f - sz, h/2f, w/2f - gap, h/2f, p);
                canvas.drawLine(w/2f + gap, h/2f, w/2f + sz, h/2f, p);
                canvas.drawLine(w/2f, h/2f - sz, w/2f, h/2f - gap, p);
                canvas.drawLine(w/2f, h/2f + gap, w/2f, h/2f + sz, p);
                if (st.bool("Crosshair Dot")) { p.setColor(Color.YELLOW); canvas.drawCircle(w/2f, h/2f, dp(2), p); }
            }

            Module fovM = st.mod("fov");
            if (fovM != null && fovM.enabled) {
                float rad = Math.min(w, h) * 0.42f * (st.val("FOV Radius") / 100f);
                int alpha = (int) (255 * st.val("FOV Opacity") / 100f);
                int fillA = (int) (255 * st.val("FOV Fill Opacity") / 100f);
                int col = colorOf(settingChoice(st, "FOV Color"), alpha);
                if (fillA > 0) {
                    p.setColor(Color.argb(fillA, Color.red(col), Color.green(col), Color.blue(col)));
                    p.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(w/2f, h/2f, rad, p);
                }
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(st.val("FOV Width")));
                p.setColor(col);
                canvas.drawCircle(w/2f, h/2f, rad, p);
                p.setStyle(Paint.Style.FILL);
            }

            Module espM = st.mod("esp");
            if (espM != null && espM.enabled && !eng.enemies.isEmpty()) {
                int alpha = (int) (255 * st.val("ESP Opacity") / 100f);
                int col = colorOf(settingChoice(st, "ESP Color"), alpha);
                float box = dp(st.val("ESP Box Size") * 0.6f);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2)); p.setColor(col);
                for (float[] e : eng.enemies) {
                    float ex = e[0] * w, ey = e[1] * h;
                    canvas.drawRect(ex - box, ey - box * 1.4f, ex + box, ey + box, p);
                    if (st.bool("Show Distance")) {
                        float d = (float) Math.hypot(ex - w / 2f, ey - h / 2f) / dp(40);
                        drawText(canvas, String.format(Locale.US, "%.0fm", d), ex - dp(12), ey - box * 1.4f - dp(4), dp(10), Color.WHITE, true);
                    }
                    if (st.bool("ESP Lines")) {
                        canvas.drawLine(w/2f, h/2f, ex, ey, p);
                    }
                }
                p.setStyle(Paint.Style.FILL);
            }

            Module trailM = st.mod("trail");
            long now = System.currentTimeMillis();
            if (trailM != null && trailM.enabled && eng.dodgeFlash != null && now < eng.dodgeFlashUntil) {
                float fx = eng.dodgeFlash[0] * w, fy = eng.dodgeFlash[1] * h;
                int alpha = (int) (255 * st.val("Trail Opacity") / 100f);
                p.setColor(colorOf(settingChoice(st, "Trail Color"), alpha));
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(3));
                canvas.drawCircle(fx, fy, dp(st.val("Trail Size")), p);
                p.setStyle(Paint.Style.FILL);
            }

            Module radM = st.mod("radar");
            if (radM != null && radM.enabled) {
                float rs = dp(st.val("Radar Size") * 0.5f);
                float cx = dp(20) + rs, cy = h * 0.25f;
                int alpha = (int) (255 * st.val("Radar Opacity") / 100f);
                p.setColor(Color.argb((int) (alpha * 0.5f), 18, 13, 30));
                canvas.drawCircle(cx, cy, rs, p);
                p.setStyle(Paint.Style.STROKE); p.setColor(t.accent); canvas.drawCircle(cx, cy, rs, p);
                p.setStyle(Paint.Style.FILL);
                if (st.bool("Radar Center Dot")) { p.setColor(t.accent2); canvas.drawCircle(cx, cy, dp(3), p); }
                p.setColor(t.accent2);
                float range = st.val("Radar Range") / 100f;
                for (float[] e : eng.enemies) {
                    float rx = cx + (e[0] - 0.5f) * 2f * rs * range;
                    float ry = cy + (e[1] - 0.5f) * 2f * rs * range;
                    if (Math.hypot(rx - cx, ry - cy) <= rs) canvas.drawCircle(rx, ry, dp(st.val("Radar Dot Size")), p);
                }
            }

            Module hudM = st.mod("hud");
            if (hudM != null && hudM.enabled) {
                int alpha = (int) (255 * st.val("HUD Opacity") / 100f);
                StringBuilder sb = new StringBuilder();
                if (st.bool("Show FPS")) sb.append(eng.fps).append(" FPS");
                if (st.bool("Show Clock")) {
                    if (sb.length() > 0) sb.append(" • ");
                    sb.append(new java.text.SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
                }
                String txt = sb.toString();
                String pos = settingChoice(st, "HUD Position");
                float x = ("tr".equals(pos) || "br".equals(pos)) ? w - dp(80) : dp(16);
                float y = ("bl".equals(pos) || "br".equals(pos)) ? h - dp(16) : dp(28);
                drawText(canvas, txt, x, y, dp(st.val("HUD Font Size")), Color.argb(alpha, 255, 255, 255), true);
            }

            Module wm = st.mod("watermark");
            if (wm != null && wm.enabled) {
                int alpha = (int) (255 * st.val("Watermark Opacity") / 100f);
                String txt = settingChoice(st, "Watermark Text");
                int col = colorOf(settingChoice(st, "Watermark Color"), alpha);
                String pos = settingChoice(st, "Watermark Position");
                float x = ("tr".equals(pos) || "br".equals(pos)) ? w - dp(100) : dp(16);
                float y = ("bl".equals(pos) || "br".equals(pos)) ? h - dp(20) : dp(24);
                drawText(canvas, txt, x, y, dp(st.val("Watermark Size")), col, true);
            }

            Module al = st.mod("aimline");
            if (al != null && al.enabled && !eng.enemies.isEmpty()) {
                float[] best = eng.enemies.get(0);
                int alpha = (int) (255 * st.val("Aim Line Opacity") / 100f);
                p.setColor(colorOf(settingChoice(st, "Aim Line Color"), alpha));
                p.setStrokeWidth(dp(st.val("Aim Line Width")));
                float len = st.val("Aim Line Length") / 100f;
                float ex = w/2f + (best[0]*w - w/2f) * len;
                float ey = h/2f + (best[1]*h - h/2f) * len;
                canvas.drawLine(w/2f, h/2f, ex, ey, p);
            }
        }

        String settingChoice(Store st, String title) {
            Setting s = st.setting(title);
            return s != null ? s.choiceVal : "";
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
            p.setColor(t.track); canvas.drawRoundRect(bar, trackH / 2f, trackH / 2f, p);
            p.setColor(t.accent);
            canvas.drawRoundRect(new RectF(bar.left, bar.top, bar.left + bar.width() * pct, bar.bottom), trackH / 2f, trackH / 2f, p);
            float kx = bar.left + bar.width() * pct;
            p.setColor(Color.WHITE); canvas.drawCircle(kx, bar.centerY(), dp(9), p);
            String valStr = String.format(Locale.US, "%.0f%s", s.value, s.unit != null ? s.unit : "%");
            drawText(canvas, valStr, bar.right + dp(8), bar.centerY() + dp(4), dp(12), t.sub, true);
        }

        void drawChoices(Canvas canvas, RectF r, Setting s, Theme t) {
            if (s.choices == null || s.choices.length == 0) return;
            int n = s.choices.length;
            float cw = r.width() / n;
            for (int i = 0; i < n; i++) {
                String ch = s.choices[i];
                boolean sel = ch.equals(s.choiceVal);
                RectF br = new RectF(r.left + i * cw, r.top, r.left + (i + 1) * cw - dp(4), r.bottom);
                p.setColor(sel ? t.bg : t.track); canvas.drawRoundRect(br, dp(8), dp(8), p);
                String label = ch;
                if ("Language".equals(s.title)) label = tr(ch.equals("en") ? "English" : ch.equals("de") ? "Deutsch" : ch.equals("ru") ? "Русский" : ch.equals("es") ? "Español" : "Français");
                else if ("Theme".equals(s.title)) label = tr(ch.equals("purple") ? "Purple Red" : ch.equals("midnight") ? "Midnight" : ch.equals("crimson") ? "Crimson" : ch.equals("toxic") ? "Toxic" : ch.equals("mono") ? "Mono" : ch.equals("ocean") ? "Ocean" : "Sunset");
                drawTextCenter(canvas, label, br.centerX(), br.centerY() + dp(4), dp(10), sel ? t.accent : t.sub, true);
            }
        }

        void drawModuleIcon(Canvas canvas, float cx, float cy, int type, int color) {
            p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.8f));
            if (type == 0) canvas.drawCircle(cx, cy, dp(8), p);
            else if (type == 1) { canvas.drawCircle(cx, cy, dp(8), p); canvas.drawLine(cx - dp(10), cy, cx + dp(10), cy, p); canvas.drawLine(cx, cy - dp(10), cx, cy + dp(10), p); }
            else if (type == 2) { canvas.drawLine(cx - dp(7), cy, cx + dp(7), cy, p); canvas.drawLine(cx, cy - dp(7), cx, cy + dp(7), p); }
            else canvas.drawRect(cx - dp(7), cy - dp(7), cx + dp(7), cy + dp(7), p);
            p.setStyle(Paint.Style.FILL);
        }

        void drawText(Canvas canvas, String text, float x, float y, float size, int color, boolean bold) {
            if (text == null) return;
            tp.setColor(color); tp.setTextSize(size); tp.setFakeBoldText(bold);
            tp.setTypeface(Typeface.create(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL));
            canvas.drawText(text, x, y, tp);
        }

        void drawTextCenter(Canvas canvas, String text, float cx, float y, float size, int color, boolean bold) {
            if (text == null) return;
            tp.setColor(color); tp.setTextSize(size); tp.setFakeBoldText(bold);
            tp.setTypeface(Typeface.create(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL));
            float tw = tp.measureText(text);
            canvas.drawText(text, cx - tw / 2f, y, tp);
        }

        @Override public boolean onTouchEvent(MotionEvent ev) {
            try {
                float x = ev.getX(), y = ev.getY();
                int action = ev.getActionMasked();
                Store st = ctrl.store;
                if (!panelOpen) {
                    if (action == MotionEvent.ACTION_DOWN && reopenRect.contains(x, y)) {
                        panelOpen = true; layoutUI(); invalidate(); return true;
                    }
                    return false;
                }
                if (action == MotionEvent.ACTION_DOWN) {
                    if (closeRect.contains(x, y)) { panelOpen = false; invalidate(); return true; }
                    if (searchRect.contains(x, y)) { ctrl.showSearchDialog(); return true; }
                    for (int i = 0; i < 5; i++) {
                        if (tabRects[i].contains(x, y)) {
                            String[] tabs = {"main","combat","visual","utility","settings"};
                            ctrl.tab = tabs[i]; scrollLeftY = 0; scrollRightY = 0; ctrl.selected = null;
                            rebuildLayout(); invalidate(); return true;
                        }
                    }
                    for (int i = 0; i < cardRects.size() && i < visibleModules.size() && i < toggleRects.size(); i++) {
                        if (cardRects.get(i).contains(x, y)) {
                            Module m = visibleModules.get(i);
                            if (toggleRects.get(i).contains(x, y)) { m.enabled = !m.enabled; st.save(); }
                            else { ctrl.selected = m; scrollRightY = 0; rebuildLayout(); }
                            invalidate(); return true;
                        }
                    }
                    for (int i = 0; i < activeSettings.size() && i < settingRects.size() && i < controlRects.size(); i++) {
                        Setting s = activeSettings.get(i);
                        RectF rr = settingRects.get(i);
                        if (rr.bottom < rightRect.top + dp(60) || rr.top > rightRect.bottom) continue;
                        if (controlRects.get(i).contains(x, y)) {
                            if (s.type == 0) { s.boolVal = !s.boolVal; st.save(); }
                            else if (s.type == 1) { draggingSetting = s; draggingIndex = i; updateSlider(s, controlRects.get(i), x); }
                            else if (s.type == 2 && s.choices != null && s.choices.length > 0) {
                                int n = s.choices.length;
                                float cw = controlRects.get(i).width() / n;
                                int idx = (int) ((x - controlRects.get(i).left) / cw);
                                if (idx >= 0 && idx < n) {
                                    String ch = s.choices[idx];
                                    if ("Language".equals(s.title)) st.setLang(ch);
                                    else if ("Theme".equals(s.title)) st.setTheme(ch);
                                    else if ("Reset All".equals(s.title) && "Yes".equals(ch)) {
                                        st.resetAll(); s.choiceVal = "No";
                                    } else { s.choiceVal = ch; st.save(); }
                                    rebuildLayout();
                                }
                            }
                            invalidate(); return true;
                        }
                    }
                    if (leftRect.contains(x, y)) { scrollingLeft = true; lastTouchY = y; return true; }
                    if (rightRect.contains(x, y)) { scrollingRight = true; lastTouchY = y; return true; }
                    return true;
                } else if (action == MotionEvent.ACTION_MOVE) {
                    if (draggingSetting != null && draggingIndex >= 0 && draggingIndex < controlRects.size()) {
                        updateSlider(draggingSetting, controlRects.get(draggingIndex), x); invalidate(); return true;
                    }
                    if (scrollingLeft) { scrollLeftY = Math.max(0, scrollLeftY - (y - lastTouchY)); lastTouchY = y; rebuildLayout(); invalidate(); return true; }
                    if (scrollingRight) { scrollRightY = Math.max(0, scrollRightY - (y - lastTouchY)); lastTouchY = y; rebuildLayout(); invalidate(); return true; }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    draggingSetting = null; draggingIndex = -1; scrollingLeft = false; scrollingRight = false;
                }
                return true;
            } catch (Throwable t) {
                draggingSetting = null; draggingIndex = -1; scrollingLeft = false; scrollingRight = false; return false;
            }
        }

        void updateSlider(Setting s, RectF ctrlR, float x) {
            try {
                float barLeft = ctrlR.left, barRight = ctrlR.right - dp(56);
                float pct = Math.max(0f, Math.min(1f, (x - barLeft) / Math.max(1f, barRight - barLeft)));
                s.value = s.min + pct * (s.max - s.min);
                if ("GUI Scale".equals(s.title)) {
                    ctrl.store.guiScale = s.value / 100f; layoutUI();
                } else if ("GUI Opacity".equals(s.title)) {
                    ctrl.store.guiOpacity = s.value / 100f;
                }
                ctrl.store.save();
            } catch (Throwable ignored) {}
        }
    }
}
