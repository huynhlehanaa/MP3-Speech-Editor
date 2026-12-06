package model;

import java.time.DateTimeException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

import model.service.AudioMergeService;
import model.util.TimeUtil;

/**
 * Model của màn hình ghép: giữ danh sách file hiện có, danh sách đoạn cần ghép, kết quả ghép,
 * thực hiện nghiệp vụ và thông báo cho các View đang quan sát mỗi khi trạng thái thay đổi.
 */
public class MergeModel extends ObservableModel {
    public static final String PROP_AVAILABLE_FILES = "availableFiles";
    public static final String PROP_ITEMS = "items";
    public static final String PROP_MERGED_FILE = "mergedFile";

    private final AudioMergeService service = new AudioMergeService();

    private final List<AudioFile> availableFiles = new ArrayList<>();
    private final List<MergeItem> items = new ArrayList<>();
    /** Kết quả lần ghép gần nhất, chờ xuất (lưu CSDL). */
    private MergedFile mergedFile;

    /** @param uiExecutor nơi chạy cập nhật trạng thái + phát sự kiện (luồng giao diện). */
    public MergeModel(Executor uiExecutor) {
        super(uiExecutor);
    }

    private void fireItemsChanged() {
        support.firePropertyChange(PROP_ITEMS, null, getItems());
    }

    // ====== Đọc trạng thái ======
    public List<AudioFile> getAvailableFiles() {
        return Collections.unmodifiableList(availableFiles);
    }

    public List<MergeItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /** Tổng thời lượng (giây) sau khi ghép, chỉ tính các đoạn hợp lệ. */
    public long getTotalSeconds() {
        return service.calculateTotalSeconds(items);
    }

    public boolean hasMergedFile() {
        return mergedFile != null;
    }

    public MergedFile getMergedFile() {
        return mergedFile;
    }

    // ====== Thay đổi trạng thái ======
    /**
     * Thêm file thứ {@code availableIndex} vào danh sách ghép, mặc định lấy cả file.
     * @return false nếu file đã có trong danh sách (hoặc model đang bận).
     */
    public boolean addItem(int availableIndex) {
        if (rejectIfBusy()) return false;
        AudioFile audioFile = availableFiles.get(availableIndex);
        for (MergeItem item : items) {
            if (item.getAudioFile() == audioFile) return false;
        }
        LocalTime end = audioFile.getDuration() != null ? audioFile.getDuration() : LocalTime.MIDNIGHT;
        items.add(new MergeItem(audioFile, LocalTime.MIDNIGHT, end));
        fireItemsChanged();
        return true;
    }

    /**
     * Đặt thời gian bắt đầu/kết thúc của đoạn thứ {@code index} từ chuỗi người dùng nhập.
     * @return false nếu chuỗi không hợp lệ (giá trị cũ được giữ nguyên).
     */
    public boolean setItemTime(int index, boolean isStart, String text) {
        if (rejectIfBusy()) return false;
        LocalTime time;
        try {
            time = TimeUtil.parse(text);
        } catch (DateTimeException ex) {
            postError("❌ Thời gian bắt đầu/kết thúc phải có dạng HH:mm:ss.");
            return false;
        }
        MergeItem item = items.get(index);
        if (isStart) item.setStart(time); else item.setEnd(time);
        fireItemsChanged();
        return true;
    }

    // ====== Nghiệp vụ (chạy nền) ======
    public void loadAvailableFiles() {
        runInBackground(service::getAllAudioFiles, files -> {
            availableFiles.clear();
            availableFiles.addAll(files);
            support.firePropertyChange(PROP_AVAILABLE_FILES, null, getAvailableFiles());
        }, ex -> postError("❌ Không tải được danh sách file từ CSDL!"));
    }

    /** Cắt và ghép các đoạn thành file MP3 mới (chưa lưu CSDL). */
    public void merge() {
        if (items.isEmpty()) {
            postWarning("⚠️ Hãy chọn ít nhất một file để ghép!");
            return;
        }
        // Bản sao độc lập để luồng nền không đọc dữ liệu người dùng có thể đang sửa
        List<MergeItem> snapshot = new ArrayList<>();
        for (MergeItem item : items) {
            snapshot.add(new MergeItem(item.getAudioFile(), item.getStart(), item.getEnd()));
        }

        runInBackground(() -> service.merge(snapshot), result -> {
            MergedFile old = mergedFile;
            mergedFile = result;
            support.firePropertyChange(PROP_MERGED_FILE, old, mergedFile);
            postInfo("🎉 Ghép thành công! Bạn có thể xuất dữ liệu.");
        }, ex -> postError("❌ Lỗi khi ghép file."));
    }

    /** Lưu kết quả ghép gần nhất vào CSDL. */
    public void exportMergedFile() {
        if (mergedFile == null) {
            postWarning("⚠️ Bạn cần ghép file trước khi xuất!");
            return;
        }
        MergedFile toSave = mergedFile;
        runInBackground(() -> {
            service.save(toSave);
            return toSave;
        }, saved -> postInfo("✅ File đã được lưu vào CSDL!"),
           ex -> postError("❌ Lỗi khi lưu file vào database!"));
    }
}
