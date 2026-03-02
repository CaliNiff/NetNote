package client.scenes;

import client.utils.ServerUtils;
import jakarta.inject.Inject;
import javafx.fxml.Initializable;

import java.net.URL;
import java.util.ResourceBundle;

public class CollectionOverviewCtrl implements Initializable {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;

    @Inject
    public CollectionOverviewCtrl(MainCtrl mainCtrl, ServerUtils serverUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
    }

    public void initialize(URL location, ResourceBundle resources) {
        // TODO
    }

    public void addCollection() {
        System.out.println("Add Collection");
        // TODO
    }

    public void removeCollection() {
        System.out.println("Remove Collection");
        // TODO
    }

    public void makeDefault() {
        System.out.println("Make Default");
        // TODO
    }

    public void save() {
        System.out.println("Save Collection Updates");
        // TODO
    }
}
