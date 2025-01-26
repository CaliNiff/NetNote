package client.utils.misc;

import client.scenes.*;
import commons.NoteCollection;
import commons.NoteSummary;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;

import java.util.Optional;

public class HandleUtils {
    private NoteOverviewCtrl noteOverviewCtrl;
    private AddNoteCtrl addNoteCtrl;
    private EditTitleCtrl editTitleCtrl;
    private AddCollectionCtrl addCollectionCtrl;
    private CollectionOverviewCtrl collectionOverviewCtrl;

    // Constructor for NoteOverviewCtrl and FileUtils
    public HandleUtils(NoteOverviewCtrl noteOverviewCtrl) {
        this.noteOverviewCtrl = noteOverviewCtrl;
    }

    // Constructor for AddNoteCtrl
    public HandleUtils(AddNoteCtrl addNoteCtrl) {
        this.addNoteCtrl = addNoteCtrl;
    }

    // Constructor for EditTitleCtrl
    public HandleUtils(EditTitleCtrl editTitleCtrl) {
        this.editTitleCtrl = editTitleCtrl;
    }

    // Constructor for AddCollectionCtrl
    public HandleUtils(AddCollectionCtrl addCollectionCtrl) {
        this.addCollectionCtrl = addCollectionCtrl;
    }

    // Constructor for CollectionOverviewCtrl
    public HandleUtils(CollectionOverviewCtrl collectionOverviewCtrl) {
        this.collectionOverviewCtrl = collectionOverviewCtrl;
    }


    // note overview shortcuts
    public void noteListKeyPress(KeyEvent event, TextField searchBar, ListView<NoteSummary> noteListView) {
        if (noteListView.getSelectionModel().getSelectedItem() != null &&
                (event.getCode() == KeyCode.DOWN || event.getCode() == KeyCode.UP)) {
            noteOverviewCtrl.showNoteClicked(noteListView.getSelectionModel().getSelectedItem().getId());
            event.consume();
        }
        if (event.getCode() == KeyCode.ESCAPE) {searchBar.requestFocus(); event.consume();}
    }

    public void noteContentKeyPress(KeyEvent event, TextArea noteContentField,
                                    Button editButton, ListView<NoteSummary> noteListView,
                                    Button addFileButton, ChoiceBox<String> collectionChanger) {
        KeyCode code = event.getCode();
        if (noteContentField.getCaretPosition() == 0) {
            if (code == KeyCode.UP) {
                editButton.requestFocus();
            } else if (code == KeyCode.LEFT) {
                noteListView.requestFocus();
            }
            event.consume();
        }if (noteContentField.getCaretPosition() == noteContentField.getLength() && code == KeyCode.DOWN) {
            addFileButton.requestFocus();
            event.consume();
        }else if (event.isAltDown() && code == KeyCode.C) {
            collectionChanger.show();
            event.consume();
        }
    }

    public void noteOverviewCtrlKeyPress(KeyEvent event, ListView<NoteSummary> noteListView,
                                TextArea noteContentField, HBox tagBox) {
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
        else if (code == KeyCode.T) {tagKeyPress(event,tagBox);}
    }
    public void tagKeyPress(KeyEvent event, HBox tagBox){
        KeyCode code = event.getCode();
        if (code == KeyCode.T && !event.isAltDown()) {
            ObservableList<Node> childrenList = tagBox.getChildren();
            Optional<Node> comboNode = childrenList.stream()
                    .filter(node -> node instanceof ComboBox)
                    .findFirst();
            comboNode.ifPresent(node -> ((ComboBox<?>) node).show());
            event.consume();
        }
        else if (code == KeyCode.T && !tagBox.getChildren().isEmpty()) {
            noteOverviewCtrl.clearTags();
            event.consume();
        }
    }

    public void noteOverviewKeyPress(KeyEvent event, TextField searchBar,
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

    // collection overview shortcuts
    public void collectionOverviewKeyPress(KeyEvent keyEvent, TextField collectionName,
                                               Button makeDefaultButton, ListView<NoteCollection> collectionList) {
        KeyCode code = keyEvent.getCode();
        if(code == KeyCode.DOWN && collectionName.isFocused() &&
                collectionName.getCaretPosition() == collectionName.getText().length()) {
            makeDefaultButton.requestFocus();
        }
        if (code == KeyCode.ESCAPE) {collectionOverviewCtrl.cancel(); keyEvent.consume();}
        else if (collectionList.isFocused()) {handleCollectionListKeyPress(keyEvent);}

    }
    private void handleCollectionListKeyPress(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();
        if (keyEvent.isControlDown() && code == KeyCode.N) {
            collectionOverviewCtrl.addCollection();
            keyEvent.consume();
        }
        if (keyEvent.isControlDown() && code == KeyCode.DELETE) {
            collectionOverviewCtrl.removeCollection();
            keyEvent.consume();
        }
    }

    //AddNote shortcuts

    public void addNoteKeyPress(KeyEvent keyEvent, TextArea noteContent, TextField noteTitle, Button addBtn) {
        KeyCode code = keyEvent.getCode();
        if (code == KeyCode.ESCAPE) {
            addNoteCtrl.cancel();
            keyEvent.consume();
            return;
        }
        if (noteContent.isFocused()) {
            handleNoteContentKeyPress(code, noteContent, noteTitle,addBtn);
        } else if (noteTitle.isFocused()) {
            handleNoteTitleKeyPress(code,noteContent,noteTitle);
        }
    }
    private void handleNoteContentKeyPress(KeyCode code,
                                           TextArea noteContent, TextField noteTitle, Button addBtn) {
        int caretPosition = noteContent.getCaretPosition();
        int textLength = noteContent.getText().length();

        if (caretPosition == 0 && code == KeyCode.UP) {
            noteTitle.requestFocus();
        } else if (caretPosition == textLength) {
            addEventFilterForKey(noteContent, code, addBtn::requestFocus);
        }
    }

    private void handleNoteTitleKeyPress(KeyCode code,
                                         TextArea noteContent, TextField noteTitle) {
        int caretPosition = noteTitle.getCaretPosition();
        int textLength = noteTitle.getText().length();

        if (caretPosition == textLength) {
            addEventFilterForKey(noteTitle, code, noteContent::requestFocus);
        }
    }

    private void addEventFilterForKey(Node node, KeyCode eventCode, Runnable action) {
        if (eventCode == KeyCode.DOWN) {
            node.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.DOWN) {
                    event.consume();
                    action.run();
                }
            });
        }
    }

    // edit title shortcuts
    public void editTitleKeyPress(KeyEvent keyEvent, TextField noteTitle, Button cancelBtn) {
        if(keyEvent.getCode() == KeyCode.ESCAPE){
            editTitleCtrl.cancel();
            keyEvent.consume();
        }
        else if(noteTitle.isFocused() &&
                noteTitle.getCaretPosition() == noteTitle.getText().length()){
            noteTitle.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if(event.getCode() == KeyCode.DOWN){
                    if (noteTitle.getCaretPosition() == noteTitle.getText().length()) {
                        event.consume();
                        cancelBtn.requestFocus();
                    }
                }
            });
        }
        //
    }
    //add collection shortcuts
    public void handleAddCollectionKeyPress(KeyEvent keyEvent,
                                            TextField noteCollectionTitle, Button addBtn) {
        if (keyEvent.getCode()== KeyCode.ESCAPE){addCollectionCtrl.cancel(null);}
        keyEvent.consume();
        if (keyEvent.getCode() == KeyCode.DOWN && noteCollectionTitle.isFocused() &&
                noteCollectionTitle.getCaretPosition() == noteCollectionTitle.getText().length()) {
            keyEvent.consume();
            addBtn.requestFocus();
        }
    }
}
