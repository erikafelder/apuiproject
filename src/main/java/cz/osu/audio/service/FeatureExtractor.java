package cz.osu.audio.service;

import cz.osu.audio.model.AudioFeatures;
import cz.osu.audio.util.WavData;
import cz.osu.audio.util.WavFileReader;

import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FeatureExtractor {
    private final WavFileReader wavFileReader = new WavFileReader();

    public AudioFeatures extract(File file) throws UnsupportedAudioFileException, IOException {
        WavData wavData = wavFileReader.read(file);
        double[] samples = normalize(wavData.getSamples());
        float sampleRate = wavData.getSampleRate();

        double rms = calculateRms(samples);
        double peak = calculatePeak(samples);
        double zeroCrossingRate = calculateZeroCrossingRate(samples);
        double durationSeconds = samples.length / sampleRate;
        double attackTimeMs = calculateAttackTimeMs(samples, sampleRate, peak);
        double[] spectrumInfo = calculateSpectrumInfo(samples, sampleRate);
        double eventRate = calculateEventRate(samples, sampleRate);
        double energyVariation = calculateEnergyVariation(samples);

        return new AudioFeatures(
                rms,
                peak,
                zeroCrossingRate,
                durationSeconds,
                attackTimeMs,
                spectrumInfo[0],
                spectrumInfo[1],
                eventRate,
                energyVariation
        );
    }

    private double[] normalize(double[] samples) {
        double max = calculatePeak(samples);
        if (max == 0) {
            return samples;
        }

        double[] normalized = new double[samples.length];
        for (int i = 0; i < samples.length; i++) {
            normalized[i] = samples[i] / max;
        }
        return normalized;
    }

    private double calculateRms(double[] samples) {
        if (samples.length == 0) {
            return 0;
        }

        double sum = 0;
        for (double sample : samples) {
            sum += sample * sample;
        }
        return Math.sqrt(sum / samples.length);
    }

    private double calculatePeak(double[] samples) {
        double peak = 0;
        for (double sample : samples) {
            peak = Math.max(peak, Math.abs(sample));
        }
        return peak;
    }

    private double calculateZeroCrossingRate(double[] samples) {
        if (samples.length < 2) {
            return 0;
        }

        int zeroCrossings = 0;
        for (int i = 1; i < samples.length; i++) {
            if ((samples[i - 1] >= 0 && samples[i] < 0) || (samples[i - 1] < 0 && samples[i] >= 0)) {
                zeroCrossings++;
            }
        }
        return zeroCrossings / (double) samples.length;
    }

    private double calculateAttackTimeMs(double[] samples, float sampleRate, double peak) {
        if (peak == 0) {
            return 0;
        }

        double threshold = peak * 0.7;
        for (int i = 0; i < samples.length; i++) {
            if (Math.abs(samples[i]) >= threshold) {
                return (i / sampleRate) * 1000.0;
            }
        }
        return 0;
    }

    private double[] calculateSpectrumInfo(double[] samples, float sampleRate) {
        int size = Math.min(2048, samples.length);
        if (size < 32) {
            return new double[]{0, 0};
        }

        double weightedFrequencySum = 0;
        double magnitudeSum = 0;
        List<Double> frequencies = new ArrayList<>();
        List<Double> magnitudes = new ArrayList<>();

        for (int k = 1; k < size / 2; k++) {
            double real = 0;
            double imaginary = 0;

            for (int n = 0; n < size; n++) {
                double window = 0.5 - 0.5 * Math.cos(2 * Math.PI * n / (size - 1));
                double angle = 2 * Math.PI * k * n / size;
                double value = samples[n] * window;

                real += value * Math.cos(angle);
                imaginary -= value * Math.sin(angle);
            }

            double magnitude = Math.sqrt(real * real + imaginary * imaginary);
            double frequency = k * sampleRate / size;

            weightedFrequencySum += frequency * magnitude;
            magnitudeSum += magnitude;
            frequencies.add(frequency);
            magnitudes.add(magnitude);
        }

        if (magnitudeSum == 0) {
            return new double[]{0, 0};
        }

        double centroid = weightedFrequencySum / magnitudeSum;
        double spreadSum = 0;

        for (int i = 0; i < frequencies.size(); i++) {
            double diff = frequencies.get(i) - centroid;
            spreadSum += diff * diff * magnitudes.get(i);
        }

        double spread = Math.sqrt(spreadSum / magnitudeSum);
        return new double[]{centroid, spread};
    }

    private double calculateEventRate(double[] samples, float sampleRate) {
        int windowSize = Math.max(1, (int) (sampleRate * 0.02));
        List<Double> energies = new ArrayList<>();

        for (int start = 0; start < samples.length; start += windowSize) {
            int end = Math.min(samples.length, start + windowSize);
            double energy = 0;

            for (int i = start; i < end; i++) {
                energy += samples[i] * samples[i];
            }

            energies.add(energy / (end - start));
        }

        if (energies.size() < 3) {
            return 0;
        }

        double average = energies.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double threshold = average * 2.5;
        int events = 0;
        boolean inEvent = false;

        for (double energy : energies) {
            if (energy > threshold && !inEvent) {
                events++;
                inEvent = true;
            } else if (energy <= threshold) {
                inEvent = false;
            }
        }

        double duration = samples.length / sampleRate;
        if (duration == 0) {
            return 0;
        }

        return events / duration;
    }

    private double calculateEnergyVariation(double[] samples) {
        int windowSize = 1024;
        List<Double> energies = new ArrayList<>();

        for (int start = 0; start < samples.length; start += windowSize) {
            int end = Math.min(samples.length, start + windowSize);
            double energy = 0;

            for (int i = start; i < end; i++) {
                energy += samples[i] * samples[i];
            }

            energies.add(energy / (end - start));
        }

        if (energies.isEmpty()) {
            return 0;
        }

        double average = energies.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = 0;

        for (double energy : energies) {
            double diff = energy - average;
            variance += diff * diff;
        }

        return Math.sqrt(variance / energies.size());
    }
}
