package com.manuxit.senmax;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(9, 9, 13);
    private static final int PANEL = Color.rgb(24, 17, 21);
    private static final int RED = Color.rgb(255, 55, 76);
    private static final int WHITE = Color.rgb(245, 242, 244);
    private static final String PREFS = "senmax_settings";
    private SharedPreferences prefs;
    private LinearLayout content;
    private TextView deviceInfo, thermalInfo, sensitivityValue;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        buildUi();
        refreshDeviceInfo();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(22), dp(18), dp(28));
        scroll.addView(content);
        setContentView(scroll);

        TextView brand = text("SENMAX", 32, RED, true);
        brand.setGravity(Gravity.CENTER);
        content.addView(brand);
        TextView subtitle = text("CENTRO DE JUEGOS Y RENDIMIENTO", 11, Color.LTGRAY, true);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle);
        addSpace(18);

        section("PANEL PRINCIPAL");
        addCard("Bienvenido a SENMAX", "Acceso rápido a Free Fire y Free Fire MAX. Creado por MANUXIT.");
        addButton("ABRIR FREE FIRE", v -> launchGame("com.dts.freefireth", "Free Fire"));
        addButton("ABRIR FREE FIRE MAX", v -> launchGame("com.dts.freefiremax", "Free Fire MAX"));

        section("ESTADO DEL DISPOSITIVO");
        deviceInfo = text("", 14, WHITE, false);
        addCardView(deviceInfo);
        thermalInfo = text("", 14, WHITE, false);
        addCardView(thermalInfo);
        addButton("ACTUALIZAR INFORMACIÓN", v -> refreshDeviceInfo());

        section("OPTIMIZACIÓN SEGURA");
        addCard("Qué puede hacer SENMAX",
                "SENMAX no modifica los archivos ni la memoria de los juegos. Android limita lo que una app externa puede cambiar. Estas opciones guardan tus preferencias y abren ajustes oficiales.");
        addToggle("Modo de juego (preferencia)", "game_mode");
        addToggle("Priorizar estabilidad (recordatorio)", "stability");
        addToggle("Aviso de temperatura", "thermal_notice");
        addButton("ABRIR AJUSTES DE PANTALLA", v -> openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        addButton("ABRIR AJUSTES DE BATERÍA", v -> openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS));

        section("FPS Y PANTALLA");
        addCard("Frecuencia de actualización",
                "La frecuencia disponible depende de la pantalla, del fabricante, de la temperatura y de los límites del juego. SENMAX no puede imponer 120 FPS si el dispositivo o Free Fire no lo permiten.");
        addButton("CONSULTAR FRECUENCIA ACTUAL", v -> showRefreshRate());
        addButton("ABRIR AJUSTES DE PANTALLA", v -> openSettings(Settings.ACTION_DISPLAY_SETTINGS));

        section("SENSIBILIDAD — PERFIL PERSONAL");
        addCard("Control de sensibilidad",
                "Este control guarda una nota personal para que recuerdes tu perfil. No cambia la sensibilidad dentro de Free Fire ni garantiza más precisión.");
        SeekBar seek = new SeekBar(this);
        seek.setMax(100);
        int saved = prefs.getInt("sensitivity_note", 50);
        seek.setProgress(saved);
        sensitivityValue = text("Perfil guardado: " + saved + "/100", 14, WHITE, true);
        content.addView(sensitivityValue);
        content.addView(seek);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) {
                sensitivityValue.setText("Perfil guardado: " + p + "/100");
                if (user) prefs.edit().putInt("sensitivity_note", p).apply();
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {
                Toast.makeText(MainActivity.this, "OPCIÓN ACTIVADA: perfil guardado", Toast.LENGTH_SHORT).show();
            }
        });

        section("INFORMACIÓN");
        addCard("SENMAX v1.0",
                "Aplicación auxiliar para abrir tus juegos, consultar datos básicos del dispositivo y guardar preferencias. No altera el juego, no inyecta código y no desbloquea funciones restringidas.");
        TextView credit = text("TODO FUE CREADO POR MANUXIT", 13, RED, true);
        credit.setGravity(Gravity.CENTER);
        content.addView(credit);
    }

    private void launchGame(String packageName, String gameName) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launch == null) {
            new AlertDialog.Builder(this)
                .setTitle(gameName + " no encontrado")
                .setMessage("Instala el juego desde la tienda oficial y vuelve a intentarlo. La disponibilidad del paquete puede variar según la región.")
                .setPositiveButton("ENTENDIDO", null).show();
            return;
        }
        Toast.makeText(this, "BIENVENIDO A NUESTRO SISTEMA — " + gameName, Toast.LENGTH_LONG).show();
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(launch);
    }

    private void refreshDeviceInfo() {
        String model = Build.MANUFACTURER + " " + Build.MODEL;
        String android = "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
        float hz = getWindowManager().getDefaultDisplay().getRefreshRate();
        deviceInfo.setText("Dispositivo: " + model + "\nSistema: " + android
                + String.format(Locale.US, "\nFrecuencia informada: %.0f Hz", hz));
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        String status = "Estado térmico: no disponible";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && pm != null) {
            int t = pm.getCurrentThermalStatus();
            String[] names = {"Normal", "Ligero", "Moderado", "Severo", "Crítico", "Emergencia", "Apagado"};
            if (t >= 0 && t < names.length) status = "Estado térmico: " + names[t];
        }
        thermalInfo.setText(status + "\nNota: el estado térmico es orientativo y puede variar.");
    }

    private void showRefreshRate() {
        float hz = getWindowManager().getDefaultDisplay().getRefreshRate();
        String msg = String.format(Locale.US,
                "Frecuencia de actualización informada: %.0f Hz.\nEsto no equivale necesariamente a los FPS del juego. El juego y el dispositivo deciden el límite real.",
                hz);
        new AlertDialog.Builder(this).setTitle("Pantalla y FPS")
                .setMessage(msg).setPositiveButton("OK", null).show();
    }

    private void openSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch (Exception e) {
            Toast.makeText(this, "Este ajuste no está disponible en este dispositivo.", Toast.LENGTH_SHORT).show();
        }
    }

    private void addToggle(String label, String key) {
        Button b = button("");
        boolean enabled = prefs.getBoolean(key, false);
        updateToggleText(b, label, enabled);
        b.setOnClickListener(v -> {
            boolean next = !prefs.getBoolean(key, false);
            prefs.edit().putBoolean(key, next).apply();
            updateToggleText(b, label, next);
            Toast.makeText(this, next ? "OPCIÓN ACTIVADA" : "OPCIÓN DESACTIVADA",
                    Toast.LENGTH_SHORT).show();
        });
        content.addView(b, matchWrap());
    }

    private void updateToggleText(Button b, String label, boolean enabled) {
        b.setText((enabled ? "● ACTIVADO  " : "○ DESACTIVADO  ") + label);
    }

    private void section(String title) {
        addSpace(18);
        TextView t = text(title, 14, RED, true);
        content.addView(t);
        View line = new View(this);
        line.setBackgroundColor(Color.rgb(105, 31, 43));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(1));
        lp.topMargin = dp(5); lp.bottomMargin = dp(8);
        content.addView(line, lp);
    }

    private void addCard(String title, String body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackgroundColor(PANEL);
        TextView h = text(title, 16, WHITE, true);
        TextView p = text(body, 13, Color.LTGRAY, false);
        card.addView(h); card.addView(p);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(8);
        content.addView(card, lp);
    }

    private void addCardView(TextView view) {
        view.setPadding(dp(14), dp(12), dp(14), dp(12));
        view.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(8);
        content.addView(view, lp);
    }

    private void addButton(String label, View.OnClickListener listener) {
        Button b = button(label);
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(7);
        content.addView(b, lp);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(WHITE);
        b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(91, 24, 38)));
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    private void addSpace(int h) {
        View v = new View(this);
        content.addView(v, new LinearLayout.LayoutParams(1, dp(h)));
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
