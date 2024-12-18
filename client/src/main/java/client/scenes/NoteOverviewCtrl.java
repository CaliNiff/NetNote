package client.scenes;

import client.utils.MarkdownParser;
import client.utils.ServerUtils;
import com.google.inject.Inject;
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
        noteContentField.textProperty().addListener((observable, prevText, currentText) -> {
            displayMarkdownPreview(currentText);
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
        System.out.println("Edit note title");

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


    public void startSearch() {
        refresh();
        if (searchBar.getCharacters().toString().isEmpty()) {
            return;
        }

        SearchCtrl searchCtrl = new SearchCtrl(mainCtrl, serverUtils,
                (ListView<String>) noteListView.getItems().
                        stream().map(NoteSummary::getTitle).toList(),
                noteListView.getItems().stream().map(NoteSummary::getId).toList());
        //this looks horrible, but I thought I shouldn't change your implementation of the class
        //it would be better to pass the list of note summaries then make methods to get ids and titles inside the class
        searchCtrl.search(searchBar.getCharacters().toString(),matchCase.isSelected(),matchWholeWord.isSelected());

    }

    public void handleListClick() {
        if (noteListView.getSelectionModel().getSelectedItem() != null) {
            showNoteClicked(noteListView.getSelectionModel().getSelectedItem().getId());
        }
    }
    public void showNoteClicked(long noteId){
        String noteTitle = serverUtils.getNote(noteId).getTitle();
        String noteContent = serverUtils.getNote(noteId).getContent();
        displayNoteContent(noteContent);
        displayNoteTitle(noteTitle);
        displayMarkdownPreview(noteContent);
    }
}
