package cz.osu.audio.util;

import javax.sound.sampled.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

public class WavFileReader {

    public WavData read(File file) throws IOException, UnsupportedAudioFileException {
        try (AudioInputStream originalStream = AudioSystem.getAudioInputStream(file)) {
            AudioFormat originalFormat = originalStream.getFormat();

            AudioFormat targetFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    originalFormat.getSampleRate(),
                    16,
                    originalFormat.getChannels(),
                    originalFormat.getChannels() * 2,
                    originalFormat.getSampleRate(),
                    false
            );

            try (AudioInputStream convertedStream = AudioSystem.getAudioInputStream(targetFormat, originalStream)) {
                byte[] audioBytes = readAllBytes(convertedStream);
                double[] samples = convertToMonoSamples(audioBytes, targetFormat);
                return new WavData(samples, targetFormat.getSampleRate());
            }
        }
    }

    private byte[] readAllBytes(AudioInputStream stream) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = stream.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }

        return output.toByteArray();
    }

    private double[] convertToMonoSamples(byte[] audioBytes, AudioFormat format) {
        int channels = format.getChannels();
        int frameSize = format.getFrameSize();
        int frameCount = audioBytes.length / frameSize;
        double[] samples = new double[frameCount];

        for (int frame = 0; frame < frameCount; frame++) {
            double sum = 0;

            for (int channel = 0; channel < channels; channel++) {
                int index = frame * frameSize + channel * 2;
                int low = audioBytes[index] & 0xff;
                int high = audioBytes[index + 1];
                int value = (high << 8) | low;

                sum += value / 32768.0;
            }

            samples[frame] = sum / channels;
        }

        return samples;
    }
}
