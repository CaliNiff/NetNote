package client.scenes;
import client.MiscUtil;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;


import java.net.URL;
import java.util.*;
import java.util.ResourceBundle;

public class NoteOverviewCtrl implements Initializable {
    private final MainCtrl mainCtrl;
    @FXML
    private WebView webView;
    private WebEngine engine;
    @FXML
    private ListView<String> noteListView;
    @FXML
    private TextArea noteContentField;
    @FXML
    private Label noteTitleField;
    @FXML
    private CheckBox matchCase;
    @FXML
    private CheckBox matchWholeWord;
    @FXML
    private TextField searchBar;
    @Inject
    public NoteOverviewCtrl(MainCtrl mainCtrl) {
        this.mainCtrl = mainCtrl;

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // TODO add values that need to be loaded on startup
        engine = webView.getEngine();
        engine.load("https://streamable.com/zxxayc");

        ObservableList<String> items = FXCollections.observableArrayList(
                "Note 1", "Notes 2", "Note 3", "Note 4", "Note 5",
                "That one cool movie night", "list Of cRushes from high school",
                "An example with 0 imagination","example example examples example"

        );

        noteListView.setItems(items);
    }

    public void refresh() {
        // TODO read server refresh listview
        System.out.println("refresh");
    }

    public void addNote(){
        System.out.println("addNote");
    }

    public void removeNote(){
        System.out.println("removeNote");
    }

    public void edit(){
        System.out.println("Edit note title");
    }

    public void displayNoteContent(String content) {
        noteContentField.setText(content);
    }
    public void displayNoteTitle(String title) {
        noteTitleField.setText(title);
    }

    /**
     * Search through all notes for a match on the current char sequence in the search bar
     */
    public void startSearch() {
        if (searchBar.getCharacters().isEmpty())
            return;
        ObservableList<String> noteList = noteListView.getItems();


        ArrayList<ArrayList<Integer>> notePoints = new ArrayList<>();
        ArrayList<ArrayList<Integer>> titleFieldPoints = new ArrayList<>();
        ArrayList<ArrayList<Integer>> contentFieldPoints = new ArrayList<>();
        for (String note : noteList) {
            // to change once the notes are no longer hard-coded
            notePoints.add(MiscUtil.search(note,searchBar.getCharacters(),
            matchCase.isSelected(),matchWholeWord.isSelected()));

            titleFieldPoints.add(MiscUtil.search(noteTitleField.getText(),searchBar.getCharacters(),
                    matchCase.isSelected(),matchWholeWord.isSelected()));

            contentFieldPoints.add(MiscUtil.search(noteContentField.getText(),searchBar.getCharacters(),
                    matchCase.isSelected(),matchWholeWord.isSelected()));
        }
        //...
        //The search matches are in the 3 arraylists, they are to be visualized once the other implementations are done
        //for now, trust that it works, the arraylists contain the points where a match start
        System.out.println("\n========================================================\n");
    }



}
