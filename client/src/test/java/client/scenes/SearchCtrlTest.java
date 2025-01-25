package client.scenes;

import commons.Note;
import commons.NoteSummary;
import commons.SearchQuery;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchCtrlTest {
    @Test
    public void testSearch() {
        SearchQuery query = new SearchQuery("keyword", true,false);
        List<Note> notes = List.of(new Note("title","there is a keyword and a keyword and also keywords," +
                        " but also Keyword Keyword which should be ignored, as well.",3),
                                   new Note("title with keyword", "none here",2));
        SearchCtrl searchCtrl = new SearchCtrl(query, notes);
        searchCtrl.search();
        List<NoteSummary> notesReceived = searchCtrl.getSearchList();

        assertNotNull(notesReceived, "Notes received shouldn't be null");
        assertEquals(List.of(3L,2L),notesReceived.stream().map(NoteSummary::getId).toList(),
                "Notes should be properly remembered");

        assertEquals("title (3 found)",notesReceived.getFirst().getTitle(),
                "There should be 3 instances found.");
        assertEquals("title with keyword (1 found)", notesReceived.getLast().getTitle(),
                "Title should also be counted in.");

        query = new SearchQuery("keyword", false, true);
        searchCtrl = new SearchCtrl(query,notes);
        searchCtrl.search();
        notesReceived = searchCtrl.getSearchList();

        assertNotNull(notesReceived, "Notes received shouldn't be null");
        assertEquals("title (4 found)",notesReceived.getFirst().getTitle(),
                "search filters should be taken into consideration");
    }
}
