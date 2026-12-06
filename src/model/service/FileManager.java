package model.service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import model.dao.AudioFileDAO;
import model.AudioFile;
import java.time.LocalDateTime;

public class FileManager 
{
    // Kiểm tra file có tồn tại và đúng định dạng MP3 không
    public static boolean isValidAudioFile(String filePath) 
    {
        File file = new File(filePath);
        return file.exists() && file.isFile() && filePath.endsWith(".mp3");
    }

    public static Path getAbsolutePath(String relativePath) 
    {
        return Paths.get(relativePath).toAbsolutePath();
    }

    // Lưu file MP3 vào database
    public static void saveAudioFile(String filePath, String fileName) 
    {
        if (!isValidAudioFile(filePath)) 
        {
            System.out.println("File không hợp lệ hoặc không tồn tại: " + filePath);
            return;
        }

        AudioFileDAO audioFileDAO = new AudioFileDAO();
        AudioFile audioFile = new AudioFile(0, fileName, filePath, null, null, LocalDateTime.now());

        audioFileDAO.insert(audioFile);
        System.out.println("File đã lưu vào database: " + fileName);
    }

    public static boolean deleteFile(String filePath) 
    {
        File file = new File(filePath);
        if (file.exists()) 
        {
            return file.delete();
        }
        return false;
    }
}