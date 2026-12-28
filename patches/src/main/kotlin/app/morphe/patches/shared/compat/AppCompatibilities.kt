/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

@Suppress("MemberVisibilityCanBePrivate")
internal object AppCompatibilities {
    val DEEPSEEK = Compatibility(
        name = "DeepSeek",
        packageName = "com.deepseek.chat",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x4D6BFE,
        signatures = setOf(
            "1eecc46fdc2173437d70140f163aaa97941d41b04d91da3eb689aec4f339abeb",
            "c6893c5368f7b5122fecdafc6c4ecf49e0b3dc4e42bd166cdb646907788c7ffa",
        ),
        targets = listOf(AppTarget(version = "2.11.1", versionCode = 314, minSdk = 24)),
    )

    val DSEEK = Compatibility(
        name = "DSeek",
        packageName = "com.deepseek.chat.nov",
        apkFileType = DEEPSEEK.apkFileType,
        appIconColor = DEEPSEEK.appIconColor,
        signatures = setOf("4de87ddd3c6ec3a229242f1a01e2ce52a3c1a921d62b7eccbebde13fc6420fbf"),
        targets = listOf(AppTarget(version = "2.11.1", versionCode = 314, minSdk = 24)),
    )

    val DEEPSEEK_APPS = arrayOf(DEEPSEEK, DSEEK)

    val DSEEK_ANY_VERSION = Compatibility(
        name = DSEEK.name!!,
        packageName = DSEEK.packageName!!,
        apkFileType = DSEEK.apkFileType,
        appIconColor = DSEEK.appIconColor,
        signatures = DSEEK.signatures,
        targets = listOf(AppTarget(version = null, minSdk = 24)),
    )

    val DEEPSEEK_ANY_VERSION = Compatibility(
        name = DEEPSEEK.name!!,
        packageName = DEEPSEEK.packageName!!,
        apkFileType = DEEPSEEK.apkFileType,
        appIconColor = DEEPSEEK.appIconColor,
        signatures = DEEPSEEK.signatures,
        targets = listOf(AppTarget(version = null, minSdk = 24)),
    )
}
