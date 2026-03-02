package client.utils;

import commons.NoteCollection;
import commons.NoteSummary;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.StageStyle;

import java.util.Optional;

public class AlertUtils {
    public void confirmNoteDeletionAlert(NoteSummary note, Runnable onConformation){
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
    public void exitCollectionOverview(Runnable onConformation){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Collection Overview");
        alert.setHeaderText("Are you sure you want to exit?");
        alert.setContentText("Any unsaved changes will be lost.");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {onConformation.run();}
        });
    }

    public void cancelAddNoteCollection(Runnable onConformation){
        cancelConformation("Cancel Adding Note Collection", onConformation);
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

    public void confirmCollectionDeletionAlert(NoteCollection selectedCollection, Runnable onConformation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Are you sure you want to delete: " + selectedCollection.getCollectionName());
        alert.setContentText("This action cannot be undone.");
        alert.showAndWait().ifPresent(response -> {
            if (response != ButtonType.OK) return;
            onConformation.run();
        });
    }

    public void confirmDefaultCollectionDeletionAlert(NoteCollection selectedCollection, Runnable onConformation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Are you sure you want to delete: " + selectedCollection.getCollectionName());
        alert.setContentText("THIS IS THE DEFAULT COLLECTION!\nThis action cannot be undone.");
        alert.showAndWait().ifPresent(response -> {
            if (response != ButtonType.OK) return;
            onConformation.run();
        });
    }

    public void confirmCollectionMakeDefault(NoteCollection selectedCollection, Runnable onConformation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Changing Default Collection");
        alert.setHeaderText("Are you sure you want to change the default collection to: "
                + selectedCollection.getCollectionName() + "?");
        alert.setContentText("This action cannot be undone.\nNote: " +
                "This will not delete the previous default collection.");
        alert.showAndWait().ifPresent(response -> {
            if (response != ButtonType.OK) return;
            onConformation.run();
        });
    }
    public void emptyNoteCollectionTitleWarning(){
        showWarningAlert("Title cannot be empty","Please enter a title for the note collection.");
    }

    public void noCollectionSelectedWarning() {
        showWarningAlert("No Collection Selected", "Please select a collection.");
    }

    public void collectionNotFoundError(){
        showErrorAlert("Error", "The selected collection does not exist.\nPlease choose a valid collection.");
    }

    public void duplicateTitleError() {
        showErrorAlert("Title already exists",
                "The selected title already exists in the collection.\nPlease choose another title.");
    }

    public void blacklistedCollectionName() {
        showErrorAlert("Blacklisted Collection Name!",
                "This collection name is not allowed, sorry for the inconvenience.\nPlease select another name.");
    }

    public void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showWarningAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean deleteFileAlert(String name) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete confirmation");
        alert.setHeaderText("Are you sure you want to delete " + name + "?");

        Optional<ButtonType> answer = alert.showAndWait();
        if (!answer.isEmpty() && answer.get() == ButtonType.OK) {
            return true;
        }
        return false;
    }

    public void noteRemovedAlert() {
        showWarningAlert("Note Does Not Exist Anymore", "Please select another note.");
    }

    public static void showDownloadNotification(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.initStyle(StageStyle.UNDECORATED);
        alert.show();
    }

}
