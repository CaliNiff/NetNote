package client.utils.misc;

import client.scenes.MainCtrl;
import client.scenes.NoteOverviewCtrl;
import client.utils.MarkdownParser;
import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ChoiceBox;
import javafx.scene.web.WebView;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public class CollectionUtils {
    private MainCtrl mainCtrl;
    private NoteOverviewCtrl noteOverviewCtrl;
    private ServerUtils serverUtils;
    private DisplayUtils displayUtils;
    private int refreshCount = 0;
    private static final int MAX_REFRESH_ATTEMPTS = 5;

    public CollectionUtils(MainCtrl mainctrl, NoteOverviewCtrl noteOverviewCtrl, ServerUtils serverUtils) {
        this.mainCtrl = mainctrl;
        this.noteOverviewCtrl = noteOverviewCtrl;
        this.serverUtils = serverUtils;

        displayUtils = new DisplayUtils(noteOverviewCtrl);
    }

    public void setupCollections(String defaultCollectionName, ObservableList<String> collectionNames,
                                 ChoiceBox<String> collectionSelector, ChoiceBox<String> collectionChanger,
                                 WebView markdownPreview) {
        collectionSelector.setOnAction(this.noteOverviewCtrl::handleCollectionSelect);
        collectionChanger.setOnAction(this.noteOverviewCtrl::handleCollectionChange);

        List<NoteCollection> allCol = serverUtils.getAllCollections();
        if(allCol.isEmpty()){
            noteOverviewCtrl.setMainCollectionId(serverUtils.createCollection(defaultCollectionName));
        } else {
            noteOverviewCtrl.setMainCollectionId(allCol.getFirst().getId());
        }

        allCol = serverUtils.getAllCollections();
        noteOverviewCtrl.setSelectedCollectionId(allCol.getFirst().getId());

        collectionNames.addAll(allCol.stream()
                .filter(collection -> collection.getCollectionName() != null
                        && !collection.getCollectionName().isEmpty())
                .map(NoteCollection::getCollectionName)
                .toList()
        );
        ObservableList<String> collections = FXCollections.observableList(collectionNames.stream().toList());
        // ^ feel free to change if there ia a better way to copy an observableList without linking them together
        collectionChanger.setItems(collections);
        collectionNames.add("<View All>");
        collectionNames.add("<Edit Collections>");
        collectionSelector.setItems(collectionNames);

        collectionSelector.getSelectionModel().select(
                serverUtils.getNoteCollectionById(noteOverviewCtrl.getSelectedCollectionId()).getCollectionName());

        noteOverviewCtrl.getNoteContentField().textProperty().addListener((_, _, currentText) -> {
            MarkdownParser.displayMarkdownPreview(markdownPreview, currentText);
            noteOverviewCtrl.handleContentChange();
        });
        noteOverviewCtrl.refresh();
    }

    public void refreshCollections() {
        String selectedCollection = noteOverviewCtrl.getCollectionSelector().getSelectionModel().getSelectedItem();
        if (selectedCollection == null || selectedCollection.isEmpty()) {
            return;
        }
        if (selectedCollection.equals("<View All>")) {
            ObservableList<NoteSummary> notes = FXCollections.observableArrayList(
                    serverUtils.getAllNoteSummaries());
            noteOverviewCtrl.setNoteListViewItems(notes);
            displayUtils.showWelcomeMessage();
        } else if (Objects.equals(selectedCollection, "<Edit Collections>")) {
            mainCtrl.showCollectionOverview();
        } else {
            refreshWithExceptions(selectedCollection);
        }
        noteOverviewCtrl.getCollectionNames().clear();
        noteOverviewCtrl.getCollectionNames().addAll(serverUtils.getAllCollections().stream()
                .map(NoteCollection::getCollectionName)
                .toList());
        noteOverviewCtrl.getCollectionNames().add("<View All>");
        noteOverviewCtrl.getCollectionNames().add("<Edit Collections>");

        if (!selectedCollection.equals("<View All>") &&
                serverUtils.collectionExists(noteOverviewCtrl.getSelectedCollectionId())) {
            noteOverviewCtrl.getCollectionSelector().getSelectionModel().select(
                    serverUtils.getNoteCollectionById(noteOverviewCtrl.getSelectedCollectionId()).getCollectionName());
        } else {
            noteOverviewCtrl.getCollectionSelector().getSelectionModel().select("<View All>");
        }

        refreshCount = 0;
    }

    private void refreshWithExceptions(String selectedCollection) {
        try {
            noteOverviewCtrl.setSelectedCollectionId(
                    serverUtils.getAllCollectionsByName(selectedCollection).getFirst().getId());
            ObservableList<NoteSummary> items = FXCollections.observableArrayList(
                    serverUtils.getNoteSummaries(noteOverviewCtrl.getSelectedCollectionId()));
            noteOverviewCtrl.setNoteListViewItems(items);
            List<Note> notes = serverUtils.getNotesByCollectionId(noteOverviewCtrl.getSelectedCollectionId());
            if (!notes.isEmpty()) {
                noteOverviewCtrl.showNoteClicked(notes.getFirst().getId());
            } else {
                displayUtils.showWelcomeMessage();
            }
        } catch (NullPointerException | NoSuchElementException e) {
            if (refreshCount < MAX_REFRESH_ATTEMPTS) {
                refreshCount++;
                try {
                    noteOverviewCtrl.getCollectionSelector().getSelectionModel()
                            .select(serverUtils.getAllCollections().getFirst().getCollectionName());
                    noteOverviewCtrl.refresh();
                } catch (NullPointerException | NoSuchElementException ne) {
                    if (refreshCount < MAX_REFRESH_ATTEMPTS) {
                        refreshCount++;
                        serverUtils.createCollection("<default>");
                        noteOverviewCtrl.refresh();
                    } else {
                        System.err.println("Congratulations! You found an easter egg! " +
                                "Here's an egg for you \uD83E\uDD5A" +
                                "Maximum refresh attempts reached. Aborting further refresh calls.");
                    }
                }
            } else {
                System.err.println("Congratulations! You found an easter egg! " +
                        "Here's an egg for you \uD83E\uDD5A" +
                        "Maximum refresh attempts reached. Aborting further refresh calls.");
            }
        }
    }

    public void refreshCollectionChanger() {
        ChoiceBox<String> collectionChanger = noteOverviewCtrl.getCollectionChanger();
        collectionChanger.setItems(FXCollections.observableList(
                serverUtils.getAllCollections().stream().map(NoteCollection::getCollectionName).toList()));
        Note selectedNote = noteOverviewCtrl.getSelectedNote();
        try {
            if (selectedNote != null) {
                collectionChanger.getSelectionModel().select(
                        serverUtils.getNoteCollectionByNoteId(selectedNote.getId()).getCollectionName());
            }
        } catch (Exception e) {
            //TODO
            // This still throws errors on the server because the Note Class' getCollection() method
            // always returns null, i dont know what to do about that
        }
    }
}
