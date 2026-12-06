package controller;

import java.awt.EventQueue;
import java.util.concurrent.Executor;

import model.ExtractModel;
import model.MergeModel;
import view.AudioMergerView;
import view.FileUploadView;
import view.MainView;

/**
 * Điều hướng giữa các màn hình. Mỗi màn hình được lắp theo thứ tự: Model → View (quan sát Model) → Controller.
 */
public class MainController {
    /** Model chạy tác vụ nặng ở luồng nền, rồi cập nhật trạng thái + phát sự kiện trên luồng giao diện qua executor này. */
    private static final Executor UI_THREAD = EventQueue::invokeLater;

    private final MainView view;

    public MainController(MainView view) {
        this.view = view;
        this.view.addExtractListener(e -> openFileUpload());
        this.view.addMergeListener(e -> openAudioMerger());
    }

    public void show() {
        view.setVisible(true);
    }

    private void openFileUpload() {
        ExtractModel model = new ExtractModel(UI_THREAD);
        new FileUploadController(model, new FileUploadView(model)).show();
        view.dispose();
    }

    private void openAudioMerger() {
        MergeModel model = new MergeModel(UI_THREAD);
        new AudioMergerController(model, new AudioMergerView(model)).show();
        view.dispose();
    }

    /** Quay về màn hình chính (dùng cho nút "Quay lại" của các màn hình con). */
    static void backToMain() {
        new MainController(new MainView()).show();
    }
}
