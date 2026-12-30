/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.menu;

import app.hxreborn.extension.deepseek.PatchSettings;

final class PromptTemplates {

    static final int COUNT = 4;

    private static final String[] DEFAULTS = new String[] {
        "Explain this step by step in simple terms:",
        "Check for factual or logical errors and list them:",
        "Summarize the key points concisely:",
        "Translate into clear academic style:"
    };

    private PromptTemplates() {
    }

    static String get(int index) {
        if (index < 0 || index >= COUNT) {
            return "";
        }
        String saved = PatchSettings.text(PatchSettings.PROMPT_TEMPLATE_PREFIX + index);
        return saved.isEmpty() ? DEFAULTS[index] : saved;
    }

    static boolean save(int index, String text) {
        if (index < 0 || index >= COUNT) {
            return false;
        }
        String trimmed = text == null ? "" : text.trim();
        return PatchSettings.setText(PatchSettings.PROMPT_TEMPLATE_PREFIX + index, trimmed);
    }

}
