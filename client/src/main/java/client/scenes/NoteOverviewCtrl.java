package client.scenes;
import client.utils.AlertUtils;
import client.utils.ConfigUtils;
import client.utils.FileUtils;
import client.utils.MarkdownParser;
import client.utils.ServerUtils;
import java.util.prefs.Preferences;
import com.google.inject.Inject;
import commons.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.yaml.snakeyaml.error.Mark;

import java.io.File;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class NoteOverviewCtrl implements Initializable {
    private final MainCtrl mainCtrl;
    private final ServerUtils serverUtils;
    private final AlertUtils alertUtils;
    private Note selectedNote;
    private final FileUtils fileUtils;
    // TODO remove this when collection behavior is implemented
    private long mainCollectionId;

    private long selectedCollectionId;
    private String defaultCollectionName;
    private static final Preferences preferences = Preferences.userNodeForPackage(NoteOverviewCtrl.class);


    private static final String LAST_OPENED_COLLECTION_KEY = "lastOpenedCollectionId";
    private static final String LAST_OPENED_NOTE_KEY = "lastOpenedNoteId";
    private long lastOpenedCollectionId = -1; // Default to -1 or an invalid ID
    private long lastOpenedNoteId = -1;       // Default to -1 or an invalid ID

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
    private int charCountSinceUpdate = 0;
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
    private ObservableList<String> collectionNames = FXCollections.observableArrayList();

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
        } else {
            // If no valid collection was stored, select "<view all>" as the default
            collectionSelector.getSelectionModel().select("<view all>");
            System.out.println("No valid collection stored, selecting 'View All'.");
        }

        // Select the last opened note, if available
        if (lastOpenedNoteId != -1) {
            showNoteClicked(lastOpenedNoteId);
            System.out.println("Restoring to note ID: " + lastOpenedNoteId);
        } else {
            showWelcomeMessage(); // Or show a default note
            System.out.println("No valid note stored, showing welcome message.");
        }

        // Make sure to refresh UI and load other necessary configurations
        refresh();
        loadCss(ConfigUtils.readCss());
        MarkdownParser.setOverviewCtrl(this);
        markdownPreview.getEngine().setOnAlert(event -> {
            String message = event.getData();
            addSelectedTag(message);
        });
    }

    private void loadCss(String css){
        WebEngine webEngine = this.markdownPreview.getEngine();
        webEngine.documentProperty().addListener((_, _, _) -> webEngine.executeScript(
                "var style = document.createElement('style');" +
                        "style.innerHTML = `" + css + "`;" +
                        "document.head.appendChild(style);"
        ));
    }

    private void setupCollections(){
        // TODO add actual collection behavior -> non basic requirement

        // check if there is already a collection else make one
        List<NoteCollection> allCol = serverUtils.getAllCollections();
        if(allCol.isEmpty()){
            this.mainCollectionId = serverUtils.createCollection(defaultCollectionName);
        } else {
            this.mainCollectionId = allCol.getFirst().getId();
        }
        collectionSelector.setOnAction(this::handleCollectionSelect);

        List<NoteCollection> allCollections = serverUtils.getAllCollections();

        // Check if collections exist in the database
        if (allCollections.isEmpty()) {
            this.selectedCollectionId = serverUtils.createCollection("Your First Collection!");
            Note hardCodedTestNote = serverUtils.addNote(new Note("Welcome to NetNote!",
                            "You can begin by creating a new note by pressing \"Add Note\" in the bottom left!"),
                    selectedCollectionId);
            displayNoteContent(hardCodedTestNote.getContent());
            displayNoteTitle(hardCodedTestNote.getTitle());
        } else {
            this.selectedCollectionId = allCollections.getFirst().getId();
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
                serverUtils.getNoteCollectionById(selectedCollectionId).getCollectionName());

        noteContentField.textProperty().addListener((_, _, currentText) -> {
            displayMarkdownPreview(currentText);
            handleContentChange();
        });
        noteListView.sceneProperty().addListener((_, _, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(this::handleKeyPress);
            }
        });
        searchBar.setPromptText("Search for notes inside this collection...");
    }

    //////////// COLLECTIONS

    public String getDefaultCollectionName() {
        return defaultCollectionName;
    }

    public void setDefaultCollectionName(String defaultCollectionName) {
        this.defaultCollectionName = defaultCollectionName.trim();
        preferences.put("defaultCollectionName", this.defaultCollectionName);
    }

    public void getAllCollections(){
        collectionSelector.setItems(FXCollections.observableArrayList(
                serverUtils.getAllCollections().stream().map(b -> b.toString()).toList()));
    }


    //////////// GENERAL CLIENT-SERVER UPDATE


    public void handleKeyPress(KeyEvent event) {
        KeyCode code = event.getCode();
        if (code == KeyCode.ESCAPE) {
            searchBar.requestFocus();
        } else if (matchCase.isFocused() && code == KeyCode.LEFT) {
            searchBar.requestFocus();
        } else if (event.isControlDown()) {
            handleControlKeyPress(event);
        } else if (event.isAltDown() && code == KeyCode.C) {
            collectionSelector.show();
            event.consume();
        }
    }
    public void handleSearchBarKeyPress(KeyEvent event) {
        if (searchBar.getCaretPosition() == searchBar.getLength()) {
            if (event.getCode() == KeyCode.RIGHT) {
                matchCase.requestFocus();
                event.consume();
            } else if (event.getCode() == KeyCode.DOWN) {
                noteListView.requestFocus();
                event.consume();
            }
        }
    }
    public void handleControlKeyPress(KeyEvent event) {
        KeyCode code = event.getCode();
        if (code == KeyCode.R) {
            refresh();
        } else if (noteListView.isFocused() && code == KeyCode.N) {
            addNote();
        } else if (noteListView.isFocused() && code == KeyCode.DELETE) {
            removeNote();
            event.consume();
        } else if ((noteListView.isFocused() || noteContentField.isFocused()) && code == KeyCode.E) {
            edit();
            event.consume();
        }
    }
    public void handleNoteListKeyPress(KeyEvent event) {
        if (noteListView.getSelectionModel().getSelectedItem() != null &&
                (event.getCode() == KeyCode.DOWN || event.getCode() == KeyCode.UP)) {
            showNoteClicked(noteListView.getSelectionModel().getSelectedItem().getId());
        }
        if (event.getCode() == KeyCode.ESCAPE) {searchBar.requestFocus();}
    }

    public void handleNoteContentKeyPress(KeyEvent event) {
        KeyCode code = event.getCode();
        if (noteContentField.getCaretPosition() == 0) {
            if (code == KeyCode.UP) {
                editButton.requestFocus();
            } else if (code == KeyCode.LEFT) {
                noteListView.requestFocus();
            }
        }
    }

    /**
     * COLLECTION SELECTOR
     */
    public void handleCollectionSelect(ActionEvent event) {
        refresh();
    }

    /**
     * NOTE LIST BUTTONS
     */
    public void refresh() {
        refreshCollections();
        startSearch();
    }

    private void refreshTags(){
        List<Tag> tags = new ArrayList<>();
        for(NoteSummary sum : noteListView.getItems()){
            Note note = serverUtils.getNoteById(sum.getId());
            note.setTags(MarkdownParser.getNoteTags(note.getContent()));
            for(String tag : note.getTags()){
                tags.add(new Tag(tag, note.getId()));
            }
        }

        tagsAvailable = tags.stream().map(Tag::getName).distinct().toList();
        tagsSelected.removeIf(tag -> !tagsAvailable.contains(tag));
        generateTagDropdowns();
    }

    public void refreshCollections(){
        String selectedCollection = collectionSelector.getSelectionModel().getSelectedItem();
        if (selectedCollection == null || selectedCollection.isEmpty()) { return; }
        if (selectedCollection.equals("<View All>")) {
            ObservableList<NoteSummary> notes = FXCollections.observableArrayList(
                    serverUtils.getAllNoteSummaries());
            setNoteListViewItems(notes);
            selectedCollectionId = 0;
        } else if (Objects.equals(selectedCollection, "<Edit Collections>")) {
            mainCtrl.showCollectionOverview();
        } else {
            try {
                selectedCollectionId = serverUtils.getAllCollectionsByName(selectedCollection).getFirst().getId();
                ObservableList<NoteSummary> items = FXCollections.observableArrayList(
                        serverUtils.getNoteSummaries(this.selectedCollectionId));
                setNoteListViewItems(items);
            } catch (NullPointerException | NoSuchElementException e ) {
                try {
                    collectionSelector.getSelectionModel()
                            .select(serverUtils.getAllCollections().getFirst().getCollectionName());
                } catch (NullPointerException | NoSuchElementException ne) {
                    serverUtils.createCollection("<default>");
                }
            }
        }

        collectionNames.clear();
        collectionNames.addAll(serverUtils.getAllCollections().stream()
                .map(c -> (c.getCollectionName()))
                .toList());
        collectionNames.add("<View All>");
        collectionNames.add("<Edit Collections>");

        if (!selectedCollection.equals("<View All>") && serverUtils.collectionExists(selectedCollectionId)) {
            collectionSelector.getSelectionModel().select(
                    serverUtils.getNoteCollectionById(selectedCollectionId).getCollectionName());
        } else { collectionSelector.getSelectionModel().select("<View All>"); }
    }

    public void handleContentChange(){
        if (this.selectedNote == null)
            return;
        charCountSinceUpdate++;
        selectedNote.setDate(new Date());
        if(charCountSinceUpdate < 10) return;
        charCountSinceUpdate = 0;
        saveSelectedNoteContent();
        if (selectedNote == null){
            noteDeleted();
        }
        else{
            showNoteClicked(selectedNote.getId());
        }
    }

    public void saveSelectedNoteContent(){
        if (!serverUtils.collectionExists(selectedCollectionId))    refreshCollections();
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

    public void setNoteTags(List<String> tags){
        if(selectedNote != null){
            selectedNote.setTags(tags);
        }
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

        NoteSummary selectedNote = noteListView.getSelectionModel().getSelectedItem();
        alertUtils.confirmNoteDeletionAlert(selectedNote, () -> {
            serverUtils.deleteNote(selectedNote.getId());
            refresh();
            showWelcomeMessage();
        });
        this.selectedNote = null;
        updateFileList();
    }

    /**
     * NOTE DISPLAY FUNCTIONS
     */
    public void edit(){
        selectedNote = serverUtils.getNoteById(selectedNote.getId());
        if (selectedNote == null){
            noteDeleted();
        }
        else {
            mainCtrl.showEditTitle(selectedNote);
            refresh();
        }
    }

    public void displayNoteContent(String content) {
        noteContentField.setText(content);
    }

    public void displayNoteTitle(String title) {
        noteTitleField.setText(title);
    }

    public void displayMarkdownPreview(String text) {
        String htmlText = MarkdownParser.parse(text);
        markdownPreview.getEngine().loadContent(htmlText, "text/html");
    }

    // this code is utter dogshit I with to never look at it again
    private void setNoteListViewItems(ObservableList<NoteSummary> summaries) {
        if (!tagsSelected.isEmpty()) {
            List<Note> filteredNotes = new ArrayList<>();
            for (NoteSummary summary : summaries) {
                Note note = serverUtils.getNoteById(summary.getId());
                note.setTags(MarkdownParser.getNoteTags(note.getContent()));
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
        editButton.setVisible(true);
        noteContentField.setEditable(true);
        this.selectedNote = serverUtils.getNoteById(noteId);
        if (selectedNote != null) {
            String noteTitle = selectedNote.getTitle();
            String noteContent = selectedNote.getContent();
            displayNoteContent(noteContent);
            displayNoteTitle(noteTitle);
            displayNoteContent(noteContent);
            displayNoteTitle(noteTitle);
            updateFileList();
        }
        else{
            noteDeleted();
        }
    }

    public void noteDeleted(){
        AlertUtils alert = new AlertUtils();
        alert.noteRemovedAlert();
        refresh();
        showWelcomeMessage();
    }

    public void showWelcomeMessage(){
        Note hardCodedTestNote = new Note("Welcome to NetNote!",
                "You can begin by creating a new note by pressing \"Add Note\" in the bottom left!");
        displayNoteContent(hardCodedTestNote.getContent());
        displayNoteTitle(hardCodedTestNote.getTitle());
        editButton.setVisible(false);
        noteContentField.setEditable(false);
        addFileButton.setVisible(false);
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

    public void updateFileList() {
        if(fileContainer == null) {
            return;
        }

        fileContainer.getChildren().clear();
        if(selectedNote == null) {
            addFileButton.setVisible(false);
            return;
        }else{
            addFileButton.setVisible(true);
        }
        for (EmbeddedFile file : selectedNote.getAttachedFiles()) {
            Label label = new Label(file.getFileName() + "." + file.getFileType());
            label.setStyle("-fx-background-color: white; " +
                    "-fx-border-color: white; -fx-border-radius: 10; -fx-background-radius: 10;");
            label.setOnMouseClicked(e -> {
                fileUtils.downloadFile(selectedNote.getId(), file);
                showNoteClicked(selectedNote.getId());
            });

            Image editImage = new Image("/client/icons/iconita.png");
            Image removeImage = new Image("/client/icons/remove-button.png");
            ImageView editIcon = new ImageView(editImage);
            ImageView removeIcon = new ImageView(removeImage);


            editIcon.setFitHeight(25);
            editIcon.setFitWidth(25);
            StackPane editContainer = new StackPane(editIcon);
            editContainer.setStyle("-fx-padding: 0 5 0 5; -fx-background-color: transparent;");
            editContainer.setOnMouseClicked(e -> {
                editFileName(file);
                showNoteClicked(selectedNote.getId());
            });

            removeIcon.setFitWidth(25);
            removeIcon.setFitHeight(25);
            StackPane removeContainer = new StackPane(removeIcon);
            removeContainer.setStyle("-fx-padding: 0 5 0 5; -fx-background-color: transparent;");
            removeContainer.setOnMouseClicked(e -> {
                deleteFile(file);
                showNoteClicked(selectedNote.getId());
            });

            editIcon.setFocusTraversable(true);
            removeIcon.setFocusTraversable(true);

            HBox fileView = new HBox(0, label, editContainer, removeContainer);
            fileView.setPadding(new Insets(4, 10, 4, 10));
            fileView.setAlignment(Pos.CENTER_LEFT);
            fileView.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(15), null)));
            fileContainer.getChildren().add(fileView);
        }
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
        if (checkAllCollections.isSelected()){
            searchBar.setPromptText("Search for notes across all collections...");
        }
        else{
            searchBar.setPromptText("Search for notes inside this collection...");
        }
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
        if (searchBar.getCharacters().toString().isEmpty()) {
            refreshCollections();
            return;
        }
        List <Note> notes;
        if (checkAllCollections.isSelected()){
            notes = serverUtils.getAllCollections().stream()
                    .flatMap(b -> b.getNotes().stream())
                    .collect(Collectors.toList());
        }
        else{
            notes = serverUtils.getNotesByCollectionId(selectedCollectionId);
        }
        SearchCtrl searchCtrl = new SearchCtrl(
                new SearchQuery(searchBar.getCharacters().toString(),
                        matchCase.isSelected(), matchWholeWord.isSelected()),notes);
        searchCtrl.search();
        setNoteListViewItems(FXCollections.observableArrayList(searchCtrl.getSearchList()));
    }
}
