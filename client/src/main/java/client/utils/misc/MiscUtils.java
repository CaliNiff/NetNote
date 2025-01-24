package client.utils.misc;

import client.scenes.MainCtrl;
import client.scenes.NoteOverviewCtrl;
import client.scenes.SearchCtrl;
import client.utils.AlertUtils;
import client.utils.FileUtils;
import client.utils.MarkdownParser;
import client.utils.ServerUtils;
import commons.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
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
    private FileUtils fileUtils;

    public MiscUtils(MainCtrl mainCtrl, NoteOverviewCtrl noteOverviewCtrl,
                     ServerUtils serverUtils, AlertUtils alertUtils, FileUtils fileUtils){
        this.mainCtrl = mainCtrl;
        this.noteOverviewCtrl = noteOverviewCtrl;
        this.serverUtils = serverUtils;
        this.alertUtils = alertUtils;
        this.fileUtils = fileUtils;
        displayUtils = new DisplayUtils(noteOverviewCtrl);
    }

    public void removeNote(ListView<NoteSummary> noteListView) {
        NoteSummary selectedNote = noteListView.getSelectionModel().getSelectedItem();
        alertUtils.confirmNoteDeletionAlert(selectedNote, () -> {
            fileUtils.deleteNoteFiles(noteOverviewCtrl.getSelectedNote());
            serverUtils.deleteNote(selectedNote.getId());
            noteOverviewCtrl.refresh();
            noteOverviewCtrl.setSelectedNote(null);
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

    public void updateFileList() {
        HBox fileContainer = noteOverviewCtrl.getFileContainer();
        Note selectedNote = noteOverviewCtrl.getSelectedNote();
        Button addFileButton = noteOverviewCtrl.getAddFileButton();

        if(fileContainer == null)   return;
        fileContainer.getChildren().clear();

        if(selectedNote == null) {
            addFileButton.setVisible(false);
            return;
        }
        addFileButton.setVisible(true);

        for (EmbeddedFile file : selectedNote.getAttachedFiles()) {
            Label label = new Label(file.getFileName() + "." + file.getFileType());
            label.setStyle("-fx-background-color: white; " +
                    "-fx-border-color: white; -fx-border-radius: 10; -fx-background-radius: 10;");
            label.setOnMouseClicked(e -> {
                noteOverviewCtrl.getFileUtils().downloadFile(selectedNote.getId(), file);
                alertUtils.showDownloadNotification("The download was successful");
                noteOverviewCtrl.showNoteClicked(selectedNote.getId());
            });

            Image editImage = new Image("/client/icons/iconita.png");
            Image quoteImage = new Image("/client/icons/quote.png");
            Image removeImage = new Image("/client/icons/remove-button.png");
            ImageView editIcon = new ImageView(editImage);
            ImageView removeIcon = new ImageView(removeImage);
            ImageView quoteIcon = new ImageView(quoteImage);


            editIcon.setFitHeight(25);
            editIcon.setFitWidth(25);
            StackPane editContainer = new StackPane(editIcon);
            editContainer.setStyle("-fx-padding: 0 5 0 5; -fx-background-color: transparent;");
            editContainer.setOnMouseClicked(e -> {
                noteOverviewCtrl.editFileName(file);
                noteOverviewCtrl.showNoteClicked(selectedNote.getId());
            });

            removeIcon.setFitWidth(25);
            removeIcon.setFitHeight(25);
            StackPane removeContainer = new StackPane(removeIcon);
            removeContainer.setStyle("-fx-padding: 0 5 0 5; -fx-background-color: transparent;");
            removeContainer.setOnMouseClicked(e -> {
                noteOverviewCtrl.deleteFile(file);
                noteOverviewCtrl.showNoteClicked(selectedNote.getId());
            });

            quoteIcon.setFitWidth(25);
            quoteIcon.setFitHeight(25);
            StackPane quoteContainer = new StackPane(quoteIcon);
            quoteContainer.setStyle("-fx-padding: 0 5 0 5; -fx-background-color: transparent;");
            quoteContainer.setOnMouseClicked(e -> {
                int position = noteOverviewCtrl.getNoteContentField().getCaretPosition();
                String textAppended = "![info](http://localhost:8080/files/"
                        + selectedNote.getId() + "/" + file.getId()+")";
                noteOverviewCtrl.getNoteContentField().insertText(position, textAppended);
                noteOverviewCtrl.getNoteContentField().requestFocus();
                noteOverviewCtrl.getNoteContentField().positionCaret(position + textAppended.length());
                noteOverviewCtrl.showNoteClicked(selectedNote.getId());
            });


            editIcon.setFocusTraversable(true);
            removeIcon.setFocusTraversable(true);
            quoteIcon.setFocusTraversable(true);
            HBox fileView;
            if(file.getFileType().equals("png" ) || file.getFileType().equals("jpg")) {
                fileView = new HBox(0, label, editContainer, removeContainer, quoteContainer);
            }else{
                fileView = new HBox(0, label, editContainer, removeContainer);            }
            fileView.setPadding(new Insets(4, 10, 4, 10));
            fileView.setAlignment(Pos.CENTER_LEFT);
            fileView.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(15), null)));
            fileContainer.getChildren().add(fileView);
        }


    }
}
