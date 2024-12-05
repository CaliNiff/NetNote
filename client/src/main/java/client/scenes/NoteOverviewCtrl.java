package client.scenes;

import client.utils.SearchUtils;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Note;
import commons.NoteCollection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import java.util.*;

import java.net.URL;
import java.util.ResourceBundle;

public class NoteOverviewCtrl implements Initializable {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    // TODO remove this when collection behavior is implemented
    private long mainCollectionId;
    @FXML
    private WebView webView;

    @FXML
    private TextField searchBar;

    @FXML
    private CheckBox matchCase;
    private CheckBox matchWholeWord;
    private WebEngine engine;
    @FXML
    private ListView<String> noteListView;
    // A list of note id's as they are currently displayed in the listview -> order
    private List<Long> noteIds;
    @FXML
    private TextArea noteContentField;
    @FXML
    private Label noteTitleField;


    @Inject
    public NoteOverviewCtrl(MainCtrl mainCtrl, ServerUtils serverUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
//          rickroll left in for refrence remove after md preview has been implemented
//        engine = webView.getEngine();
//        engine.load("https://streamable.com/zxxayc");

        // TODO add actual collection behavior -> non basic requirement
        this. mainCollectionId = serverUtils.createCollection("MainCollection");
        refresh();
    }

    public void refresh() {
        List<NoteCollection> noteCols = serverUtils.getAllCollections();
        List<Note> notes  = noteCols.stream().flatMap(col -> col.getNotes().stream()).toList();

        noteIds = notes.stream().map(Note::getId).toList();

        ObservableList<String> items = FXCollections.observableArrayList(
                notes.stream()
                        .map(Note::getTitle)
                        .toList()
        );
        noteListView.setItems(items);
    }

    public void addNote(){
        mainCtrl.showAddNote("Test collection", this.mainCollectionId);
    }

    public void removeNote(){
        int index = noteListView.getSelectionModel().getSelectedIndex();
        String title = noteListView.getSelectionModel().getSelectedItem();

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Are you sure you want to delete: " + title);
        alert.setContentText("This action cannot be undone.");
        alert.showAndWait().ifPresent(response -> {
            if (response != ButtonType.OK) return;
            serverUtils.deleteNote(noteIds.get(index));
            refresh();
        });
    }

    public void edit(){
        System.out.println("Edit note title");

        refresh();
    }

    public void displayNoteContent(String content) {
        noteContentField.setText(content);
    }
    public void displayNoteTitle(String title) {
        noteTitleField.setText(title);
    }

    public void startSearch() {
        if (searchBar.getCharacters().isEmpty())
            return;
        ObservableList<String> noteList = noteListView.getItems();


        ArrayList<ArrayList<Integer>> notePoints = new ArrayList<>();
        ArrayList<ArrayList<Integer>> titleFieldPoints = new ArrayList<>();
        ArrayList<ArrayList<Integer>> contentFieldPoints = new ArrayList<>();
        for (String note : noteList) {
            // to change once the notes are no longer hard-coded
            notePoints.add(SearchUtils.search(note,searchBar.getCharacters(),
                    matchCase.isSelected(),matchWholeWord.isSelected()));

            titleFieldPoints.add(SearchUtils.search(noteTitleField.getText(),searchBar.getCharacters(),
                    matchCase.isSelected(),matchWholeWord.isSelected()));

            contentFieldPoints.add(SearchUtils.search(noteContentField.getText(),searchBar.getCharacters(),
                    matchCase.isSelected(),matchWholeWord.isSelected()));
        }
        //...
        //The search matches are in the 3 arraylists, they are to be visualized once the other implementations are done
        //for now, trust that it works, the arraylists contain the points where a match start
        System.out.println("\n========================================================\n");
    }

    public void handleListClick() {
        String selectedNote = noteListView.getSelectionModel().getSelectedItem();
        int indexSelectedNote = noteListView.getSelectionModel().getSelectedIndex();
        if (selectedNote != null) {
            showNoteClicked(indexSelectedNote);
        }
    }
    public void showNoteClicked(int indexSelectedNote){
        String noteTitle = serverUtils.getNote(noteIds.get(indexSelectedNote)).getTitle();
        String noteContent = serverUtils.getNote(noteIds.get(indexSelectedNote)).getContent();
        displayNoteContent(noteContent);
        displayNoteTitle(noteTitle);
    }
}
