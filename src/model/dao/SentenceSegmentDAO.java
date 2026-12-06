package model.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.AudioFile;
import model.SentenceSegment;

public class SentenceSegmentDAO
{
    private Connection conn;

    public SentenceSegmentDAO() 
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

    // Thêm câu thoại mới vào DB
    public void insert(SentenceSegment segment) 
    {
        String sql = "INSERT INTO SentenceSegment (STT, FileID, StartTime, EndTime, Text) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
        	stmt.setInt(1,  segment.getSTT());
            stmt.setInt(2, segment.getAudioFile().getFileID());
            stmt.setTime(3, Time.valueOf(segment.getStartTime()));
            stmt.setTime(4, Time.valueOf(segment.getEndTime()));
            stmt.setString(5, segment.getText());
            stmt.executeUpdate();
        } catch (SQLException e) 
        {
            e.printStackTrace();
        }
    }

    // Xóa câu thoại theo ID
    public void delete(int id) 
    {
        String sql = "DELETE FROM SentenceSegment WHERE ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void deleteByFile(int fileID) 
    {
        String sql = "DELETE FROM SentenceSegment WHERE FileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, fileID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Cập nhật câu thoại
    public void update(SentenceSegment segment) 
    {
        String sql = "UPDATE SentenceSegment SET STT = ?, FileID = ?, StartTime = ?, EndTime = ?, Text = ? WHERE ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
        	stmt.setInt(1,  segment.getSTT());
            stmt.setInt(2, segment.getAudioFile().getFileID());
            stmt.setTime(3, Time.valueOf(segment.getStartTime()));
            stmt.setTime(4, Time.valueOf(segment.getEndTime()));
            stmt.setString(5, segment.getText());
            stmt.setInt(6, segment.getId());
            stmt.executeUpdate();
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
    }

    // Truy vấn câu thoại theo ID
    public SentenceSegment getById(int id) 
    {
        String sql = "SELECT * FROM SentenceSegment WHERE ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) 
            {
            	AudioFileDAO audioFileDAO = new AudioFileDAO();
                AudioFile audio = audioFileDAO.getById(rs.getInt("FileID"));
                
                return new SentenceSegment(
                    rs.getInt("ID"),
                    rs.getInt("STT"),
                    audio,
                    rs.getTime("StartTime").toLocalTime(),
                    rs.getTime("EndTime").toLocalTime(),
                    rs.getString("Text")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Lấy danh sách tất cả câu thoại
    public List<SentenceSegment> getAll() {
        List<SentenceSegment> segments = new ArrayList<>();
        String sql = "SELECT * FROM SentenceSegment";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) 
        {
        	AudioFileDAO audioFileDAO = new AudioFileDAO();
            while (rs.next()) 
            {
            	AudioFile audio = audioFileDAO.getById(rs.getInt("FileID"));
                segments.add(new SentenceSegment(
                    rs.getInt("ID"),
                    rs.getInt("STT"),
                    audio,
                    rs.getTime("StartTime").toLocalTime(),
                    rs.getTime("EndTime").toLocalTime(),
                    rs.getString("Text")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return segments;
    }
}