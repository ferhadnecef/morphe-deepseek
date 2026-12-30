/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.menu;

import java.util.function.IntConsumer;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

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
        String title = MenuStrings.text(activity, "hx_deepseek_prompt_templates", "Prompt templates");
        AlertDialog[] holder = new AlertDialog[1];
        View list = capsuleList(activity, style, (index) -> {
            if (holder[0] != null) {
                holder[0].dismiss();
            }
            ClipboardCopy.copy("Template", PromptTemplates.get(index),
                    "hx_deepseek_template_copied", "Template copied");
        });
        AlertDialog dialog = new AlertDialog.Builder(activity, style.dialogTheme())
            .setTitle(title)
            .setView(list)
            .setNeutralButton(MenuStrings.text(activity, "hx_deepseek_edit_templates", "Edit"),
                    (d, w) -> showEditPicker(activity, style))
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        holder[0] = dialog;
        MaterialDialogStyle.apply(dialog, style);
    }

    private static void showEditPicker(Activity activity, SettingsStyle style) {
        AlertDialog[] holder = new AlertDialog[1];
        View list = capsuleList(activity, style, (index) -> {
            if (holder[0] != null) {
                holder[0].dismiss();
            }
            showEditor(activity, style, index);
        });
        AlertDialog dialog = new AlertDialog.Builder(activity, style.dialogTheme())
            .setTitle(MenuStrings.text(activity, "hx_deepseek_edit_templates", "Edit"))
            .setView(list)
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        holder[0] = dialog;
        MaterialDialogStyle.apply(dialog, style);
    }

    private static View capsuleList(Activity activity, SettingsStyle style, IntConsumer onClick) {
        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPaddingRelative(style.dp(18), style.dp(8), style.dp(18), style.dp(4));

        int fillColor = (style.secondaryText & 0x00FFFFFF) | 0x16000000;
        int strokeColor = (style.secondaryText & 0x00FFFFFF) | 0x38000000;
        int badgeBgColor = (style.accent & 0x00FFFFFF) | 0x26000000;

        for (int i = 0; i < PromptTemplates.COUNT; i++) {
            final int idx = i;
            LinearLayout capsule = new LinearLayout(activity);
            capsule.setOrientation(LinearLayout.HORIZONTAL);
            capsule.setGravity(Gravity.CENTER_VERTICAL);
            capsule.setPadding(style.dp(12), style.dp(12), style.dp(14), style.dp(12));

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(style.dp(16));
            bg.setColor(fillColor);
            bg.setStroke(style.dp(1), strokeColor);
            capsule.setBackground(bg);

            TextView badge = new TextView(activity);
            badge.setText(String.valueOf(i + 1));
            badge.setGravity(Gravity.CENTER);
            badge.setTextSize(12f);
            badge.setTextColor(style.accent);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(style.dp(11));
            badgeBg.setColor(badgeBgColor);
            badge.setBackground(badgeBg);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(style.dp(24), style.dp(24));
            badgeLp.setMarginEnd(style.dp(10));
            capsule.addView(badge, badgeLp);

            TextView body = new TextView(activity);
            body.setText(PromptTemplates.get(i));
            body.setTextColor(style.primaryText);
            body.setTextSize(14f);
            body.setLineSpacing(0f, 1.25f);
            capsule.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            capsule.setOnClickListener((v) -> onClick.accept(idx));
            LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < PromptTemplates.COUNT - 1) {
                itemLp.bottomMargin = style.dp(8);
            }
            container.addView(capsule, itemLp);
        }
        scroll.addView(container);
        return scroll;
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
            .setPositiveButton(MenuStrings.text(activity, "hx_menu_save", "Save"),
                    (d, w) -> PromptTemplates.save(index, edit.getText().toString()))
            .setNeutralButton(MenuStrings.text(activity, "hx_menu_reset", "Reset"),
                    (d, w) -> PromptTemplates.save(index, ""))
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, style);
    }

}
