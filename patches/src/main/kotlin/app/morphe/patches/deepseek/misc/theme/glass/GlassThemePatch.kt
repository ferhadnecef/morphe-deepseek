/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.misc.theme.glass

import app.morphe.patcher.Match.InstructionMatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.misc.wallpaper.AppEntryBackgroundFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.BottomImeSpacerFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.BottomInsetsSpacerFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.ChatDrawerContentFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.ChatInputBackgroundFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.ChatPageBackgroundFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.ChatPageTopBarFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.ChatScaffoldContainerFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.ContentShadowFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.DrawerContentDimFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.LandscapeDrawerBackgroundFingerprint
import app.morphe.patches.deepseek.misc.wallpaper.MainActivityCreateFingerprint
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekThemeExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val GLASS_THEME_CLASS = "Lapp/hxreborn/extension/deepseek/theme/GlassTheme;"

private const val GLASS_ROWS_CLASS = "Lapp/hxreborn/extension/deepseek/theme/GlassRows;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val PAGE_BACKGROUND_HOOK = "$GLASS_THEME_CLASS->pageBackground(J)J"

private const val TRANSPARENT_BACKGROUND_HOOK = "$GLASS_THEME_CLASS->transparentBackground(J)J"

private const val DRAWER_DIM_HOOK = "$GLASS_THEME_CLASS->drawerDimAlpha(F)F"

private const val SHADOW_COLOR = 0x1000L shl 48

private const val DRAW_RECT_ALPHA_OFFSET = 7

private fun InstructionMatch.pageColor(site: String): FieldReference {
    if (instruction.opcode != Opcode.IGET_WIDE) {
        throw PatchException("$site reads its page color with ${instruction.opcode}, expected iget-wide")
    }
    return instruction.getReference<FieldReference>()
        ?: throw PatchException("$site page color read carries no field reference")
}

private fun InstructionMatch.fiveRegisterCall(site: String) =
    instruction as? FiveRegisterInstruction
        ?: throw PatchException("$site background call is not a five register invoke")

private fun InstructionMatch.colorRegister() = (instruction as TwoRegisterInstruction).registerA

private fun MutableMethod.hookColor(read: InstructionMatch, hook: String) {
    val register = read.colorRegister()
    addInstructions(
        read.index + 1,
        """
            invoke-static { v$register, v${register + 1} }, $hook
            move-result-wide v$register
        """,
    )
}

private fun MutableMethod.hookColorParameter(site: String) {
    if (!AccessFlags.STATIC.isSet(accessFlags)) {
        throw PatchException("$site is not a static composable")
    }
    val colorIndex = parameterTypes.indexOfFirst { it == "J" }
    if (colorIndex < 0 || parameterTypes.count { it == "J" } != 1) {
        throw PatchException("$site does not take exactly one color parameter")
    }
    val register = parameterTypes.take(colorIndex).sumOf { if (it == "J" || it == "D") 2 else 1 }
    addInstructions(
        0,
        """
            invoke-static { p$register, p${register + 1} }, $TRANSPARENT_BACKGROUND_HOOK
            move-result-wide p$register
        """,
    )
}

@Suppress("unused")
val glassThemePatch: Patch = patch(
    name = "Glass theme",
    description = "Adds Liquid glass and Frosted glass themes with a transparency slider that works with AMOLED mode too.",
    default = true,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekThemeExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("glassTheme", glassThemePatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addGlassThemeRows", GLASS_ROWS_CLASS, targetName = "add")
        forwardStub(
            PATCHES_SETTINGS_ACTIVITY_CLASS,
            "applyGlassSettingsWindow",
            GLASS_THEME_CLASS,
            targetName = "applyToSettingsWindow",
        )

        val chatPage = ChatPageBackgroundFingerprint.match()
        val (_, pageRead, pageCall) = chatPage.instructionMatches
        val pageField = pageRead.pageColor("ChatPage")
        val pageRegister = pageRead.colorRegister()
        if (pageCall.fiveRegisterCall("ChatPage").registerD != pageRegister) {
            throw PatchException("ChatPage background call does not take the page color in v$pageRegister")
        }

        val appEntry = AppEntryBackgroundFingerprint.match()
        val (_, groupedRead, _, appRead, appCall) = appEntry.instructionMatches
        if (groupedRead.pageColor("AppEntry grouped branch") == pageField) {
            throw PatchException("AppEntry grouped branch reads the same field as ChatPage")
        }
        if (appRead.pageColor("AppEntry") != pageField) {
            throw PatchException("AppEntry page branch does not read ${descriptor(pageField)}")
        }
        if (appCall.fiveRegisterCall("AppEntry").registerD != appRead.colorRegister()) {
            throw PatchException("AppEntry background call does not take the page color in v${appRead.colorRegister()}")
        }

        val scaffold = ChatScaffoldContainerFingerprint.match()
        val (_, _, scaffoldRead) = scaffold.instructionMatches
        if (scaffoldRead.pageColor("ChatScaffold") != pageField) {
            throw PatchException("ChatScaffold container does not read ${descriptor(pageField)}")
        }

        LandscapeDrawerBackgroundFingerprint.method.hookColorParameter("LandscapeNavigationDrawer")
        ChatDrawerContentFingerprint.method.hookColorParameter("ChatNavigationDrawerContent")
        BottomImeSpacerFingerprint.method.hookColorParameter("BottomImeInsetsSpacerWithDisclaimerLabel")
        BottomInsetsSpacerFingerprint.method.hookColorParameter("BottomInsetsSpacerWithoutIme")
        val topBar = ChatPageTopBarFingerprint.match()
        val (_, _, topBarRead) = topBar.instructionMatches
        if (topBarRead.pageColor("ChatPageTopBar") != pageField) {
            throw PatchException("ChatPageTopBar does not read ${descriptor(pageField)}")
        }
        topBar.method.hookColor(topBarRead, TRANSPARENT_BACKGROUND_HOOK)
        val input = ChatInputBackgroundFingerprint.match()
        val (_, inputCall) = input.instructionMatches
        val inputRegister = inputCall.fiveRegisterCall("ChatInput").registerC
        input.method.addInstructions(
            inputCall.index,
            """
                invoke-static { v$inputRegister, v${inputRegister + 1} }, $TRANSPARENT_BACKGROUND_HOOK
                move-result-wide v$inputRegister
            """,
        )
        val shadow = ContentShadowFingerprint.match().method
        shadow.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.CONST_WIDE_HIGH16 &&
                    (instruction as WideLiteralInstruction).wideLiteral == SHADOW_COLOR
            }
            .map { it.index }
            .asReversed()
            .forEach { index ->
                val register = shadow.getInstruction<OneRegisterInstruction>(index).registerA
                shadow.addInstructions(
                    index + 1,
                    """
                        invoke-static { v$register, v${register + 1} }, $TRANSPARENT_BACKGROUND_HOOK
                        move-result-wide v$register
                    """,
                )
            }
        val dim = DrawerContentDimFingerprint.match()
        val dimDraw = dim.instructionMatches.last()
        val dimCall = dimDraw.instruction as? RegisterRangeInstruction
            ?: throw PatchException("Drawer dim draw is not a range invoke")
        val dimAlpha = dimCall.startRegister + DRAW_RECT_ALPHA_OFFSET
        dim.method.addInstructions(
            dimDraw.index,
            """
                invoke-static { v$dimAlpha }, $DRAWER_DIM_HOOK
                move-result v$dimAlpha
            """,
        )
        appEntry.method.hookColor(appRead, PAGE_BACKGROUND_HOOK)
        appEntry.method.hookColor(groupedRead, PAGE_BACKGROUND_HOOK)
        chatPage.method.hookColor(pageRead, TRANSPARENT_BACKGROUND_HOOK)
        scaffold.method.hookColor(scaffoldRead, TRANSPARENT_BACKGROUND_HOOK)

        MainActivityCreateFingerprint.method.apply {
            addInstructionsAtControlFlowLabel(
                indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
                "invoke-static { p0 }, $GLASS_THEME_CLASS->install(Landroid/app/Activity;)V",
            )
        }
    }
}
