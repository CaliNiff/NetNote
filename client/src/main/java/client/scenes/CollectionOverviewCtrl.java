package client.scenes;

import client.utils.AlertUtils;
import client.utils.ServerUtils;
import commons.NoteCollection;
import commons.NoteSummary;
import jakarta.inject.Inject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableArray;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;

import java.net.URL;
import java.util.ResourceBundle;

public class CollectionOverviewCtrl implements Initializable {
    private final NoteOverviewCtrl noteOverviewCtrl;
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;

    private NoteCollection selectedCollection;

    @FXML
    private ListView<NoteCollection> collectionList;

    @Inject
    public CollectionOverviewCtrl(NoteOverviewCtrl noteOverviewCtrl, MainCtrl mainCtrl, ServerUtils serverUtils, AlertUtils alertUtils) {
        this.noteOverviewCtrl = noteOverviewCtrl;
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alertUtils;
    }

    public void initialize(URL location, ResourceBundle resources) {
        ObservableList<NoteCollection> allCollections = FXCollections.observableArrayList(serverUtils.getAllCollections());
        collectionList.setItems(allCollections);
        noteOverviewCtrl.refresh();
        refresh();
    }

    public void addCollection() {
        mainCtrl.showAddCollection();
    }

    public void removeCollection() {
        if (collectionList.getSelectionModel().isEmpty()){
            alertUtils.noCollectiomSelectedWarning();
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
        ObservableList<NoteCollection> allCollections = FXCollections.observableArrayList(serverUtils.getAllCollections());
        collectionList.setItems(allCollections);
    }

    public void makeDefault() {
        NoteCollection selectedNoteCollection = collectionList.getSelectionModel().getSelectedItem();
        alertUtils.confirmCollectionMakeDefault(selectedNoteCollection, () -> {
            mainCtrl.setDefaultCollectionName(selectedNoteCollection.getCollectionName());
        });
        refresh();
    }

    public void displayCollection(NoteCollection noteCollection) {
        this.selectedCollection = noteCollection;
        collectionList.getSelectionModel().select(noteCollection);
    }

    public void save() {
        System.out.println("Save Collection Updates");
        // TODO
    }

    public void cancel() {
        noteOverviewCtrl.refresh();
    }
}
