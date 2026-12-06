package model;

/**
 * Các ngôn ngữ hỗ trợ trích xuất giọng nói.
 * languageID khớp với khóa chính bảng Language trong CSDL.
 */
public enum SupportedLanguage {
    VIETNAMESE(1, "vi", "Tiếng Việt", "D:\\downloads\\model\\vosk-model-small-vn-0.4"),
    ENGLISH(2, "en", "English", "D:\\downloads\\model\\vosk-model-small-en-us-0.15"),
    JAPANESE(3, "ja", "日本語", "D:\\downloads\\model\\vosk-model-small-ja-0.22");

    private final int languageID;
    private final String code;
    private final String displayName;
    private final String voskModelPath;

    SupportedLanguage(int languageID, String code, String displayName, String voskModelPath) {
        this.languageID = languageID;
        this.code = code;
        this.displayName = displayName;
        this.voskModelPath = voskModelPath;
    }

    public int getLanguageID() {
        return languageID;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getVoskModelPath() {
        return voskModelPath;
    }

    /** JComboBox hiển thị tên ngôn ngữ qua toString(). */
    @Override
    public String toString() {
        return displayName;
    }
}
