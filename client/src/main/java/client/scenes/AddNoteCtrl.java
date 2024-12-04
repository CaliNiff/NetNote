package client.scenes;

import client.utils.ServerUtils;
import commons.Note;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.*;


public class AddNoteCtrl {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private long collectionId;

    @FXML
    private Label collectionTitle;
    @FXML
    private TextField noteTitle;
    @FXML
    private TextField noteContent;

    @Inject
    public AddNoteCtrl(MainCtrl mainCtrl, ServerUtils serverUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
    }

    public void setCollectionTitle(String title, long collectionId){
        collectionTitle.setText(title);
        this.collectionId = collectionId;
        this.noteTitle.setText("");
        this.noteContent.setText("");
    }

    public void add(){
        String title = this.noteTitle.getText();
        if (title.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Warning");
            alert.setHeaderText("Title cannot be empty");
            alert.setContentText("Please enter a title for the note.");
            alert.showAndWait();
            return;
        }
        String noteContent = this.noteContent.getText();
        Note newNote = new Note(title,noteContent);

        serverUtils.addNote(newNote,collectionId);

        mainCtrl.refreshOverview();
        mainCtrl.closeAddNote();
    }

    public void cancel(){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel Adding Note");
        alert.setHeaderText("Are you sure you want to cancel?");
        alert.setContentText("Any unsaved changes will be lost.");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) mainCtrl.closeAddNote();
        });
    }
}
