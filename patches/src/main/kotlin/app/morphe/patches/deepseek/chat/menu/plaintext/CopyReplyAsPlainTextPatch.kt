/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.chat.menu.plaintext

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.chat.menu.messageMenuHookPatch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val copyReplyAsPlainTextPatch: Patch = patch(
    name = "Copy reply as plain text",
    description = "Adds a Copy without formatting row to the long-press menu of a reply. " +
        "Strips Markdown formatting and citation markers when copying.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(messageMenuHookPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("copyReplyAsPlainText", copyReplyAsPlainTextPatch)
    }
}
