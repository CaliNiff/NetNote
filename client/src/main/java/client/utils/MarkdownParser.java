package client.utils;

import client.scenes.NoteOverviewCtrl;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownParser {
    private static NoteOverviewCtrl overviewCtrl;

    public static void setOverviewCtrl(NoteOverviewCtrl overviewCtrl) {
        MarkdownParser.overviewCtrl = overviewCtrl;
    }

    public static String parse(String s){
        /// Code written with the help of the commonmark documentation - https://github.com/commonmark/commonmark-java/blob/main/commonmark/src/main/java/org/commonmark/parser/Parser.java
        if(overviewCtrl != null) s = parseOutTagsAndLinks(s);
        Parser parser = Parser.builder().build();
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(parser.parse(s));
    }

    public static String parseOutTagsAndLinks(String s){
        overviewCtrl.setNoteTags(getNoteTags(s));
        return s.replaceAll("#(\\w+)", "<a href=\"/tags/$1\" class=\"tag\" onclick=\"alert('$1')\">#$1</a>");
    }

    public static List<String> getNoteTags(String s){
        List<String> tags = new ArrayList<>();

        Pattern pattern = Pattern.compile("#(\\w+)");
        Matcher matcher = pattern.matcher(s);

        while (matcher.find()) {
            tags.add(matcher.group(1));
        }
        return tags;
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
