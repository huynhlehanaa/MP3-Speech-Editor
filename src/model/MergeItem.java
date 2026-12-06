package model;

import java.time.LocalTime;

/**
 * Một đoạn cần cắt từ file MP3 gốc để đưa vào file ghép.
 */
public class MergeItem {
    private final AudioFile audioFile;
    private LocalTime start;
    private LocalTime end;

    public MergeItem(AudioFile audioFile, LocalTime start, LocalTime end) {
        this.audioFile = audioFile;
        this.start = start;
        this.end = end;
    }

    public AudioFile getAudioFile() {
        return audioFile;
    }

    public LocalTime getStart() {
        return start;
    }

    public void setStart(LocalTime start) {
        this.start = start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public void setEnd(LocalTime end) {
        this.end = end;
    }
}
