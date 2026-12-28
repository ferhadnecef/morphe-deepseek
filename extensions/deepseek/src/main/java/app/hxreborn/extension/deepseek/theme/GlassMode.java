/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.theme;

import app.hxreborn.extension.deepseek.PatchSettings;

public enum GlassMode {
    OFF(0, "hx_deepseek_glass_off", "Off", 0f),
    LIQUID(1, "hx_deepseek_glass_liquid", "Liquid glass", 14f),
    FROSTED(2, "hx_deepseek_glass_frosted", "Frosted glass", 40f);

    private final int id;
    private final String stringName;
    private final String english;
    private final float blurDp;

    GlassMode(int id, String stringName, String english, float blurDp) {
        this.id = id;
        this.stringName = stringName;
        this.english = english;
        this.blurDp = blurDp;
    }

    public int id() {
        return this.id;
    }

    public String stringName() {
        return this.stringName;
    }

    public String english() {
        return this.english;
    }

    public float blurDp() {
        return this.blurDp;
    }

    public boolean isEnabled() {
        return this != OFF;
    }

    public static GlassMode fromId(int id) {
        for (GlassMode mode : values()) {
            if (mode.id == id) {
                return mode;
            }
        }
        return OFF;
    }

    public static GlassMode current() {
        if (!app.hxreborn.extension.deepseek.settings.AppliedPatches.isApplied(
                app.hxreborn.extension.deepseek.settings.AppliedPatches.GLASS_THEME)) {
            return OFF;
        }
        return fromId(PatchSettings.integer(PatchSettings.GLASS_THEME_STYLE, OFF.id));
    }
}
