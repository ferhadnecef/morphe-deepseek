/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pairip

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

val removePairipProtectionPatch: Patch = patch {
    compatibleWith(
        AppCompatibilities.DEEPSEEK,
        AppCompatibilities.DEEPSEEK_ANY_VERSION,
        AppCompatibilities.DSEEK,
        AppCompatibilities.DSEEK_ANY_VERSION,
    )

    execute {
        if (classDefByOrNull(LICENSE_CLIENT_CLASS) == null) return@execute

        InitializeLicenseCheckFingerprint.matchSingle().method.returnEarly()
    }
}
