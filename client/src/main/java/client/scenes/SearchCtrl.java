package client.scenes;

import client.utils.ServerUtils;
import commons.NoteCollection;
import jakarta.inject.Inject;

import java.util.List;

public class SearchCtrl {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private long collectionId;

    @Inject
    public SearchCtrl(MainCtrl mainCtrl, ServerUtils serverUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
    }

    public List<NoteCollection> search(String query)
    {
        List<NoteCollection> noteList = serverUtils.getAllCollections();


        return noteList;
    }
}
