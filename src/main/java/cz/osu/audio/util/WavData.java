package cz.osu.audio.util;

public class WavData {
    private final double[] samples;
    private final float sampleRate;

    public WavData(double[] samples, float sampleRate) {
        this.samples = samples;
        this.sampleRate = sampleRate;
    }

    public double[] getSamples() {
        return samples;
    }

    public float getSampleRate() {
        return sampleRate;
    }
}
