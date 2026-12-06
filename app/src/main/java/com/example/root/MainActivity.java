package com.example.root;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.*;

public class MainActivity extends Activity {

    // ====== СВОИ ЗНАЧЕНИЯ ======
    private static final String TITLE = "VTKernel";
    private static final String PKG_TT = "com.rekoo.pubgm";
    private static final String PKG_GG = "com.tencent.ig";
    // ===========================

    private SharedPreferences prefs;
    private Button btn;
    private boolean selectedTT = true;
    private View pill;
    private TextView tvTT, tvGG;
    private float density;

    private int dp(int v) {
        return (int) (v * density + 0.5f);
    }

    // ---------- Анимированный фон ----------
    static class GradientView extends View {
        private final Paint paint = new Paint();
        private final Matrix matrix = new Matrix();
        private LinearGradient shader;
        private float period;
        private final long startTime = SystemClock.uptimeMillis();

        public GradientView(Context c) {
            super(c);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            period = h * 0.8f;
            shader = new LinearGradient(0, 0, 0, -period,
                    new int[]{0xFFFF2E6E, 0xFFB3123F, 0xFF000000},
                    null, Shader.TileMode.MIRROR);
            paint.setShader(shader);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (shader == null) return;
            float t = (SystemClock.uptimeMillis() - startTime) / 9000f; // скорость
            float shift = -((t * 2f * period) % (2f * period));
            matrix.setTranslate(0, getHeight() + shift);
            shader.setLocalMatrix(matrix);
            canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
            postInvalidateOnAnimation();
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (getActionBar() != null) getActionBar().hide();

        density = getResources().getDisplayMetrics().density;
        prefs = getSharedPreferences("app", MODE_PRIVATE);

        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.BLACK);
            getWindow().getDecorView().setSystemUiVisibility(
				View.SYSTEM_UI_FLAG_LAYOUT_STABLE
				| View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }

        FrameLayout frame = new FrameLayout(this);
        frame.addView(new GradientView(this), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));

        // Заголовок
        TextView title = new TextView(this);
        title.setText(TITLE);
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setShadowLayer(dp(8), 0, 0, 0xAAFF2E6E);

        // Кнопка (бело-розовая, скруглённая)
        btn = new Button(this);
        btn.setText("Launch");
        btn.setAllCaps(false);
        btn.setTextSize(20);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(0xFFB3123F);

        GradientDrawable normal = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFFFFFFF, 0xFFFFC9DC});
        normal.setCornerRadius(dp(30));
        GradientDrawable pressed = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFFFE3EC, 0xFFFFA8C5});
        pressed.setCornerRadius(dp(30));
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[]{android.R.attr.state_pressed}, pressed);
        sl.addState(new int[]{}, normal);
        btn.setBackgroundDrawable(sl);

        LinearLayout.LayoutParams btnLp =
                new LinearLayout.LayoutParams(dp(260), dp(60));
        btnLp.topMargin = dp(28);
        btnLp.bottomMargin = dp(28);

        // ---------- Liquid glass переключатель ----------
        FrameLayout glass = new FrameLayout(this);
        GradientDrawable glassBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x55FFFFFF, 0x18FFFFFF});
        glassBg.setCornerRadius(dp(26));
        glassBg.setStroke(dp(1), 0x88FFFFFF);
        glass.setBackgroundDrawable(glassBg);

        // Двигающаяся "стеклянная" капсула
        pill = new View(this);
        GradientDrawable pillBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xAAFFFFFF, 0x44FFFFFF});
        pillBg.setCornerRadius(dp(22));
        pillBg.setStroke(dp(1), 0xDDFFFFFF);
        pill.setBackgroundDrawable(pillBg);
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(dp(108), dp(44));
        pillLp.leftMargin = dp(4);
        pillLp.topMargin = dp(4);
        glass.addView(pill, pillLp);

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.HORIZONTAL);
        tvTT = makeLabel("TW");
        tvGG = makeLabel("GL");
        labels.addView(tvTT, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        labels.addView(tvGG, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        glass.addView(labels, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        tvTT.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                select(true);
            }
        });
        tvGG.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                select(false);
            }
        });
        updateLabels();

        root.addView(title);
        root.addView(btn, btnLp);
        root.addView(glass, new LinearLayout.LayoutParams(dp(224), dp(52)));

        frame.addView(root, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(frame);

        btn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                start();
            }
        });

        if (!prefs.contains("launched_before")) {
            new AlertDialog.Builder(this)
                .setTitle("Запускали ли вы раньше его?")
                .setCancelable(false)
                .setPositiveButton("Да", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        prefs.edit().putBoolean("launched_before", true).commit();
                    }
                })
                .setNegativeButton("Нет", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        prefs.edit().putBoolean("launched_before", false).commit();
                    }
                })
                .show();
        }
    }

    private TextView makeLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(18);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private void select(boolean tt) {
        selectedTT = tt;
        pill.animate().translationX(tt ? 0 : dp(108)).setDuration(250).start();
        updateLabels();
    }

    private void updateLabels() {
        tvTT.setTextColor(selectedTT ? Color.WHITE : 0xAAFFFFFF);
        tvGG.setTextColor(selectedTT ? 0xAAFFFFFF : Color.WHITE);
    }

    private void start() {
        final boolean before = prefs.getBoolean("launched_before", false);
        final String pkg = selectedTT ? PKG_TT : PKG_GG;

        btn.setEnabled(false);
        new Thread(new Runnable() {
            public void run() {
                try {
                    RootScriptRunner.run(getApplicationContext(), "script.sh", before,
                        new RootScriptRunner.LogCallback() {
                            public void onLine(String line) {
                                Log.d("ROOT", line);
                            }
                        });
                    runOnUiThread(new Runnable() {
                        public void run() {
                            launchApp(pkg);
                        }
                    });
                } catch (final Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        public void run() {
                            Toast.makeText(MainActivity.this,
                                "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                } finally {
                    runOnUiThread(new Runnable() {
                        public void run() {
                            btn.setEnabled(true);
                        }
                    });
                }
            }
        }).start();
    }

    private void launchApp(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i != null) {
            startActivity(i);
        } else {
            Toast.makeText(this, "Не установлено: " + pkg, Toast.LENGTH_LONG).show();
        }
    }
}
