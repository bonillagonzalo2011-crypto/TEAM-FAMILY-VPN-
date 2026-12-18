package com.teamfamily.vpnfloat;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;
import java.io.IOException;

public class LocalVpnService extends VpnService {
    public static final String ACTION_START = "com.teamfamily.vpnfloat.START";
    public static final String ACTION_STOP = "com.teamfamily.vpnfloat.STOP";

    private ParcelFileDescriptor vpnInterface;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            closeTunnel();
            stopSelf();
            return START_NOT_STICKY;
        }
        openTunnel();
        return START_STICKY;
    }

    private void openTunnel() {
        if (vpnInterface != null) return;
        Builder builder = new Builder();
        builder.setSession("TeamFamilyTunnel")
               .setMtu(1280)
               .addAddress("10.0.0.2", 32)
               .addRoute("0.0.0.0", 0);
        vpnInterface = builder.establish();
    }

    private void closeTunnel() {
        if (vpnInterface != null) {
            try {
                vpnInterface.close();
            } catch (IOException ignored) {}
            vpnInterface = null;
        }
    }

    @Override
    public void onDestroy() {
        closeTunnel();
        super.onDestroy();
    }
}
