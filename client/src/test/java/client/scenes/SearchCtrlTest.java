package client.scenes;

import commons.NoteCollection;
import commons.Range;
import commons.SearchQuery;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchCtrlTest {
    private SearchCtrl sut;


    @Test
    public void basicTests() {
        sut = new SearchCtrl(null,new SearchQuery("xx",true,true), new NoteCollection());
        assertEquals(List.of(new Range(1,3), new Range(4,6)), sut.allPoints(List.of(1,4)));
    }

    @Test
    public void intertwinedTests() {
        sut = new SearchCtrl(null,new SearchQuery("xxx ",true,true), new NoteCollection());
        assertEquals(List.of(new Range(0,6)),sut.allPoints(List.of(0,2)));
    }

    @Test
    public void superInterTwinedTests() {
        sut = new SearchCtrl(null,new SearchQuery("xxx   ",true,true), new NoteCollection());
        assertEquals(List.of(new Range(0,10)),sut.allPoints(List.of(0,1,2,3,4)));
    }
    @Test
    public void disjointTests() {
        sut = new SearchCtrl(null,new SearchQuery("xxx",true,true), new NoteCollection());
        assertEquals(List.of(new Range(0,3), new Range(4,7)),sut.allPoints(List.of(0,4)));
    }
}
