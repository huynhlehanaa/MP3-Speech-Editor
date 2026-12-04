package model;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "SentenceSegment")
public class SentenceSegment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column()
    private int STT;
    
    @ManyToOne
    @JoinColumn(name = "fileID", nullable = false)
    private AudioFile audioFile;
    @Transient
    public String getFileName() 
    {
        return audioFile != null ? audioFile.getFileName() : null;
    }

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String text;

    public SentenceSegment() {}

    public SentenceSegment(int ID, int STT, AudioFile audioFile, LocalTime startTime, LocalTime endTime, String text) 
    {
    	this.id = ID;
    	this.STT = STT;
        this.audioFile = audioFile;
        this.startTime = startTime;
        this.endTime = endTime;
        this.text = text;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    
    public int getSTT() {
        return STT;
    }

    public void setSTT(int stt) {
        this.STT = stt;
    }
    
    public AudioFile getAudioFile() {
        return audioFile;
    }

    public void setAudioFile(AudioFile audioFile) {
        this.audioFile = audioFile;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}