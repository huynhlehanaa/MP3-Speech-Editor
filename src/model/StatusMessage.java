package model;

/**
 * Thông báo kết quả xử lý mà Model phát ra cho View hiển thị.
 */
public class StatusMessage {
    public enum Type { INFO, WARNING, ERROR }

    private final Type type;
    private final String text;

    public StatusMessage(Type type, String text) {
        this.type = type;
        this.text = text;
    }

    public Type getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return type + ": " + text;
    }
}
