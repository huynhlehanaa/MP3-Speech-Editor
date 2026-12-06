package controller;

import java.io.File;

import model.ExtractModel;
import view.FileUploadView;

/**
 * Nhận thao tác người dùng từ FileUploadView và chuyển thành lệnh cho ExtractModel.
 * Controller không cập nhật View: kết quả và thông báo đều do Model phát ra, View tự hiển thị.
 */
public class FileUploadController {
    private final ExtractModel model;
    private final FileUploadView view;

    public FileUploadController(ExtractModel model, FileUploadView view) {
        this.model = model;
        this.view = view;

        view.addBrowseListener(e -> browseFile());
        view.addLanguageListener(e -> model.setLanguage(view.getSelectedLanguage()));
        view.addExtractListener(e -> model.extract());
        view.addSaveListener(e -> save());
        view.addEditListener(e -> editSentence());
        view.addDeleteListener(e -> deleteSentence());
        view.addBackListener(e -> back());
    }

    public void show() {
        view.setVisible(true);
    }

    private void browseFile() {
        File selected = view.chooseFile();
        if (selected != null) {
            model.selectFile(selected);
        }
    }

    private void save() {
        model.setFileName(view.getFileNameInput()); // người dùng có thể đã sửa tên file
        model.save();
    }

    private void editSentence() {
        int row = view.getSelectedSentenceRow();
        if (row != -1) {
            model.updateSentenceText(row, view.getEditText());
        }
    }

    private void deleteSentence() {
        int row = view.getSelectedSentenceRow();
        if (row != -1) {
            model.removeSentence(row);
        }
    }

    private void back() {
        view.dispose();
        MainController.backToMain();
    }
}
