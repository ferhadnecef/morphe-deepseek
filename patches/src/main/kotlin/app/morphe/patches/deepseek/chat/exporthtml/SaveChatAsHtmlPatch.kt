/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.chat.exporthtml

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.chat.exportmarkdown.saveChatAsMarkdownFilePatch
import app.morphe.patches.deepseek.chat.menu.messageMenuHookPatch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val saveChatAsHtmlFilePatch: Patch = patch(
    name = "Save chat as HTML file",
    description = "Adds a Save chat as HTML row to the long-press menu of a message. " +
        "Exports the open conversation as a styled, print-ready HTML document with RTL support.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(messageMenuHookPatch, saveChatAsMarkdownFilePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("saveChatAsHtml", saveChatAsHtmlFilePatch)
    }
}
