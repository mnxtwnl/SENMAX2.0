package com.manuxit.senmax;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
    static final String[] BG_NAMES = {"Verde neón", "Rojo fuego", "Azul eléctrico", "Galaxia"};
    static final String[] ACC_NAMES = {"Verde", "Rojo", "Azul", "Morado"};
    static final int[] ACC = {Color.rgb(57, 255, 20), Color.rgb(255, 70, 70), Color.rgb(0, 170, 255), Color.rgb(190, 100, 255)};
    static final String[] CHECKS = {
            "Pon la pantalla en su máximo de Hz en Ajustes > Pantalla.",
            "En Free Fire elige gráficos Fluido y la tasa de FPS más alta.",
            "Activa el Modo Juego de tu teléfono y añade Free Fire.",
            "Desactiva el ahorro de batería.",
            "Cierra las apps en segundo plano.",
            "Quita la funda si el teléfono se calienta.",
            "No juegues con carga rápida conectada.",
            "Baja un poco el brillo.",
            "Deja al menos 5 GB de espacio libre.",
            "Mantén el juego y Android actualizados.",
            "Usa WiFi de 5 GHz o datos estables.",
            "Reinicia el teléfono antes de jugar."};

    SharedPreferences sp;
    LinearLayout content, nav;
    ImageView bg;
    TextView title;
    TextToSpeech tts;
    boolean ttsReady;
    Typeface titleFont, bodyFont;
    int tab = 0;

    int accent() { return ACC[sp.getInt("acc", 0)]; }
    int dp(int n) { return (int) (n * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("senmax", MODE_PRIVATE);
        tts = new TextToSpeech(this, this);
        titleFont = font("fonts/title.ttf");
        bodyFont = font("fonts/body.ttf");

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        bg = new ImageView(this);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));
        View shade = new View(this);
        shade.setBackgroundColor(Color.argb(140, 0, 0, 0));
        root.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        title = txt("SENMAX", 32, accent(), true);
        if (titleFont != null) title.setTypeface(titleFont, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(12), 0, dp(6));
        col.addView(title, new LinearLayout.LayoutParams(-1, -2));

        ScrollView sv = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(6), dp(14), dp(14));
        sv.addView(content);
        col.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        nav = new LinearLayout(this);
        nav.setBackgroundColor(Color.argb(225, 10, 10, 14));
        col.addView(nav, new LinearLayout.LayoutParams(-1, -2));

        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        root.setFitsSystemWindows(true);
        setContentView(root);
        loadBg();
        show();
    }

    @Override public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int r = tts.setLanguage(new Locale("es", "MX"));
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) tts.setLanguage(new Locale("es"));
            ttsReady = true;
            speak("Senmax listo");
        }
    }

    @Override protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }

    void speak(String s) {
        if (ttsReady && sp.getBoolean("voice", true)) tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "senmax");
    }

    Typeface font(String path) {
        try { return Typeface.createFromAsset(getAssets(), path); } catch (Exception e) { return null; }
    }

    void loadBg() {
        try (InputStream in = getAssets().open("bg/bg" + sp.getInt("bg", 0) + ".png")) {
            bg.setImageBitmap(BitmapFactory.decodeStream(in));
        } catch (Exception e) {
            bg.setImageDrawable(null);
        }
        title.setTextColor(accent());
    }

    TextView txt(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bodyFont != null) t.setTypeface(bodyFont, bold ? Typeface.BOLD : Typeface.NORMAL);
        else if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.argb(190, 12, 12, 18));
        g.setCornerRadius(dp(14));
        g.setStroke(dp(1), accent());
        c.setBackground(g);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(10);
        content.addView(c, p);
        return c;
    }

    Button mkBtn(String label, Runnable r) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        if (bodyFont != null) b.setTypeface(bodyFont, Typeface.BOLD);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.argb(230, 30, 30, 42));
        g.setCornerRadius(dp(10));
        g.setStroke(dp(1), accent());
        b.setBackground(g);
        b.setOnClickListener(v -> r.run());
        return b;
    }

    void addBtn(LinearLayout parent, String label, Runnable r) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(6);
        parent.addView(mkBtn(label, r), p);
    }

    Spinner spin(LinearLayout parent, String[] items) {
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items));
        parent.addView(s, new LinearLayout.LayoutParams(-1, -2));
        return s;
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    void openSettings(String action, String say) {
        try { speak(say); startActivity(new Intent(action)); } catch (Exception e) { toast("No disponible en este teléfono"); }
    }

    void show() {
        content.removeAllViews();
        nav.removeAllViews();
        String[] n = {"Inicio", "Juegos", "Sensi", "Boost", "Temas"};
        for (int i = 0; i < n.length; i++) {
            final int k = i;
            TextView t = txt(n[i], 13, i == tab ? accent() : Color.LTGRAY, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(13), 0, dp(13));
            t.setOnClickListener(v -> { tab = k; show(); });
            nav.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        if (tab == 0) home();
        else if (tab == 1) games();
        else if (tab == 2) sensi();
        else if (tab == 3) boost();
        else themes();
    }

    // ---------- INICIO ----------
    void home() {
        LinearLayout c = card();
        c.addView(txt("Bienvenido a SENMAX", 18, Color.WHITE, true));
        c.addView(txt("Centro de juegos y rendimiento. Todo fue creado por MANUXIT.", 13, Color.LTGRAY, false));
        LinearLayout g = card();
        g.addView(txt("Jugar", 17, accent(), true));
        gameRow(g, "Free Fire", "com.dts.freefireth", -1);
        gameRow(g, "Free Fire MAX", "com.dts.freefiremax", -1);

        LinearLayout d = card();
        d.addView(txt("Tu dispositivo", 17, accent(), true));
        Intent bat = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int raw = bat == null ? -1 : bat.getIntExtra("temperature", -1);
        String temp = raw < 0 ? "No disponible" : String.format(Locale.US, "%.1f °C", raw / 10.0);
        float hz = getWindowManager().getDefaultDisplay().getRefreshRate();
        d.addView(txt(Build.MANUFACTURER + " " + Build.MODEL + "\nAndroid " + Build.VERSION.RELEASE
                + " (API " + Build.VERSION.SDK_INT + ")\nPantalla: " + Math.round(hz) + " Hz"
                + "\nBatería: " + temp, 14, Color.WHITE, false));
        d.addView(txt("Los Hz son de la pantalla, no los FPS reales del juego.", 12, Color.LTGRAY, false));
        addBtn(d, "Actualizar información", () -> { speak("Información actualizada"); show(); });
    }

    void gameRow(LinearLayout parent, String name, String pkg, int idx) {
        boolean ok = getPackageManager().getLaunchIntentForPackage(pkg) != null;
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, dp(6), 0, dp(6));
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.addView(txt(name, 15, Color.WHITE, true));
        l.addView(txt(ok ? "✔ Instalado" : "No instalado", 12, ok ? Color.rgb(61, 220, 132) : Color.rgb(255, 176, 32), false));
        r.addView(l, new LinearLayout.LayoutParams(0, -2, 1f));
        r.addView(mkBtn(ok ? "Abrir" : "Instalar", () -> {
            if (ok) {
                speak("Abriendo " + name);
                startActivity(getPackageManager().getLaunchIntentForPackage(pkg));
            } else {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkg))); }
                catch (Exception e) { toast("No se pudo abrir la tienda"); }
            }
        }), new LinearLayout.LayoutParams(-2, -2));
        if (idx >= 0) {
            r.addView(mkBtn("✕", () -> {
                ArrayList<String[]> l2 = loadGames();
                if (idx < l2.size()) l2.remove(idx);
                saveGames(l2);
                speak("Juego quitado");
                show();
            }), new LinearLayout.LayoutParams(-2, -2));
        }
        parent.addView(r);
    }

    // ---------- JUEGOS ----------
    ArrayList<String[]> loadGames() {
        ArrayList<String[]> l = new ArrayList<>();
        for (String line : sp.getString("games", "").split("\n")) {
            String[] p = line.split("\t");
            if (p.length == 2) l.add(p);
        }
        return l;
    }

    void saveGames(ArrayList<String[]> l) {
        StringBuilder b = new StringBuilder();
        for (String[] g : l) b.append(g[0]).append('\t').append(g[1]).append('\n');
        sp.edit().putString("games", b.toString()).apply();
    }

    EditText input(LinearLayout parent, String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.GRAY);
        parent.addView(e, new LinearLayout.LayoutParams(-1, -2));
        return e;
    }

    void games() {
        LinearLayout c = card();
        c.addView(txt("Mis juegos", 17, accent(), true));
        gameRow(c, "Free Fire", "com.dts.freefireth", -1);
        gameRow(c, "Free Fire MAX", "com.dts.freefiremax", -1);
        ArrayList<String[]> l = loadGames();
        for (int i = 0; i < l.size(); i++) gameRow(c, l.get(i)[0], l.get(i)[1], i);

        LinearLayout a = card();
        a.addView(txt("Añadir juego", 17, accent(), true));
        a.addView(txt("El paquete sale en la dirección de Play Store, después de id=", 12, Color.LTGRAY, false));
        EditText n = input(a, "Nombre del juego");
        EditText p = input(a, "Paquete (ej: com.activision.callofduty.shooter)");
        addBtn(a, "Añadir", () -> {
            String name = n.getText().toString().trim().replaceAll("[\\t\\n]", " ");
            String pkg = p.getText().toString().trim();
            if (name.isEmpty() || !pkg.matches("[A-Za-z0-9_.]+")) { toast("Revisa el nombre y el paquete"); return; }
            ArrayList<String[]> l2 = loadGames();
            l2.add(new String[]{name, pkg});
            saveGames(l2);
            speak("Juego añadido");
            show();
        });
    }

    // ---------- SENSI ----------
    void sensi() {
        LinearLayout c = card();
        c.addView(txt("Generador de sensibilidad", 17, accent(), true));
        c.addView(txt("Punto de partida. Pruébalo en el campo de entrenamiento y ajusta de 2 en 2. No modifica el juego.", 12, Color.LTGRAY, false));
        Spinner g = spin(c, new String[]{"Gama alta", "Gama media", "Gama baja"});
        Spinner e = spin(c, new String[]{"Rápido y agresivo", "Equilibrado", "Preciso y estable"});
        LinearLayout res = card();
        res.setVisibility(View.GONE);
        int[] go = {0, -4, -8};
        int[] so = {7, 0, -8};
        String[] names = {"General", "Punto rojo", "Mira 2x", "Mira 4x", "AWM", "Mirar libre"};
        int[] base = {92, 88, 85, 82, 68, 80};
        addBtn(c, "Generar", () -> {
            int d = go[g.getSelectedItemPosition()] + so[e.getSelectedItemPosition()];
            res.removeAllViews();
            res.setVisibility(View.VISIBLE);
            res.addView(txt("Tus valores", 17, accent(), true));
            for (int i = 0; i < names.length; i++) {
                int v = Math.max(20, Math.min(100, base[i] + d));
                res.addView(txt(names[i] + ":  " + v, 16, Color.WHITE, true));
            }
            speak("Sensibilidad generada");
        });
    }

    // ---------- BOOST ----------
    void boost() {
        LinearLayout c = card();
        c.addView(txt("Lista de rendimiento", 17, accent(), true));
        c.addView(txt("Marca lo que ya hiciste. Se guarda en tu teléfono.", 12, Color.LTGRAY, false));
        for (int i = 0; i < CHECKS.length; i++) {
            final int k = i;
            CheckBox cb = new CheckBox(this);
            cb.setText(CHECKS[i]);
            cb.setTextColor(Color.WHITE);
            cb.setChecked(sp.getBoolean("ck" + i, false));
            cb.setOnCheckedChangeListener((v, on) -> {
                sp.edit().putBoolean("ck" + k, on).apply();
                if (on) speak("Listo");
            });
            c.addView(cb, new LinearLayout.LayoutParams(-1, -2));
        }
        addBtn(c, "Reiniciar lista", () -> {
            SharedPreferences.Editor ed = sp.edit();
            for (int i = 0; i < CHECKS.length; i++) ed.remove("ck" + i);
            ed.apply();
            speak("Lista reiniciada");
            show();
        });
        LinearLayout a = card();
        a.addView(txt("Accesos rápidos", 17, accent(), true));
        addBtn(a, "Ajustes de pantalla", () -> openSettings(Settings.ACTION_DISPLAY_SETTINGS, "Abriendo ajustes de pantalla"));
        addBtn(a, "Ajustes de batería", () -> openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS, "Abriendo ajustes de batería"));
        LinearLayout n = card();
        n.addView(txt("Sobre los FPS", 17, accent(), true));
        n.addView(txt("Ninguna app puede forzar a Free Fire a 120 FPS. Eso lo decide el juego y tu teléfono. Lo que sí ayuda es lo de esta lista.", 13, Color.LTGRAY, false));
    }

    // ---------- TEMAS ----------
    void themes() {
        LinearLayout c = card();
        c.addView(txt("Fondo", 17, accent(), true));
        for (int i = 0; i < BG_NAMES.length; i++) {
            final int k = i;
            addBtn(c, (sp.getInt("bg", 0) == i ? "● " : "") + BG_NAMES[i], () -> {
                sp.edit().putInt("bg", k).apply();
                loadBg();
                speak("Fondo " + BG_NAMES[k]);
                show();
            });
        }
        LinearLayout a = card();
        a.addView(txt("Color de acento", 17, accent(), true));
        for (int i = 0; i < ACC_NAMES.length; i++) {
            final int k = i;
            addBtn(a, (sp.getInt("acc", 0) == i ? "● " : "") + ACC_NAMES[i], () -> {
                sp.edit().putInt("acc", k).apply();
                loadBg();
                speak("Color " + ACC_NAMES[k]);
                show();
            });
        }
        LinearLayout v = card();
        v.addView(txt("Voz", 17, accent(), true));
        v.addView(txt("Usa la voz de tu teléfono para avisar cuando activas algo.", 12, Color.LTGRAY, false));
        boolean on = sp.getBoolean("voice", true);
        addBtn(v, on ? "Voz: ACTIVADA" : "Voz: DESACTIVADA", () -> {
            sp.edit().putBoolean("voice", !on).apply();
            if (!on) speak("Voz activada");
            show();
        });
        LinearLayout i = card();
        i.addView(txt("Acerca de SENMAX 3.0", 17, accent(), true));
        i.addView(txt("Todo fue creado por MANUXIT.\nNo modifica Free Fire ni su memoria.", 13, Color.LTGRAY, false));
    }
}
