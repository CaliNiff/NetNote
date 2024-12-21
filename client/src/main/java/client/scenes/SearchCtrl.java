package client.scenes;

import client.utils.SearchUtils;
import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;

import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class SearchCtrl {
    private final ServerUtils serverUtils;
    private List<NoteSummary> searchList;
    /**
     * strictly use searchCtrl with an object to remain loyal to the other ctrl schemes
     * @param serverUtils the server-client contact
     */
    @Inject
    public SearchCtrl(ServerUtils serverUtils) {
        this.serverUtils = serverUtils;
        searchList = new ArrayList<>();
    }

    /**
     * get the list of search matches found
     * @return the list
     */
    public List<NoteSummary> getSearchList() {
        return searchList;
    }

    /**
     * modifies the list of notes on the front end depending on the search input
     * @param query the search input
     * @param Case whether letter case matters
     * @param Whole whether it should find whole word rather than any occurrence
     */
    void search(String query, boolean Case, boolean Whole) {
        searchList = new ArrayList<>();

        List<NoteCollection> noteList = serverUtils.getAllCollections();
        for (NoteCollection noteCollection : noteList) {
            List<Note> notes = noteCollection.getNotes();
            for (Note note : notes) {
                List<Integer> resultTitle = SearchUtils.search(note.getTitle(), query, Case, Whole);
                List<Integer> resultContent = SearchUtils.search(note.getContent(), query, Case, Whole);
                if (!resultTitle.isEmpty() || !resultContent.isEmpty()) {
                    note.setTitle(note.getTitle() + " (" + (resultTitle.size() + resultContent.size()) + " found)");
                    NoteSummary noteSummary = new NoteSummary(note);
                    searchList.add(noteSummary);
                }
            }
        }
        //For now this just takes the first NoteCollection it finds (i.e. Main Collection)
        //TODO: modify the code below to work for multiple note collections once they're implemented
    }
}
