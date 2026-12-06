package model.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.MergedFile;

public class MergedFileDAO {
    private Connection conn;

    public MergedFileDAO() {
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

    // Thêm file mới đã ghép vào DB
    public int insert(MergedFile mergedFile) 
    {
    	int generatedId = -1;
        String sql = "INSERT INTO MergedFile (FileName, FilePath, Duration, CreateAt) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) 
        {
            stmt.setString(1, mergedFile.getFileName());
            stmt.setString(2, mergedFile.getFilePath());
            stmt.setTime(3, mergedFile.getDuration() != null ? Time.valueOf(mergedFile.getDuration()) : null);
            stmt.setTimestamp(4, mergedFile.getCreateAt() != null ? Timestamp.valueOf(mergedFile.getCreateAt()) : null);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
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

    // Xóa file ghép theo ID
    public void delete(int mergedFileID) 
    {
        String sql = "DELETE FROM MergedFile WHERE MergedFileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, mergedFileID);
            stmt.executeUpdate();
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
    }

    // Cập nhật thông tin file ghép
    public void update(MergedFile mergedFile) 
    {
        String sql = "UPDATE MergedFile SET FileName = ?, FilePath = ?, Duration = ?, CreateAt = ? WHERE MergedFileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setString(1, mergedFile.getFileName());
            stmt.setString(2, mergedFile.getFilePath());
            stmt.setTime(3, mergedFile.getDuration() != null ? Time.valueOf(mergedFile.getDuration()) : null);
            stmt.setTimestamp(4, mergedFile.getCreateAt() != null ? Timestamp.valueOf(mergedFile.getCreateAt()) : null);
            stmt.setInt(5, mergedFile.getMergedFileID());
            stmt.executeUpdate();
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
    }

    // Truy vấn file ghép theo ID
    public MergedFile getById(int mergedFileID) 
    {
        String sql = "SELECT * FROM MergedFile WHERE MergedFileID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, mergedFileID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) 
            {
                return new MergedFile(
                    rs.getInt("MergedFileID"),
                    rs.getString("FileName"),
                    rs.getString("FilePath"),
                    rs.getTime("Duration") != null ? rs.getTime("Duration").toLocalTime() : null,
                    rs.getTimestamp("CreateAt") != null ? rs.getTimestamp("CreateAt").toLocalDateTime() : null
                );
            }
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
        return null;
    }

    // Lấy danh sách tất cả file ghép
    public List<MergedFile> getAll() 
    {
        List<MergedFile> mergedFiles = new ArrayList<>();
        String sql = "SELECT * FROM MergedFile";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) 
        {
            while (rs.next()) {
                mergedFiles.add(new MergedFile(
                    rs.getInt("MergedFileID"),
                    rs.getString("FileName"),
                    rs.getString("FilePath"),
                    rs.getTime("Duration") != null ? rs.getTime("Duration").toLocalTime() : null,
                    rs.getTimestamp("CreateAt") != null ? rs.getTimestamp("CreateAt").toLocalDateTime() : null
                ));
            }
        } catch (SQLException e) 
        {
            e.printStackTrace();
        }
        return mergedFiles;
    }
}