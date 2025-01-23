package client.utils.misc;

import client.scenes.MainCtrl;
import client.scenes.NoteOverviewCtrl;
import client.scenes.SearchCtrl;
import client.utils.AlertUtils;
import client.utils.MarkdownParser;
import client.utils.ServerUtils;
import commons.Note;
import commons.NoteCollection;
import commons.NoteSummary;
import commons.SearchQuery;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.web.WebView;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Collectors;

public class MiscUtils {
    private MainCtrl mainCtrl;
    private NoteOverviewCtrl noteOverviewCtrl;
    private ServerUtils serverUtils;
    private AlertUtils alertUtils;
    private DisplayUtils displayUtils;

    public MiscUtils(MainCtrl mainCtrl, NoteOverviewCtrl noteOverviewCtrl,
                     ServerUtils serverUtils, AlertUtils alertUtils){
        this.mainCtrl = mainCtrl;
        this.noteOverviewCtrl = noteOverviewCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alertUtils;
        displayUtils = new DisplayUtils(noteOverviewCtrl);
    }

    public void setupCollections(String defaultCollectionName, ChoiceBox<String> collectionSelector,
                                 ObservableList<String> collectionNames, WebView markdownPreview) {
        List<NoteCollection> allCol = serverUtils.getAllCollections();
        if(allCol.isEmpty()){
            noteOverviewCtrl.setMainCollectionId(serverUtils.createCollection(defaultCollectionName));
        } else {
            noteOverviewCtrl.setMainCollectionId(allCol.getFirst().getId());
        }
        collectionSelector.setOnAction(this.noteOverviewCtrl::handleCollectionSelect);
        List<NoteCollection> allCollections = serverUtils.getAllCollections();
        // Check if collections exist in the database
        if (allCollections.isEmpty()) {
            noteOverviewCtrl.setSelectedCollectionId(serverUtils.createCollection("Your First Collection!"));
            Note hardCodedTestNote = serverUtils.addNote(new Note("Welcome to NetNote!",
                            "You can begin by creating a new note by pressing \"Add Note\" in the bottom left!"),
                    noteOverviewCtrl.getSelectedCollectionId());
            displayUtils.displayNoteContent(hardCodedTestNote.getContent());
            displayUtils.displayNoteTitle(hardCodedTestNote.getTitle());
        } else {
            noteOverviewCtrl.setSelectedCollectionId(allCollections.getFirst().getId());
        }

        collectionNames.addAll(allCollections.stream()
                .filter(collection -> collection.getCollectionName() != null
                        && !collection.getCollectionName().isEmpty())
                .map(NoteCollection::getCollectionName)
                .toList()
        );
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

    public void removeNote(ListView<NoteSummary> noteListView) {
        NoteSummary selectedNote = noteListView.getSelectionModel().getSelectedItem();
        alertUtils.confirmNoteDeletionAlert(selectedNote, () -> {
            serverUtils.deleteNote(selectedNote.getId());
            noteOverviewCtrl.refresh();
            displayUtils.showWelcomeMessage();
        });
    }

    public void checkingAllCollections(boolean selected, TextField searchBar) {
        if (selected)
            searchBar.setPromptText("Search for notes across all collections...");
        else
            searchBar.setPromptText("Search for notes inside this collection...");
        noteOverviewCtrl.startSearch();
    }

    public void refreshCollections(ObservableList<String> collectionNames, ChoiceBox<String> collectionSelector,
                                      long selectedCollectionId) {
        String selectedCollection = collectionSelector.getSelectionModel().getSelectedItem();
        if (selectedCollection == null || selectedCollection.isEmpty()) { return; }
        if (selectedCollection.equals("<View All>")) {
            ObservableList<NoteSummary> notes = FXCollections.observableArrayList(
                    serverUtils.getAllNoteSummaries());
            noteOverviewCtrl.setNoteListViewItems(notes);
            noteOverviewCtrl.setSelectedCollectionId(0);
        } else if (Objects.equals(selectedCollection, "<Edit Collections>")) {
            mainCtrl.showCollectionOverview();
        } else {
            try {
                selectedCollectionId = serverUtils.getAllCollectionsByName(selectedCollection).getFirst().getId();
                ObservableList<NoteSummary> items = FXCollections.observableArrayList(
                        serverUtils.getNoteSummaries(noteOverviewCtrl.getSelectedCollectionId()));
                noteOverviewCtrl.setNoteListViewItems(items);
            } catch (NullPointerException | NoSuchElementException e ) {
                try {
                    collectionSelector.getSelectionModel()
                            .select(serverUtils.getAllCollections().getFirst().getCollectionName());
                    noteOverviewCtrl.refresh();
                } catch (NullPointerException | NoSuchElementException ne) {
                    serverUtils.createCollection("<default>");
                    noteOverviewCtrl.refresh();
                }
            }
        }
        collectionNames.clear();
        collectionNames.addAll(serverUtils.getAllCollections().stream()
                .map(NoteCollection::getCollectionName)
                .toList());
        collectionNames.add("<View All>");
        collectionNames.add("<Edit Collections>");

        if (!selectedCollection.equals("<View All>") && serverUtils.collectionExists(selectedCollectionId)) {
            collectionSelector.getSelectionModel().select(
                    serverUtils.getNoteCollectionById(selectedCollectionId).getCollectionName());
        } else { collectionSelector.getSelectionModel().select("<View All>"); }
    }

    public void search(boolean matchCase, boolean matchWholeWord, boolean checkAllCollections,
                       long selectedCollectionId, String searchBar) {
        List<Note> notes = (checkAllCollections || selectedCollectionId == 0
                ? serverUtils.getAllCollections().stream()
                    .flatMap(b -> b.getNotes().stream())
                    .collect(Collectors.toList())

                : serverUtils.getNotesByCollectionId(selectedCollectionId));

        SearchCtrl searchCtrl = new SearchCtrl(new SearchQuery(searchBar, matchCase, matchWholeWord),notes);
        searchCtrl.search();
        noteOverviewCtrl.setNoteListViewItems(FXCollections.observableArrayList(searchCtrl.getSearchList()));
    }
}
