package client.scenes;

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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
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
    @FXML
    private Label noteTitleField;

    @Inject
    public NoteOverviewCtrl(MainCtrl mainCtrl, ServerUtils serverUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // TODO add actual collection behavior -> non basic requirement
        this. mainCollectionId = serverUtils.createCollection("MainCollection");
        mainCollectionId = 1;
        noteContentField.textProperty().addListener((observable, prevText, currentText) -> {
            displayMarkdownPreview(currentText);
        });
        refresh();
        noteListView.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(this::handleKeyPress);
            }
        });
    }

    public void handleKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            searchBar.requestFocus();
        }
        else if (event.isControlDown() && event.getCode() == KeyCode.R) {
            refresh();
        }
        else if (noteListView.isFocused()
                && event.isControlDown() && event.getCode() == KeyCode.N) {
            addNote();
        }
        else if (noteListView.isFocused()
                && event.isControlDown() && event.getCode() == KeyCode.DELETE) {
            removeNote();
        }
        else if (noteListView.isFocused()
                && event.isControlDown() && event.getCode() == KeyCode.E) {
            edit();
        }
        else if (event.isControlDown() && event.getCode() == KeyCode.RIGHT) {
            //Cycle to the next collection (implement this method if needed)
            cycleToNextCollection();
            }
        else if (noteListView.isFocused() &&
                (event.getCode() == KeyCode.DOWN || event.getCode() == KeyCode.UP)) {
            showNoteClicked(noteListView.getSelectionModel().getSelectedItem().getId());
        }
    }

    private void cycleToNextCollection() {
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
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Are you sure you want to delete: " +
                noteListView.getSelectionModel().getSelectedItem().getTitle());
        alert.setContentText("This action cannot be undone.");
        alert.showAndWait().ifPresent(response -> {
            if (response != ButtonType.OK) return;
            serverUtils.deleteNote(noteListView.getSelectionModel().getSelectedItem().getId());
            refresh();
        });
    }

    public void edit(){
        mainCtrl.showEditTitle();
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
            mainCtrl.setCurrentNote(serverUtils.getNote(noteListView.getSelectionModel().getSelectedItem().getId()));
        }
    }
    public void showNoteClicked(long noteId){
        String noteTitle = serverUtils.getNote(noteId).getTitle();
        String noteContent = serverUtils.getNote(noteId).getContent();
        displayNoteContent(noteContent);
        displayNoteTitle(noteTitle);
        displayMarkdownPreview(noteContent);
    }
    public String getCurrentNoteTitle() {
        return mainCtrl.getCurrentNoteTitle();
    }
}
