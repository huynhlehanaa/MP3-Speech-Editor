package model;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

import model.service.AudioExtractService;

/**
 * Model của màn hình trích xuất: giữ trạng thái (file đang chọn, ngôn ngữ, danh sách câu),
 * thực hiện nghiệp vụ và thông báo cho các View đang quan sát mỗi khi trạng thái thay đổi.
 */
public class ExtractModel extends ObservableModel {
    public static final String PROP_FILE = "file";
    public static final String PROP_LANGUAGE = "language";
    public static final String PROP_SENTENCES = "sentences";

    private final AudioExtractService service = new AudioExtractService();

    private String filePath = "";
    private String fileName = "";
    private SupportedLanguage language = SupportedLanguage.VIETNAMESE;
    private final List<SentenceSegment> sentences = new ArrayList<>();
    private File wavFile;

    /** @param uiExecutor nơi chạy cập nhật trạng thái + phát sự kiện (luồng giao diện). */
    public ExtractModel(Executor uiExecutor) {
        super(uiExecutor);
    }

    private void fireSentencesChanged() {
        support.firePropertyChange(PROP_SENTENCES, null, getSentences());
    }

    // ====== Đọc trạng thái ======
    public String getFilePath() {
        return filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public SupportedLanguage getLanguage() {
        return language;
    }

    public SupportedLanguage[] getAvailableLanguages() {
        return SupportedLanguage.values();
    }

    public List<SentenceSegment> getSentences() {
        return Collections.unmodifiableList(sentences);
    }

    // ====== Thay đổi trạng thái ======
    /** Chọn file mới: kết quả trích xuất của file cũ không còn giá trị nên bị xoá. */
    public void selectFile(File file) {
        if (rejectIfBusy()) return;
        this.filePath = file.getAbsolutePath();
        this.fileName = file.getName();
        this.wavFile = null;
        this.sentences.clear();
        support.firePropertyChange(PROP_FILE, null, filePath);
        fireSentencesChanged();
    }

    public void setFileName(String fileName) {
        String old = this.fileName;
        this.fileName = fileName != null ? fileName.trim() : "";
        support.firePropertyChange(PROP_FILE, old, this.fileName);
    }

    public void setLanguage(SupportedLanguage language) {
        if (language == null) return;
        SupportedLanguage old = this.language;
        this.language = language;
        support.firePropertyChange(PROP_LANGUAGE, old, language);
    }

    public void updateSentenceText(int index, String text) {
        if (rejectIfBusy()) return;
        sentences.get(index).setText(text);
        fireSentencesChanged();
    }

    public void removeSentence(int index) {
        if (rejectIfBusy()) return;
        sentences.remove(index);
        fireSentencesChanged();
    }

    // ====== Nghiệp vụ (chạy nền) ======
    private record ExtractResult(File wavFile, List<SentenceSegment> sentences) {}

    /** Chuyển MP3 → WAV rồi nhận dạng giọng nói. */
    public void extract() {
        if (filePath.isEmpty()) {
            postWarning("⚠️ Bạn cần chọn file MP3 trước!");
            return;
        }
        // Chụp lại dữ liệu đầu vào: luồng nền không được đọc trạng thái model
        File mp3File = new File(filePath);
        SupportedLanguage lang = language;

        runInBackground(() -> {
            File wav = service.convertToWav(mp3File);
            if (wav == null) return null;
            return new ExtractResult(wav, service.transcribe(wav, lang));
        }, result -> {
            if (result == null) {
                postError("Chuyển đổi WAV thất bại!");
                return;
            }
            wavFile = result.wavFile();
            sentences.clear();
            sentences.addAll(result.sentences());
            fireSentencesChanged();
            postInfo("🧠 Đã trích xuất " + sentences.size() + " câu.");
        }, ex -> postError("Lỗi khi trích xuất giọng nói!"));
    }

    /** Lưu file MP3 và các câu đã trích xuất vào CSDL. */
    public void save() {
        if (!service.isValidAudioFile(filePath)) {
            postError("File không hợp lệ!");
            return;
        }
        String name = fileName, path = filePath;
        SupportedLanguage lang = language;
        File wav = wavFile;
        List<SentenceSegment> toSave = new ArrayList<>(sentences);

        runInBackground(() -> service.save(name, path, lang, wav, toSave),
                saved -> postInfo("Đã lưu thành công!"),
                ex -> postError("Lỗi khi lưu vào CSDL!"));
    }
}
