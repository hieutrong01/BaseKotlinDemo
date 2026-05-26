package com.example.kotlindemo.widget.blurview;

import static java.lang.Math.min;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.util.Log;

import androidx.annotation.NonNull;

/**
 * Blur using RenderScript, processed on GPU when device drivers support it.
 * Requires API 17+
 *
 * @deprecated because RenderScript is deprecated and its hardware acceleration is not guaranteed.
 * On API 31+ an alternative hardware accelerated blur implementation is automatically used.
 */
@Deprecated
public class RenderScriptBlur implements BlurAlgorithm {
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private RenderScript renderScript;
    private ScriptIntrinsicBlur blurScript;
    private Allocation outAllocation;

    private int lastBitmapWidth = -1;
    private int lastBitmapHeight = -1;
    private boolean isFallback = false;

    /**
     * @param context Context to create the {@link RenderScript}
     */
    public RenderScriptBlur(@NonNull Context context) {
        isFallback = true;
        renderScript = null;
        blurScript = null;
    }

    private boolean canReuseAllocation(@NonNull Bitmap bitmap) {
        return bitmap.getHeight() == lastBitmapHeight && bitmap.getWidth() == lastBitmapWidth;
    }

    /**
     * @param bitmap     bitmap to blur
     * @param blurRadius blur radius (1..25)
     * @return blurred bitmap
     */
    @Override
    public Bitmap blur(@NonNull Bitmap bitmap, float blurRadius) {
        if (isFallback) {
            return stackBlur(bitmap, (int) blurRadius);
        }
        try {
            //Allocation will use the same backing array of pixels as bitmap if created with USAGE_SHARED flag
            Allocation inAllocation = Allocation.createFromBitmap(renderScript, bitmap);

            if (!canReuseAllocation(bitmap)) {
                if (outAllocation != null) {
                    outAllocation.destroy();
                }
                outAllocation = Allocation.createTyped(renderScript, inAllocation.getType());
                lastBitmapWidth = bitmap.getWidth();
                lastBitmapHeight = bitmap.getHeight();
            }

            blurScript.setRadius(min(blurRadius, 25f));
            blurScript.setInput(inAllocation);
            //do not use inAllocation in forEach. it will cause visual artifacts on blurred Bitmap
            blurScript.forEach(outAllocation);
            outAllocation.copyTo(bitmap);

            inAllocation.destroy();
        } catch (Exception e) {
            // Can potentially crash because RenderScript context was released by someone else via RenderScript.releaseAllContexts()
            // Some Glide transformations can cause this.
            Log.e("BlurView", "RenderScript blur failed. Falling back to StackBlur for this frame", e);
            return stackBlur(bitmap, (int) blurRadius);
        }
        return bitmap;
    }

    private Bitmap stackBlur(Bitmap sentBitmap, int radius) {
        Bitmap bitmap = sentBitmap;
        if (radius < 1) {
            return bitmap;
        }

        int w = bitmap.getWidth();
        int h = bitmap.getHeight();

        int[] pix = new int[w * h];
        bitmap.getPixels(pix, 0, w, 0, 0, w, h);

        int wm = w - 1;
        int hm = h - 1;
        int wh = w * h;
        int div = radius + radius + 1;

        int r[] = new int[wh];
        int g[] = new int[wh];
        int b[] = new int[wh];
        int rsum, gsum, bsum, x, y, i, p, yp, yi, yw;
        int vmin[] = new int[Math.max(w, h)];

        int divsum = (div + 1) >> 1;
        divsum *= divsum;
        int tempoutsum[] = new int[256 * divsum];
        for (i = 0; i < 256 * divsum; i++) {
            tempoutsum[i] = (i / divsum);
        }

        yw = yi = 0;

        int[][] stack = new int[div][3];
        int stackpointer;
        int stackstart;
        int[] sir;
        int rscale, gscale, bscale;
        int rsumout, gsumout, bsumout;
        int rsumin, gsumin, bsumin;

        for (y = 0; y < h; y++) {
            rsum = gsum = bsum = rsumout = gsumout = bsumout = rsumin = gsumin = bsumin = 0;
            for (i = -radius; i <= radius; i++) {
                p = pix[yi + Math.min(wm, Math.max(i, 0))];
                sir = stack[i + radius];
                sir[0] = (p & 0xff0000) >> 16;
                sir[1] = (p & 0x00ff00) >> 8;
                sir[2] = (p & 0x0000ff);
                rscale = radius + 1 - Math.abs(i);
                rsum += sir[0] * rscale;
                gsum += sir[1] * rscale;
                bsum += sir[2] * rscale;
                if (i > 0) {
                    rsumin += sir[0];
                    gsumin += sir[1];
                    bsumin += sir[2];
                } else {
                    rsumout += sir[0];
                    gsumout += sir[1];
                    bsumout += sir[2];
                }
            }
            stackpointer = radius;

            for (x = 0; x < w; x++) {

                r[yi] = tempoutsum[rsum];
                g[yi] = tempoutsum[gsum];
                b[yi] = tempoutsum[bsum];

                rsum -= rsumout;
                gsum -= gsumout;
                bsum -= bsumout;

                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];

                rsumout -= sir[0];
                gsumout -= sir[1];
                bsumout -= sir[2];

                if (y == 0) {
                    vmin[x] = Math.min(x + radius + 1, wm);
                }
                p = pix[yw + vmin[x]];

                sir[0] = (p & 0xff0000) >> 16;
                sir[1] = (p & 0x00ff00) >> 8;
                sir[2] = (p & 0x0000ff);

                rsumin += sir[0];
                gsumin += sir[1];
                bsumin += sir[2];

                rsum += rsumin;
                gsum += gsumin;
                bsum += bsumin;

                stackpointer = (stackpointer + 1) % div;
                sir = stack[(stackpointer) % div];

                rsumout += sir[0];
                gsumout += sir[1];
                bsumout += sir[2];

                rsumin -= sir[0];
                gsumin -= sir[1];
                bsumin -= sir[2];

                yi++;
            }
            yw += w;
        }
        for (x = 0; x < w; x++) {
            rsum = gsum = bsum = rsumout = gsumout = bsumout = rsumin = gsumin = bsumin = 0;
            yp = -radius * w;
            for (i = -radius; i <= radius; i++) {
                yi = Math.max(0, yp) + x;

                sir = stack[i + radius];

                sir[0] = r[yi];
                sir[1] = g[yi];
                sir[2] = b[yi];

                rscale = radius + 1 - Math.abs(i);

                rsum += r[yi] * rscale;
                gsum += g[yi] * rscale;
                bsum += b[yi] * rscale;

                if (i > 0) {
                    rsumin += sir[0];
                    gsumin += sir[1];
                    bsumin += sir[2];
                } else {
                    rsumout += sir[0];
                    gsumout += sir[1];
                    bsumout += sir[2];
                }

                if (i < hm) {
                    yp += w;
                }
            }
            yi = x;
            stackpointer = radius;
            for (y = 0; y < h; y++) {
                pix[yi] = (0xff000000 & pix[yi]) | (tempoutsum[rsum] << 16) | (tempoutsum[gsum] << 8) | tempoutsum[bsum];

                rsum -= rsumout;
                gsum -= gsumout;
                bsum -= bsumout;

                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];

                rsumout -= sir[0];
                gsumout -= sir[1];
                bsumout -= sir[2];

                if (x == 0) {
                    vmin[y] = Math.min(y + radius + 1, hm) * w;
                }
                p = x + vmin[y];

                sir[0] = r[p];
                sir[1] = g[p];
                sir[2] = b[p];

                rsumin += sir[0];
                gsumin += sir[1];
                bsumin += sir[2];

                rsum += rsumin;
                gsum += gsumin;
                bsum += bsumin;

                stackpointer = (stackpointer + 1) % div;
                sir = stack[stackpointer];

                rsumout += sir[0];
                gsumout += sir[1];
                bsumout += sir[2];

                rsumin -= sir[0];
                gsumin -= sir[1];
                bsumin -= sir[2];

                yi += w;
            }
        }

        bitmap.setPixels(pix, 0, w, 0, 0, w, h);
        return bitmap;
    }

    @Override
    public final void destroy() {
        if (blurScript != null) {
            blurScript.destroy();
        }
        if (renderScript != null) {
            renderScript.destroy();
        }
        if (outAllocation != null) {
            outAllocation.destroy();
        }
    }

    @Override
    public boolean canModifyBitmap() {
        return true;
    }

    @NonNull
    @Override
    public Bitmap.Config getSupportedBitmapConfig() {
        return Bitmap.Config.ARGB_8888;
    }

    @Override
    public void render(@NonNull Canvas canvas, @NonNull Bitmap bitmap) {
        canvas.drawBitmap(bitmap, 0f, 0f, paint);
    }
}
