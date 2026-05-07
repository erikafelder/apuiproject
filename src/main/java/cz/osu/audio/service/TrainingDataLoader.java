package cz.osu.audio.service;

import cz.osu.audio.model.SoundCategory;
import cz.osu.audio.model.TrainingSample;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TrainingDataLoader {
    private final FeatureExtractor featureExtractor = new FeatureExtractor();

    public List<TrainingSample> loadTrainingData(String trainingDirectoryPath) {
        List<TrainingSample> samples = new ArrayList<>();
        File trainingDirectory = new File(trainingDirectoryPath);

        if (!trainingDirectory.exists() || !trainingDirectory.isDirectory()) {
            System.out.println("Trénovací složka neexistuje: " + trainingDirectory.getAbsolutePath());
            return samples;
        }

        File[] categoryFolders = trainingDirectory.listFiles(File::isDirectory);
        if (categoryFolders == null) {
            return samples;
        }

        for (File categoryFolder : categoryFolders) {
            SoundCategory category;
            try {
                category = SoundCategory.fromFolderName(categoryFolder.getName());
            } catch (IllegalArgumentException exception) {
                System.out.println("Přeskakuji neznámou složku: " + categoryFolder.getName());
                continue;
            }

            File[] wavFiles = categoryFolder.listFiles(file -> file.isFile() && file.getName().toLowerCase().endsWith(".wav"));
            if (wavFiles == null || wavFiles.length == 0) {
                System.out.println("Kategorie " + category.getFolderName() + " zatím nemá žádné WAV soubory.");
                continue;
            }

            for (File wavFile : wavFiles) {
                try {
                    samples.add(new TrainingSample(
                            wavFile.getName(),
                            category,
                            featureExtractor.extract(wavFile)
                    ));
                    System.out.println("Načteno: " + wavFile.getPath() + " jako " + category.getFolderName());
                } catch (Exception exception) {
                    System.out.println("Nepodařilo se načíst soubor: " + wavFile.getName());
                    System.out.println("Důvod: " + exception.getMessage());
                }
            }
        }

        return samples;
    }
}
