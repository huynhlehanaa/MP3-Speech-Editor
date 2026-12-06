package model.dao;

import java.sql.*;
import model.Language;

public class LanguageDAO 
{
    private Connection conn;

    public LanguageDAO() 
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

    public Language getById(int languageID) {
        String sql = "SELECT * FROM Language WHERE LanguageID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) 
        {
            stmt.setInt(1, languageID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) 
            {
                return new Language(rs.getInt("LanguageID"), rs.getString("Code"), rs.getString("LanguageName"));
            }
        } 
        catch (SQLException e) 
        {
            e.printStackTrace();
        }
        return null;
    }
}