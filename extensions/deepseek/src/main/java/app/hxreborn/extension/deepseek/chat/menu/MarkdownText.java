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
package app.hxreborn.extension.deepseek.chat.menu;

import java.util.regex.Pattern;

final class MarkdownText {

    private static final Pattern CITATION = Pattern.compile("\\[citation:\\d+]");

    private static final Pattern CODE_FENCE = Pattern.compile("(?m)^```[a-zA-Z0-9_-]*\\s*$");

    private static final Pattern HEADING = Pattern.compile("(?m)^#{1,6}\\s+");

    private static final Pattern BLOCKQUOTE = Pattern.compile("(?m)^>\\s?");

    private static final Pattern MD_LINK = Pattern.compile("\\[([^\\]]+)]\\([^)]+\\)");

    private static final Pattern EMPHASIS = Pattern.compile("(\\*\\*|__|~~|`)");

    private static final Pattern MULTI_BLANK = Pattern.compile("\\n{3,}");

    private static final Pattern OUTER_NEWLINES = Pattern.compile("^[\\r\\n]+|[\\r\\n]+$");

    private MarkdownText() {
    }

    static String forClipboard(String source) {
        if (source == null) {
            return "";
        }
        String withoutCitations = CITATION.matcher(source).replaceAll("");
        return OUTER_NEWLINES.matcher(withoutCitations).replaceAll("");
    }

    static String asPlainText(String source) {
        String text = forClipboard(source);
        if (text.isEmpty()) {
            return "";
        }
        text = CODE_FENCE.matcher(text).replaceAll("");
        text = HEADING.matcher(text).replaceAll("");
        text = BLOCKQUOTE.matcher(text).replaceAll("");
        text = MD_LINK.matcher(text).replaceAll("$1");
        text = EMPHASIS.matcher(text).replaceAll("");
        text = MULTI_BLANK.matcher(text).replaceAll("\n\n");
        return OUTER_NEWLINES.matcher(text).replaceAll("");
    }

}
