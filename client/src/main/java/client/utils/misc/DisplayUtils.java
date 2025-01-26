package client.utils.misc;

import client.scenes.NoteOverviewCtrl;
import client.utils.AlertUtils;
import client.utils.ConfigUtils;
import client.utils.MarkdownParser;
import commons.Note;
import commons.NoteSummary;
import javafx.scene.control.ListView;
import javafx.scene.web.WebView;

public class DisplayUtils {
    private NoteOverviewCtrl noteOverviewCtrl;
    public DisplayUtils(NoteOverviewCtrl noteOverviewCtrl){
        this.noteOverviewCtrl = noteOverviewCtrl;
    }
    public void displayNoteContent(String content) {
        noteOverviewCtrl.getNoteContentField().setText(content);
    }

    public void displayNoteTitle(String title) {
        noteOverviewCtrl.getNoteTitleField().setText(title);
    }

    public void showWelcomeMessage(){
        Note hardCodedTestNote = new Note("Welcome to NetNote!",
                "You can begin by creating a new note by pressing \"Create Note\" in the bottom left " +
                        "or by selecting an existing one from the menu on the left!");
        displayNoteContent(hardCodedTestNote.getContent());
        displayNoteTitle(hardCodedTestNote.getTitle());
        noteOverviewCtrl.getEditButton().setVisible(false);
        noteOverviewCtrl.getNoteContentField().setEditable(false);
        noteOverviewCtrl.getNoteContentField().setFocusTraversable(false);
        noteOverviewCtrl.getAddFileButton().setVisible(false);
        noteOverviewCtrl.getCollectionChanger().setVisible(false);
        noteOverviewCtrl.setSelectedNote(null);
    }

    public void noteDeleted(){
        new AlertUtils().noteRemovedAlert();
        noteOverviewCtrl.refresh();
        showWelcomeMessage();
    }

    public void showNoteClicked(Note selectedNote) {
        noteOverviewCtrl.getEditButton() .setVisible(true);
        noteOverviewCtrl.getNoteContentField().setEditable(true);
        noteOverviewCtrl.getCollectionChanger().setVisible(true);

        if (selectedNote != null) {
            displayNoteContent(selectedNote.getContent());
            displayNoteTitle(selectedNote.getTitle());
            noteOverviewCtrl.getMiscUtils().updateFileList();
        }
        else{
            noteDeleted();
        }
    }

    public void initializeUI(ListView<NoteSummary> noteListView, WebView markdownPreview) {
        showWelcomeMessage();
        System.out.println("No valid note stored, showing welcome message.");

        // Make sure to refresh UI and load other necessary configurations
        noteOverviewCtrl.refresh();
        MarkdownParser.loadCss(markdownPreview, ConfigUtils.readCss());
        noteListView.setStyle("-fx-font-family: System; -fx-font-size: 20px;");
    }
}
