/*
 * Copyright © 2026 ferhadnecef
 * https://github.com/ferhadnecef/morphe-deepseek
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hxreborn.extension.deepseek.chat.exportmarkdown;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ChatHtml {

    private static final Pattern CODE_BLOCK = Pattern.compile("```([a-zA-Z0-9_-]*)\\n([\\s\\S]*?)```");

    private static final Pattern INLINE_CODE = Pattern.compile("`([^`\\n]+)`");

    private static final Pattern BOLD = Pattern.compile("\\*\\*([^*\\n]+)\\*\\*");

    private ChatHtml() {
    }

    static String fileName(String heading, long now, java.util.TimeZone zone) {
        String md = ChatMarkdown.fileName(heading, now, zone);
        return md.endsWith(".md") ? md.substring(0, md.length() - 3) + ".html" : md + ".html";
    }

    static String format(List<ExportedMessage> messages, String exported) {
        String title = esc(ChatMarkdown.heading(messages));
        StringBuilder sb = new StringBuilder(4096);
        sb.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">")
            .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
            .append("<title>").append(title).append("</title><style>")
            .append(":root{--bg:#0b1014;--card:#121920;--user:#14362d;--bd:#22313f;--fg:#e8eef4;--mut:#8fa3b5;--ac:#10a37f}")
            .append("@media(prefers-color-scheme:light){:root{--bg:#f5f7f9;--card:#fff;--user:#e6f4ef;--bd:#dce3ea;--fg:#16202a;--mut:#5b6b7a}}")
            .append("*{box-sizing:border-box}body{margin:0;padding:20px 14px;background:var(--bg);color:var(--fg);")
            .append("font:15px/1.65 system-ui,-apple-system,sans-serif}.wrap{max-width:780px;margin:0 auto}")
            .append("h1{font-size:1.35rem;margin:0 0 4px}.meta{color:var(--mut);font-size:.85rem;margin-bottom:18px}")
            .append(".msg{background:var(--card);border:1px solid var(--bd);border-radius:16px;padding:14px 16px;margin-bottom:12px}")
            .append(".msg.u{background:var(--user)}.role{font:700 .78rem/1 system-ui,sans-serif;color:var(--ac);margin-bottom:8px;text-transform:uppercase}")
            .append(".body{white-space:pre-wrap;word-break:break-word}pre{background:#090d11;color:#e6edf3;padding:12px;border-radius:10px;overflow-x:auto;font:13px/1.5 ui-monospace,monospace}")
            .append("code{background:rgba(127,127,127,.18);padding:1px 5px;border-radius:5px;font-family:ui-monospace,monospace}")
            .append("pre code{background:none;padding:0}@media print{body{background:#fff;color:#000}.msg{break-inside:avoid}}")
            .append("</style></head><body><div class=\"wrap\"><h1>").append(title)
            .append("</h1><div class=\"meta\">Exported ").append(esc(exported)).append("</div>");
        for (ExportedMessage message : messages) {
            String body = ChatMarkdown.body(message);
            if (body.isEmpty()) {
                continue;
            }
            sb.append("<section class=\"msg").append(message.fromUser ? " u" : "").append("\" dir=\"auto\">")
                .append("<div class=\"role\">").append(message.fromUser ? "You" : "DeepSeek").append("</div>")
                .append("<div class=\"body\">").append(renderBody(body)).append("</div></section>");
        }
        sb.append("</div></body></html>");
        return sb.toString();
    }

    private static String renderBody(String body) {
        Matcher m = CODE_BLOCK.matcher(body);
        StringBuffer out = new StringBuffer();
        while (m.find()) {
            String code = esc(m.group(2));
            m.appendReplacement(out, Matcher.quoteReplacement("<pre><code>" + code + "</code></pre>"));
        }
        m.appendTail(out);
        String html = out.toString();
        // Escape text segments outside <pre><code>...</code></pre>
        String[] parts = html.split("(<pre><code>[\\s\\S]*?</code></pre>)");
        Matcher preMatcher = Pattern.compile("<pre><code>[\\s\\S]*?</code></pre>").matcher(html);
        StringBuilder res = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            res.append(formatInline(esc(parts[i])));
            if (preMatcher.find()) {
                res.append(preMatcher.group());
            }
        }
        while (preMatcher.find()) {
            res.append(preMatcher.group());
        }
        return res.toString();
    }

    private static String formatInline(String escaped) {
        String s = INLINE_CODE.matcher(escaped).replaceAll("<code>$1</code>");
        return BOLD.matcher(s).replaceAll("<strong>$1</strong>");
    }

    private static String esc(String raw) {
        return raw.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }

}
