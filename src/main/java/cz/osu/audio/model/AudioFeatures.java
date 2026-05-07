package cz.osu.audio.model;

import java.util.Arrays;

public class AudioFeatures {
    private final double rms;
    private final double peak;
    private final double zeroCrossingRate;
    private final double durationSeconds;
    private final double attackTimeMs;
    private final double spectralCentroid;
    private final double spectralSpread;
    private final double eventRate;
    private final double energyVariation;

    public AudioFeatures(double rms, double peak, double zeroCrossingRate,
                         double durationSeconds, double attackTimeMs,
                         double spectralCentroid, double spectralSpread,
                         double eventRate, double energyVariation) {
        this.rms = rms;
        this.peak = peak;
        this.zeroCrossingRate = zeroCrossingRate;
        this.durationSeconds = durationSeconds;
        this.attackTimeMs = attackTimeMs;
        this.spectralCentroid = spectralCentroid;
        this.spectralSpread = spectralSpread;
        this.eventRate = eventRate;
        this.energyVariation = energyVariation;
    }

    public double[] toArray() {
        return new double[]{
                rms,
                peak,
                zeroCrossingRate,
                durationSeconds,
                attackTimeMs,
                spectralCentroid,
                spectralSpread,
                eventRate,
                energyVariation
        };
    }

    public boolean isProbablySilence() {
        return rms < 0.01 && peak < 0.05;
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
