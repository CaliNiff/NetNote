package client.utils;

import client.scenes.NoteOverviewCtrl;
import com.google.inject.Inject;
import commons.NoteCollection;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownParser {

    private static NoteOverviewCtrl overviewCtrl;

    public static void setOverviewCtrl(NoteOverviewCtrl overviewCtrl) {
        MarkdownParser.overviewCtrl = overviewCtrl;
    }

    public static String parse(String s){
        /// Code written with the help of the commonmark documentation - https://github.com/commonmark/commonmark-java/blob/main/commonmark/src/main/java/org/commonmark/parser/Parser.java
        s = parseOutTagsAndLinks(s);
        Parser parser = Parser.builder().build();
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(parser.parse(s));
    }

    public static String parseOutTagsAndLinks(String s) {
        s = s.replaceAll("#(\\w+)", "<a href=\"/tags/$1\" class=\"tag\" onclick=\"alert('tag:$1')\">#$1</a>");
        Pattern pattern = Pattern.compile("\\[\\[(.*?)\\]\\]");
        Matcher matcher = pattern.matcher(s);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String noteTitle = matcher.group(1);
            boolean isValid = overviewCtrl.linkExists(noteTitle);
            String replacement;
            if (isValid) {
                replacement = String.format("<a href=\"/notes/%s\" class=\"note-link\" onclick=\"alert('link:%s')\">%s</a>",
                        noteTitle, noteTitle, noteTitle);
            } else {
                replacement = String.format("<a href=\"/notes/%s\" class=\"note-link missing\">%s</a>",
                        noteTitle, noteTitle);
            }
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);
        s = sb.toString();
        return s;
    }


    public static void displayMarkdownPreview(WebView markdownPreview, String text) {
        String htmlText = MarkdownParser.parse(text);
        markdownPreview.getEngine().loadContent(htmlText, "text/html");
    }

    public static void loadCss(WebView markdownPreview, String css) {
        WebEngine webEngine = markdownPreview.getEngine();
        webEngine.documentProperty().addListener((_, _, _) -> webEngine.executeScript(
                "var style = document.createElement('style');" +
                        "style.innerHTML = `" + css + "`;" +
                        "document.head.appendChild(style);"
        ));
    }
}
