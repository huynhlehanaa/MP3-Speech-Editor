package model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "AudioFile")
public class AudioFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int fileID;

    @Column(nullable = false, length = 50)
    private String fileName;

    @Column(nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String filePath;

    @ManyToOne
    @JoinColumn(name = "languageID", nullable = false)
    private Language language;
    @Transient
    public String getLanguageName() 
    {
        return language != null ? language.getLanguageName() : null;
    }

    private LocalTime duration;
    private LocalDateTime createAt;

    public AudioFile() {}

    public AudioFile(int ID, String fileName, String filePath, Language language, LocalTime duration, LocalDateTime createAt) {
        this.fileID = ID;
    	this.fileName = fileName;
        this.filePath = filePath;
        this.language = language;
        this.duration = duration;
        this.createAt = createAt;
    }

    public int getFileID() {
        return fileID;
    }

    public void setFileID(int fileID) {
        this.fileID = fileID;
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

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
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
}