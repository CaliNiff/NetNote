package client.scenes;

import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;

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
    }

    public void cancel() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel changing title");
        alert.setHeaderText("Are you sure you want to cancel?");
        alert.setContentText("Any unsaved changes will be lost.");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) mainCtrl.closeEditTitle();
        });
    }

    public void edit() {
        String title = noteTitle.getText();
        System.out.println("Edited title: " + title);

        if(mainCtrl.getCurrentNote() != null) {
            System.out.println("test");
            Note currentNote = mainCtrl.getCurrentNote();
            serverUtils.getNote(currentNote.getId()).setTitle(title);
        }
        mainCtrl.closeEditTitle();
        mainCtrl.refreshOverview();

    }

    public String getTitle() {
        syncNoteMetadataWithServer();
        if(mainCtrl.getCurrentNote() != null) {
            return mainCtrl.getCurrentNote().getTitle();
        }
        return null;
    }
    public void syncNoteMetadataWithServer() {
        List<Note> notes = serverUtils.getAllNotes();

        List<Map<String, String>> notesMetadata = new ArrayList<>();
        for (Note note : notes) {
            Map<String, String> metadata = new HashMap<>();
            metadata.put("noteId", String.valueOf(note.getId()));
            metadata.put("noteTitle", note.getTitle());
            metadata.put("noteTimestamp", String.valueOf(System.currentTimeMillis()));  // Fake timestamp
            notesMetadata.add(metadata);
        }


        boolean syncSuccessful = serverUtils.syncNotesMetadata(notesMetadata);

        if (syncSuccessful) {
            System.out.println("Note metadata successfully synced.");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sync Successful");
            alert.setHeaderText("Metadata Sync Complete");
            alert.setContentText("The note metadata has been successfully synchronized with the server.");
            alert.showAndWait();
        } else {
            System.out.println("Note metadata sync failed.");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Sync Failed");
            alert.setHeaderText("Metadata Sync Failed");
            alert.setContentText("There was an issue syncing the note metadata.");
            alert.showAndWait();
        }
    }
}
