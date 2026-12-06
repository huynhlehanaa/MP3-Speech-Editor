package model.util;

import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class TimeUtil {
    private static final DateTimeFormatter HH_MM_SS = DateTimeFormatter.ofPattern("HH:mm:ss");

    private TimeUtil() {}

    /**
     * Đọc chuỗi "H:m:s" (chấp nhận cả "0:5:3") thành LocalTime.
     * @throws DateTimeException nếu sai định dạng hoặc giá trị ngoài phạm vi.
     */
    public static LocalTime parse(String text) {
        if (text == null) throw new DateTimeException("Thời gian trống");
        String[] parts = text.trim().split(":");
        if (parts.length != 3) throw new DateTimeException("Sai định dạng HH:mm:ss: " + text);
        try {
            return LocalTime.of(Integer.parseInt(parts[0].trim()),
                                Integer.parseInt(parts[1].trim()),
                                Integer.parseInt(parts[2].trim()));
        } catch (NumberFormatException e) {
            throw new DateTimeException("Sai định dạng HH:mm:ss: " + text, e);
        }
    }

    public static String formatSecondsToTime(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    /** Luôn trả về đủ "HH:mm:ss" (LocalTime.toString() bỏ phần giây khi giây = 0). */
    public static String format(LocalTime time) {
        return time != null ? time.format(HH_MM_SS) : "00:00:00";
    }
}
