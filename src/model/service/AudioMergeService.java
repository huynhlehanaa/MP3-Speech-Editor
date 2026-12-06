package model.service;

import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import model.AudioFile;
import model.MergeItem;
import model.MergedFile;
import model.MergedFileSegment;
import model.dao.AudioFileDAO;
import model.dao.MergedFileDAO;
import model.dao.MergedFileSegmentDAO;

/**
 * Nghiệp vụ ghép file MP3: lấy danh sách file, cắt + ghép bằng FFmpeg, lưu kết quả vào CSDL.
 */
public class AudioMergeService {
    public static final String OUTPUT_DIR = "D:\\downloads\\output";

    public List<AudioFile> getAllAudioFiles() {
        return new AudioFileDAO().getAll();
    }

    /** Tổng thời lượng (giây) của các đoạn hợp lệ (end > start). */
    public long calculateTotalSeconds(List<MergeItem> items) {
        long total = 0;
        for (MergeItem item : items) {
            if (item.getStart() != null && item.getEnd() != null && item.getEnd().isAfter(item.getStart())) {
                total += Duration.between(item.getStart(), item.getEnd()).getSeconds();
            }
        }
        return total;
    }

    /**
     * Cắt từng đoạn rồi ghép thành một file MP3 mới (chưa lưu CSDL).
     * @return MergedFile chứa đường dẫn, thời lượng và danh sách segment.
     */
    public MergedFile merge(List<MergeItem> items) throws Exception {
        List<File> outputClips = new ArrayList<>();
        List<MergedFileSegment> segments = new ArrayList<>();
        long totalDuration = 0;

        File outputFolder = new File(OUTPUT_DIR);
        if (!outputFolder.exists()) outputFolder.mkdirs();

        String fileName = "merged_" + System.currentTimeMillis() + ".mp3";
        File mergedOutput = new File(outputFolder, fileName);

        MergedFile mergedFile = new MergedFile();
        mergedFile.setFileName(fileName);
        mergedFile.setFilePath(mergedOutput.getAbsolutePath());
        mergedFile.setCreateAt(LocalDateTime.now());

        for (int i = 0; i < items.size(); i++) {
            MergeItem item = items.get(i);
            LocalTime start = item.getStart();
            LocalTime end = item.getEnd();
            if (start.equals(end)) continue;

            AudioFile audioFile = item.getAudioFile();
            File inputFile = new File(audioFile.getFilePath());
            if (!inputFile.exists()) {
                System.err.println("❌ File không tồn tại: " + inputFile.getAbsolutePath());
                continue;
            }

            totalDuration += Duration.between(start, end).getSeconds();

            String cutPath = OUTPUT_DIR + "/cut_" + i + "_" + System.currentTimeMillis() + ".mp3";
            outputClips.add(VideoProcessor.cutVideo(inputFile, start, end, cutPath));

            MergedFileSegment segment = new MergedFileSegment();
            segment.setMergedFile(mergedFile);
            segment.setAudioFile(audioFile);
            segment.setSegmentOrder(i + 1);
            segment.setStartTimeOverride(start);
            segment.setEndTimeOverride(end);
            segments.add(segment);
        }

        VideoProcessor.mergeVideos(outputClips, mergedOutput.getAbsolutePath());

        if (!mergedOutput.exists()) {
            System.out.println("❌ Merge thất bại, file không được tạo!");
        } else {
            System.out.println("✅ Merge thành công: " + mergedOutput.getAbsolutePath());
        }

        mergedFile.setDuration(LocalTime.ofSecondOfDay(totalDuration));
        mergedFile.setSegments(segments);
        return mergedFile;
    }

    /** Lưu file đã ghép và các segment của nó vào CSDL. */
    public void save(MergedFile mergedFile) {
        mergedFile.setCreateAt(LocalDateTime.now());

        int mergedFileID = new MergedFileDAO().insert(mergedFile);
        if (mergedFileID < 0) {
            throw new IllegalStateException("Không lưu được MergedFile vào CSDL");
        }
        mergedFile.setMergedFileID(mergedFileID);
        System.out.println("🔹 FileID được lưu: " + mergedFileID);

        MergedFileSegmentDAO segmentDAO = new MergedFileSegmentDAO();
        for (MergedFileSegment segment : mergedFile.getSegments()) {
            segment.setMergedFile(mergedFile);
            segmentDAO.insert(segment);
        }
    }
}
