package cz.osu.audio.model;

public class Prediction implements Comparable<Prediction> {
    private final SoundCategory category;
    private final double confidence;
    private final double distance;

    public Prediction(SoundCategory category, double confidence, double distance) {
        this.category = category;
        this.confidence = confidence;
        this.distance = distance;
    }

    public SoundCategory getCategory() {
        return category;
    }

    public double getConfidence() {
        return confidence;
    }

    public double getDistance() {
        return distance;
    }

    @Override
    public int compareTo(Prediction other) {
        return Double.compare(other.confidence, this.confidence);
    }
}
