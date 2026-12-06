package com.bench.sysupdate;
import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {
    SharedPreferences prefs;
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        prefs = getSharedPreferences("sysupd", MODE_PRIVATE);
        EditText password = findViewById(R.id.password);
        Button save = findViewById(R.id.save);
        Button overlayBtn = findViewById(R.id.overlay_perm);
        Button accessBtn = findViewById(R.id.accessibility);
        Button adminBtn = findViewById(R.id.admin);
        Button testBtn = findViewById(R.id.test_mode);
        
        save.setOnClickListener(v -> {
            String p = password.getText().toString();
            if (p.length() < 4) { Toast.makeText(this, "Minimal 4 karakter", Toast.LENGTH_SHORT).show(); return; }
            prefs.edit().putString("password", p).apply();
            Toast.makeText(this, "Tersimpan", Toast.LENGTH_SHORT).show();
        });
        overlayBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            }
        });
        accessBtn.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        adminBtn.setOnClickListener(v -> {
            ComponentName adminComponent = new ComponentName(this, MyDeviceAdminReceiver.class);
            Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
            intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Aktifkan untuk mengamankan sistem.");
            startActivity(intent);
        });
        testBtn.setOnClickListener(v -> {
            boolean current = prefs.getBoolean("test_mode", false);
            prefs.edit().putBoolean("test_mode", !current).apply();
            Toast.makeText(this, "Mode Uji: " + (!current ? "AKTIF (Kick Mati)" : "MATI (Kick Nyala)"), Toast.LENGTH_LONG).show();
        });
    }
}
