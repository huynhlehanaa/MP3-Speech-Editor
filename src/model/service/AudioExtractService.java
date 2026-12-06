package model.service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import model.AudioFile;
import model.Language;
import model.SentenceSegment;
import model.SupportedLanguage;
import model.dao.AudioFileDAO;
import model.dao.LanguageDAO;
import model.dao.SentenceSegmentDAO;

/**
 * Nghiệp vụ trích xuất câu thoại từ file MP3 và lưu kết quả vào CSDL.
 */
public class AudioExtractService {

    /** Chuyển MP3 sang WAV (16kHz, mono) để Vosk nhận dạng. Trả về null nếu thất bại. */
    public File convertToWav(File mp3File) {
        return SpeechProcessor.convertMp3ToWav(mp3File);
    }

    /** Nhận dạng giọng nói trong file WAV theo ngôn ngữ đã chọn. */
    public List<SentenceSegment> transcribe(File wavFile, SupportedLanguage language) {
        System.out.println("🔤 Đang sử dụng model: " + language.getVoskModelPath());
        SpeechProcessor speechProcessor = new SpeechProcessor(language.getVoskModelPath());
        return speechProcessor.transcribe(wavFile);
    }

    public boolean isValidAudioFile(String filePath) {
        return FileManager.isValidAudioFile(filePath);
    }

    /**
     * Lưu file MP3, thời lượng (tính từ file WAV) và các câu đã trích xuất.
     * @return AudioFile đã có FileID.
     */
    public AudioFile save(String fileName, String filePath, SupportedLanguage supportedLanguage,
                          File wavFile, List<SentenceSegment> sentences) {
        Language language = new LanguageDAO().getById(supportedLanguage.getLanguageID());

        AudioFileDAO audioFileDAO = new AudioFileDAO();
        AudioFile audioFile = new AudioFile(0, fileName, filePath, language, LocalTime.of(0, 0, 0), LocalDateTime.now());
        int fileID = audioFileDAO.insert(audioFile);
        if (fileID < 0) {
            throw new IllegalStateException("Không lưu được AudioFile vào CSDL");
        }
        audioFile.setFileID(fileID);
        System.out.println("🔹 FileID được lưu: " + fileID);

        if (wavFile != null) {
            LocalTime duration = SpeechProcessor.getAudioDuration(wavFile);
            audioFileDAO.updateDuration(fileID, duration);
            audioFile.setDuration(duration);
        }

        SentenceSegmentDAO sentenceDAO = new SentenceSegmentDAO();
        for (SentenceSegment segment : sentences) {
            segment.setAudioFile(audioFile);
            sentenceDAO.insert(segment);
        }
        return audioFile;
    }
}
