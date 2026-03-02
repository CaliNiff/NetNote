package client.scenes;

import client.utils.AlertUtils;
import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.List;

public class EditTitleCtrl {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;
    private Note selectedNote;

    @FXML
    private TextField noteTitle;
    @FXML
    private Button cancelBtn;

    public void setNoteTitle(TextField noteTitle) {
        this.noteTitle = noteTitle;
    }

    @Inject
    public EditTitleCtrl(MainCtrl mainCtrl, ServerUtils serverUtils, AlertUtils alerts) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alerts;
    }

    @FXML
    public void initialize() {
        noteTitle.setPromptText(getTitle());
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
        else if(noteTitle.isFocused() &&
                noteTitle.getCaretPosition() == noteTitle.getText().length()){
            noteTitle.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if(event.getCode() == KeyCode.DOWN){
                    if (noteTitle.getCaretPosition() == noteTitle.getText().length()) {
                        event.consume();
                        cancelBtn.requestFocus();
                    }
                }
            });
        }
    }

    public void cancel() {
        alertUtils.cancelEditTitle(() -> {
            mainCtrl.closeEditTitle(-1);
            noteTitle.setText("");
        });
    }

    public void edit() {
        String title = noteTitle.getText();
        if (title == null || title.isEmpty()) {
            alertUtils.emptyNoteTitleWarning();
            return;
        }

        var collection = serverUtils.getNoteCollectionByNoteId(selectedNote.getId());
        if (serverUtils.checkDuplicateTitles(title,collection)) {
            alertUtils.duplicateTitleError();
            return;
        }

        selectedNote.setTitle(title);
        serverUtils.updateNoteTitle(selectedNote.getId(), title);
        mainCtrl.closeEditTitle(selectedNote.getId());
        mainCtrl.refreshOverview();
    }

    public String getTitle () {
        if (selectedNote == null) return "";
        return selectedNote.getTitle();
    }

    public void setSelectedNote(Note note){
        this.selectedNote = note;
    }
}