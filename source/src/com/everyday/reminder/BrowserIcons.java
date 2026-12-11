package com.everyday.reminder;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.content.pm.ResolveInfo;

/** Produces a browser icon with a uniform rounded square shape and outline, so every browser looks the same in the submenu. */
final class BrowserIcons {
    private static final float ICON_SIZE_DP = 28.0f;
    private static final float CORNER_DP = 5.0f;
    private static final float OUTLINE_DP = 0.5f;

    private BrowserIcons() {
    }

    static Drawable normalized(Context context, ResolveInfo resolveInfo, PackageManager packageManager) {
        float density = context.getResources().getDisplayMetrics().density;
        int size = Px.of(ICON_SIZE_DP, density);
        float corner = CORNER_DP * density;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Path clip = new Path();
        clip.addRoundRect(new RectF(0.0f, 0.0f, size, size), corner, corner, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        Drawable icon = resolveInfo.loadIcon(packageManager);
        icon.setBounds(0, 0, size, size);
        icon.draw(canvas);
        canvas.restore();
        drawOutline(canvas, size, corner, density);
        return new BitmapDrawable(context.getResources(), bitmap);
    }

    private static void drawOutline(Canvas canvas, int size, float corner, float density) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(density * OUTLINE_DP);
        paint.setColor(Palette.STROKE_LIGHT);
        float inset = paint.getStrokeWidth() / 2.0f;
        canvas.drawRoundRect(new RectF(inset, inset, size - inset, size - inset), corner, corner, paint);
    }
}
