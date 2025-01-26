package client.scenes;

import client.utils.AlertUtils;
import client.utils.ServerUtils;
import client.utils.misc.HandleUtils;
import commons.Note;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;


public class EditTitleCtrl {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;
    private final HandleUtils handleUtils;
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
        this.handleUtils = new HandleUtils(this);
    }

    @FXML
    public void initialize() {
        noteTitle.setPromptText(getTitle());
        noteTitle.sceneProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                newValue.setOnKeyPressed(this::handleKeyPress);
            }
        });
    }

    public void handleKeyPress(KeyEvent keyEvent) {
        handleUtils.editTitleKeyPress(keyEvent, noteTitle, cancelBtn);}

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
        try {
            if (serverUtils.checkDuplicateTitles(title, selectedNote)) {
                alertUtils.duplicateTitleError();
                return;
            }
            selectedNote.setTitle(title);
            serverUtils.updateNoteTitle(selectedNote.getId(), title);
        } catch(RuntimeException e){
            // There already is a warning for empty note ahead, so I'm leaving this empty
        }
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