package view;

import java.awt.Component;

import javax.swing.JOptionPane;

import model.StatusMessage;

/** Hiển thị StatusMessage do Model phát ra thành hộp thoại tương ứng. */
final class StatusDialog {
    private StatusDialog() {}

    static void show(Component parent, StatusMessage status) {
        if (status == null) return;
        int type = switch (status.getType()) {
            case INFO -> JOptionPane.INFORMATION_MESSAGE;
            case WARNING -> JOptionPane.WARNING_MESSAGE;
            case ERROR -> JOptionPane.ERROR_MESSAGE;
        };
        String title = status.getType() == StatusMessage.Type.ERROR ? "Lỗi" : "Thông báo";
        JOptionPane.showMessageDialog(parent, status.getText(), title, type);
    }
}
