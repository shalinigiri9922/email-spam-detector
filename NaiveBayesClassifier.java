import java.util.*;

public class NaiveBayesClassifier {
    private Map<String, Integer> spamWordCounts = new HashMap<>();
    private Map<String, Integer> hamWordCounts = new HashMap<>();
    private Set<String> vocabulary = new HashSet<>();
    private int spamEmails = 0, hamEmails = 0;
    private int spamWordTotal = 0, hamWordTotal = 0;

    // Train the classifier
    public void train(String email, boolean isSpam) {
        List<String> words = EmailPreprocessor.tokenize(email);
        if (isSpam) {
            spamEmails++;
            for (String word : words) {
                spamWordCounts.put(word, spamWordCounts.getOrDefault(word, 0) + 1);
                spamWordTotal++;
                vocabulary.add(word);
            }
        } else {
            hamEmails++;
            for (String word : words) {
                hamWordCounts.put(word, hamWordCounts.getOrDefault(word, 0) + 1);
                hamWordTotal++;
                vocabulary.add(word);
            }
        }
    }

    // Classify an email
    public boolean classify(String email) {
        List<String> words = EmailPreprocessor.tokenize(email);

        double totalEmails = spamEmails + hamEmails;

        double spamProb = Math.log((spamEmails + 1.0) / (totalEmails + 2));
        double hamProb  = Math.log((hamEmails + 1.0) / (totalEmails + 2));
        for (String word : words) {
            // Laplace smoothing
            if (!vocabulary.contains(word)) continue;
            double pwSpam = (spamWordCounts.getOrDefault(word, 0) + 1.0)
                    / (spamWordTotal + vocabulary.size());

            double pwHam  = (hamWordCounts.getOrDefault(word, 0) + 1.0)
                    / (hamWordTotal + vocabulary.size());
            spamProb += Math.log(pwSpam);
            hamProb  += Math.log(pwHam);
        }

        return spamProb > hamProb; // true = spam, false = ham
    }
}
