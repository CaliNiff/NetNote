package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Note;
import commons.NoteSummary;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;


import java.net.URL;
import java.util.ResourceBundle;

public class NoteOverviewCtrl implements Initializable {
    private final MainCtrl mainCtrl;
    private ServerUtils utils;
    @FXML
    private WebView webView;
    private WebEngine engine;
    @FXML
    private ListView<NoteSummary> noteListView;

    @Inject
    public NoteOverviewCtrl(MainCtrl mainCtrl, ServerUtils utils) {
        this.mainCtrl = mainCtrl;
        this.utils = utils;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // TODO add values that need to be loaded on startup,

        engine = webView.getEngine();
        engine.load("https://streamable.com/zxxayc");
        noteListView.setItems(null);
    }

    public void handleListClick(MouseEvent event) {
        NoteSummary selectedNote = noteListView.getSelectionModel().getSelectedItem();
        System.out.println(selectedNote);
        System.out.println("Now you have access to the id: " + selectedNote.getId()+" it should be useful");
    }

    public void refresh() {
        // TODO read server refresh listview
        ObservableList<NoteSummary> items = FXCollections.observableArrayList(utils.getNoteSummaries());
        noteListView.setItems(items);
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
}
