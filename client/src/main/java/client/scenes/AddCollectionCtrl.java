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
            return;
        }

        serverUtils.createCollection(title);
        noteCollectionTitle.clear();
        mainCtrl.refreshCollectionOverview();
        mainCtrl.closeAddCollection(serverUtils.getAllCollectionsByName(title).get(0).getId());
        mainCtrl.refreshOverview();
    }

    public void cancel(ActionEvent actionEvent) {
        alertUtils.cancelAddNote(() -> {
            noteCollectionTitle.clear();
            mainCtrl.closeAddCollection(-1);
        });
    }

}
