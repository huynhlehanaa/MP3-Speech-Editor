package model;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "MergedFileSegment")
public class MergedFileSegment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "mergedFileID", nullable = false)
    private MergedFile mergedFile;
    @Transient
    public String getFileName1() 
    {
        return mergedFile != null ? mergedFile.getFileName() : null;
    }
    
    @ManyToOne
    @JoinColumn(name = "FileID", nullable = false)
    private AudioFile audioFile;
    @Transient
    public String getFileName2() 
    {
        return audioFile != null ? audioFile.getFileName() : null;
    }

    @Column(nullable = false)
    private int segmentOrder;

    @Column(nullable = false)
    private LocalTime startTimeOverride;

    @Column(nullable = false)
    private LocalTime endTimeOverride;

    public MergedFileSegment() {}

    public MergedFileSegment(int ID, MergedFile mergedFile, AudioFile audioFile, int segmentOrder, LocalTime startTimeOverride, LocalTime endTimeOverride) {
        this.id = ID;
    	this.mergedFile = mergedFile;
        this.audioFile = audioFile;
        this.segmentOrder = segmentOrder;
        this.startTimeOverride = startTimeOverride;
        this.endTimeOverride = endTimeOverride;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public MergedFile getMergedFile() {
        return mergedFile;
    }

    public void setMergedFile(MergedFile mergedFile) {
        this.mergedFile = mergedFile;
    }

    public AudioFile getAudioFile() {
        return audioFile;
    }

    public void setAudioFile(AudioFile audioFile) {
        this.audioFile = audioFile;
    }

    public int getSegmentOrder() {
        return segmentOrder;
    }

    public void setSegmentOrder(int segmentOrder) {
        this.segmentOrder = segmentOrder;
    }

    public LocalTime getStartTimeOverride() {
        return startTimeOverride;
    }

    public void setStartTimeOverride(LocalTime startTimeOverride) {
        this.startTimeOverride = startTimeOverride;
    }

    public LocalTime getEndTimeOverride() {
        return endTimeOverride;
    }

    public void setEndTimeOverride(LocalTime endTimeOverride) {
        this.endTimeOverride = endTimeOverride;
    }
}