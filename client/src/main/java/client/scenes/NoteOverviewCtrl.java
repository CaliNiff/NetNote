package client.scenes;
import client.utils.*;

import java.util.List;
import java.util.prefs.Preferences;

import client.utils.misc.*;
import com.google.inject.Inject;
import commons.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.scene.input.KeyEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;


import java.io.File;
import java.net.URL;
import java.util.*;

public class NoteOverviewCtrl implements Initializable {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;
    private final FileUtils fileUtils;

    private final DisplayUtils displayUtils;
    private final MiscUtils miscUtils;
    private final HandleUtils handleUtils;
    private final CollectionUtils collectionUtils;


    private long mainCollectionId;

    private Note selectedNote;
    private long selectedCollectionId;
    private String defaultCollectionName;
    private static final Preferences preferences = Preferences.userNodeForPackage(NoteOverviewCtrl.class);


    private static final String LAST_OPENED_COLLECTION_KEY = "lastOpenedCollectionId";
    private static final String LAST_OPENED_NOTE_KEY = "lastOpenedNoteId";
    private long lastOpenedCollectionId = -1; // Default to -1 or an invalid ID
    private long lastOpenedNoteId = -1;       // Default to -1 or an invalid ID

    private int charCountSinceUpdate = 0;
    @FXML
    private WebView markdownPreview;

    @FXML
    private TextField searchBar;
    @FXML
    private CheckBox matchCase;
    @FXML
    private CheckBox matchWholeWord;
    @FXML
    private CheckBox checkAllCollections;
    @FXML
    private ListView<NoteSummary> noteListView;

    @FXML
    private TextArea noteContentField;
    @FXML
    private Label noteTitleField;
    @FXML
    private Button editButton;
    @FXML
    private HBox fileContainer;
    @FXML
    private Button addFileButton;
    @FXML
    private ChoiceBox<String> collectionSelector;
    private ObservableList<String> collectionNames;

    @FXML
    private HBox tagBox;
    private List<String> tagsAvailable;
    private List<String> tagsSelected;


    /**
     * INJECTIONS
     */
    @Inject
    public NoteOverviewCtrl(MainCtrl mainCtrl, ServerUtils serverUtils, AlertUtils alertUtils,
                            FileUtils fileUtils) {
        this.mainCtrl = mainCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alertUtils;
        this.fileUtils = fileUtils;
        tagsSelected = new ArrayList<>();
        collectionNames = FXCollections.observableArrayList();

        displayUtils = new DisplayUtils(this);
        miscUtils = new MiscUtils(mainCtrl, this, serverUtils, alertUtils, fileUtils);
        handleUtils = new HandleUtils(this, fileUtils);
        collectionUtils = new CollectionUtils(mainCtrl, this,serverUtils);
    }


    //////////// INITIALIZATION


    /**
     * INITIALIZATION OF THE CLIENT
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {

        // Retrieve the last opened collection and note IDs from preferences
        lastOpenedCollectionId = preferences.getLong(LAST_OPENED_COLLECTION_KEY, -1);
        lastOpenedNoteId = preferences.getLong(LAST_OPENED_NOTE_KEY, -1);
        defaultCollectionName = preferences.get("defaultCollectionName", "<default>");

        // Set up collections first
        setupCollections();

        // Check if the last opened collection ID is valid
        if (lastOpenedCollectionId != -1) {
            if (lastOpenedCollectionId == -2) {
                // If the last opened collection is "<view all>", select the "view all" option
                collectionSelector.getSelectionModel().select("<view all>");
                System.out.println("Restoring to 'View All' collection.");
            } else {
                // If it's a valid collection ID, select the collection by name
                NoteCollection lastOpenedCollection = serverUtils.getNoteCollectionById(lastOpenedCollectionId);
                if (lastOpenedCollection != null) {
                    collectionSelector.getSelectionModel().select(lastOpenedCollection.getCollectionName());
                    System.out.println("Restoring to collection: " + lastOpenedCollection.getCollectionName());
                } else {
                    // If the collection doesn't exist (maybe deleted or invalid), select "<view all>"
                    collectionSelector.getSelectionModel().select("<view all>");
                    preferences.putLong(LAST_OPENED_COLLECTION_KEY, -1);  // Clear the invalid ID
                    System.out.println("Invalid collection, restoring to 'View All'.");
                }
            }
            refresh();
        } else {
            // If no valid collection was stored, select "<view all>" as the default
            collectionSelector.getSelectionModel().select("<view all>");
            System.out.println("No valid collection stored, selecting 'View All'.");
        }

        displayUtils.initializeUI(noteListView, markdownPreview);
        MarkdownParser.setOverviewCtrl(this);
        markdownPreview.getEngine().setOnAlert(event -> {
            String[] message = event.getData().split(":");
            String type = message[0];
            String title = message[1];
            if(type.equals("tag")){
                addSelectedTag(title);
            } else{
                openSelectedLink(title);
            }
        });
    }

    private void setupCollections(){
        collectionUtils.setupCollections(defaultCollectionName, collectionSelector, collectionNames, markdownPreview);
        noteListView.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(this::handleKeyPress);
            }
        });
    }

    //////////// COLLECTIONS

    public void setDefaultCollectionName(String defaultCollectionName) {
        this.defaultCollectionName = defaultCollectionName.trim();
        preferences.put("defaultCollectionName", this.defaultCollectionName);
    }


    //////////// GENERAL CLIENT-SERVER UPDATE


    public void handleKeyPress(KeyEvent event) {
        handleUtils.keyPress(event,searchBar,collectionSelector,matchCase);
    }
    public void handleSearchBarKeyPress(KeyEvent event) {
        handleUtils.searchBarKeyPress(event, searchBar,matchCase,noteListView);
    }
    public void handleControlKeyPress(KeyEvent event) {
        handleUtils.controlKeyPress(event,noteListView,noteContentField);
    }

    public void handleNoteListKeyPress(KeyEvent event) {
        handleUtils.noteListKeyPress(event, searchBar, noteListView);
    }

    public void handleNoteContentKeyPress(KeyEvent event) {
        handleUtils.noteContentKeyPress(event,noteContentField,editButton,noteListView);
    }

    public void handleCollectionSelect(ActionEvent event) {
        refresh();
    }

    /**
     * NOTE LIST BUTTONS
     */
    public void refresh() {
        collectionUtils.refreshCollections();
        miscUtils.checkingAllCollections();
        startSearch();
    }

    private void refreshTags(){
        List<Tag> tags = new ArrayList<>();
        for(NoteSummary sum : noteListView.getItems()){
            Note note = serverUtils.getNoteById(sum.getId());
            for(String tag : note.getTags()){
                tags.add(new Tag(tag, note.getId()));
            }
        }

        tagsAvailable = tags.stream().map(Tag::getName).distinct().toList();
        tagsSelected.removeIf(tag -> !tagsAvailable.contains(tag));
        generateTagDropdowns();
    }

    public boolean linkExists(String link){
        if(serverUtils == null) return false;
        NoteCollection coll = serverUtils.getNoteCollectionByNoteId(selectedNote.getId());
        return coll.getNotes().stream().map(Note::getTitle).toList().contains(link);
    }

    public void handleContentChange(){
        if (this.selectedNote == null)
            return;
        charCountSinceUpdate++;
        selectedNote.setDate(new Date());
        if(charCountSinceUpdate < 7) return;
        charCountSinceUpdate = 0;
        saveSelectedNoteContent();

        if (selectedNote == null)
            displayUtils.noteDeleted();
        else
            showNoteClicked(selectedNote.getId());
    }

    public void saveSelectedNoteContent(){
        if (!serverUtils.collectionExists(selectedCollectionId))    collectionUtils.refreshCollections();
        if(selectedNote == null) return;

        selectedNote.setContent(noteContentField.getText());
        selectedNote = serverUtils.updateNote(selectedNote.getId(),selectedNote);
    }


    //////////// TAGS

    private void addSelectedTag(String tag){
        if(tagsSelected.contains(tag)) return;
        tagsSelected.add(tag);
        refresh();
    }

    private void openSelectedLink(String noteName){
        if(selectedNote == null) return;
        NoteCollection coll = serverUtils.getNoteCollectionByNoteId(selectedNote.getId());
        Note newNote = coll.getNotes().stream()
                .filter(note -> note.getTitle().equals(noteName))
                .toList()
                .getFirst();
        noteListView.getSelectionModel().select(new NoteSummary(newNote.getId(),newNote.getTitle()));
        handleListClick();
    }


    public void generateTagDropdowns(){
        tagBox.getChildren().clear();

        List<String> unselectedTags = new ArrayList<>();
        for(String tag :tagsAvailable){
            if(!tagsSelected.contains(tag)) unselectedTags.add(tag);
        }

        for (String tag : tagsSelected) {
            addDropdown(tag, unselectedTags);
        }
        if(!unselectedTags.isEmpty()) addDropdown(null, unselectedTags);


        // generate clear tags button
        Button clearButton = new Button();
        clearButton.setText("Clear tags");
        clearButton.setOnAction(_ -> clearTags());

        tagBox.getChildren().add(clearButton);
    }

    public void addDropdown(String selectedItem, List<String> unselectedTags){
        ComboBox<String> dropdown = new ComboBox<>();
        ObservableList<String> observableTags = FXCollections.observableArrayList(unselectedTags);
        dropdown.setItems(observableTags);
        if(selectedItem != null) dropdown.getSelectionModel().select(selectedItem);
        dropdown.getSelectionModel().selectedItemProperty().addListener((_, oldValue, newValue) -> {
            if (oldValue != null) tagsSelected.remove(oldValue);
            tagsSelected.add(newValue);
            generateTagDropdowns();
            setNoteListViewItems(noteListView.getItems());
        });
        tagBox.getChildren().add(dropdown);
    }

    public void clearTags(){
        tagsSelected = new ArrayList<>();
        setNoteListViewItems(noteListView.getItems());
        refresh();
    }

    //////////// NOTES


    public void addNote() {
        mainCtrl.showAddNote(this.selectedCollectionId);
    }

    public void removeNote(){
        if (noteListView.getSelectionModel().isEmpty()){
            alertUtils.noNoteSelectedWarning();
            return;
        }
        miscUtils.removeNote(noteListView);
        miscUtils.updateFileList();
    }

    /**
     * NOTE DISPLAY FUNCTIONS
     */
    public void edit(){
        selectedNote = serverUtils.getNoteById(selectedNote.getId());
        if (selectedNote == null){
            displayUtils.noteDeleted();
        }
        else {
            mainCtrl.showEditTitle(selectedNote);
            refresh();
        }
    }

    public void setNoteListViewItems(ObservableList<NoteSummary> summaries) {
        if (!tagsSelected.isEmpty()) {
            List<Note> filteredNotes = new ArrayList<>();
            for (NoteSummary summary : summaries) {
                Note note = serverUtils.getNoteById(summary.getId());
                if (noteContainsAllSelectedTags(note)) {
                    filteredNotes.add(note);
                }
            }

            summaries.removeIf(summary -> filteredNotes.stream()
                    .noneMatch(note -> note.getId() == summary.getId()));
        }
        noteListView.setItems(summaries);
        refreshTags();
    }

    private boolean noteContainsAllSelectedTags(Note note) {
        return tagsSelected.stream().allMatch(tag -> note.getTags().contains(tag));
    }


    /**
     * NOTE LIST FUNCTIONS
     */
    public void handleListClick() {
        NoteSummary selectedItem = noteListView.getSelectionModel().getSelectedItem();
        if (selectedItem != null){
            showNoteClicked(selectedItem.getId());
        }
    }

    public void showNoteClicked(long noteId) {
        saveSelectedNoteContent();
        selectedNote = serverUtils.getNoteById(noteId);
        displayUtils.showNoteClicked(selectedNote);
    }

    //////////// FILES

    /**
     * EMBEDDED FILES FUNCTIONS
     */
    public void addFile(){
        if(selectedNote == null) return;
        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(new Stage());
        if(file == null) return;
        fileUtils.uploadFile(file, selectedNote.getId());
        showNoteClicked(selectedNote.getId());
    }

    public void editFileName(EmbeddedFile file) {
        TextInputDialog dialog = new TextInputDialog(file.getFileName());
        dialog.setTitle("Edit the name of the file");
        dialog.setHeaderText("Edit the name of the file");
        dialog.setContentText("Enter new file name:");

        dialog.showAndWait().ifPresent(newName -> {
            fileUtils.changeFileName(file, selectedNote.getId(), newName);
            showNoteClicked(selectedNote.getId());
        });
    }

    public void deleteFile(EmbeddedFile file) {
        boolean response = AlertUtils.deleteFileAlert(file.getFileName() + "." + file.getFileType());
        if(response){
            fileUtils.deleteFile(file, selectedNote.getId());
        }
    }


    //////////// SEARCH


    public void checkingAllCollections(){
        miscUtils.checkingAllCollections();
        startSearch();
    }

    /**
     * SEARCH IMPLEMENTATION
     * Attached to the search bar
     * Called for every key press while on the search bar
     * Looks for matches in all note collections (for both title and content of each note)
     * modifies noteListView into only containing summaries of notes that have at least one match
     * changes the title to also contain the amount of matches found
     */
    public void startSearch() {
        if (searchBar.getCharacters().toString().isEmpty())
            collectionUtils.refreshCollections();
        else
            miscUtils.search(matchCase.isSelected(),matchWholeWord.isSelected(), checkAllCollections.isSelected(),
                    selectedCollectionId, searchBar.getCharacters().toString());
    }

    //////////// GETTERS

    public TextArea getNoteContentField() {
        return noteContentField;
    }
    public Label getNoteTitleField() {
        return noteTitleField;
    }

    public Button getEditButton() {
        return editButton;
    }

    public Button getAddFileButton() {
        return addFileButton;
    }

    public String getDefaultCollectionName() {
        return defaultCollectionName;
    }

    public long getSelectedCollectionId() {
        return selectedCollectionId;
    }
    public Note getSelectedNote() {
        return selectedNote;
    }

    public HBox getFileContainer() {
        return fileContainer;
    }

    public MiscUtils getMiscUtils() {
        return miscUtils;
    }

    public FileUtils getFileUtils() {
        return fileUtils;
    }


    //////////// SETTERS

    public void setMainCollectionId(long mainCollectionId) {
        this.mainCollectionId = mainCollectionId;
    }

    public void setSelectedCollectionId(long selectedCollectionId) {
        this.selectedCollectionId = selectedCollectionId;
    }

    public void setSelectedNote(Note selectedNote){
        this.selectedNote = selectedNote;
    }

    public ChoiceBox<String> getCollectionSelector() {
        return collectionSelector;
    }

    public ObservableList<String> getCollectionNames() {
        return collectionNames;
    }

    public CheckBox getCheckAllCollections() {
        return checkAllCollections;
    }

    public TextField getSearchBar() {
        return searchBar;
    }
}
