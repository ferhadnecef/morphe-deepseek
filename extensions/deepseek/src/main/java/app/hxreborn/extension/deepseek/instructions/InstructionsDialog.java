/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.deepseek.instructions;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class InstructionsDialog {

    private static final int FIELD_INSET_DP = 24;

    private static final int FIELD_TOP_DP = 8;

    private static final int MIN_LINES = 5;

    private static final int MAX_LINES = 10;

    private static final String HINT = "Enter your instructions";

    private final Activity activity;

    private final SettingsStyle style;

    private int selectedProfile = CustomInstructions.activeProfile();

    InstructionsDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
    }

    void show(String title, Runnable onSaved) {
        String[] drafts = new String[CustomInstructions.PROFILE_COUNT];
        for (int i = 0; i < CustomInstructions.PROFILE_COUNT; i++) {
            drafts[i] = CustomInstructions.profileText(i);
        }
        EditText editor = editor(drafts[this.selectedProfile]);
        TextView counter = counter(editor.length());
        LinearLayout tabs = profileTabs(editor, drafts, counter);
        editor.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                drafts[InstructionsDialog.this.selectedProfile] = s.toString();
                counter.setText(s.length() + " / " + CustomInstructions.MAX_LENGTH);
            }
        });
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setView(container(tabs, editor, counter))
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_save", "Save"), null)
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .setNeutralButton(MenuStrings.text(this.activity, "hx_menu_reset", "Reset"), null)
            .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener((button) -> saveAndClose(dialog, editor.getText().toString(), onSaved));
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
            .setOnClickListener((button) -> saveAndClose(dialog, "", onSaved));
        MaterialDialogStyle.apply(dialog, this.style);
    }

    private void saveAndClose(AlertDialog dialog, String typed, Runnable onSaved) {
        if (!CustomInstructions.saveProfile(this.selectedProfile, typed)) {
            Toast
                .makeText(this.activity,
                        MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                        Toast.LENGTH_SHORT)
                .show();
            return;
        }
        dialog.dismiss();
        onSaved.run();
    }

    private EditText editor(String initialText) {
        EditText editor = new EditText(this.activity);
        editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        editor.setMinLines(MIN_LINES);
        editor.setMaxLines(MAX_LINES);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setFilters(new InputFilter[] { new InputFilter.LengthFilter(CustomInstructions.MAX_LENGTH) });
        editor.setHint(MenuStrings.text(this.activity, "hx_deepseek_instructions_hint", HINT));
        editor.setTextColor(this.style.primaryText);
        editor.setHintTextColor(this.style.secondaryText);
        editor.setBackgroundTintList(ColorStateList.valueOf(this.style.accent));
        editor.setText(initialText);
        editor.setSelection(editor.length());
        return editor;
    }

    private TextView counter(int length) {
        TextView tv = new TextView(this.activity);
        tv.setText(length + " / " + CustomInstructions.MAX_LENGTH);
        tv.setTextColor(this.style.secondaryText);
        tv.setTextSize(12f);
        tv.setGravity(Gravity.END);
        return tv;
    }

    private LinearLayout profileTabs(EditText editor, String[] drafts, TextView counter) {
        LinearLayout row = new LinearLayout(this.activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, this.style.dp(8));
        TextView[] pills = new TextView[CustomInstructions.PROFILE_COUNT];
        for (int i = 0; i < CustomInstructions.PROFILE_COUNT; i++) {
            final int idx = i;
            TextView pill = new TextView(this.activity);
            pill.setText("#" + (i + 1));
            pill.setGravity(Gravity.CENTER);
            pill.setTextSize(13f);
            pill.setPadding(this.style.dp(14), this.style.dp(6), this.style.dp(14), this.style.dp(6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(this.style.dp(8));
            pill.setOnClickListener((v) -> {
                if (this.selectedProfile == idx) return;
                drafts[this.selectedProfile] = editor.getText().toString();
                this.selectedProfile = idx;
                editor.setText(drafts[idx]);
                editor.setSelection(editor.length());
                counter.setText(editor.length() + " / " + CustomInstructions.MAX_LENGTH);
                refreshPills(pills);
            });
            pills[i] = pill;
            row.addView(pill, lp);
        }
        refreshPills(pills);
        return row;
    }

    private void refreshPills(TextView[] pills) {
        for (int i = 0; i < pills.length; i++) {
            boolean active = (i == this.selectedProfile);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(this.style.dp(14));
            bg.setColor(active ? this.style.accent : 0x00000000);
            if (!active) {
                bg.setStroke(this.style.dp(1), this.style.secondaryText);
            }
            pills[i].setBackground(bg);
            pills[i].setTextColor(active ? 0xFFFFFFFF : this.style.primaryText);
        }
    }

    private LinearLayout container(LinearLayout tabs, EditText editor, TextView counter) {
        LinearLayout box = new LinearLayout(this.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPaddingRelative(this.style.dp(FIELD_INSET_DP), this.style.dp(FIELD_TOP_DP),
                this.style.dp(FIELD_INSET_DP), 0);
        box.addView(tabs,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(editor,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(counter,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

}
