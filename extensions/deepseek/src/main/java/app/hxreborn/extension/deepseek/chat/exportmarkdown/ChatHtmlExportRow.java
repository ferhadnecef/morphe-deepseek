/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.exportmarkdown;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.chat.menu.MenuRow;
import app.hxreborn.extension.deepseek.chat.menu.MessageMenu;

public final class ChatHtmlExportRow implements MenuRow {

    private static final String LABEL_RESOURCE = "hx_deepseek_save_chat_html";

    @Override
    public boolean enabled() {
        return PatchSettings.saveChatAsHtml();
    }

    @Override
    public Object item(Object message, Object session) {
        int label = MessageMenu.labelResource(LABEL_RESOURCE);
        if (label == 0) {
            return null;
        }
        return MessageMenu.item(MessageMenu.shareIcon(), label, message, session, ChatHtmlExportRow::export);
    }

    private static void export(Object message, Object session) {
        ChatHtmlExportAction.start(ChatSnapshot.of(session));
    }

}
