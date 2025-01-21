package client.scenes;

import client.utils.AlertUtils;
import client.utils.MarkdownParser;
import client.utils.ServerUtils;
import commons.Note;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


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
    @FXML
    private Button addBtn;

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

    @FXML
    public void initialize() {
        collectionTitle.sceneProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                newValue.setOnKeyPressed(this::handleKeyPress);
            }
        });
    }
    public void handleKeyPress(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();

        if (code == KeyCode.ESCAPE) {
            cancel();
            return;
        }
        if (noteContent.isFocused()) {
            handleNoteContentKeyPress(keyEvent, code);
        } else if (noteTitle.isFocused()) {
            handleNoteTitleKeyPress(keyEvent, code);
        }
    }

    private void handleNoteContentKeyPress(KeyEvent keyEvent, KeyCode code) {
        int caretPosition = noteContent.getCaretPosition();
        int textLength = noteContent.getText().length();

        if (caretPosition == 0 && code == KeyCode.UP) {
            noteTitle.requestFocus();
        } else if (caretPosition == textLength) {
            addEventFilterForKey(noteContent, code, () -> addBtn.requestFocus());
        }
    }

    private void handleNoteTitleKeyPress(KeyEvent keyEvent, KeyCode code) {
        int caretPosition = noteTitle.getCaretPosition();
        int textLength = noteTitle.getText().length();

        if (caretPosition == textLength) {
            addEventFilterForKey(noteTitle, code, () -> noteContent.requestFocus());
        }
    }

    private void addEventFilterForKey(Node node, KeyCode eventCode, Runnable action) {
        if (eventCode == KeyCode.DOWN) {
            node.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.DOWN) {
                    event.consume();
                    action.run();
                }
            });
        }
    }

    public void add(){
        String title = this.noteTitle.getText();

        if (title.isEmpty()) {
            alertUtils.emptyNoteTitleWarning();
            return;
        }

        String noteContent = this.noteContent.getText();
        Note newNote = new Note(title,noteContent);

        if (collectionId == 0) {
            if (serverUtils.getAllCollectionsByName(mainCtrl.getDefaultCollectionName()).isEmpty()) {
                collectionId = serverUtils.createCollection(mainCtrl.getDefaultCollectionName());
            }else {
                collectionId = serverUtils.getAllCollectionsByName(mainCtrl.getDefaultCollectionName()).get(0).getId();
            }
        }

        if (!serverUtils.collectionExists(collectionId)) {
            alertUtils.collectionNotFoundError();
            return;
        }
        if(serverUtils.checkDuplicateTitles(title, serverUtils.getNoteCollectionById(collectionId))) {
            alertUtils.duplicateTitleError();
            return;
        }
        newNote.setTags(MarkdownParser.getNoteTags(newNote.getContent()));
        long id = serverUtils.addNote(newNote, collectionId).getId();
        mainCtrl.closeAddNote(id);
        mainCtrl.refreshOverview();
    }

    public void cancel(){
        alertUtils.cancelAddNote(() -> mainCtrl.closeAddNote(-1));
    }
}
