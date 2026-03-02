package client.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MarkdownParserTest {

    @Test
    void parseTest() {
        String initialInput = "# Sample Markdown\n" +
                "\n" +
                "This is some basic, sample markdown.\n" +
                "\n" +
                "## Second Heading\n" +
                "\n" +
                " * Unordered lists, and:\n" +
                "  1. One\n" +
                "  1. Two\n" +
                "  1. Three\n" +
                " * More\n" +
                "\n" +
                "> Blockquote\n" +
                "\n" +
                "And **bold**, *italics*, and even *italics and later **bold***. Even ~~strikethrough~~. [A link](https://markdowntohtml.com) to somewhere.\n" +
                "\n" +
                "And code highlighting:\n" +
                "\n" +
                "```js\n" +
                "var foo = 'bar';\n" +
                "\n" +
                "function baz(s) {\n" +
                "   return foo + ':' + s;\n" +
                "}\n" +
                "```\n" +
                "\n" +
                "Or inline code like `var foo = 'bar';`.\n" +
                "\n" +
                "Or an image of bears\n" +
                "\n" +
                "![bears](http://placebear.com/200/200)\n" +
                "\n" +
                "The end ...\n";
        String correctOutput = "<h1>Sample Markdown</h1>\n" +
                "<p>This is some basic, sample markdown.</p>\n" +
                "<h2>Second Heading</h2>\n" +
                "<ul>\n" +
                "<li>Unordered lists, and:</li>\n" +
                "</ul>\n" +
                "<ol>\n" +
                "<li>One</li>\n" +
                "<li>Two</li>\n" +
                "<li>Three</li>\n" +
                "</ol>\n" +
                "<ul>\n" +
                "<li>More</li>\n" +
                "</ul>\n" +
                "<blockquote>\n" +
                "<p>Blockquote</p>\n" +
                "</blockquote>\n" +
                "<p>And <strong>bold</strong>, <em>italics</em>, and even <em>italics and later <strong>bold</strong></em>. Even ~~strikethrough~~. <a href=\"https://markdowntohtml.com\">A link</a> to somewhere.</p>\n" +
                "<p>And code highlighting:</p>\n" +
                "<pre><code class=\"language-js\">var foo = 'bar';\n" +
                "\n" +
                "function baz(s) {\n" +
                "   return foo + ':' + s;\n" +
                "}\n" +
                "</code></pre>\n" +
                "<p>Or inline code like <code>var foo = 'bar';</code>.</p>\n" +
                "<p>Or an image of bears</p>\n" +
                "<p><img src=\"http://placebear.com/200/200\" alt=\"bears\" /></p>\n" +
                "<p>The end ...</p>\n";
        String finalOutput = MarkdownParser.parse(initialInput);
        assertEquals(finalOutput, correctOutput);
    }
}