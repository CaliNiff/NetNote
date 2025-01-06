package client.scenes;

import client.utils.SearchUtils;
import client.utils.ServerUtils;
import commons.*;

import commons.SearchQuery;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class SearchCtrl {
    private final ServerUtils serverUtils;
    private final SearchQuery searchBar;
    private List<NoteSummary> searchList;
    /**
     * strictly use searchCtrl with an object to remain loyal to the other ctrl schemes
     * @param serverUtils the server-client contact
     */
    @Inject
    public SearchCtrl(ServerUtils serverUtils, SearchQuery searchBar) {
        this.serverUtils = serverUtils;
        this.searchBar = searchBar;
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
     */
    void search() {
        searchList = new ArrayList<>();

        List<NoteCollection> noteList = serverUtils.getAllCollections();
        for (NoteCollection noteCollection : noteList) {
            List<Note> notes = noteCollection.getNotes();
            for (Note note : notes) {
                List<Integer> resultTitle = SearchUtils.search(note.getTitle(), searchBar);
                List<Integer> resultContent = SearchUtils.search(note.getContent(), searchBar);
                if (!resultTitle.isEmpty() || !resultContent.isEmpty()) {
                    note.setTitle(note.getTitle() + " (" + (resultTitle.size() + resultContent.size()) + " found)");
                    NoteSummary noteSummary = new NoteSummary(note,resultTitle,resultContent);
                    searchList.add(noteSummary);
                }
            }
        }
        //For now this just takes the first NoteCollection it finds (i.e. Main Collection)
        //TODO: modify the code below to work for multiple note collections once they're implemented
    }
}
