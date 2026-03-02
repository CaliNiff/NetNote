package client.scenes;

import client.utils.SearchUtils;
import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import jakarta.inject.Inject;
import javafx.collections.FXCollections;
import javafx.scene.control.ListView;

import java.util.ArrayList;
import java.util.List;

public class SearchCtrl {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private ListView<NoteSummary> noteListView;

    /**
     * remake the scene to match what the search wants
     * @param mainCtrl the main scene
     * @param serverUtils the server-client contact
     * @param noteListView the notes that the user will see
     */
    @Inject
    public SearchCtrl(MainCtrl mainCtrl, ServerUtils serverUtils,
                      ListView<NoteSummary> noteListView) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
        this.noteListView = noteListView;
    }

    /**
     * modifies the list of notes on the front end depending on the search input
     * @param query the search input
     * @param Case whether letter case matters
     * @param Whole whether it should find whole word rather than any occurrence
     */
    void search(String query, boolean Case, boolean Whole) {
        List<NoteCollection> noteList = serverUtils.getAllCollections();
        List<NoteCollection> searchList = new ArrayList<>();
        for (NoteCollection noteCollection : noteList) {
            List<Note> searchNotes = new ArrayList<>();
            List<Note> notes = noteCollection.getNotes();
            for (Note note : notes) {
                List<Integer> resultTitle = SearchUtils.search(note.getTitle(), query, Case, Whole);
                List<Integer> resultContent = SearchUtils.search(note.getContent(), query, Case, Whole);
                if (!resultTitle.isEmpty() || !resultContent.isEmpty()) {
                    note.setTitle(note.getTitle() + " (" + (resultTitle.size() + resultContent.size()) + " found)");
                    searchNotes.add(note);
                }
            }
            NoteCollection searchCollection = new NoteCollection();
            searchCollection.setNotes(searchNotes);
            searchList.add(searchCollection);
            List<Long> ids = searchNotes.stream().map(Note::getId).toList();

            noteListView.setItems(FXCollections.observableArrayList(
                    noteListView.getItems().stream().filter(ns -> ids.contains(ns.getId())).toList()));

            break;
            //For now this just takes the first NoteCollection it finds (i.e. Main Collection)
            //TODO: modify the code below to work for multiple note collections once they're implemented
        }
    }
}
