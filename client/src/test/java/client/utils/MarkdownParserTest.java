package client.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MarkdownParserTest {

    private String paragraph(String msg){
        return "<p>" + msg + "</p>\n";
    }

    @Test
    void testHeaders(){

        assertEquals("<h1>headerExample</h1>\n",MarkdownParser.parse("# headerExample"));
        assertEquals("<h2>headerExample</h2>\n",MarkdownParser.parse("## headerExample"));
        assertEquals("<h3>headerExample</h3>\n",MarkdownParser.parse("### headerExample"));
        assertEquals("<h4>headerExample</h4>\n",MarkdownParser.parse("#### headerExample"));
        assertEquals("<h5>headerExample</h5>\n",MarkdownParser.parse("##### headerExample"));
        assertEquals("<h6>headerExample</h6>\n",MarkdownParser.parse("###### headerExample"));
    }

    @Test
    void textTextStyle(){
        assertEquals(paragraph("<em>italicExample</em>"),MarkdownParser.parse("_italicExample_"));
        assertEquals(paragraph("<em>italicExample</em>"),MarkdownParser.parse("*italicExample*"));
        assertEquals(paragraph("<strong>boldExample</strong>"),MarkdownParser.parse("__boldExample__"));
        assertEquals(paragraph("<strong>boldExample</strong>"),MarkdownParser.parse("**boldExample**"));
    }

    @Test
    void testIncorrectFormatting(){
        //assertEquals(paragraph("#headerExample"),MarkdownParser.parse("#headerExample")); <-- should parse these are tags
        assertEquals(paragraph("####### headerExample"),MarkdownParser.parse("####### headerExample"));
        assertEquals(MarkdownParser.parse("Amount of end lines doesn't matter\n\n\n\n\nRight?"),
                MarkdownParser.parse("Amount of end lines doesn't matter\n\nRight?"));
        assertEquals(paragraph("_ i_"), MarkdownParser.parse("_ i_"));
        assertEquals(paragraph("_ i _"), MarkdownParser.parse("_ i _"));
        assertEquals(paragraph("_i _"), MarkdownParser.parse("_i _"));
    }

    @Test
    void testEscapeSequence(){
        assertEquals(paragraph("_i_"),MarkdownParser.parse("\\_i\\_"));
        assertEquals(paragraph("\\"),MarkdownParser.parse("\\"));
    }

    @Test
    void testMisc(){
        assertEquals("<p>Just a paragraph</p>\n", MarkdownParser.parse("Just a paragraph"));
    }
    @Test
    void fullParseTest() {
        String initialInput = """
                # Sample Markdown
                
                This is some basic, sample markdown.
                
                ## Second Heading
                
                 * Unordered lists, and:
                  1. One
                  1. Two
                  1. Three
                 * More
                
                > Blockquote
                
                And **bold**, *italics*, and even *italics and later **bold***. Even ~~strikethrough~~. [A link](https://markdowntohtml.com) to somewhere.
                
                And code highlighting:
                
                ```js
                var foo = 'bar';
                
                function baz(s) {
                   return foo + ':' + s;
                }
                ```
                
                Or inline code like `var foo = 'bar';`.
                
                Or an image of bears
                
                ![bears](http://placebear.com/200/200)
                
                The end ...
                """;
        String correctOutput = """
                <h1>Sample Markdown</h1>
                <p>This is some basic, sample markdown.</p>
                <h2>Second Heading</h2>
                <ul>
                <li>Unordered lists, and:</li>
                </ul>
                <ol>
                <li>One</li>
                <li>Two</li>
                <li>Three</li>
                </ol>
                <ul>
                <li>More</li>
                </ul>
                <blockquote>
                <p>Blockquote</p>
                </blockquote>
                <p>And <strong>bold</strong>, <em>italics</em>, and even <em>italics and later <strong>bold</strong></em>. Even ~~strikethrough~~. <a href="https://markdowntohtml.com">A link</a> to somewhere.</p>
                <p>And code highlighting:</p>
                <pre><code class="language-js">var foo = 'bar';
                
                function baz(s) {
                   return foo + ':' + s;
                }
                </code></pre>
                <p>Or inline code like <code>var foo = 'bar';</code>.</p>
                <p>Or an image of bears</p>
                <p><img src="http://placebear.com/200/200" alt="bears" /></p>
                <p>The end ...</p>
                """;
        String finalOutput = MarkdownParser.parse(initialInput);
        assertEquals(finalOutput, correctOutput);
    }
}