package client;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
public class MiscUtilTest {

    @Test
    void searchMatchesTrueTests() {
        assertTrue(MiscUtil.checkSearchMatch("a Example","Example",2));
        assertTrue(MiscUtil.checkSearchMatch( " Paul", "Paul",1));
        assertTrue(MiscUtil.checkSearchMatch( "Amogus", "Amogus",0));
    }

    @Test
    void searchMatchesFalseTests() {
        assertFalse(MiscUtil.checkSearchMatch("Example","Example",2));
        assertFalse(MiscUtil.checkSearchMatch( " Paul", "Paul",0));
        assertFalse(MiscUtil.checkSearchMatch( "PaulLevanovskiPlm", "PaulLevanosvki",0));
        assertFalse(MiscUtil.checkSearchMatch("a Example","Example",1));
    }

    @Test
    void isWhiteSpaceTests() {
        assertTrue(MiscUtil.isWhiteSpace(' '));
        assertTrue(MiscUtil.isWhiteSpace('\n'));
        assertFalse(MiscUtil.isWhiteSpace('-'));
        assertFalse(MiscUtil.isWhiteSpace('_'));
    }

    @Test
    void checkPrefixSuffixTrueTests(){
        assertTrue(MiscUtil.checkPrefixSuffix("Example", "Example",0));
        assertTrue(MiscUtil.checkPrefixSuffix(" Example ", "Example",1));
        assertTrue(MiscUtil.checkPrefixSuffix(" Example\n", "Example",1));
        assertTrue(MiscUtil.checkPrefixSuffix(" \nExample", "Example",2));
        assertTrue(MiscUtil.checkPrefixSuffix("s Example ", " Example ",1));
    }

    @Test
    void checkPrefixSuffixFalseTests(){
        assertFalse(MiscUtil.checkPrefixSuffix("Examples", "Example",0));

        assertFalse(MiscUtil.checkPrefixSuffix("sExample", "Example",1));
    }

    @Test
    void MatchCaseTest() {
        var v = MiscUtil.search("eXamPLe", "ExAmPle", true, false);
        ArrayList<Integer> v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = MiscUtil.search("ExaMplE", "ExAmPle", false, false);
        v_check = new ArrayList<>(List.of(0));
        assertEquals(v_check, v);
    }

    @Test
    void wholeWordTest() {
        var v = MiscUtil.search("eXamPLe", "ExAmPle", true, true);
        ArrayList<Integer> v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = MiscUtil.search(" ExaMplEs", "ExAmPle", false, true);
        v_check = new ArrayList<>(List.of());
        assertEquals(v_check, v);

        v = MiscUtil.search(" ExaMplE\n", "ExAmPle", false, true);
        v_check = new ArrayList<>(List.of(1));
        assertEquals(v_check, v);


    }

    @Test
    void MultipleWordsTest() {
        var v = MiscUtil.search("ax\nEx el ex Exs", "Ex", false, false);
        ArrayList<Integer> v_check = new ArrayList<>(List.of(3, 9, 12));
        assertEquals(v_check,v);

        v = MiscUtil.search(" 12312", "12", true, false );
        v_check = new ArrayList<>(List.of(1,4));
        assertEquals(v_check, v);
    }

}