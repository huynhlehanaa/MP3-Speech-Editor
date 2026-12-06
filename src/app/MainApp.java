package app;

import javax.swing.SwingUtilities;

import controller.MainController;
import view.MainView;

/** Điểm khởi chạy ứng dụng: tạo View chính và gắn Controller. */
public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainController(new MainView()).show());
    }
}
