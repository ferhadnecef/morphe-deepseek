/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.theme;

import android.content.Context;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SliderSetting;

final class GlassTransparencySetting implements SliderSetting {

    private static final String ICON = "hx_deepseek_ic_opacity";

    private static final String TITLE_NAME = "hx_deepseek_glass_transparency";

    private static final String TITLE = "Glass transparency";

    private static final String DESCRIPTION_NAME = "hx_deepseek_glass_transparency_description";

    private static final String DESCRIPTION = "Sets how transparent the glass background is";

    static int progress(int transparency) {
        return Math.max(0, Math.min(GlassTheme.TRANSPARENCY_MAX, transparency)) - GlassTheme.TRANSPARENCY_MIN;
    }

    static int transparency(int progress) {
        return Math.max(0, Math.min(maxProgress(), progress)) + GlassTheme.TRANSPARENCY_MIN;
    }

    private static int maxProgress() {
        return GlassTheme.TRANSPARENCY_MAX - GlassTheme.TRANSPARENCY_MIN;
    }

    @Override
    public String key() {
        return PatchSettings.GLASS_THEME_TRANSPARENCY;
    }

    @Override
    public String iconName() {
        return ICON;
    }

    @Override
    public String title() {
        return TITLE;
    }

    @Override
    public String title(Context context) {
        return MenuStrings.text(context, TITLE_NAME, TITLE);
    }

    @Override
    public String description() {
        return DESCRIPTION;
    }

    @Override
    public String description(Context context) {
        return MenuStrings.text(context, DESCRIPTION_NAME, DESCRIPTION);
    }

    @Override
    public int max() {
        return maxProgress();
    }

    @Override
    public int defaultValue() {
        return progress(GlassTheme.TRANSPARENCY_DEFAULT);
    }

    @Override
    public int read(Context context) {
        return progress(GlassTheme.transparency());
    }

    @Override
    public void write(Context context, int value) {
        PatchSettings.setIntegerAsync(PatchSettings.GLASS_THEME_TRANSPARENCY, transparency(value));
        GlassTheme.invalidateCache();
    }

    @Override
    public String label(int value) {
        return transparency(value) + "%";
    }

    @Override
    public String label(Context context, int value) {
        return label(value);
    }

    @Override
    public boolean isSupported() {
        return true;
    }
}
