package com.teamfamily.vpnfloat;

import android.content.Intent;
import android.net.Uri;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final int REQ_OVERLAY = 201;
    private static final int REQ_VPN = 202;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 100, 40, 40);

        Button btnStart = new Button(this);
        btnStart.setText("PEDIR PERMISOS Y MOSTRAR BOTÓN");
        btnStart.setOnClickListener(v -> requestPermissionsAndLaunch());

        Button btnHide = new Button(this);
        btnHide.setText("OCULTAR BOTÓN FLOTANTE");
        btnHide.setOnClickListener(v -> stopService(new Intent(this, FloatingVpnService.class)));

        layout.addView(btnStart);
        layout.addView(btnHide);
        setContentView(layout);
    }

    private void requestPermissionsAndLaunch() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQ_OVERLAY);
            return;
        }
        requestVpnPermission();
    }

    private void requestVpnPermission() {
        Intent vpnIntent = VpnService.prepare(this);
        if (vpnIntent != null) {
            startActivityForResult(vpnIntent, REQ_VPN);
        } else {
            startFloatingService();
        }
    }

    private void startFloatingService() {
        startService(new Intent(this, FloatingVpnService.class));
        Toast.makeText(this, "Botón flotante activo", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OVERLAY) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
                requestVpnPermission();
            } else {
                Toast.makeText(this, "Falta permiso de mostrar sobre otras apps", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQ_VPN) {
            if (resultCode == RESULT_OK) {
                startFloatingService();
            } else {
                Toast.makeText(this, "Falta permiso de VPN", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
