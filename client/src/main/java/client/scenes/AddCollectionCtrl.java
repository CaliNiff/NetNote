package client.scenes;

import client.utils.AlertUtils;
import client.utils.ServerUtils;
import commons.NoteCollection;
import jakarta.inject.Inject;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class AddCollectionCtrl {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;

    @FXML
    private TextField noteCollectionTitle;

    @Inject
    public AddCollectionCtrl(MainCtrl mainCtrl, ServerUtils serverUtils, AlertUtils alertUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alertUtils;
    }

    public void add() {
        String title = this.noteCollectionTitle.getText();
        if (title.isEmpty()) {
            alertUtils.emptyNoteCollectionTitleWarning();
        }
        else if (serverUtils.getAllCollections().stream().anyMatch(c -> c.getCollectionName().equals(title))) {
            alertUtils.showErrorAlert("Collections Already Exists!",
                    "A collection with this name already exists.\nPlease select a unique name.");
        }
        else if (title.equals("<View All>") || title.equals("<Edit Collections>")) {
            alertUtils.blacklistedCollectionName();
        }
        else {
            serverUtils.createCollection(title);
            noteCollectionTitle.clear();
            mainCtrl.refreshCollectionOverview();
            mainCtrl.closeAddCollection(serverUtils.getAllCollectionsByName(title).getFirst().getId());
            mainCtrl.refreshOverview();
        }
    }

    public void cancel(ActionEvent actionEvent) {
        alertUtils.cancelAddNote(() -> {
            noteCollectionTitle.clear();
            mainCtrl.closeAddCollection(-1);
        });
    }

}
