package client.scenes;

import client.utils.AlertUtils;
import client.utils.ServerUtils;
import client.utils.misc.HandleUtils;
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
    private final HandleUtils handleUtils;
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
        this.handleUtils = new HandleUtils(this);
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
        handleUtils.addNoteKeyPress( keyEvent, noteContent, noteTitle,addBtn);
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
        long id = serverUtils.addNote(newNote, collectionId).getId();
        mainCtrl.closeAddNote(id);
        mainCtrl.refreshOverview();
    }

    public void cancel(){
        alertUtils.cancelAddNote(() -> mainCtrl.closeAddNote(-1));
    }
}
