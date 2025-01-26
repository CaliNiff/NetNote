package client.utils.misc;

import client.scenes.NoteOverviewCtrl;
import client.utils.FileUtils;
import commons.NoteSummary;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.Optional;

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
                                    Button editButton, ListView<NoteSummary> noteListView, Button addFileButton, ChoiceBox<String> collectionChanger) {
        KeyCode code = event.getCode();
        if (noteContentField.getCaretPosition() == 0) {
            if (code == KeyCode.UP) {
                editButton.requestFocus();
            } else if (code == KeyCode.LEFT) {
                noteListView.requestFocus();
            }
        }else if (noteContentField.getCaretPosition() == noteContentField.getLength() && code == KeyCode.DOWN) {
            addFileButton.requestFocus();
        }else if (event.isAltDown() && code == KeyCode.C) {
            collectionChanger.show();
            event.consume();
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
        else if (code == KeyCode.T) {tagKeyPress(event);}
    }
    public void tagKeyPress(KeyEvent event){
        KeyCode code = event.getCode();
        if (code == KeyCode.T && !event.isAltDown()) {
            ObservableList<Node> childrenList = noteOverviewCtrl.tagBox.getChildren();
            Optional<Node> comboNode = childrenList.stream()
                    .filter(node -> node instanceof ComboBox)
                    .findFirst();
            comboNode.ifPresent(node -> ((ComboBox<?>) node).show());
            event.consume();
        }
        else if (code == KeyCode.T && !noteOverviewCtrl.tagBox.getChildren().isEmpty()) {
            noteOverviewCtrl.clearTags();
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
                if (noteListView.getSelectionModel().getSelectedItem() != null){
                noteOverviewCtrl.showNoteClicked(noteListView.getSelectionModel().getSelectedItem().getId());}
                event.consume();
            }
        }
    }


}
