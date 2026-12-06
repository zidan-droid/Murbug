package com.bench.sysupdate;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Build;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;

public class LockOverlay {
    private Context ctx;
    private WindowManager wm;
    private View view;
    private SharedPreferences prefs;
    private boolean shown = false;
    public LockOverlay(Context c) {
        this.ctx = c;
        this.wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
        this.prefs = c.getSharedPreferences("sysupd", Context.MODE_PRIVATE);
    }
    public void show() {
        if (shown) return;
        shown = true;
        view = LayoutInflater.from(ctx).inflate(R.layout.overlay_lock, null);
        int type = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, type, WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.CENTER;
        EditText pw = view.findViewById(R.id.overlay_password);
        Button unlock = view.findViewById(R.id.overlay_unlock);
        unlock.setOnClickListener(v -> {
            String expected = prefs.getString("password", "");
            String got = pw.getText().toString();
            if (got.equals(expected)) { hide(); }
            else {
                pw.setText("");
                pw.setError("Password salah");
                TranslateAnimation a = new TranslateAnimation(0, 24, 0, 0);
                a.setDuration(50); a.setRepeatCount(6); a.setRepeatMode(Animation.REVERSE);
                pw.startAnimation(a);
            }
        });
        try { wm.addView(view, lp); } catch (Exception e) { shown = false; }
    }
    public void hide() {
        if (!shown) return;
        shown = false;
        try { if (view != null) wm.removeView(view); } catch (Exception ignored) {}
        view = null;
    }
}
