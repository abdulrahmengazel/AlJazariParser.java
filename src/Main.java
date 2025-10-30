import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * The main class to run the "AlJazari" language parser.
 * This class reads a source file, passes it to the validator (AlJazariParser) line by line,
 * and prints any syntax errors found.
 */
public class Main {

    /**
     * The main entry point for the application.
     */
    public static void main(String[] args) {

        // Define the name of the source file to be parsed.
        String dosya = "program.txt";

        // A list to store all lines read from the file.
        ArrayList<String> satirlar = new ArrayList<>();

        // Use a try-with-resources block to ensure the file reader is closed automatically.
        try (BufferedReader br = new BufferedReader(new FileReader(dosya))) {
            String s;
            // Read the file line by line until the end (null).
            while ((s = br.readLine()) != null) {
                satirlar.add(s);
            }
        } catch (IOException e) {
            // Handle the error if the file is not found or cannot be read.
            System.out.println("File read error: " + e.getMessage());
        }

        // A flag to track if any error has been found in the file.
        boolean hataVar = false;

        // Iterate over every line read from the file.
        for (int i = 0; i < satirlar.size(); i++) {

            // Call the parser to validate the current line.
            String reason = AlJazariParser.validateLine(satirlar.get(i));

            // If the parser returns a 'reason' (i.e., not null), it means an error was found.
            if (reason != null) {
                hataVar = true; // Mark that an error exists.

                // Calculate the human-readable line number (since index starts at 0).
                int lineNo = i + 1;

                // Print the error details.
                System.out.println("Syntax Error: Line " + lineNo + " -> " + satirlar.get(i));
                System.out.println("Reason: " + reason);
                System.out.println("----------------------------------------");
            }
        }

        // Print a final summary after checking the entire file.
        if (hataVar) {
            // Errors were found.
            System.out.println("Syntax errors found in the file.");
        } else {
            // No errors were found.
            System.out.println("File successfully validated. No syntax errors.");
        }
    }
}