package com.maxi.lockscreen;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private String eingegebenePin = "";
    private final String RICHTIGE_PIN = "2482011";
    private TextView pinAnzeige;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Bitte 'Über anderen Apps einblenden' erlauben!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } else {
            Intent serviceIntent = new Intent(this, LockService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }
        }

        LinearLayout hauptLayout = new LinearLayout(this);
        hauptLayout.setOrientation(LinearLayout.VERTICAL);
        hauptLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        hauptLayout.setBackground(new AlpenHintergrund());
        hauptLayout.setPadding(40, 110, 40, 60);

        TextClock uhr = new TextClock(this);
        uhr.setFormat24Hour("HH:mm");
        uhr.setTextSize(82);
        uhr.setTextColor(Color.WHITE);
        uhr.setTypeface(Typeface.create("sans-serif-light", Typeface.BOLD));
        uhr.setShadowLayer(12f, 0f, 4f, Color.parseColor("#AA000000"));
        uhr.setGravity(Gravity.CENTER);
        hauptLayout.addView(uhr);

        TextClock datum = new TextClock(this);
        datum.setFormat24Hour("EEEE, dd. MMMM");
        datum.setTextSize(20);
        datum.setTextColor(Color.parseColor("#F0F6FC"));
        datum.setShadowLayer(8f, 0f, 2f, Color.parseColor("#AA000000"));
        datum.setGravity(Gravity.CENTER);
        datum.setPadding(0, 0, 0, 70);
        hauptLayout.addView(datum);

        pinAnzeige = new TextView(this);
        pinAnzeige.setText("PIN eingeben");
        pinAnzeige.setTextSize(24);
        pinAnzeige.setTextColor(Color.WHITE);
        pinAnzeige.setShadowLayer(8f, 0f, 2f, Color.BLACK);
        pinAnzeige.setGravity(Gravity.CENTER);
        pinAnzeige.setPadding(0, 20, 0, 40);
        hauptLayout.addView(pinAnzeige);

        GridLayout tastenfeld = new GridLayout(this);
        tastenfeld.setColumnCount(3);
        tastenfeld.setRowCount(4);

        GradientDrawable tastenDesign = new GradientDrawable();
        tastenDesign.setShape(GradientDrawable.OVAL);
        tastenDesign.setColor(Color.parseColor("#55000000"));
        tastenDesign.setStroke(2, Color.parseColor("#66FFFFFF"));

        String[] tasten = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "⌫"};
        for (String t : tasten) {
            Button btn = new Button(this);
            btn.setText(t);
            btn.setTextSize(26);
            btn.setTextColor(Color.WHITE);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 190;
            params.height = 190;
            params.setMargins(22, 16, 22, 16);
            btn.setLayoutParams(params);

            if (t.isEmpty()) {
                btn.setVisibility(Button.INVISIBLE);
            } else {
                btn.setBackground(tastenDesign);
                btn.setOnClickListener(v -> tasteGedrueckt(t));
            }
            tastenfeld.addView(btn);
        }

        hauptLayout.addView(tastenfeld);
        setContentView(hauptLayout);
    }

    private void tasteGedrueckt(String taste) {
        if (taste.equals("⌫")) {
            if (eingegebenePin.length() > 0) {
                eingegebenePin = eingegebenePin.substring(0, eingegebenePin.length() - 1);
                pinAnzeige.setText(eingegebenePin.isEmpty() ? "PIN eingeben" : eingegebenePin.replaceAll(".", "● "));
            }
        } else {
            eingegebenePin += taste;
            pinAnzeige.setText(eingegebenePin.replaceAll(".", "● "));

            if (eingegebenePin.length() == RICHTIGE_PIN.length()) {
                if (eingegebenePin.equals(RICHTIGE_PIN)) {
                    finish();
                } else {
                    eingegebenePin = "";
                    pinAnzeige.setText("Falsche PIN!");
                }
            }
        }
    }

    @Override
    public void onBackPressed() {
    }

    private static class AlpenHintergrund extends Drawable {
        @Override
        public void draw(Canvas canvas) {
            int w = getBounds().width();
            int h = getBounds().height();
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

            p.setShader(new LinearGradient(0, 0, 0, h * 0.65f,
                    Color.parseColor("#0F2027"),
                    Color.parseColor("#4A779D"),
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, p);
            p.setShader(null);

            Path bergeHinten = new Path();
            bergeHinten.moveTo(0, h * 0.55f);
            bergeHinten.lineTo(w * 0.22f, h * 0.34f);
            bergeHinten.lineTo(w * 0.45f, h * 0.48f);
            bergeHinten.lineTo(w * 0.72f, h * 0.30f);
            bergeHinten.lineTo(w, h * 0.46f);
            bergeHinten.lineTo(w, h);
            bergeHinten.lineTo(0, h);
            bergeHinten.close();
            p.setColor(Color.parseColor("#2C4A63"));
            canvas.drawPath(bergeHinten, p);

            Path schneeHinten = new Path();
            schneeHinten.moveTo(w * 0.22f, h * 0.34f);
            schneeHinten.lineTo(w * 0.14f, h * 0.42f);
            schneeHinten.lineTo(w * 0.21f, h * 0.40f);
            schneeHinten.lineTo(w * 0.29f, h * 0.41f);
            schneeHinten.close();

            schneeHinten.moveTo(w * 0.72f, h * 0.30f);
            schneeHinten.lineTo(w * 0.61f, h * 0.40f);
            schneeHinten.lineTo(w * 0.71f, h * 0.38f);
            schneeHinten.lineTo(w * 0.81f, h * 0.39f);
            schneeHinten.close();
            p.setColor(Color.parseColor("#DCE8F2"));
            canvas.drawPath(schneeHinten, p);

            Path bergeVorne = new Path();
            bergeVorne.moveTo(0, h * 0.48f);
            bergeVorne.lineTo(w * 0.38f, h * 0.42f);
            bergeVorne.lineTo(w * 0.62f, h * 0.54f);
            bergeVorne.lineTo(w * 0.88f, h * 0.40f);
            bergeVorne.lineTo(w, h * 0.49f);
            bergeVorne.lineTo(w, h);
            bergeVorne.lineTo(0, h);
            bergeVorne.close();
            p.setColor(Color.parseColor("#13222E"));
            canvas.drawPath(bergeVorne, p);

            p.setShader(new LinearGradient(0, h * 0.45f, 0, h,
                    Color.parseColor("#22000000"),
                    Color.parseColor("#BB000000"),
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0, h * 0.45f, w, h, p);
        }

        @Override
        public void setAlpha(int alpha) {}
        @Override
        public void setColorFilter(ColorFilter colorFilter) {}
        @Override
        public int getOpacity() { return PixelFormat.OPAQUE; }
    }
}
