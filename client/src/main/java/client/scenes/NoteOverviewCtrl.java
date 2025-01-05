package client.scenes;

import client.utils.AlertUtils;
import client.utils.MarkdownParser;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.web.WebView;
import java.util.*;

import java.net.URL;
import java.util.ResourceBundle;

public class NoteOverviewCtrl implements Initializable {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;
    private Note selectedNote;
    // TODO remove this when collection behavior is implemented
    private long mainCollectionId;
    private Note selectedNote;

    @FXML
    private WebView markdownPreview;

    @FXML
    private WebView webView;

    @FXML
    private TextField searchBar;

    @FXML
    private CheckBox matchCase;

    @FXML
    private CheckBox matchWholeWord;
    @FXML
    private ListView<NoteSummary> noteListView;
    @FXML
    private TextArea noteContentField;
    private int charCountSinceUpdate = 0;
    @FXML
    private Label noteTitleField;
    @FXML
    private Button editButton;


    @Inject
    public NoteOverviewCtrl(MainCtrl mainCtrl, ServerUtils serverUtils, AlertUtils alertUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alertUtils;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // TODO add actual collection behavior -> non basic requirement

        // check if there is already a collection else make one
        List<NoteCollection> allCol = serverUtils.getAllCollections();
        if(allCol.isEmpty()){
            this.mainCollectionId = serverUtils.createCollection("MainCollection");
        } else {
            this.mainCollectionId = allCol.getFirst().getId();
        }
        noteContentField.textProperty().addListener((observable, prevText, currentText) -> {
            displayMarkdownPreview(currentText);
            handleContentChange();
        });
        refresh();
    }

    public void refresh() {
        List<NoteCollection> noteCols = serverUtils.getAllCollections();
        ObservableList<NoteSummary> items = FXCollections.observableArrayList(
                // TODO add functionality that gets the id of the collection selected and pass that as a param
                serverUtils.getNoteSummaries(this.mainCollectionId));
        noteListView.setItems(items);
    }

    public void addNote(){
        mainCtrl.showAddNote("Test collection", this.mainCollectionId);
    }

    public void removeNote(){
        if (noteListView.getSelectionModel().isEmpty()){
            alertUtils.noNoteSelectedWarning();
            return;
        }

        NoteSummary selectedNote = noteListView.getSelectionModel().getSelectedItem();
        alertUtils.confirmDeletionAlert(selectedNote, () -> {
            serverUtils.deleteNote(selectedNote.getId());
            refresh();
            showWelcomeMessage();
        });
    }

    public void edit(){
        mainCtrl.showEditTitle(selectedNote);
        refresh();
    }

    public void displayNoteContent(String content) {
        noteContentField.setText(content);
    }
    public void displayNoteTitle(String title) {
        noteTitleField.setText(title);
    }
    public void displayMarkdownPreview(String text) {
        String htmlText = MarkdownParser.parse(text);
        markdownPreview.getEngine().loadContent(htmlText, "text/html");
    }

    public void handleContentChange(){
        charCountSinceUpdate++;
        if(charCountSinceUpdate < 10) return;
        charCountSinceUpdate = 0;
        saveSelectedNoteContent();
    }

    /**
     * SEARCH IMPLEMENTATION
     * Attached to the search bar
     * Called for every key press while on the search bar
     * Looks for matches in all note collections (for both title and content of each note)
     * modifies noteListView into only containing summaries of notes that have at least one match
     */
    public void startSearch() {
        refresh();
        if (searchBar.getCharacters().toString().isEmpty()) {
            return;
        }
        SearchCtrl searchCtrl = new SearchCtrl(serverUtils);
        searchCtrl.search
                (searchBar.getCharacters().toString(),
                        matchCase.isSelected(),
                        matchWholeWord.isSelected());
        noteListView.setItems(FXCollections.observableArrayList(searchCtrl.getSearchList()));
    }

    public void handleListClick() {
        if (noteListView.getSelectionModel().getSelectedItem() != null) {
            showNoteClicked(noteListView.getSelectionModel().getSelectedItem().getId());
        }
    }

    public void showNoteClicked(long noteId){
        saveSelectedNoteContent();
        editButton.setVisible(true);
        noteContentField.setEditable(true);
        this.selectedNote = serverUtils.getNote(noteId);
        String noteTitle = selectedNote.getTitle();
        String noteContent = selectedNote.getContent();
        displayNoteContent(noteContent);
        displayNoteTitle(noteTitle);
        displayMarkdownPreview(noteContent);
    }

    public void saveSelectedNoteContent(){
        if(selectedNote == null) return;
        selectedNote.setContent(noteContentField.getText());
        serverUtils.updateNote(selectedNote.getId(),selectedNote);
    }

    public void showWelcomeMessage(){
        Note hardCodedTestNote = new Note("Welcome to NetNote!",
                "You can begin by creating a new note by pressing \"Add Note\" in the bottom left!");
        displayNoteContent(hardCodedTestNote.getContent());
        displayNoteTitle(hardCodedTestNote.getTitle());
        editButton.setVisible(false);
        noteContentField.setEditable(false);
    }
}
