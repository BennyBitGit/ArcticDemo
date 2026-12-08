package se.lu.ics.util;

import java.io.File;
import java.io.FileNotFoundException;

import javafx.application.HostServices;

/**
 * Grade B: opens the Excel file with the program the operating system uses for .xlsx files.
 */
public class ExcelFileOpener {
    private final HostServices hostServices;

    /**
     * Creates an opener that uses JavaFX's host services, which work on both Windows and macOS.
     *
     * @param hostServices the application's host services
     */
    public ExcelFileOpener(HostServices hostServices) {
        this.hostServices = hostServices;
    }

    /**
     * Opens a file in its default program.
     *
     * @param filePath path to the file, absolute or relative to the working directory
     * @throws FileNotFoundException if the file does not exist
     */
    public void openFile(String filePath) throws FileNotFoundException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("The Excel file was not found at " + file.getAbsolutePath() + ".");
        }
        hostServices.showDocument(file.toURI().toString());
    }
}
