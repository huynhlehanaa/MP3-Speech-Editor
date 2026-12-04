package UI;

import javax.swing.*;

import app.MainApp;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;
import service.FileManager;
import service.SpeechProcessor;
import dao.AudioFileDAO;
import dao.LanguageDAO;
import dao.SentenceSegmentDAO;
import model.AudioFile;
import model.Language;
import model.SentenceSegment;
import model.SentenceTableModel;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class FileUploadUI extends JFrame {
    private JTextField txtFilePath, txtFileName, txtEditSentence;
    private JComboBox<String> comboLanguage;
    private JButton btnBrowse, btnExtractAI, btnSave, btnEdit, btnDelete, btnBack;
    private JTable tableSentences;
    private SentenceTableModel tableModel;

    private AudioFile savedFile;
    private File wavFileResult;


    public FileUploadUI() {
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
        txtFilePath = new JTextField();
        btnBrowse = new JButton("Chọn file");
        fileLine.add(txtFileName);
        fileLine.add(btnBrowse);
        filePanel.add(fileLine);

        // 2. Panel ngôn ngữ
        JPanel langLine = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String[] languages = {"Tiếng Việt", "English", "日本語"};
        comboLanguage = new JComboBox<>(languages);
        comboLanguage.setPreferredSize(new Dimension(350, 25));
        langLine.add(new JLabel("                                     🌐 Ngôn ngữ:"));
        langLine.add(comboLanguage);
        langLine.add(new JLabel("                                    "));
//        filePanel.add(langLine);

        // 3. Panel nút trích xuất AI
//        JPanel extractLine = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnExtractAI = new JButton("🧠 Trích xuất AI");
        langLine.add(btnExtractAI);
        filePanel.add(langLine);

        add(filePanel, BorderLayout.NORTH);

        // ====== BẢNG HIỂN THỊ CÂU ======
        tableModel = new SentenceTableModel();
        tableSentences = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableSentences);

        // Bọc bảng trong panel có nhãn
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("📑 Danh sách các câu trích xuất:"));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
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

        add(actionPanel, BorderLayout.SOUTH);

        // ====== CHỨC NĂNG ======
        btnBrowse.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showOpenDialog(null);
            if (option == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                txtFilePath.setText(selectedFile.getAbsolutePath());
                txtFileName.setText(selectedFile.getName());
            }
        });

        btnExtractAI.addActionListener(e -> {
            File mp3File = new File(txtFilePath.getText());
            String languageCode = switch (comboLanguage.getSelectedIndex()) {
                case 0 -> "vi";
                case 1 -> "en";
                case 2 -> "ja";
                default -> "vi";
            };
            String modelPath = switch (languageCode) {
                case "vi" -> "D:\\downloads\\model\\vosk-model-small-vn-0.4";
                case "en" -> "D:\\downloads\\model\\vosk-model-small-en-us-0.15";
                case "ja" -> "D:\\downloads\\model\\vosk-model-small-ja-0.22";
                default -> "D:\\downloads\\model\\vosk-model-small-vn-0.4";
            };
            SpeechProcessor speechProcessor = new SpeechProcessor(modelPath);
            System.out.println("🔤 Đang sử dụng model: " + modelPath);
            wavFileResult = speechProcessor.convertMp3ToWav(mp3File);
            if (wavFileResult == null) {
                JOptionPane.showMessageDialog(this, "Chuyển đổi WAV thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            List<SentenceSegment> sentences = speechProcessor.transcribe(wavFileResult);
            tableModel.setSentences(sentences);
        });

        btnSave.addActionListener(e -> {
            String fileName = txtFileName.getText();
            String filePath = txtFilePath.getText();
            int selectedLangIndex = comboLanguage.getSelectedIndex() + 1;

            if (!FileManager.isValidAudioFile(filePath)) {
                JOptionPane.showMessageDialog(null, "File không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            AudioFileDAO audioFileDAO = new AudioFileDAO();
            LanguageDAO languageDAO = new LanguageDAO();
            Language language = languageDAO.getById(selectedLangIndex);
                       
            savedFile = new AudioFile(0, fileName, filePath, language, LocalTime.of(0, 0, 0), LocalDateTime.now());         
            savedFile.setFileID(audioFileDAO.insert(savedFile));
            System.out.println("🔹 FileID được lưu: " + savedFile.getFileID());
            
            LocalTime duration = SpeechProcessor.getAudioDuration(wavFileResult);
            audioFileDAO.updateDuration(savedFile.getFileID(), duration); 
            
            SentenceSegmentDAO sentenceDAO = new SentenceSegmentDAO();
            for (SentenceSegment segment : tableModel.getSentences()) {
                segment.setAudioFile(savedFile);
            	sentenceDAO.insert(segment);
            }
            JOptionPane.showMessageDialog(null, "Đã lưu thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        });
        
        btnEdit.addActionListener(e -> {
            int row = tableSentences.getSelectedRow();
            if (row != -1) {
                tableModel.updateSentence(row, txtEditSentence.getText());
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tableSentences.getSelectedRow();
            if (row != -1) {
                tableModel.removeSentence(row);
            }
        });

        btnBack.addActionListener(e -> {
        	this.dispose();
        	new MainApp().setVisible(true);
        });
    }
}
