package client.scenes;

import client.utils.AlertUtils;
import client.utils.ServerUtils;
import commons.NoteCollection;
import jakarta.inject.Inject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.text.Text;

import java.net.URL;
import java.util.ResourceBundle;

public class CollectionOverviewCtrl implements Initializable {
    private final NoteOverviewCtrl noteOverviewCtrl;
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;

    private NoteCollection selectedCollection;
    private boolean isRefreshing = false;

    @FXML
    private ListView<NoteCollection> collectionList;
    @FXML
    private TextField collectionName;
    @FXML
    private TextField collectionID;
    @FXML
    private TextField serverName;
    @FXML
    private Text collectionStatus;
    @FXML
    private Button saveButton;
    @FXML
    private Button makeDefaultButton;

    @Inject
    public CollectionOverviewCtrl(NoteOverviewCtrl noteOverviewCtrl, MainCtrl mainCtrl,
                                  ServerUtils serverUtils, AlertUtils alertUtils) {
        this.noteOverviewCtrl = noteOverviewCtrl;
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alertUtils;
    }

    public void initialize(URL location, ResourceBundle resources) {
        ObservableList<NoteCollection> allCollections =
                FXCollections.observableArrayList(serverUtils.getAllCollections());
        collectionList.setItems(allCollections);
        collectionList.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (!isRefreshing && newValue != null) {
                refresh();
            }
        });
        if (!allCollections.isEmpty()) {
            collectionList.getSelectionModel().select(allCollections.getFirst());
            refresh();
        }
        noteOverviewCtrl.refresh();
        refresh();
    }
    public void handleKeyPress(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();
        if(code == KeyCode.DOWN && collectionName.isFocused() &&
                collectionName.getCaretPosition() == collectionName.getText().length()) {
            makeDefaultButton.requestFocus();
        }
        if (collectionList.isFocused()) {handleCollectionListKeyPress(keyEvent);}
        if (code == KeyCode.ESCAPE) {cancel(); keyEvent.consume();}
    }

    private void handleCollectionListKeyPress(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();
        if (keyEvent.isControlDown() && code == KeyCode.N) {
            addCollection();
            keyEvent.consume();
        }
        if (keyEvent.isControlDown() && code == KeyCode.DELETE) {
            removeCollection();
            keyEvent.consume();
        }
    }

    public void addCollection() {
        mainCtrl.showAddCollection();
        refresh();
    }

    public void removeCollection() {
        if (collectionList.getSelectionModel().isEmpty()){
            alertUtils.noCollectionSelectedWarning();
            return;
        }

        NoteCollection selectedCollection = collectionList.getSelectionModel().getSelectedItem();
        alertUtils.confirmCollectionDeletionAlert(selectedCollection, () -> {
            if (selectedCollection.getCollectionName().equals(mainCtrl.getDefaultCollectionName())) {
                alertUtils.confirmDefaultCollectionDeletionAlert(selectedCollection, () -> {
                    serverUtils.deleteNoteCollection(selectedCollection.getId());
                    if (serverUtils.getAllCollections().isEmpty()) {
                        serverUtils.createCollection("<default>");
                        mainCtrl.setDefaultCollectionName("<default>");
                    }else {
                        if (!serverUtils.getAllCollectionsByName("<default>").isEmpty()) {
                            mainCtrl.setDefaultCollectionName("<default>");
                        }else {
                            mainCtrl.setDefaultCollectionName(
                                    serverUtils.getAllCollections().getFirst().getCollectionName());
                        }
                    }
                });
            }else {
                serverUtils.deleteNoteCollection(selectedCollection.getId());
            }
        });
        this.selectedCollection = null;
        mainCtrl.refreshOverview();
        refresh();
    }

    public void refresh() {
        isRefreshing = true;

        ObservableList<NoteCollection> allCollections =
                FXCollections.observableArrayList(serverUtils.getAllCollections());
        collectionList.setItems(allCollections);

        NoteCollection selectedCollection = collectionList.getSelectionModel().getSelectedItem();
        if (selectedCollection != null) {
            collectionName.setText(selectedCollection.getCollectionName());
            collectionID.setText(String.valueOf(selectedCollection.getId()));
            enableDisableSaving();
            makeDefaultButton.setDisable(
                    selectedCollection.getCollectionName().equals(noteOverviewCtrl.getDefaultCollectionName()));
            // TODO: Servers???
            serverName.setText("Local server :("); // Placeholder for server name
            collectionStatus.setText(
                    serverUtils.collectionExists(selectedCollection.getId()) ?
                            "Status: Collection Exists! " : "Status: Collection Does Not Exist!");
        } else {
            collectionName.clear();
            collectionID.clear();
            serverName.clear();
            collectionStatus.setText("Status: No Collection Selected");
        }

        isRefreshing = false;
    }
    public void enableDisableSaving(){
        if (!collectionName.getText().trim().isEmpty() &&
                !collectionName.getText().trim().
                equals(collectionList.getSelectionModel().getSelectedItem().getCollectionName())) {
            saveButton.setOpacity(1); saveButton.setDisable(false);
        } else if (saveButton.getOpacity() == 1) {
            saveButton.setOpacity(0.25); saveButton.setDisable(true);
        }
    }

    public void makeDefault() {
        NoteCollection selectedNoteCollection = collectionList.getSelectionModel().getSelectedItem();
        alertUtils.confirmCollectionMakeDefault(selectedNoteCollection, () ->
                mainCtrl.setDefaultCollectionName(selectedNoteCollection.getCollectionName()));
        refresh();
    }

    public void displayCollection(NoteCollection noteCollection) {
        this.selectedCollection = noteCollection;
        collectionList.getSelectionModel().select(noteCollection);
    }

    public void save() {
        String newName = collectionName.getText().trim();
        if (collectionList.getSelectionModel().isEmpty()) {
            alertUtils.noCollectionSelectedWarning();
        }
        else if (newName.isEmpty()) {
            alertUtils.emptyNoteCollectionTitleWarning();
        }
        else if (serverUtils.getAllCollections().stream().anyMatch(c -> c.getCollectionName().equals(newName))) {
            alertUtils.showErrorAlert("Collections Already Exists!",
                    "A collection with this name already exists.\nPlease select a unique name.");
        }
        else if (newName.equals("<View All>") || newName.equals("<Edit Collections>")) {
            alertUtils.blacklistedCollectionName();
        }
        else {
            if (collectionList.getSelectionModel().getSelectedItem().getCollectionName().
                    equals(mainCtrl.getDefaultCollectionName())) {
                mainCtrl.setDefaultCollectionName(newName);
            }
            serverUtils.updateNoteCollectionName(collectionList.getSelectionModel().getSelectedItem().getId(), newName);
            refresh();
            noteOverviewCtrl.refresh();
            collectionList.getSelectionModel().select(serverUtils.getAllCollectionsByName(newName).getFirst());
        }
    }


    public void cancel() {
        noteOverviewCtrl.refresh();
    }
}
