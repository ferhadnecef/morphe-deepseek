/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.menu;

import app.hxreborn.extension.deepseek.PatchSettings;

final class PlainTextCopyRow implements MenuRow {

    private static final String CLIP_LABEL = "Plain text";

    private static final String LABEL_RESOURCE = "hx_deepseek_copy_plain_text";

    private static final String COPIED_MESSAGE = "hx_deepseek_copied_plain_text";

    private static final String COPIED_TEXT = "Copied as plain text";

    @Override
    public boolean enabled() {
        return PatchSettings.copyReplyAsPlainText();
    }

    @Override
    public Object item(Object message, Object session) {
        int label = MessageMenu.labelResource(LABEL_RESOURCE);
        if (label == 0) {
            return null;
        }
        return MessageMenu.item(MessageMenu.copyIcon(), label, message, session, PlainTextCopyRow::copy);
    }

    private static void copy(Object message, Object session) {
        String plain = MarkdownText.asPlainText(MessageMenu.messageText(message));
        ClipboardCopy.copy(CLIP_LABEL, plain, COPIED_MESSAGE, COPIED_TEXT);
    }

}
