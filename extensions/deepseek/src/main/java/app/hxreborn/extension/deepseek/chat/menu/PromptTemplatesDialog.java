/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.menu;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;

import app.hxreborn.extension.deepseek.host.ForegroundActivity;
import app.hxreborn.extension.deepseek.settings.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class PromptTemplatesDialog {

    private PromptTemplatesDialog() {
    }

    static void show() {
        Activity activity = ForegroundActivity.current();
        if (activity == null) {
            return;
        }
        SettingsStyle style = new SettingsStyle(activity);
        String[] items = new String[PromptTemplates.COUNT];
        for (int i = 0; i < PromptTemplates.COUNT; i++) {
            items[i] = (i + 1) + ". " + PromptTemplates.get(i);
        }
        String title = MenuStrings.text(activity, "hx_deepseek_prompt_templates", "Prompt templates");
        AlertDialog dialog = new AlertDialog.Builder(activity, style.dialogTheme())
            .setTitle(title)
            .setItems(items, (d, which) ->
                ClipboardCopy.copy("Template", PromptTemplates.get(which),
                        "hx_deepseek_template_copied", "Template copied"))
            .setNeutralButton(MenuStrings.text(activity, "hx_deepseek_edit_templates", "Edit"), (d, w) -> showEditPicker(activity, style))
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, style);
    }

    private static void showEditPicker(Activity activity, SettingsStyle style) {
        String[] items = new String[PromptTemplates.COUNT];
        for (int i = 0; i < PromptTemplates.COUNT; i++) {
            items[i] = "#" + (i + 1) + ": " + PromptTemplates.get(i);
        }
        AlertDialog dialog = new AlertDialog.Builder(activity, style.dialogTheme())
            .setTitle(MenuStrings.text(activity, "hx_deepseek_edit_templates", "Edit"))
            .setItems(items, (d, which) -> showEditor(activity, style, which))
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, style);
    }

    private static void showEditor(Activity activity, SettingsStyle style, int index) {
        EditText edit = new EditText(activity);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        edit.setMinLines(3);
        edit.setTextColor(style.primaryText);
        edit.setText(PromptTemplates.get(index));
        edit.setSelection(edit.length());
        FrameLayout box = new FrameLayout(activity);
        box.setPaddingRelative(style.dp(20), style.dp(8), style.dp(20), 0);
        box.addView(edit, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = new AlertDialog.Builder(activity, style.dialogTheme())
            .setTitle("#" + (index + 1))
            .setView(box)
            .setPositiveButton(MenuStrings.text(activity, "hx_menu_save", "Save"), (d, w) -> PromptTemplates.save(index, edit.getText().toString()))
            .setNeutralButton(MenuStrings.text(activity, "hx_menu_reset", "Reset"), (d, w) -> PromptTemplates.save(index, ""))
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, style);
    }

}
