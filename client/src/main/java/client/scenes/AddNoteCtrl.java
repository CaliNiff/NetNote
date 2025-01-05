package client.scenes;

import client.utils.AlertUtils;
import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;


public class AddNoteCtrl {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;
    private long collectionId;

    @FXML
    private Label collectionTitle;
    @FXML
    private TextField noteTitle;
    @FXML
    private TextArea noteContent;

    @Inject
    public AddNoteCtrl(MainCtrl mainCtrl, ServerUtils serverUtils, AlertUtils alertUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alertUtils;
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
            alertUtils.emptyNoteTitleWarning();
            return;
        }

        String noteContent = this.noteContent.getText();
        Note newNote = new Note(title,noteContent);

        if (!serverUtils.collectionExists(collectionId)) {
            alertUtils.collectionNotFoundError();
            return;
        }

        NoteCollection collection = serverUtils.getNoteCollectionById(collectionId);
        newNote.setNoteCollection(collection);

        long id = serverUtils.addNote(newNote,collectionId).getId();

        mainCtrl.refreshOverview();
        mainCtrl.closeAddNote(id);
        mainCtrl.refreshOverview();


        if(checkDuplicateTitles(title)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Collection already exists");
            alert.setContentText("The selected collection already exists. Please choose a valid collection.");
            alert.showAndWait();
            this.noteTitle.setText("");
            return;

        }
        String noteContent = this.noteContent.getText();
        Note newNote = new Note(title, noteContent);

        if (!serverUtils.collectionExists(collectionId)) {
            alertUtils.collectionNotFoundError();
            return;
        }

        NoteCollection collection = serverUtils.getNoteCollectionById(collectionId);
        newNote.setNoteCollection(collection);

        serverUtils.addNote(newNote, collectionId);

        mainCtrl.refreshOverview();
        mainCtrl.closeAddNote();
        mainCtrl.refreshOverview();
    }

    public void cancel(){
        alertUtils.cancelAddNote(() -> mainCtrl.closeAddNote(-1));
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
