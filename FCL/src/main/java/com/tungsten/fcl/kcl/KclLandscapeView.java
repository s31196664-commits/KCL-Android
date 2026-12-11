package com.tungsten.fcl.kcl;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/** Original KCL background: a small voxel island in a frosted night scene. */
public final class KclLandscapeView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF(0, 0, 560, 300);
    private final Path mask = new Path();
    private final Path polygon = new Path();
    private final LinearGradient sky = new LinearGradient(40, 5, 450, 300,
            new int[] {0xFF12303C, 0xFF26646C, 0xFF0C2636},
            new float[] {0f, .62f, 1f}, Shader.TileMode.CLAMP);
    private final LinearGradient tint = new LinearGradient(0, 0, 410, 0,
            new int[] {0xCC091E28, 0x00102D36}, null, Shader.TileMode.CLAMP);
    private final int[] grass = {0xFF80A785, 0xFF9BB787, 0xFFACC799, 0xFF749E83};
    private final int[][] island = {{0,1,1,0,-1},{1,2,3,2,0},{1,2,3,2,1},{0,1,2,1,1},{-1,0,1,0,-1}};

    public KclLandscapeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mask.addRoundRect(bounds, 24, 24, Path.Direction.CW);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        float sx = getWidth() / 560f, sy = getHeight() / 300f;
        if (sx <= 0 || sy <= 0) return;
        c.save();
        c.scale(sx, sy);
        c.clipPath(mask);
        paint.setShader(sky);
        c.drawRect(bounds, paint);
        paint.setShader(null);
        paint.setColor(0xB7DDECB1);
        c.drawCircle(456, 67, 34, paint);
        paint.setColor(0xE0DAE8B8);
        c.drawCircle(456, 67, 28, paint);
        face(c, 0xFF497477, 0,172, 105,113, 164,144, 244,95, 333,157, 412,104, 502,146, 560,120, 560,300, 0,300);
        face(c, 0xFF2F5660, 0,203, 79,168, 165,195, 245,147, 322,180, 403,140, 473,171, 560,138, 560,300, 0,300);
        face(c, 0xFF234653, 0,239, 86,229, 161,243, 238,204, 311,225, 388,191, 473,210, 560,182, 560,300, 0,300);
        paint.setColor(0x50699D96);
        for (int y = 208; y < 295; y += 12) {
            int shift = (y * 11) % 33;
            c.drawRect(275 + shift, y, 500 - shift, y + .7f, paint);
        }
        paint.setColor(0x8BD6EAD1);
        for (int i = 0; i < 12; i++) {
            float x = 279 + 21 * i;
            float y = 23 + (19 * i % 110);
            if (Math.abs(x - 456) > 42 || Math.abs(y - 67) > 40) {
                c.drawRect(x, y, x + 2, y + 2, paint);
            }
        }
        paint.setColor(0x4810232F);
        c.drawOval(309, 218, 501, 257, paint);
        for (int depth = 0; depth <= 8; depth++) {
            for (int z = 0; z < 5; z++) {
                int x = depth - z;
                if (x < 0 || x > 4 || island[z][x] < 0) continue;
                float yy = island[z][x] * 12;
                cube(c, x, z, x + 1, z + 1, yy, yy - 24, grass[(x + 3 * z) % grass.length], 0xFF56776D, 0xFF3D625D);
                if ((x == 2 && z == 1) || (x == 4 && z == 2) || (x == 1 && z == 3)) {
                    cube(c, x + .43f, z + .43f, x + .57f, z + .57f, yy + 25, yy, 0xFF8B966C, 0xFF687B62, 0xFF516859);
                    cube(c, x + .12f, z + .12f, x + .88f, z + .88f, yy + 31, yy + 19, 0xFFA9C79C, 0xFF78A282, 0xFF447668);
                    cube(c, x + .29f, z + .29f, x + .71f, z + .71f, yy + 43, yy + 31, 0xFFC4D6A1, 0xFF8BAD89, 0xFF5C8C73);
                }
            }
        }
        paint.setShader(tint);
        c.drawRect(bounds, paint);
        paint.setShader(null);
        paint.setColor(0x8896D4CE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f);
        c.drawRoundRect(new RectF(1, 1, 559, 299), 24, 24, paint);
        paint.setStyle(Paint.Style.FILL);
        c.restore();
    }

    private void cube(Canvas c, float x, float z, float x2, float z2, float t, float b,
                      int top, int left, int right) {
        face(c, left, ix(x,z2), iy(x,z2,t), ix(x2,z2), iy(x2,z2,t), ix(x2,z2), iy(x2,z2,b), ix(x,z2), iy(x,z2,b));
        face(c, right, ix(x2,z), iy(x2,z,t), ix(x2,z2), iy(x2,z2,t), ix(x2,z2), iy(x2,z2,b), ix(x2,z), iy(x2,z,b));
        face(c, top, ix(x,z), iy(x,z,t), ix(x2,z), iy(x2,z,t), ix(x2,z2), iy(x2,z2,t), ix(x,z2), iy(x,z2,t));
    }

    private static float ix(float x, float z) { return 416 + (x - z) * 20; }
    private static float iy(float x, float z, float y) { return 158 + (x + z) * 8.2f - y; }

    private void face(Canvas c, int color, float... xy) {
        polygon.reset();
        polygon.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) polygon.lineTo(xy[i], xy[i + 1]);
        polygon.close();
        paint.setColor(color);
        c.drawPath(polygon, paint);
    }
}
