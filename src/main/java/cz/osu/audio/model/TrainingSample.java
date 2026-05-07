package cz.osu.audio.model;

public class TrainingSample {
    private final String fileName;
    private final SoundCategory category;
    private final AudioFeatures features;

    public TrainingSample(String fileName, SoundCategory category, AudioFeatures features) {
        this.fileName = fileName;
        this.category = category;
        this.features = features;
    }

    public String getFileName() {
        return fileName;
    }

    public SoundCategory getCategory() {
        return category;
    }

    public AudioFeatures getFeatures() {
        return features;
    }
}
