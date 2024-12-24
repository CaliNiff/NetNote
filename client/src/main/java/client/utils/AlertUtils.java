package client.utils;

import commons.Note;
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

    public void noNoteSelectedWarning() {
        showWarningAlert("No Note Selected", "Please select a note to remove.");
    }

    private void showWarningAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
