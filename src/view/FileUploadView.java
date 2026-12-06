package view;

import javax.swing.*;

import model.ExtractModel;
import model.StatusMessage;
import model.SupportedLanguage;

import java.awt.*;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;

/**
 * View màn hình trích xuất. Quan sát ExtractModel và tự cập nhật khi model thay đổi;
 * thao tác của người dùng được chuyển cho FileUploadController qua các listener.
 */
public class FileUploadView extends JFrame implements PropertyChangeListener {
    private final ExtractModel model;

    private final JTextField txtFileName, txtEditSentence;
    private final JComboBox<SupportedLanguage> comboLanguage;
    private final JButton btnBrowse, btnExtractAI, btnSave, btnEdit, btnDelete, btnBack;
    private final JTable tableSentences;
    private final JLabel lblBusy;
    private final SentenceTableModel tableModel;

    public FileUploadView(ExtractModel model) {
        this.model = model;

        setTitle("Trích Xuất File MP3");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ====== PANEL THÔNG TIN FILE ======
        JPanel filePanel = new JPanel(new GridLayout(2, 1));

        // 1. Panel file + nút chọn
        JPanel fileLine = new JPanel(new FlowLayout());
        fileLine.add(new JLabel("📁 File:"));
        txtFileName = new JTextField(50);
        btnBrowse = new JButton("Chọn file");
        fileLine.add(txtFileName);
        fileLine.add(btnBrowse);
        filePanel.add(fileLine);

        // 2. Panel ngôn ngữ + nút trích xuất AI
        JPanel langLine = new JPanel(new FlowLayout(FlowLayout.LEFT));
        comboLanguage = new JComboBox<>(model.getAvailableLanguages());
        comboLanguage.setPreferredSize(new Dimension(350, 25));
        langLine.add(new JLabel("                                     🌐 Ngôn ngữ:"));
        langLine.add(comboLanguage);
        langLine.add(new JLabel("                                    "));
        btnExtractAI = new JButton("🧠 Trích xuất AI");
        langLine.add(btnExtractAI);
        filePanel.add(langLine);

        add(filePanel, BorderLayout.NORTH);

        // ====== BẢNG HIỂN THỊ CÂU ======
        tableModel = new SentenceTableModel(model);
        tableSentences = new JTable(tableModel);
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("📑 Danh sách các câu trích xuất:"));
        centerPanel.add(new JScrollPane(tableSentences), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // ====== PANEL HÀNH ĐỘNG ======
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        txtEditSentence = new JTextField(20);
        btnSave = new JButton("💾 Lưu");
        btnEdit = new JButton("✏️ Sửa");
        btnDelete = new JButton("❌ Xoá");
        btnBack = new JButton("🔙 Quay lại");

        actionPanel.add(txtEditSentence);
        actionPanel.add(btnEdit);
        actionPanel.add(btnDelete);
        actionPanel.add(btnSave);
        actionPanel.add(btnBack);
        lblBusy = new JLabel("⏳ Đang xử lý...");
        actionPanel.add(lblBusy);
        add(actionPanel, BorderLayout.SOUTH);

        // Đồng bộ trạng thái ban đầu rồi đăng ký quan sát model
        renderFile();
        renderLanguage();
        renderBusy();
        model.addPropertyChangeListener(this);
    }

    // ====== Observer: model thay đổi → vẽ lại phần tương ứng ======
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        switch (evt.getPropertyName()) {
            case ExtractModel.PROP_FILE -> renderFile();
            case ExtractModel.PROP_LANGUAGE -> renderLanguage();
            case ExtractModel.PROP_SENTENCES -> tableModel.fireTableDataChanged();
            case ExtractModel.PROP_BUSY -> renderBusy();
            case ExtractModel.PROP_STATUS -> StatusDialog.show(this, (StatusMessage) evt.getNewValue());
        }
    }

    /** Khi model đang chạy tác vụ nặng: khoá các nút thao tác, hiện chữ "Đang xử lý" và con trỏ chờ. */
    private void renderBusy() {
        boolean busy = model.isBusy();
        for (JComponent c : new JComponent[]{btnBrowse, comboLanguage, btnExtractAI, btnSave, btnEdit, btnDelete}) {
            c.setEnabled(!busy);
        }
        lblBusy.setVisible(busy);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }


    private void renderFile() {
        if (!txtFileName.getText().equals(model.getFileName())) {
            txtFileName.setText(model.getFileName());
        }
    }

    private void renderLanguage() {
        if (comboLanguage.getSelectedItem() != model.getLanguage()) {
            comboLanguage.setSelectedItem(model.getLanguage());
        }
    }

    @Override
    public void dispose() {
        model.removePropertyChangeListener(this);
        super.dispose();
    }

    // ====== Dữ liệu người dùng nhập (Controller đọc) ======
    public String getFileNameInput() {
        return txtFileName.getText();
    }

    public SupportedLanguage getSelectedLanguage() {
        return (SupportedLanguage) comboLanguage.getSelectedItem();
    }

    public String getEditText() {
        return txtEditSentence.getText();
    }

    public int getSelectedSentenceRow() {
        return tableSentences.getSelectedRow();
    }

    /** Mở hộp thoại chọn file; trả về null nếu người dùng huỷ. */
    public File chooseFile() {
        JFileChooser fileChooser = new JFileChooser();
        return fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION
                ? fileChooser.getSelectedFile()
                : null;
    }


    // ====== Đăng ký sự kiện (Controller gắn vào) ======
    public void addBrowseListener(ActionListener l)   { btnBrowse.addActionListener(l); }
    public void addLanguageListener(ActionListener l) { comboLanguage.addActionListener(l); }
    public void addExtractListener(ActionListener l)  { btnExtractAI.addActionListener(l); }
    public void addSaveListener(ActionListener l)     { btnSave.addActionListener(l); }
    public void addEditListener(ActionListener l)     { btnEdit.addActionListener(l); }
    public void addDeleteListener(ActionListener l)   { btnDelete.addActionListener(l); }
    public void addBackListener(ActionListener l)     { btnBack.addActionListener(l); }
}
