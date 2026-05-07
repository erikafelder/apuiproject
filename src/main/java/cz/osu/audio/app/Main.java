package cz.osu.audio.app;

import cz.osu.audio.model.AudioFeatures;
import cz.osu.audio.model.Prediction;
import cz.osu.audio.model.TrainingSample;
import cz.osu.audio.service.FeatureExtractor;
import cz.osu.audio.service.SoundClassifier;
import cz.osu.audio.service.TrainingDataLoader;

import java.io.File;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String TRAINING_DIRECTORY = "data/train";
    private static final String TEST_DIRECTORY = "data/test";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TrainingDataLoader loader = new TrainingDataLoader();
        FeatureExtractor extractor = new FeatureExtractor();

        System.out.println("=====================================");
        System.out.println(" Peripheral Sound Classifier");
        System.out.println("=====================================");
        System.out.println("Načítám trénovací data...");

        List<TrainingSample> trainingSamples = loader.loadTrainingData(TRAINING_DIRECTORY);

        if (trainingSamples.isEmpty()) {
            System.out.println();
            System.out.println("Nebyla nalezena žádná trénovací WAV data.");
            System.out.println("Vlož soubory do složek v data/train a spusť program znovu.");
            return;
        }

        SoundClassifier classifier = new SoundClassifier(trainingSamples);
        System.out.println();
        System.out.println("Počet načtených trénovacích souborů: " + trainingSamples.size());

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> classifyOneFile(scanner, extractor, classifier);
                case "2" -> classifyTestDirectory(extractor, classifier);
                case "3" -> printTrainingOverview(trainingSamples);
                case "0" -> running = false;
                default -> System.out.println("Neznámá volba.");
            }
        }

        System.out.println("Program ukončen.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("Vyber možnost:");
        System.out.println("1 - Rozpoznat jeden WAV soubor");
        System.out.println("2 - Rozpoznat všechny WAV soubory ve složce data/test");
        System.out.println("3 - Zobrazit přehled trénovacích dat");
        System.out.println("0 - Konec");
        System.out.print("Volba: ");
    }

    private static void classifyOneFile(Scanner scanner, FeatureExtractor extractor, SoundClassifier classifier) {
        System.out.print("Zadej cestu k WAV souboru: ");
        String path = scanner.nextLine().trim().replace("\"", "");
        File file = new File(path);

        if (!file.exists() || !file.isFile()) {
            System.out.println("Soubor neexistuje.");
            return;
        }

        classifyFile(file, extractor, classifier);
    }

    private static void classifyTestDirectory(FeatureExtractor extractor, SoundClassifier classifier) {
        File testDirectory = new File(TEST_DIRECTORY);
        File[] files = testDirectory.listFiles(file -> file.isFile() && file.getName().toLowerCase().endsWith(".wav"));

        if (files == null || files.length == 0) {
            System.out.println("Ve složce data/test nejsou žádné WAV soubory.");
            return;
        }

        for (File file : files) {
            classifyFile(file, extractor, classifier);
        }
    }

    private static void classifyFile(File file, FeatureExtractor extractor, SoundClassifier classifier) {
        try {
            System.out.println();
            System.out.println("Soubor: " + file.getName());

            AudioFeatures features = extractor.extract(file);
            List<Prediction> predictions = classifier.predict(features);

            if (predictions.isEmpty()) {
                System.out.println("Nelze klasifikovat, chybí trénovací data.");
                return;
            }

            Prediction best = predictions.get(0);
            System.out.println("Nejpravděpodobnější výsledek: " + best.getCategory().getDisplayName());
            System.out.println("Jistota: " + formatPercent(best.getConfidence()));
            System.out.println();
            System.out.println("TOP výsledky:");

            int limit = Math.min(3, predictions.size());
            for (int i = 0; i < limit; i++) {
                Prediction prediction = predictions.get(i);
                System.out.println((i + 1) + ". "
                        + prediction.getCategory().getDisplayName()
                        + " - " + formatPercent(prediction.getConfidence())
                        + " | vzdálenost: " + round(prediction.getDistance()));
            }

        } catch (Exception exception) {
            System.out.println("Chyba při zpracování souboru: " + exception.getMessage());
        }
    }

    private static void printTrainingOverview(List<TrainingSample> samples) {
        System.out.println();
        System.out.println("Přehled trénovacích dat:");

        for (TrainingSample sample : samples) {
            System.out.println("- " + sample.getCategory().getFolderName() + " / " + sample.getFileName());
        }
    }

    private static String formatPercent(double value) {
        return Math.round(value * 10000.0) / 100.0 + " %";
    }

    private static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
