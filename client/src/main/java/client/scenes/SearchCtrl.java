package client.scenes;

import client.utils.SearchUtils;


import commons.*;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class SearchCtrl {
    private SearchQuery searchBar;
    private List<NoteSummary> searchList;
    private List <Note> notes;
    private SearchUtils searchUtils;

    /**
     * a search ctrl object
     * @param searchBar the query
     * @param notes the list of notes
     */
    @Inject
    public SearchCtrl(SearchQuery searchBar, List <Note> notes) {
        this.searchBar = searchBar;
        this.notes = notes;
        searchUtils = new SearchUtils();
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
    public void search() {
        searchList = new ArrayList<>();
        for (Note note : notes) {
            int matches = searchUtils.search(note.getTitle(), searchBar) +
                    searchUtils.search(note.getContent(), searchBar);
            if (matches > 0) {
                String title = note.getTitle();
                note.setTitle(note.getTitle() + " (" + matches + " found)");
                NoteSummary noteSummary = new NoteSummary(note);
                note.setTitle(title);
                searchList.add(noteSummary);
            }
        }
    }
}
