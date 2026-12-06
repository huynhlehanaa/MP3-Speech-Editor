package model.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.MergedFileSegment;
import model.AudioFile;
import model.MergedFile;

public class MergedFileSegmentDAO 
{
    private Connection conn;

    public MergedFileSegmentDAO() 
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

    // Thêm một đoạn vào file ghép
    public void insert(MergedFileSegment segment) 
    {
        String sql = "INSERT INTO MergedFileSegment (MergedFileID, FileID, SegmentOrder, StartTimeOverride, EndTimeOverride) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, segment.getMergedFile().getMergedFileID());
            stmt.setInt(2, segment.getAudioFile().getFileID());
            stmt.setInt(3, segment.getSegmentOrder());
            stmt.setTime(4, Time.valueOf(segment.getStartTimeOverride()));
            stmt.setTime(5, Time.valueOf(segment.getEndTimeOverride()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Xóa một đoạn theo ID
    public void delete(int segmentID) 
    {
        String sql = "DELETE FROM MergedFileSegment WHERE ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, segmentID);
            stmt.executeUpdate();
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
    }

    // Cập nhật thông tin đoạn ghép
    public void update(MergedFileSegment segment) 
    {
        String sql = "UPDATE MergedFileSegment SET MergedFileID = ?, FileID = ?, SegmentOrder = ?, StartTimeOverride = ?, EndTimeOverride = ? WHERE ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, segment.getMergedFile().getMergedFileID());
            stmt.setInt(2, segment.getAudioFile().getFileID());
            stmt.setInt(3, segment.getSegmentOrder());
            stmt.setTime(4, Time.valueOf(segment.getStartTimeOverride()));
            stmt.setTime(5, Time.valueOf(segment.getEndTimeOverride()));
            stmt.setInt(6, segment.getId());
            stmt.executeUpdate();
        } catch (SQLException e) 
        {
            e.printStackTrace();
        }
    }

    // Truy vấn một đoạn theo ID
    public MergedFileSegment getById(int id) 
    {
        String sql = "SELECT * FROM MergedFileSegment WHERE ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                MergedFileDAO mergedFileDAO = new MergedFileDAO();
                AudioFileDAO audioFileDAO = new AudioFileDAO();
                
                MergedFile mergedFile = mergedFileDAO.getById(rs.getInt("MergedFileID"));
                AudioFile audio = audioFileDAO.getById(rs.getInt("FileID"));
                return new MergedFileSegment(
                    rs.getInt("ID"),
                    mergedFile,
                    audio,
                    rs.getInt("SegmentOrder"),
                    rs.getTime("StartTimeOverride").toLocalTime(),
                    rs.getTime("EndTimeOverride").toLocalTime()
                );
            }
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
        return null;
    }

    // Lấy danh sách các đoạn thuộc một file ghép
    public List<MergedFileSegment> getAllByMergedFile(int mergedFileID) 
    {
        List<MergedFileSegment> segments = new ArrayList<>();
        String sql = "SELECT * FROM MergedFileSegment WHERE MergedFileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, mergedFileID);
            ResultSet rs = stmt.executeQuery();
            
            MergedFileDAO mergedFileDAO = new MergedFileDAO();
            AudioFileDAO audioFileDAO = new AudioFileDAO();
            MergedFile mergedFile = mergedFileDAO.getById(mergedFileID);
            
            while (rs.next()) 
            {
            	AudioFile audio = audioFileDAO.getById(rs.getInt("FileID"));

                segments.add(new MergedFileSegment(
                    rs.getInt("ID"),
                    mergedFile,
                    audio,
                    rs.getInt("SegmentOrder"),
                    rs.getTime("StartTimeOverride").toLocalTime(),
                    rs.getTime("EndTimeOverride").toLocalTime()
                ));
            }
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
        return segments;
    }
}