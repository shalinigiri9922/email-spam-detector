import com.opencsv.CSVReader;
import java.io.FileReader;
import java.io.File;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static NaiveBayesClassifier classifier;

    public static void main(String[] args) {

        classifier = trainClassifier();

        if (classifier == null) {
            System.out.println("❌ Classifier not trained");
            return;
        }

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter a new message: ");
        String newMessage = sc.nextLine();

        System.out.println("Predicted: " +
                (classifier.classify(newMessage) ? "SPAM" : "HAM"));
    }

    public static NaiveBayesClassifier getTrainedClassifier() {
        if (classifier == null) {
            classifier = trainClassifier();
        }
        return classifier;
    }

    private static NaiveBayesClassifier trainClassifier() {

        String csvFile = "Mails.csv";

        System.out.println("Looking for file: " +
                new File(csvFile).getAbsolutePath());

        NaiveBayesClassifier clf = new NaiveBayesClassifier();
        List<String[]> data = new ArrayList<>();

        System.out.println("CSV reading started...");

        // ================= SAFE CSV LOAD =================
        try (CSVReader reader = new CSVReader(new FileReader(csvFile))) {

            String[] line;
            reader.readNext(); // skip header safely

            while ((line = reader.readNext()) != null) {

                if (line.length < 2) continue; // safety

                data.add(line);
            }

        } catch (Exception e) {

            // ❗ NEVER CRASH TRAINING
            System.out.println("❌ CSV LOAD FAILED - continuing with empty model");
            LOGGER.log(Level.SEVERE, "CSV ERROR", e);

            // return empty trained model (SAFE EXIT)
            System.out.println("Training finished. Accuracy = 0%");
            return clf;
        }

        // ================= SAFETY CHECK =================
        System.out.println("DATA LOADED = " + data.size());

        if (data.isEmpty()) {
            System.out.println("⚠ No data found, skipping training");
            System.out.println("Training finished. Accuracy = 0%");
            return clf;
        }

        Collections.shuffle(data);

        int split = (int) (data.size() * 0.8);
        if (split < 1) split = 1;

        List<String[]> trainData = data.subList(0, split);
        List<String[]> testData = data.subList(split, data.size());

        System.out.println("Train size = " + trainData.size());
        System.out.println("Test size = " + testData.size());

        // ================= TRAIN =================
        for (String[] row : trainData) {

            try {
                String category = row[0].trim().toLowerCase();
                String message = row[1].trim();

                clf.train(message, category.contains("spam"));
            } catch (Exception ignored) {
                // skip bad row, never crash
            }
        }

        // ================= TEST =================
        int correct = 0;

        for (String[] row : testData) {

            try {
                String category = row[0].trim().toLowerCase();
                String message = row[1].trim();

                boolean predicted = clf.classify(message);
                boolean actual = category.contains("spam");

                if (predicted == actual) correct++;

            } catch (Exception ignored) {
                // skip bad row
            }
        }

        double accuracy = testData.isEmpty()
                ? 0
                : (100.0 * correct / testData.size());

        System.out.println("Training finished. Accuracy = " + accuracy + "%");

        return clf;
    }
}