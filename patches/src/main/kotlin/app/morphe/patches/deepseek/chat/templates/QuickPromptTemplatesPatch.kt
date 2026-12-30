/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.chat.templates

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.chat.menu.messageMenuHookPatch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val quickPromptTemplatesPatch: Patch = patch(
    name = "Prompt templates",
    description = "Adds a Prompt templates row to the message menu to copy or edit reusable prompt snippets in one tap.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(messageMenuHookPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("quickPromptTemplates", quickPromptTemplatesPatch)
    }
}
