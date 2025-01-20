package client.utils;

import commons.SearchQuery;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SearchUtilsTest {
    private static SearchUtils searchUtils;

    @BeforeAll
    public static void setup(){
        searchUtils = new SearchUtils();
    }
    @Test
    void testSearchMatches_Test() {
        Assertions.assertTrue(searchUtils.checkSearchMatch("a Example", "Example", 2));
        Assertions.assertTrue(searchUtils.checkSearchMatch(" Paul", "Paul", 1));
        Assertions.assertTrue(searchUtils.checkSearchMatch("Amogus", "Amogus", 0));
        Assertions.assertTrue(searchUtils.checkSearchMatch("Test123 Test", "Test123", 0));
        Assertions.assertTrue(searchUtils.checkSearchMatch("testing123 test", "test", 11));
    }

    @Test
    void testSearchMatches_False() {
        Assertions.assertFalse(searchUtils.checkSearchMatch("Example", "Example", 2));
        Assertions.assertFalse(searchUtils.checkSearchMatch(" Paul", "Paul", 0));
        Assertions.assertFalse(searchUtils.checkSearchMatch("PaulLevanovskiPlm", "PaulLevanosvki", 0));
        Assertions.assertFalse(searchUtils.checkSearchMatch("a Example", "Example", 1));
        Assertions.assertFalse(searchUtils.checkSearchMatch("12345", "2345", 0));
        Assertions.assertFalse(searchUtils.checkSearchMatch("CaseSensitiveTest", "casesensitive", 0));
    }

    @Test
    void testIsWhiteSpace() {
        Assertions.assertTrue(searchUtils.isWhiteSpace(' '));
        Assertions.assertTrue(searchUtils.isWhiteSpace('\n'));
        Assertions.assertTrue(searchUtils.isWhiteSpace('\r'));
        Assertions.assertFalse(searchUtils.isWhiteSpace('a'));
        Assertions.assertFalse(searchUtils.isWhiteSpace('-'));
        Assertions.assertFalse(searchUtils.isWhiteSpace('_'));
    }

    @Test
    void testCheckPrefixSuffix_True() {
        Assertions.assertTrue(searchUtils.checkPrefixSuffix("Example", "Example", 0));
        Assertions.assertTrue(searchUtils.checkPrefixSuffix(" Example ", "Example", 1));
        Assertions.assertTrue(searchUtils.checkPrefixSuffix(" Example\n", "Example", 1));
        Assertions.assertTrue(searchUtils.checkPrefixSuffix(" \nExample", "Example", 2));
        Assertions.assertTrue(searchUtils.checkPrefixSuffix("s Example ", " Example ", 1));
        Assertions.assertTrue(searchUtils.checkPrefixSuffix("    Exa", "Exa", 4));
        Assertions.assertTrue(searchUtils.checkPrefixSuffix("   test ", "test", 3));
    }

    @Test
    void testCheckPrefixSuffix_False() {
        Assertions.assertFalse(searchUtils.checkPrefixSuffix("Examples", "Example", 0));
        Assertions.assertFalse(searchUtils.checkPrefixSuffix("sExample", "Example", 1));
        Assertions.assertFalse(searchUtils.checkPrefixSuffix("notMatchExample", "Example", 3));
        Assertions.assertFalse(searchUtils.checkPrefixSuffix("    no match", "match", 5));
    }

    @Test
    void testMatchCase() {
        int v = searchUtils.search("eXamPLe", new SearchQuery("ExAmPle", true, false));
        assertEquals(0, v);

        v = searchUtils.search("ExaMplE", new SearchQuery("ExAmPle", false, false));
        assertEquals(1, v);

        v = searchUtils.search("HeLlO", new SearchQuery("hello", false, false));
        assertEquals(1, v);

        v = searchUtils.search("caseTEST", new SearchQuery("caseTest", true, false));
        assertEquals(0, v);
    }

    @Test
    void testWholeWord() {
        int v = searchUtils.search("eXamPLe", new SearchQuery("ExAmPle", true, true));
        assertEquals(0, v);

        v = searchUtils.search(" ExaMplEs", new SearchQuery("ExAmPle", false, true));
        assertEquals(0, v);

        v = searchUtils.search(" ExaMplE\n", new SearchQuery("ExAmPle", false, true));
        assertEquals(1, v);

        v = searchUtils.search("ExampleExample", new SearchQuery("Example", false, false));
        assertEquals(2, v);

        v = searchUtils.search("dog cat dog", new SearchQuery("dog", false, true));
        assertEquals(2, v);
    }

    @Test
    void testMultipleWords() {
        int v = searchUtils.search("ax\nEx el ex Exs", new SearchQuery("Ex", false, false));
        assertEquals(3, v);

        v = searchUtils.search(" 12312", new SearchQuery("12", true, false));
        assertEquals(2, v);

        v = searchUtils.search("I love testing and testing is fun", new SearchQuery("test", false, false));
        assertEquals(2, v);

        v = searchUtils.search("hello world", new SearchQuery("world", false, true));
        assertEquals(1, v);
    }

    @Test
    void testEdgeCases() {
        int v = searchUtils.search("", new SearchQuery("Test", false, false));
        assertEquals(0, v);

        v = searchUtils.search("SingleWord", new SearchQuery("Single", true, false));
        assertEquals(1, v);

        v = searchUtils.search("OnlyOne", new SearchQuery("OnlyOne", true, true));
        assertEquals(1, v);

        v = searchUtils.search("123 456 789", new SearchQuery("456", true, true));
        assertEquals(1, v);

        v = searchUtils.search("longtextwithoutspaces", new SearchQuery("spaces", false, true));
        assertEquals(0, v);
    }
}
