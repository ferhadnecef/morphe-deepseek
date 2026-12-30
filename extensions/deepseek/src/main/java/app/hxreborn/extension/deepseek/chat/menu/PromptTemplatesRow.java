/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.menu;

import app.hxreborn.extension.deepseek.PatchSettings;

final class PromptTemplatesRow implements MenuRow {

    private static final String LABEL_RESOURCE = "hx_deepseek_prompt_templates";

    @Override
    public boolean enabled() {
        return PatchSettings.promptTemplates();
    }

    @Override
    public Object item(Object message, Object session) {
        int label = MessageMenu.labelResource(LABEL_RESOURCE);
        if (label == 0) {
            return null;
        }
        return MessageMenu.item(MessageMenu.copyIcon(), label, message, session, (m, s) -> PromptTemplatesDialog.show());
    }

}
