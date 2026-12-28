/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.theme;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class GlassTheme {

    static final int TRANSPARENCY_MIN = 10;

    static final int TRANSPARENCY_MAX = 95;

    static final int TRANSPARENCY_DEFAULT = 55;

    private static final long CLEAR_ALPHA_MASK = 0x00FFFFFFFFFFFFFFL;

    private static final long COLOR_SPACE_MASK = 0x3FL;

    private static final int ALPHA_SHIFT = 56;

    private static final int OPAQUE_ALPHA = 255;

    private static volatile GlassMode cachedMode;

    private static volatile int cachedTransparency = -1;

    private GlassTheme() {
    }

    public static void invalidateCache() {
        cachedMode = null;
        cachedTransparency = -1;
    }

    public static GlassMode mode() {
        GlassMode mode = cachedMode;
        if (mode == null) {
            mode = GlassMode.current();
            cachedMode = mode;
        }
        return mode;
    }

    public static int transparency() {
        int cached = cachedTransparency;
        if (cached >= TRANSPARENCY_MIN) {
            return cached;
        }
        int value = PatchSettings.integer(PatchSettings.GLASS_THEME_TRANSPARENCY, TRANSPARENCY_DEFAULT);
        int clamped = Math.max(TRANSPARENCY_MIN, Math.min(TRANSPARENCY_MAX, value));
        cachedTransparency = clamped;
        return clamped;
    }

    public static long pageBackground(long color) {
        GlassMode mode = mode();
        if (!mode.isEnabled() || !isSrgb(color)) {
            return color;
        }
        int alpha = surfaceAlpha(mode, transparency());
        return withAlpha(color, alpha);
    }

    public static long transparentBackground(long color) {
        GlassMode mode = mode();
        return (mode.isEnabled() && isSrgb(color)) ? withAlpha(color, 0) : color;
    }

    public static float drawerDimAlpha(float alpha) {
        return mode().isEnabled() ? Math.min(alpha, 0.25f) : alpha;
    }

    public static void install(Activity activity) {
        GlassMode mode = mode();
        if (!mode.isEnabled() || activity == null) {
            return;
        }
        int blurPx = blurRadiusPx(activity, mode);
        View wallpaper = findWallpaperLayer(activity.findViewById(android.R.id.content));
        if (wallpaper != null) {
            applyRenderBlur(wallpaper, blurPx);
            return;
        }
        applyWindowGlass(activity.getWindow(), blurPx, 0);
    }

    public static int settingsScreenBackground(int baseColor) {
        GlassMode mode = mode();
        if (!mode.isEnabled()) {
            return baseColor;
        }
        int alpha = surfaceAlpha(mode, transparency());
        return (baseColor & 0x00FFFFFF) | (alpha << 24);
    }

    public static void applyToSettingsWindow(Activity activity, int baseColor) {
        GlassMode mode = mode();
        if (!mode.isEnabled() || activity == null) {
            return;
        }
        int blurPx = blurRadiusPx(activity, mode);
        int alpha = surfaceAlpha(mode, transparency());
        int glassColor = (baseColor & 0x00FFFFFF) | (alpha << 24);
        applyWindowGlass(activity.getWindow(), blurPx, glassColor);
    }

    private static void applyWindowGlass(Window window, int blurPx, int overlayColor) {
        if (window == null) {
            return;
        }
        window.setFormat(PixelFormat.TRANSLUCENT);
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        window.setBackgroundDrawable(new ColorDrawable(overlayColor == 0 ? Color.TRANSPARENT : overlayColor));
        if (Build.VERSION.SDK_INT >= 31) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.setBlurBehindRadius(blurPx);
            window.setAttributes(attributes);
            window.setBackgroundBlurRadius(blurPx);
        }
    }

    private static void applyRenderBlur(View view, int blurPx) {
        if (Build.VERSION.SDK_INT >= 31 && blurPx > 0) {
            view.setRenderEffect(RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP));
        }
    }

    private static View findWallpaperLayer(View root) {
        if (root == null) {
            return null;
        }
        if ("app.hxreborn.extension.deepseek.wallpaper.WallpaperLayer".equals(root.getClass().getName())) {
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findWallpaperLayer(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int blurRadiusPx(Context context, GlassMode mode) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(mode.blurDp() * density));
    }

    private static int surfaceAlpha(GlassMode mode, int transparencyPercent) {
        int baseAlpha = Math.round(OPAQUE_ALPHA * (100 - transparencyPercent) / 100f);
        if (mode == GlassMode.FROSTED) {
            baseAlpha = Math.min(OPAQUE_ALPHA, Math.round(baseAlpha + OPAQUE_ALPHA * 0.12f));
        }
        return Math.max(12, Math.min(OPAQUE_ALPHA, baseAlpha));
    }

    private static boolean isSrgb(long color) {
        return (color & COLOR_SPACE_MASK) == 0L;
    }

    private static long withAlpha(long color, int alpha) {
        return (color & CLEAR_ALPHA_MASK) | ((long) alpha << ALPHA_SHIFT);
    }
}
