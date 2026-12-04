package UI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import app.MainApp;
import dao.AudioFileDAO;
import dao.MergedFileDAO;
import dao.MergedFileSegmentDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import model.AudioFile;
import model.MergedFile;
import model.MergedFileSegment;
import service.VideoProcessor;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AudioMergerUI extends JFrame {
    private JTable table1;
    private JTable table2;
    private DefaultTableModel tableModel1;
    private DefaultTableModel tableModel2;
    private JLabel totalTimeLabel;
    private List<AudioFile> audioFiles;
    private MergedFile latestMergedFile;
    private File lastMergedOutput;
    private List<MergedFileSegment> lastSegments;
    private long lastTotalDuration;

    public AudioMergerUI() {
        setTitle("Ghép File MP3 🎶");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        tableModel1 = new DefaultTableModel(new String[]{"Tên File", "Tổng Thời Gian"}, 0);
        table1 = new JTable(tableModel1);
        tableModel2 = new DefaultTableModel(new String[]{"Tên File", "Tổng Thời Gian", "Bắt đầu", "Kết thúc"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2 || column == 3;
            }
        };
        table2 = new JTable(tableModel2);
        
        tableModel2.addTableModelListener(e -> {
            int row = e.getFirstRow();
            int column = e.getColumn();

            if (column == 2 || column == 3) {
                updateTotalTime();
            }
        });

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(2, 1));
        
        JPanel availableFilesPanel = new JPanel(new BorderLayout());
        availableFilesPanel.setBorder(BorderFactory.createTitledBorder("📦 Danh sách file MP3 hiện có:"));
        availableFilesPanel.add(new JScrollPane(table1), BorderLayout.CENTER);
        
        JPanel mergeFilesPanel = new JPanel(new BorderLayout());
        mergeFilesPanel.setBorder(BorderFactory.createTitledBorder("📦 Danh sách file MP3 cần ghép:"));
        mergeFilesPanel.add(new JScrollPane(table2), BorderLayout.CENTER);
        
        centerPanel.add(availableFilesPanel);
        centerPanel.add(mergeFilesPanel);
        
        add(centerPanel, BorderLayout.CENTER);

        totalTimeLabel = new JLabel("👉 Tổng thời gian sau ghép: 00:00:00");

        JButton mergeButton = new JButton("📼 Ghép thành file mới");
        JButton exportButton = new JButton("💾 Xuất file");
        JButton btnBack = new JButton("🔙 Quay lại");
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout());
        
        totalTimeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        bottomPanel.add(totalTimeLabel, BorderLayout.NORTH);
//        add(bottomPanel, BorderLayout.NORTH);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(mergeButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(btnBack);
        
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        loadFilesFromDB();
        mergeButton.addActionListener(e -> {
            try {
                mergeClips();
                JOptionPane.showMessageDialog(this, "🎉 Ghép thành công! Bạn có thể xuất dữ liệu.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "❌ Lỗi khi ghép file.");
            }
        });

        exportButton.addActionListener(e -> {
            if (lastMergedOutput == null || lastSegments == null) {
                JOptionPane.showMessageDialog(null, "⚠️ Bạn cần ghép file trước khi xuất!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saveMergedFile(lastMergedOutput, lastSegments, lastTotalDuration);
        });
        
        btnBack.addActionListener(e -> {
            this.dispose();
            new MainApp().setVisible(true);
        });

        setVisible(true);
    }

    private void loadFilesFromDB() {
        AudioFileDAO dao = new AudioFileDAO();
        audioFiles = dao.getAll();

        tableModel1.setRowCount(0);
        for (AudioFile af : audioFiles) {
            String duration = af.getDuration() != null ? af.getDuration().toString() : "00:00:00";
            tableModel1.addRow(new Object[]{af.getFileName(), duration});
        }
        table1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table1.getSelectedRow();
                if (selectedRow >= 0) {
                    String fileName = (String) tableModel1.getValueAt(selectedRow, 0);
                    String duration = (String) tableModel1.getValueAt(selectedRow, 1);

                    // Kiểm tra tránh thêm trùng
                    boolean alreadyAdded = false;
                    for (int i = 0; i < tableModel2.getRowCount(); i++) {
                        if (fileName.equals(tableModel2.getValueAt(i, 0))) {
                            alreadyAdded = true;
                            break;
                        }
                    }

                    if (!alreadyAdded) {
                        tableModel2.addRow(new Object[]{fileName, duration, "00:00:00", duration});
                        updateTotalTime();
                    }
                }
            }
        });
    }
    
    private void updateTotalTime() 
    {
        long totalSeconds = 0;

        for (int i = 0; i < tableModel2.getRowCount(); i++) {
            String start = (String) tableModel2.getValueAt(i, 2);
            String end = (String) tableModel2.getValueAt(i, 3);

            try {
                long startSec = parseTimeToSeconds(start);
                long endSec = parseTimeToSeconds(end);
                if (endSec > startSec) {
                    totalSeconds += (endSec - startSec);
                }
            } 
            catch (Exception ex) {
            }
        }

        totalTimeLabel.setText("👉 Tổng thời gian sau ghép: " + formatSecondsToTime(totalSeconds));
    }
    
    private long parseTimeToSeconds(String time) {
        String[] parts = time.split(":");
        if (parts.length == 3) {
            int h = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);
            int s = Integer.parseInt(parts[2]);
            return h * 3600 + m * 60 + s;
        }
        return 0;
    }

    private String formatSecondsToTime(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
    
    private File mergeClips() throws Exception 
    {
        List<File> outputClips = new ArrayList<>();
        long totalDuration = 0;
        List<MergedFileSegment> segments = new ArrayList<>();
        
        String fileName = "merged_" + System.currentTimeMillis() + ".mp3";
        String outputDir = "D:\\downloads\\output";
        
        File outputFolder = new File(outputDir);
        if (!outputFolder.exists()) outputFolder.mkdirs();

        File mergedOutput = new File(outputFolder, fileName);
        
        MergedFile mergedFile = new MergedFile();
        mergedFile.setFileName(fileName);
        mergedFile.setFilePath(mergedOutput.getAbsolutePath());
        mergedFile.setCreateAt(LocalDateTime.now());

        for (int i = 0; i < tableModel2.getRowCount(); i++) {
            
            String filePath = (String) tableModel2.getValueAt(i, 0);
            String startStr = (String) tableModel2.getValueAt(i, 2);
            String endStr = (String) tableModel2.getValueAt(i, 3);

            LocalTime start = LocalTime.parse(startStr);
            LocalTime end = LocalTime.parse(endStr);

            if (start.equals(end)) continue;

            AudioFile audioFile = null;
            
            for (AudioFile af : audioFiles) {
            	File f = new File(af.getFilePath());
                if (f.getName().equals(filePath)) {
                    audioFile = af;
                    break;
                }
            }
            
            if (audioFile == null) {
                System.err.println("❌ Không tìm thấy AudioFile có đường dẫn: " + filePath);
                continue;
            }
            
            File inputFile = new File(audioFile.getFilePath());
            if (!inputFile.exists()) {
                System.err.println("❌ File không tồn tại: " + inputFile.getAbsolutePath());
                continue;
            }

            long duration = java.time.Duration.between(start, end).getSeconds();
            totalDuration += duration;

            String outFilePath = outputDir + "/cut_" + i + "_" + System.currentTimeMillis() + ".mp3";
            File cutFile = service.VideoProcessor.cutVideo(inputFile, start, end, outFilePath);
            outputClips.add(cutFile);
            
            MergedFileSegment segment = new MergedFileSegment();
            segment.setMergedFile(mergedFile);
            segment.setAudioFile(audioFile);
            segment.setSegmentOrder(i + 1);
            segment.setStartTimeOverride(start);
            segment.setEndTimeOverride(end);
            segments.add(segment);
        }
        
        service.VideoProcessor.mergeVideos(outputClips, mergedOutput.getAbsolutePath());
        
        if (!mergedOutput.exists()) {
            System.out.println("❌ Merge thất bại, file không được tạo!");
        } else {
            System.out.println("✅ Merge thành công: " + mergedOutput.getAbsolutePath());
        }
        
        mergedFile.setDuration(LocalTime.ofSecondOfDay(totalDuration));
        mergedFile.setSegments(segments);

        this.latestMergedFile = mergedFile;
        this.lastSegments = segments;
        this.lastTotalDuration = totalDuration;
        this.lastMergedOutput = mergedOutput;
        
        return mergedOutput;
    }
    
    private void saveMergedFile(File mergedOutput, List<MergedFileSegment> segments, long totalDuration) 
    {
        try {
            MergedFile mergedFile = new MergedFile();
            mergedFile.setFileName(mergedOutput.getName());
            mergedFile.setFilePath(mergedOutput.getAbsolutePath());
            mergedFile.setDuration(LocalTime.ofSecondOfDay(totalDuration));
            mergedFile.setCreateAt(LocalDateTime.now());

            MergedFileDAO mergedFileDAO = new MergedFileDAO();
            int mergedFileID = mergedFileDAO.insert(mergedFile);
            mergedFile.setMergedFileID(mergedFileID);
            System.out.println("🔹 FileID được lưu: " + mergedFile.getMergedFileID());
            
            MergedFileSegmentDAO segmentDAO = new MergedFileSegmentDAO();
            for (MergedFileSegment segment : segments) {
                segment.setMergedFile(mergedFile);
                segmentDAO.insert(segment);
            }

            JOptionPane.showMessageDialog(null, "✅ File đã được lưu vào CSDL!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "❌ Lỗi khi lưu file vào database!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}