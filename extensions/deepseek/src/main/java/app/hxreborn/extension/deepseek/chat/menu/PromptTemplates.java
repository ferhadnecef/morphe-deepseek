/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.menu;

import java.util.Locale;

import app.hxreborn.extension.deepseek.PatchSettings;

final class PromptTemplates {

    static final int COUNT = 4;

    private static final String[] DEFAULTS_EN = new String[] {
        "Explain this step by step in simple terms:",
        "Check for factual or logical errors and list them:",
        "Summarize the key points concisely:",
        "Translate into clear academic style:"
    };

    private static final String[] DEFAULTS_RU = new String[] {
        "Объясни это по шагам простыми словами:",
        "Проверь на фактические и логические ошибки и перечисли их:",
        "Кратко сформулируй главные тезисы:",
        "Переведи в ясном академическом стиле:"
    };

    private PromptTemplates() {
    }

    static String get(int index) {
        if (index < 0 || index >= COUNT) {
            return "";
        }
        String saved = PatchSettings.text(PatchSettings.PROMPT_TEMPLATE_PREFIX + index);
        if (!saved.isEmpty()) {
            return saved;
        }
        boolean ru = "ru".equalsIgnoreCase(Locale.getDefault().getLanguage());
        return ru ? DEFAULTS_RU[index] : DEFAULTS_EN[index];
    }

    static boolean save(int index, String text) {
        if (index < 0 || index >= COUNT) {
            return false;
        }
        String trimmed = text == null ? "" : text.trim();
        return PatchSettings.setText(PatchSettings.PROMPT_TEMPLATE_PREFIX + index, trimmed);
    }

}
