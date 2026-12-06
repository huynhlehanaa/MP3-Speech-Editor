package controller;

import model.MergeModel;
import view.AudioMergerView;

/**
 * Nhận thao tác người dùng từ AudioMergerView và chuyển thành lệnh cho MergeModel.
 * Controller không cập nhật View: kết quả và thông báo đều do Model phát ra, View tự hiển thị.
 */
public class AudioMergerController {
    private final MergeModel model;
    private final AudioMergerView view;
    /** Lần sửa giờ gần nhất bị model từ chối: không ghép với dữ liệu người dùng chưa nhập đúng. */
    private boolean invalidTimeEdit;

    public AudioMergerController(MergeModel model, AudioMergerView view) {
        this.model = model;
        this.view = view;

        view.addAvailableFileClickListener(model::addItem); // file đã có trong danh sách thì model bỏ qua
        view.addSegmentTimeEditListener(this::editSegmentTime);
        view.addMergeListener(e -> merge());
        view.addExportListener(e -> model.exportMergedFile());
        view.addBackListener(e -> back());

        model.loadAvailableFiles();
    }

    public void show() {
        view.setVisible(true);
    }

    private void editSegmentTime(int row, boolean isStart, String value) {
        invalidTimeEdit = !model.setItemTime(row, isStart, value);
    }

    private void merge() {
        invalidTimeEdit = false;
        view.commitPendingEdits(); // ô đang sửa dở được gửi tới model trước khi ghép
        if (!invalidTimeEdit) {
            model.merge();
        }
    }

    private void back() {
        view.dispose();
        MainController.backToMain();
    }
}
