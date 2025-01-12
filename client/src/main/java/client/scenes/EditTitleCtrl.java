package client.scenes;

import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EditTitleCtrl {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;

    @FXML
    private TextField noteTitle;

    public void setNoteTitle(TextField noteTitle) {
        this.noteTitle = noteTitle;
    }

    @Inject
    public EditTitleCtrl(MainCtrl mainCtrl, ServerUtils serverUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
    }

    @FXML
    public void initialize() {
        noteTitle.setText(getTitle());
        noteTitle.sceneProperty().addListener((_, _, newValue) -> {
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
    public void cancel() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel changing title");
        alert.setHeaderText("Are you sure you want to cancel?");
        alert.setContentText("Any unsaved changes will be lost.");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {mainCtrl.closeEditTitle(); noteTitle.setText("");}
        });
    }

    public void edit() {
        String title = noteTitle.getText();
        if (title == null || title.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Error");
            alert.setContentText("Please enter a title");
            alert.showAndWait().ifPresent(response -> {
            });
            return;
        }
        if (!checkDuplicateTitles(title)) {
            serverUtils.updateNoteTitle(mainCtrl.getCurrentNote().getId(), title);

            if (mainCtrl.getCurrentNote() != null) {
                Note currentNote = mainCtrl.getCurrentNote();
                serverUtils.getNote(currentNote.getId()).setTitle(title);
            }
            mainCtrl.loadNoteTitle(title);
            mainCtrl.closeEditTitle();
            mainCtrl.refreshOverview();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Error");
            alert.setContentText("Title already exists");
            alert.showAndWait().ifPresent(response -> {});
            noteTitle.setText("");
            }


        }

        public String getTitle () {
            if (mainCtrl.getCurrentNote() != null) {
                return mainCtrl.getCurrentNote().getTitle();
            }
            return null;
        }
        public boolean checkDuplicateTitles (String title){
            NoteCollection currentCollection = serverUtils.getNoteCollectionById(1);
            //hardcoded to be one because currently we only have one collection
            List<Note> noteList = currentCollection.getNotes();
            for (Note note : noteList) {
                if (note.getTitle().equals(title)) {
                    System.out.println("duplicate title found in collection");
                    return true;
                } else {
                    return false;
                }
            }
            return false;
        }
}