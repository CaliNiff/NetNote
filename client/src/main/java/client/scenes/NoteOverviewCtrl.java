package client.scenes;

import com.google.inject.Inject;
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
    @FXML
    private WebView webView;
    private WebEngine engine;
    @FXML
    private ListView<String> noteListView;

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
                "Note 1", "Note 2", "Note 3", "Note 4", "Note 5"
        );

        noteListView.setItems(items);
    }
    public void handleListClick(MouseEvent event) {
        String selectedNote = noteListView.getSelectionModel().getSelectedItem();
        if (selectedNote != null) {
            System.out.println("selected: "+selectedNote);
        }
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
}
