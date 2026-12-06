package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Lớp cơ sở cho các Model có thể quan sát (Observer pattern):
 * <ul>
 *   <li>quản lý danh sách observer và phát PropertyChangeEvent;</li>
 *   <li>trạng thái {@link #PROP_STATUS}: thông báo kết quả cho View hiển thị;</li>
 *   <li>trạng thái {@link #PROP_BUSY}: đang chạy tác vụ nặng ở luồng nền.</li>
 * </ul>
 * Mọi thay đổi trạng thái và sự kiện đều diễn ra trên {@code uiExecutor} (luồng giao diện),
 * nên View đọc Model không bao giờ gặp dữ liệu đang bị luồng nền sửa dở.
 */
public abstract class ObservableModel {
    public static final String PROP_STATUS = "status";
    public static final String PROP_BUSY = "busy";

    protected final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Executor uiExecutor;
    private boolean busy;

    protected ObservableModel(Executor uiExecutor) {
        this.uiExecutor = uiExecutor;
    }

    // ====== Observer ======
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    // ====== Trạng thái bận ======
    public boolean isBusy() {
        return busy;
    }

    private void setBusy(boolean busy) {
        boolean old = this.busy;
        this.busy = busy;
        support.firePropertyChange(PROP_BUSY, old, busy);
    }

    /** Từ chối thao tác khi đang chạy tác vụ nền. @return true nếu đang bận. */
    protected boolean rejectIfBusy() {
        if (busy) {
            postWarning("⏳ Đang xử lý, vui lòng chờ...");
        }
        return busy;
    }

    // ====== Thông báo ======
    protected void postInfo(String text)    { postStatus(StatusMessage.Type.INFO, text); }
    protected void postWarning(String text) { postStatus(StatusMessage.Type.WARNING, text); }
    protected void postError(String text)   { postStatus(StatusMessage.Type.ERROR, text); }

    private void postStatus(StatusMessage.Type type, String text) {
        support.firePropertyChange(PROP_STATUS, null, new StatusMessage(type, text));
    }

    // ====== Chạy tác vụ nặng ======
    /**
     * Chạy {@code work} ở luồng nền. {@code work} không được đọc/ghi trạng thái của Model;
     * kết quả được giao cho {@code onSuccess} (hoặc lỗi cho {@code onFailure}) trên luồng giao diện.
     */
    protected <T> void runInBackground(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onFailure) {
        if (rejectIfBusy()) return;
        setBusy(true);
        Thread worker = new Thread(() -> {
            try {
                T result = work.call();
                uiExecutor.execute(() -> {
                    setBusy(false);
                    onSuccess.accept(result);
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                uiExecutor.execute(() -> {
                    setBusy(false);
                    onFailure.accept(ex);
                });
            }
        }, getClass().getSimpleName() + "-worker");
        worker.setDaemon(true);
        worker.start();
    }
}
