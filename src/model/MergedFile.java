package model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "MergedFile")
public class MergedFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int mergedFileID;

    @Column(nullable = false, length = 50)
    private String fileName;

    @Column(nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String filePath;

    private LocalTime duration;
    private LocalDateTime createAt;

    @OneToMany(mappedBy = "mergedFile", cascade = CascadeType.ALL)
    private List<MergedFileSegment> segments;
    
    public MergedFile() {}

    public MergedFile(int ID, String fileName, String filePath, LocalTime duration, LocalDateTime createAt) 
    {
    	this.mergedFileID = ID;
        this.fileName = fileName;
        this.filePath = filePath;
        this.duration = duration;
        this.createAt = createAt;
    }

    public int getMergedFileID() {
        return mergedFileID;
    }

    public void setMergedFileID(int mergedFileID) {
        this.mergedFileID = mergedFileID;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public LocalTime getDuration() {
        return duration;
    }

    public void setDuration(LocalTime duration) {
        this.duration = duration;
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }
    
    public List<MergedFileSegment> getSegments() {
        return segments;
    }

    public void setSegments(List<MergedFileSegment> segments) {
        this.segments = segments;
    }
}