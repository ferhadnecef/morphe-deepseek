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

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class CustomInstructions {

    static final int MAX_LENGTH = 2000;

    static final int PROFILE_COUNT = 3;

    private static final String SEPARATOR = "\n\n";

    private static volatile String cachedInstructions;

    private CustomInstructions() {
    }

    public static void invalidateCache() {
        cachedInstructions = null;
    }

    public static String prefix(String prompt, Integer parentMessageId, String action) {
        if (prompt == null || parentMessageId != null || action != null) {
            return prompt;
        }
        String instructions = saved();
        if (instructions.isEmpty() || prompt.startsWith(instructions)) {
            return prompt;
        }
        return instructions + SEPARATOR + prompt;
    }

    static String saved() {
        String cached = cachedInstructions;
        if (cached == null) {
            cached = PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS);
            cachedInstructions = cached;
        }
        return cached;
    }

    static int activeProfile() {
        int p = PatchSettings.integer(PatchSettings.CUSTOM_INSTRUCTIONS_ACTIVE_PROFILE, 0);
        return (p >= 0 && p < PROFILE_COUNT) ? p : 0;
    }

    static String profileText(int index) {
        String key = PatchSettings.CUSTOM_INSTRUCTIONS_PROFILE_PREFIX + index;
        String value = PatchSettings.text(key);
        if (value.isEmpty() && index == activeProfile()) {
            return saved();
        }
        return value;
    }

    static boolean saveProfile(int index, String typed) {
        int safeIndex = (index >= 0 && index < PROFILE_COUNT) ? index : 0;
        String normalized = normalize(typed);
        String previous = saved();
        String profileKey = PatchSettings.CUSTOM_INSTRUCTIONS_PROFILE_PREFIX + safeIndex;
        boolean ok = PatchSettings.setText(profileKey, normalized)
                && PatchSettings.setInteger(PatchSettings.CUSTOM_INSTRUCTIONS_ACTIVE_PROFILE, safeIndex)
                && PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, normalized);
        if (ok) {
            cachedInstructions = normalized;
            return true;
        }
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, previous);
        cachedInstructions = previous;
        return false;
    }

    static boolean save(String typed) {
        return saveProfile(activeProfile(), typed);
    }

    static String normalize(String typed) {
        String trimmed = typed.trim();
        return (trimmed.length() > MAX_LENGTH) ? trimmed.substring(0, MAX_LENGTH).trim() : trimmed;
    }

    static String summary(String saved) {
        return saved.replaceAll("\\s+", " ");
    }

}
