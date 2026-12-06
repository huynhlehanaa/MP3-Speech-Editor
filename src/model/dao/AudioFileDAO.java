package model.dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import model.AudioFile;
import model.Language;

public class AudioFileDAO 
{
    private Connection conn;

    public AudioFileDAO() 
    {
    	try 
        {
        	conn = DatabaseConnection.getConnection();
            if (conn == null) 
            {
                throw new SQLException("Không thể kết nối database.");
            }
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
    }
    
    // Thêm file MP3 mới vào cơ sở dữ liệu
    public int insert(AudioFile audioFile) 
    {
    	int generatedId = -1;
        String sql = "INSERT INTO AudioFile (FileName, FilePath, LanguageID, Duration, CreateAt) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, audioFile.getFileName());
            stmt.setString(2, audioFile.getFilePath());
            stmt.setInt(3, audioFile.getLanguage().getLanguageID());
            stmt.setTime(4, audioFile.getDuration() != null ? Time.valueOf(audioFile.getDuration()) : null);
            stmt.setTimestamp(5, Timestamp.valueOf(audioFile.getCreateAt()));
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) { // Lấy ID mới
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                    }
                }
            }
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
        return generatedId;
    }

    // Xóa file MP3 theo ID
    public void delete(int fileID) 
    {
        String sql = "DELETE FROM AudioFile WHERE FileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, fileID);
            stmt.executeUpdate();
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
    }

    // Cập nhật thông tin file MP3
    public void update(AudioFile audioFile) {
        String sql = "UPDATE AudioFile SET FileName = ?, FilePath = ?, LanguageID = ?, Duration = ?, CreateAt = ? WHERE FileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, audioFile.getFileName());
            stmt.setString(2, audioFile.getFilePath());
            stmt.setInt(3, audioFile.getLanguage().getLanguageID());
            stmt.setTime(4, Time.valueOf(audioFile.getDuration()));
            stmt.setTimestamp(5, Timestamp.valueOf(audioFile.getCreateAt()));
            stmt.setInt(6, audioFile.getFileID());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void updateDuration(int fileID, LocalTime duration) {
        String sql = "UPDATE AudioFile SET Duration = ? WHERE FileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTime(1, Time.valueOf(duration));
            stmt.setInt(2, fileID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public AudioFile getByPath(String filePath) {
        String sql = "SELECT * FROM AudioFile WHERE FilePath = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, filePath);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new AudioFile(
                    rs.getInt("FileID"),
                    rs.getString("FileName"),
                    rs.getString("FilePath"),
                    new LanguageDAO().getById(rs.getInt("LanguageID")),
                    rs.getTime("Duration").toLocalTime(),
                    rs.getTimestamp("CreateAt").toLocalDateTime()
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Truy vấn file MP3 theo ID
    public AudioFile getById(int fileID) 
    {
        String sql = "SELECT * FROM AudioFile WHERE FileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, fileID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) 
            {
            	LanguageDAO languageDAO = new LanguageDAO();
                Language language = languageDAO.getById(rs.getInt("LanguageID"));

                LocalTime duration = rs.getTime("Duration") != null ? rs.getTime("Duration").toLocalTime() : null;
                LocalDateTime createAt = rs.getTimestamp("CreateAt") != null ? rs.getTimestamp("CreateAt").toLocalDateTime() : null;

                return new AudioFile(
                    rs.getInt("FileID"),
                    rs.getString("FileName"),
                    rs.getString("FilePath"),
                    language,
                    duration,
                    createAt
                );
            }
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
        return null;
    }

    // Lấy danh sách tất cả file MP3
    public List<AudioFile> getAll() 
    {
        List<AudioFile> audioFiles = new ArrayList<>();
        String sql = "SELECT * FROM AudioFile";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) 
        {
            LanguageDAO languageDAO = new LanguageDAO();

            while (rs.next()) {
                Language language = languageDAO.getById(rs.getInt("LanguageID"));

                LocalTime duration = rs.getTime("Duration") != null ? rs.getTime("Duration").toLocalTime() : null;
                LocalDateTime createAt = rs.getTimestamp("CreateAt") != null ? rs.getTimestamp("CreateAt").toLocalDateTime() : null;

                audioFiles.add(new AudioFile(
                    rs.getInt("FileID"),
                    rs.getString("FileName"),
                    rs.getString("FilePath"),
                    language,
                    duration,
                    createAt
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return audioFiles;
    }
}