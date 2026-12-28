/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.theme;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class GlassRows {

    private static final String ICON = "hx_deepseek_ic_dark_mode";

    private GlassRows() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.name(AppliedPatches.GLASS_THEME);
        GlassMode current = GlassMode.current();
        menu.rows().patchStates().report(name, current.isEnabled());

        String title = MenuStrings.patchName(activity, name);
        String summary = MenuStrings.patchDescription(activity, name,
                AppliedPatches.description(AppliedPatches.GLASS_THEME));
        RestartSetting styleSetting = menu.setting(PatchSettings.GLASS_THEME_STYLE, RestartPolicy.REQUIRED,
                () -> GlassMode.current().id());
        TextView value = menu.rows().choiceRow(card, ICON, title, summary, label(activity, current), styleSetting,
                (setting) -> chooseStyle(menu, setting, title, refresh));
        menu.rows().showAsDefault(value, !current.isEnabled());

        RestartSetting transparencySetting = menu.setting(PatchSettings.GLASS_THEME_TRANSPARENCY,
                RestartPolicy.REQUIRED, GlassTheme::transparency);
        View sliderRow = menu.rows().sliderRow(card, new GlassTransparencySetting(), transparencySetting, () -> {
        });
        menu.rows().requires(sliderRow, title, current.isEnabled());
    }

    private static void chooseStyle(PatchesMenuScreen menu, RestartSetting setting, String title, Runnable refresh) {
        Activity activity = menu.activity();
        GlassMode[] modes = GlassMode.values();
        String[] labels = new String[modes.length];
        for (int i = 0; i < modes.length; i++) {
            labels[i] = label(activity, modes[i]);
        }
        int selected = GlassMode.current().ordinal();
        AlertDialog dialog = new AlertDialog.Builder(activity, menu.style().dialogTheme())
            .setTitle(title)
            .setSingleChoiceItems(labels, selected, (shown, which) -> {
                PatchSettings.setInteger(PatchSettings.GLASS_THEME_STYLE, modes[which].id());
                GlassTheme.invalidateCache();
                setting.changed();
                shown.dismiss();
                refresh.run();
            })
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, menu.style());
    }

    private static String label(Context context, GlassMode mode) {
        return MenuStrings.text(context, mode.stringName(), mode.english());
    }
}
