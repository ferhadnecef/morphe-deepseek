/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.exportmarkdown;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.TimeZone;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.host.ForegroundActivity;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;

final class ChatHtmlExportAction {

    private static final String MIME_TYPE = "text/html";

    private static final String WORKER_NAME = "hxSaveChatHtml";

    private ChatHtmlExportAction() {
    }

    static void start(List<ExportedMessage> messages) {
        Activity activity = ForegroundActivity.current();
        if (activity == null) {
            return;
        }
        if (messages == null || messages.isEmpty()) {
            toast("hx_deepseek_save_chat_empty", "No messages to save yet");
            return;
        }
        long now = System.currentTimeMillis();
        TimeZone zone = TimeZone.getDefault();
        String fileName = ChatHtml.fileName(ChatMarkdown.heading(messages), now, zone);
        DocumentRequest.create(activity, MIME_TYPE, fileName, (current, document) ->
            new Thread(() -> writeDocument(document, ChatHtml.format(messages, ChatMarkdown.stamp(now, zone))), WORKER_NAME)
                .start()
        );
    }

    private static void writeDocument(Uri document, String html) {
        if (document == null) {
            toast("hx_deepseek_save_chat_failed", "Couldn't save the chat");
            return;
        }
        Context context = PatchSettings.applicationContext();
        try (OutputStream output = context.getContentResolver().openOutputStream(document, "wt")) {
            if (output == null) {
                throw new IOException("No output stream for the chosen document");
            }
            output.write(html.getBytes(StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Writing HTML chat failed", ex);
            toast("hx_deepseek_save_chat_failed", "Couldn't save the chat");
            return;
        }
        toast("hx_deepseek_save_chat_saved", "Chat saved");
    }

    private static void toast(String name, String english) {
        new Handler(Looper.getMainLooper()).post(() -> {
            Context context = PatchSettings.applicationContext();
            if (context != null) {
                Toast.makeText(context, MenuStrings.text(context, name, english), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
