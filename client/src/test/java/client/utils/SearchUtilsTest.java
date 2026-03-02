package client.utils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
public class SearchUtilsTest {

    @Test
    void searchMatchesTrueTests() {
        Assertions.assertTrue(SearchUtils.checkSearchMatch("a Example","Example",2));
        Assertions.assertTrue(SearchUtils.checkSearchMatch( " Paul", "Paul",1));
        Assertions.assertTrue(SearchUtils.checkSearchMatch( "Amogus", "Amogus",0));
    }

    @Test
    void searchMatchesFalseTests() {
        Assertions.assertFalse(SearchUtils.checkSearchMatch("Example","Example",2));
        Assertions.assertFalse(SearchUtils.checkSearchMatch( " Paul", "Paul",0));
        Assertions.assertFalse(SearchUtils.checkSearchMatch( "PaulLevanovskiPlm", "PaulLevanosvki",0));
        Assertions.assertFalse(SearchUtils.checkSearchMatch("a Example","Example",1));
    }

    @Test
    void isWhiteSpaceTests() {
        Assertions.assertTrue(SearchUtils.isWhiteSpace(' '));
        Assertions.assertTrue(SearchUtils.isWhiteSpace('\n'));
        Assertions.assertFalse(SearchUtils.isWhiteSpace('-'));
        Assertions.assertFalse(SearchUtils.isWhiteSpace('_'));
    }

    @Test
    void checkPrefixSuffixTrueTests(){
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix("Example", "Example",0));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix(" Example ", "Example",1));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix(" Example\n", "Example",1));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix(" \nExample", "Example",2));
        Assertions.assertTrue(SearchUtils.checkPrefixSuffix("s Example ", " Example ",1));
    }

    @Test
    void checkPrefixSuffixFalseTests(){
        Assertions.assertFalse(SearchUtils.checkPrefixSuffix("Examples", "Example",0));

        Assertions.assertFalse(SearchUtils.checkPrefixSuffix("sExample", "Example",1));
    }

    @Test
    void MatchCaseTest() {
        var v = SearchUtils.search("eXamPLe", "ExAmPle", true, false);
        ArrayList<Integer> v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = SearchUtils.search("ExaMplE", "ExAmPle", false, false);
        v_check = new ArrayList<>(List.of(0));
        assertEquals(v_check, v);
    }

    @Test
    void wholeWordTest() {
        var v = SearchUtils.search("eXamPLe", "ExAmPle", true, true);
        ArrayList<Integer> v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = SearchUtils.search(" ExaMplEs", "ExAmPle", false, true);
        v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = SearchUtils.search(" ExaMplE\n", "ExAmPle", false, true);
        v_check = new ArrayList<>(List.of(1));
        assertEquals(v_check, v);


    }

    @Test
    void MultipleWordsTest() {
        var v = SearchUtils.search("ax\nEx el ex Exs", "Ex", false, false);
        ArrayList<Integer> v_check = new ArrayList<>(List.of(3, 9, 12));
        assertEquals(v_check,v);

        v = SearchUtils.search(" 12312", "12", true, false );
        v_check = new ArrayList<>(List.of(1,4));
        assertEquals(v_check, v);
    }

}