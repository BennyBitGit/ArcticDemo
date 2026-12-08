package se.lu.ics.util;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * Pop-up windows that the controllers share.
 */
public final class Dialogs {

    private Dialogs() {
        // Only static methods, so no objects of this class are needed
    }

    /**
     * Asks the user a yes/no question, for example before removing something.
     *
     * @return true if the user clicked OK
     */
    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        alert.setTitle("Please confirm");
        alert.setHeaderText(null);

        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    /**
     * Shows a warning that the user must click away.
     */
    public static void showWarning(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message);
        alert.setTitle("Warning");
        alert.setHeaderText(header);
        alert.showAndWait();
    }
}
