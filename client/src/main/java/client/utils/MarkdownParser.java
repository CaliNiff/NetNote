package client.utils;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

public class MarkdownParser {
    public static String parse(String s){
        /// Code written with the help of the commonmark documentation - https://github.com/commonmark/commonmark-java/blob/main/commonmark/src/main/java/org/commonmark/parser/Parser.java
        Parser parser = Parser.builder().build();
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        return renderer.render(parser.parse(s));
    }
}
