package com.teamfamily.vpnfloat;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

public class FloatingVpnService extends Service {
    private WindowManager windowManager;
    private Button floatBtn;
    private WindowManager.LayoutParams params;
    private boolean vpnCut = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        floatBtn = new Button(this);
        floatBtn.setText("CORTAR");
        floatBtn.setTextColor(Color.WHITE);
        floatBtn.setTextSize(12f);
        styleButton(false);

        int layoutType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                210,
                210,
                layoutType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 60;
        params.y = 350;

        floatBtn.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - initialTouchX);
                        int dy = (int) (event.getRawY() - initialTouchY);
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {
                            moved = true;
                        }
                        params.x = initialX + dx;
                        params.y = initialY + dy;
                        windowManager.updateViewLayout(floatBtn, params);
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            toggleVpnState();
                        }
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(floatBtn, params);
    }

    private void toggleVpnState() {
        Intent i = new Intent(this, LocalVpnService.class);
        if (!vpnCut) {
            i.setAction(LocalVpnService.ACTION_START);
            startService(i);
            vpnCut = true;
            floatBtn.setText("VOLVER");
            styleButton(true);
        } else {
            i.setAction(LocalVpnService.ACTION_STOP);
            startService(i);
            vpnCut = false;
            floatBtn.setText("CORTAR");
            styleButton(false);
        }
    }

    private void styleButton(boolean activeCut) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(activeCut ? Color.parseColor("#D32F2F") : Color.parseColor("#00ACC1"));
        bg.setStroke(4, Color.WHITE);
        floatBtn.setBackground(bg);
    }

    @Override
    public void onDestroy() {
        if (floatBtn != null && windowManager != null) {
            windowManager.removeView(floatBtn);
        }
        Intent stopIntent = new Intent(this, LocalVpnService.class);
        stopIntent.setAction(LocalVpnService.ACTION_STOP);
        startService(stopIntent);
        super.onDestroy();
    }
}
