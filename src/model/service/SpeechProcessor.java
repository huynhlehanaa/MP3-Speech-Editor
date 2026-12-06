package model.service;

import model.SentenceSegment;

import org.vosk.LibVosk;
import org.vosk.LogLevel;
import org.vosk.Model;
import org.vosk.Recognizer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

public class SpeechProcessor {
    private Model model;

    public SpeechProcessor(String modelPath) {
        try {
            this.model = new Model(modelPath);
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi tải mô hình Vosk: " + e.getMessage());
        }
    }

    public List<SentenceSegment> transcribe(File wavFile) {
        LibVosk.setLogLevel(LogLevel.DEBUG);
        List<SentenceSegment> segments = new ArrayList<>();
        try (InputStream audioStream = AudioSystem.getAudioInputStream(
                new BufferedInputStream(new FileInputStream(wavFile)))) {

            try (Recognizer recognizer = new Recognizer(model, 16000.0f)) {
            	recognizer.setWords(true);
            	byte[] buffer = new byte[4096];
                ObjectMapper mapper = new ObjectMapper();
                int index = 1;
                int nbytes;

                while ((nbytes = audioStream.read(buffer)) >= 0) {
                    if (recognizer.acceptWaveForm(buffer, nbytes)) {
                        String resultJson = recognizer.getResult();
                        JsonNode root = mapper.readTree(resultJson);
                        String textOnly = root.has("text") ? root.get("text").asText().trim() : "";
                        if (root.has("result")) {
                            JsonNode results = root.get("result");
                            if (results.size() > 0) {
                                LocalTime startTime = toLocalTime(results.get(0).get("start").asDouble());
                                LocalTime endTime = toLocalTime(results.get(results.size() - 1).get("end").asDouble());

                                StringBuilder sentence = new StringBuilder();
                                for (JsonNode item : results) {
                                    sentence.append(item.get("word").asText()).append(" ");
                                }

                                SentenceSegment segment = new SentenceSegment();
                                segment.setSTT(index++);
                                segment.setStartTime(startTime);
                                segment.setEndTime(endTime);
                                segment.setText(sentence.toString().trim());
                                segments.add(segment);
                            }
                        }
                    }
                }

                String finalJson = recognizer.getFinalResult();
                JsonNode root = mapper.readTree(finalJson);
                if (root.has("result")) {
                    JsonNode results = root.get("result");
                    StringBuilder sentence = new StringBuilder();
                    LocalTime startTime = null, endTime = null;
                    for (JsonNode item : results) {
                        double start = item.get("start").asDouble();
                        double end = item.get("end").asDouble();
                        String word = item.get("word").asText();
                        if (startTime == null) startTime = toLocalTime(start);
                        endTime = toLocalTime(end);
                        sentence.append(word).append(" ");
                    }
                    if (sentence.length() > 0) {
                        SentenceSegment segment = new SentenceSegment();
                        segment.setSTT(index++);
                        segment.setStartTime(startTime);
                        segment.setEndTime(endTime);
                        segment.setText(sentence.toString().trim());
                        segments.add(segment);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return segments;
    }

    private LocalTime toLocalTime(double seconds) {
        int sec = (int) seconds;
        int nano = (int) ((seconds - sec) * 1_000_000_000);
        return LocalTime.ofSecondOfDay(sec).withNano(nano);
    }

    private static String formatTimeToMinuteSecond(LocalTime time) {
        if (time == null) return "--:--";
        return String.format("%d:%02d", time.getMinute(), time.getSecond());
    }

    public static File convertMp3ToWav(File mp3File) {
        try {
            String wavFilePath = mp3File.getAbsolutePath().replace(".mp3", ".wav");
            File wavFile = new File(wavFilePath);

            String command = "ffmpeg -i \"" + mp3File.getAbsolutePath() + "\" -ar 16000 -ac 1 \"" + wavFilePath + "\"";
            ProcessBuilder processBuilder = new ProcessBuilder("cmd.exe", "/c", command);
            processBuilder.start().waitFor();

            return wavFile.exists() ? wavFile : null;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static LocalTime getAudioDuration(File audioFile) {
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(audioFile);
            AudioFormat format = ais.getFormat();
            long frames = ais.getFrameLength();
            float frameRate = format.getFrameRate();
            double durationInSeconds = frames / frameRate;

            int minutes = (int) (durationInSeconds / 60);
            int seconds = (int) (durationInSeconds % 60);
            return LocalTime.of(0, minutes, seconds);
        } catch (Exception e) {
            e.printStackTrace();
            return LocalTime.of(0, 0, 0);
        }
    }
}
