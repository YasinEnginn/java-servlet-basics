package com.example.servletdemo;

public final class ServletUtilities {

    private ServletUtilities() {
        // Utility class.
    }

    // Ref: 02-Servlet-Basics.pdf, p.16 - repeated HTML setup can live in a helper class.
    public static String headWithTitle(String title) {
        return "<!DOCTYPE html>\n"
                + "<html lang=\"en\">\n"
                + "<head>\n"
                + "  <meta charset=\"UTF-8\"/>\n"
                + "  <title>" + escapeHtml(title) + "</title>\n"
                + "  <style>\n"
                + "    body { background: #fdf5e6; color: #1f2933; font-family: Arial, Helvetica, sans-serif; margin: 2rem; }\n"
                + "    h1, h2 { color: #7c2d12; }\n"
                + "    .card { background: #ffffff; border: 1px solid #e5dccf; border-radius: 12px; padding: 1.25rem; margin-bottom: 1rem; }\n"
                + "    label { display: block; font-weight: bold; margin-top: 0.75rem; }\n"
                + "    input, textarea { width: 100%; max-width: 32rem; padding: 0.65rem; margin-top: 0.25rem; border: 1px solid #cbd2d9; border-radius: 8px; box-sizing: border-box; }\n"
                + "    button { margin-top: 1rem; padding: 0.7rem 1.1rem; border: none; border-radius: 8px; background: #b45309; color: #ffffff; cursor: pointer; }\n"
                + "    .secondary { background: #475569; }\n"
                + "    .button-row { display: flex; flex-wrap: wrap; gap: 0.75rem; }\n"
                + "    ul { line-height: 1.7; }\n"
                + "    .muted { color: #52606d; }\n"
                + "    a { color: #9a3412; }\n"
                + "    table { border-collapse: collapse; width: 100%; }\n"
                + "    th, td { border: 1px solid #d8cfc2; padding: 0.7rem; text-align: left; vertical-align: top; }\n"
                + "    th { background: #f7efe5; width: 16rem; }\n"
                + "    code { background: #f3f4f6; padding: 0.1rem 0.35rem; border-radius: 4px; }\n"
                + "  </style>\n"
                + "</head>\n";
    }

    public static String pageStart(String title) {
        return headWithTitle(title) + "<body>\n";
    }

    public static String pageEnd() {
        return "</body>\n</html>\n";
    }

    public static String cardStart(String title) {
        StringBuilder html = new StringBuilder("  <div class=\"card\">\n");
        if (title != null && !title.trim().isEmpty()) {
            html.append("    <h2>").append(escapeHtml(title)).append("</h2>\n");
        }
        return html.toString();
    }

    public static String cardEnd() {
        return "  </div>\n";
    }

    public static String listItem(String label, String value, String defaultValue) {
        return "      <li><strong>" + escapeHtml(label) + ":</strong> "
                + valueOrDefault(value, defaultValue) + "</li>\n";
    }

    public static String tableRow(String label, String value, String defaultValue) {
        return "        <tr><th>" + escapeHtml(label) + "</th><td>"
                + valueOrDefault(value, defaultValue) + "</td></tr>\n";
    }

    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }

        StringBuilder escaped = new StringBuilder(input.length());
        for (char current : input.toCharArray()) {
            switch (current) {
                case '&':
                    escaped.append("&amp;");
                    break;
                case '<':
                    escaped.append("&lt;");
                    break;
                case '>':
                    escaped.append("&gt;");
                    break;
                case '"':
                    escaped.append("&quot;");
                    break;
                case '\'':
                    escaped.append("&#39;");
                    break;
                default:
                    escaped.append(current);
                    break;
            }
        }
        return escaped.toString();
    }

    public static String valueOrDefault(String value, String defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return escapeHtml(defaultValue);
        }
        return escapeHtml(value.trim());
    }
}
