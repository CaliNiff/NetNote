package client.scenes;

import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.List;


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

    @FXML
    public void initialize() {
        collectionTitle.sceneProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                newValue.setOnKeyPressed(this::handleKeyPress);
            }
        });
    }
    public void handleKeyPress(KeyEvent keyEvent) {
        if(keyEvent.getCode() == KeyCode.ESCAPE){
            cancel();
        }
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
        if(!checkDuplicateTitles(title)) {
            String noteContent = this.noteContent.getText();
            Note newNote = new Note(title, noteContent);

            if (!serverUtils.collectionExists(collectionId)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Collection Not Found");
                alert.setContentText("The selected collection does not exist. Please choose a valid collection.");
                alert.showAndWait();
                return;
            }

            NoteCollection collection = serverUtils.getNoteCollectionById(collectionId);
            newNote.setNoteCollection(collection);

            serverUtils.addNote(newNote, collectionId);

            mainCtrl.refreshOverview();
            mainCtrl.closeAddNote();
            mainCtrl.refreshOverview();
        }else{
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Collection already exists");
                alert.setContentText("The selected collection already exists. Please choose a valid collection.");
                alert.showAndWait();
                this.noteTitle.setText("");
                return;
            }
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

    public boolean checkDuplicateTitles(String title){
        NoteCollection currentCollection = serverUtils.getNoteCollectionById(1);
        //hardcoded to be one because currently we only have one collection
        List<Note> noteList = currentCollection.getNotes();
        for(Note note : noteList){
            if(note.getTitle().equals(title)){
                System.out.println("duplicate title found in collection");
                return true;
            }
            else{
                return false;
            }
        }
        return false;
    }
}
