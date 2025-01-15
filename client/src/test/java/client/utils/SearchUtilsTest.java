package client.utils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
public class SearchUtilsTest {

    @Test
    void testSearchMatches_Test() {
        Assertions.assertTrue(SearchUtils.checkSearchMatch("a Example","Example",2));
        Assertions.assertTrue(SearchUtils.checkSearchMatch( " Paul", "Paul",1));
        Assertions.assertTrue(SearchUtils.checkSearchMatch( "Amogus", "Amogus",0));
        Assertions.assertTrue(SearchUtils.checkSearchMatch("Test123 Test", "Test123", 0));
        Assertions.assertTrue(SearchUtils.checkSearchMatch("testing123 test", "test", 11));
    }

    @Test
    void testSearchMatches_False() {
        Assertions.assertFalse(SearchUtils.checkSearchMatch("Example","Example",2));
        Assertions.assertFalse(SearchUtils.checkSearchMatch( " Paul", "Paul",0));
        Assertions.assertFalse(SearchUtils.checkSearchMatch( "PaulLevanovskiPlm", "PaulLevanosvki",0));
        Assertions.assertFalse(SearchUtils.checkSearchMatch("a Example","Example",1));
        Assertions.assertFalse(SearchUtils.checkSearchMatch("12345", "2345", 0));
        Assertions.assertFalse(SearchUtils.checkSearchMatch("CaseSensitiveTest", "casesensitive", 0));
    }

    @Test
    void testIsWhiteSpace() {
        Assertions.assertTrue(SearchUtils.isWhiteSpace(' '));
        Assertions.assertTrue(SearchUtils.isWhiteSpace('\n'));
        Assertions.assertTrue(SearchUtils.isWhiteSpace('\r'));
        Assertions.assertFalse(SearchUtils.isWhiteSpace('a'));
        Assertions.assertFalse(SearchUtils.isWhiteSpace('-'));
        Assertions.assertFalse(SearchUtils.isWhiteSpace('_'));
    }

    @Test
    void testCheckPrefixSuffix_True(){
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix("Example", "Example",0));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix(" Example ", "Example",1));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix(" Example\n", "Example",1));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix(" \nExample", "Example",2));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix("s Example ", " Example ",1));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix("    Exa", "Exa", 4));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix("   test ", "test", 3));
    }

    @Test
    void testCheckPrefixSuffix_False(){
        Assertions.assertFalse(SearchUtils.checkPrefixSuffix("Examples", "Example",0));
        Assertions.assertFalse(SearchUtils.checkPrefixSuffix("sExample", "Example",1));
        Assertions.assertFalse(SearchUtils.checkPrefixSuffix("notMatchExample", "Example", 3));
        Assertions.assertFalse(SearchUtils.checkPrefixSuffix("    no match", "match", 5));
    }

    @Test
    void testMatchCase() {
        var v = SearchUtils.search("eXamPLe", "ExAmPle", true, false);
        ArrayList<Integer> v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = SearchUtils.search("ExaMplE", "ExAmPle", false, false);
        v_check = new ArrayList<>(List.of(0));
        assertEquals(v_check, v);

        v = SearchUtils.search("HeLlO", "hello", false, false);
        v_check = new ArrayList<>(List.of(0));
        assertEquals(v_check, v);

        v = SearchUtils.search("caseTEST", "caseTest", true, false);
        v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);
    }

    @Test
    void testWholeWord() {
        var v = SearchUtils.search("eXamPLe", "ExAmPle", true, true);
        ArrayList<Integer> v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = SearchUtils.search(" ExaMplEs", "ExAmPle", false, true);
        v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = SearchUtils.search(" ExaMplE\n", "ExAmPle", false, true);
        v_check = new ArrayList<>(List.of(1));
        assertEquals(v_check, v);

        v = SearchUtils.search("ExampleExample", "Example", false, false);
        v_check = new ArrayList<>(List.of(0, 7));
        assertEquals(v_check, v);

        v = SearchUtils.search("dog cat dog", "dog", false, true);
        v_check = new ArrayList<>(List.of(0, 8));
        assertEquals(v_check, v);
    }

    @Test
    void testMultipleWords() {
        var v = SearchUtils.search("ax\nEx el ex Exs", "Ex", false, false);
        ArrayList<Integer> v_check = new ArrayList<>(List.of(3, 9, 12));
        assertEquals(v_check,v);

        v = SearchUtils.search(" 12312", "12", true, false );
        v_check = new ArrayList<>(List.of(1,4));
        assertEquals(v_check, v);

        v = SearchUtils.search("I love testing and testing is fun", "test", false, false);
        v_check = new ArrayList<>(List.of(7, 19));
        assertEquals(v_check, v);

        v = SearchUtils.search("hello world", "world", false, true);
        v_check = new ArrayList<>(List.of(6));
        assertEquals(v_check, v);
    }

    @Test
    void testEdgeCases() {
        var v = SearchUtils.search("", "Test", false, false);
        ArrayList<Integer> v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = SearchUtils.search("SingleWord", "Single", true, false);
        v_check = new ArrayList<>(List.of(0));
        assertEquals(v_check, v);

        v = SearchUtils.search("OnlyOne", "OnlyOne", true, true);
        v_check = new ArrayList<>(List.of(0));
        assertEquals(v_check, v);

        v = SearchUtils.search("123 456 789", "456", true, true);
        v_check = new ArrayList<>(List.of(4));
        assertEquals(v_check, v);

        v = SearchUtils.search("longtextwithoutspaces", "spaces", false, true);
        v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);
    }

}