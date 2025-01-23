package client.utils.misc;

import client.scenes.NoteOverviewCtrl;
import client.utils.FileUtils;
import commons.EmbeddedFile;
import commons.Note;
import commons.NoteSummary;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class HandleUtils {
    private NoteOverviewCtrl noteOverviewCtrl;
    private FileUtils fileUtils;

    public HandleUtils(NoteOverviewCtrl noteOverviewCtrl, FileUtils fileUtils) {
        this.noteOverviewCtrl = noteOverviewCtrl;
        this.fileUtils = fileUtils;
    }

    public void noteListKeyPress(KeyEvent event, TextField searchBar, ListView<NoteSummary> noteListView) {
        if (noteListView.getSelectionModel().getSelectedItem() != null &&
                (event.getCode() == KeyCode.DOWN || event.getCode() == KeyCode.UP)) {
            noteOverviewCtrl.showNoteClicked(noteListView.getSelectionModel().getSelectedItem().getId());
        }
        if (event.getCode() == KeyCode.ESCAPE) {searchBar.requestFocus();}
    }

    public void noteContentKeyPress(KeyEvent event, TextArea noteContentField,
                                    Button editButton, ListView<NoteSummary> noteListView) {
        KeyCode code = event.getCode();
        if (noteContentField.getCaretPosition() == 0) {
            if (code == KeyCode.UP) {
                editButton.requestFocus();
            } else if (code == KeyCode.LEFT) {
                noteListView.requestFocus();
            }
        }
    }

    public void controlKeyPress(KeyEvent event, ListView<NoteSummary> noteListView, TextArea noteContentField) {
        KeyCode code = event.getCode();
        if (code == KeyCode.R) {
            noteOverviewCtrl.refresh();
        } else if (noteListView.isFocused() && code == KeyCode.N) {
            noteOverviewCtrl.addNote();
        } else if (noteListView.isFocused() && code == KeyCode.DELETE) {
            noteOverviewCtrl.removeNote();
            event.consume();
        } else if ((noteListView.isFocused() || noteContentField.isFocused()) && code == KeyCode.E) {
            noteOverviewCtrl.edit();
            event.consume();
        }
    }

    public void keyPress(KeyEvent event, TextField searchBar,
                         ChoiceBox<String> collectionSelector, CheckBox matchCase) {
        KeyCode code = event.getCode();
        if (code == KeyCode.ESCAPE) {
            searchBar.requestFocus();
        } else if (matchCase.isFocused() && code == KeyCode.LEFT) {
            searchBar.requestFocus();
        } else if (event.isControlDown()) {
            noteOverviewCtrl.handleControlKeyPress(event);
        } else if (event.isAltDown() && code == KeyCode.C) {
            collectionSelector.show();
            event.consume();
        }
    }

    public void searchBarKeyPress(KeyEvent event, TextField searchBar,
                                  CheckBox matchCase, ListView<NoteSummary> noteListView) {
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
                fileUtils.downloadFile(selectedNote.getId(), file);
                noteOverviewCtrl.showNoteClicked(selectedNote.getId());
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

            editIcon.setFocusTraversable(true);
            removeIcon.setFocusTraversable(true);

            HBox fileView = new HBox(0, label, editContainer, removeContainer);
            fileView.setPadding(new Insets(4, 10, 4, 10));
            fileView.setAlignment(Pos.CENTER_LEFT);
            fileView.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(15), null)));
            fileContainer.getChildren().add(fileView);
        }
    }
}
