package com.mujahid.guardian;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;

public final class OverlayNotifier {
    private static final long OVERLAY_DURATION_MS = 4_200;

    private OverlayNotifier() {
    }

    public static void show(Context context, String text) {
        if (!Settings.canDrawOverlays(context)) {
            return;
        }

        WindowManager windowManager =
                (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        if (windowManager == null) {
            return;
        }

        TextView card = new TextView(context);
        card.setText(text);
        card.setTextColor(Color.rgb(235, 253, 248));
        card.setTextSize(21);
        card.setPadding(42, 32, 42, 32);
        card.setGravity(Gravity.CENTER);
        card.setBackground(new GlassDrawable());

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = 90;

        windowManager.addView(card, params);
        card.postDelayed(() -> {
            try {
                windowManager.removeView(card);
            } catch (IllegalArgumentException ignored) {
                // The view may already be gone if Android tears down the overlay window.
            }
        }, OVERLAY_DURATION_MS);
    }

    private static final class GlassDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            RectF card = new RectF(bounds.left + 22, bounds.top, bounds.right - 22, bounds.bottom);

            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(
                    0,
                    0,
                    bounds.width(),
                    bounds.height(),
                    0xCCFFFFFF,
                    0x5538BDF8,
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRoundRect(card, 34, 34, paint);

            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(0x88FFFFFF);
            canvas.drawRoundRect(card, 34, 34, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
