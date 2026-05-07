package cz.osu.audio.service;

import cz.osu.audio.model.AudioFeatures;
import cz.osu.audio.model.Prediction;
import cz.osu.audio.model.SoundCategory;
import cz.osu.audio.model.TrainingSample;

import java.util.*;

public class SoundClassifier {
    private final List<TrainingSample> trainingSamples;
    private final double[] featureMeans;
    private final double[] featureStandardDeviations;

    public SoundClassifier(List<TrainingSample> trainingSamples) {
        this.trainingSamples = trainingSamples;
        this.featureMeans = calculateMeans(trainingSamples);
        this.featureStandardDeviations = calculateStandardDeviations(trainingSamples, featureMeans);
    }

    public List<Prediction> predict(AudioFeatures unknownFeatures) {
        if (trainingSamples.isEmpty()) {
            return Collections.emptyList();
        }

        Map<SoundCategory, List<Double>> distancesByCategory = new HashMap<>();

        for (TrainingSample sample : trainingSamples) {
            double distance = calculateNormalizedDistance(unknownFeatures, sample.getFeatures());
            distancesByCategory
                    .computeIfAbsent(sample.getCategory(), key -> new ArrayList<>())
                    .add(distance);
        }

        List<Prediction> predictions = new ArrayList<>();

        for (Map.Entry<SoundCategory, List<Double>> entry : distancesByCategory.entrySet()) {
            List<Double> distances = entry.getValue();
            Collections.sort(distances);

            int k = Math.min(3, distances.size());
            double averageDistance = 0;

            for (int i = 0; i < k; i++) {
                averageDistance += distances.get(i);
            }

            averageDistance = averageDistance / k;
            predictions.add(new Prediction(entry.getKey(), 0, averageDistance));
        }

        predictions.sort(Comparator.comparingDouble(Prediction::getDistance));
        return addConfidence(predictions);
    }

    private List<Prediction> addConfidence(List<Prediction> predictions) {
        if (predictions.isEmpty()) {
            return predictions;
        }

        double scoreSum = 0;
        Map<SoundCategory, Double> scoreByCategory = new HashMap<>();

        for (Prediction prediction : predictions) {
            double score = 1.0 / (prediction.getDistance() + 0.0001);
            scoreByCategory.put(prediction.getCategory(), score);
            scoreSum += score;
        }

        List<Prediction> result = new ArrayList<>();
        for (Prediction prediction : predictions) {
            double confidence = scoreByCategory.get(prediction.getCategory()) / scoreSum;
            result.add(new Prediction(prediction.getCategory(), confidence, prediction.getDistance()));
        }

        Collections.sort(result);
        return result;
    }

    private double calculateNormalizedDistance(AudioFeatures first, AudioFeatures second) {
        double[] firstValues = first.toArray();
        double[] secondValues = second.toArray();
        double sum = 0;

        for (int i = 0; i < firstValues.length; i++) {
            double standardDeviation = featureStandardDeviations[i];
            if (standardDeviation == 0) {
                standardDeviation = 1;
            }

            double firstNormalized = (firstValues[i] - featureMeans[i]) / standardDeviation;
            double secondNormalized = (secondValues[i] - featureMeans[i]) / standardDeviation;
            double difference = firstNormalized - secondNormalized;
            sum += difference * difference;
        }

        return Math.sqrt(sum);
    }

    private double[] calculateMeans(List<TrainingSample> samples) {
        if (samples.isEmpty()) {
            return new double[0];
        }

        int featureCount = samples.get(0).getFeatures().toArray().length;
        double[] means = new double[featureCount];

        for (TrainingSample sample : samples) {
            double[] values = sample.getFeatures().toArray();
            for (int i = 0; i < featureCount; i++) {
                means[i] += values[i];
            }
        }

        for (int i = 0; i < featureCount; i++) {
            means[i] = means[i] / samples.size();
        }

        return means;
    }

    private double[] calculateStandardDeviations(List<TrainingSample> samples, double[] means) {
        if (samples.isEmpty()) {
            return new double[0];
        }

        int featureCount = means.length;
        double[] deviations = new double[featureCount];

        for (TrainingSample sample : samples) {
            double[] values = sample.getFeatures().toArray();
            for (int i = 0; i < featureCount; i++) {
                double difference = values[i] - means[i];
                deviations[i] += difference * difference;
            }
        }

        for (int i = 0; i < featureCount; i++) {
            deviations[i] = Math.sqrt(deviations[i] / samples.size());
        }

        return deviations;
    }
}
