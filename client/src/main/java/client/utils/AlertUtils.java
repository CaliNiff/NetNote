package client.utils;

import commons.NoteSummary;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class AlertUtils {
    public void confirmDeletionAlert(NoteSummary note, Runnable onConformation){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Are you sure you want to delete: " + note.getTitle());
        alert.setContentText("This action cannot be undone.");
        alert.showAndWait().ifPresent(response -> {
            if (response != ButtonType.OK) return;
            onConformation.run();
        });
    }

    public void cancelAddNote(Runnable onConformation){
        cancelConformation("Cancel Adding Note", onConformation);
    }

    public void cancelEditTitle(Runnable onConformation){
        cancelConformation("Cancel changing title", onConformation);
    }

    private void cancelConformation(String title,Runnable onConformation){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText("Are you sure you want to cancel?");
        alert.setContentText("Any unsaved changes will be lost.");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {onConformation.run();}
        });
    }

    public void noNoteSelectedWarning() {
        showWarningAlert("No Note Selected", "Please select a note to remove.");
    }

    public void emptyNoteTitleWarning(){
        showWarningAlert("Title cannot be empty","Please enter a title for the note.");
    }

    public void collectionNotFoundError(){
        showErrorAlert("Error", "The selected collection does not exist. Please choose a valid collection.");
    }

    public void duplicateTitleError() {
        showErrorAlert("Title already exists",
                "The selected title already exists in the collection. Please choose a valid collection.");
    }

    public void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarningAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
