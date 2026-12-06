package model.dao;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Tạo kết nối SQL Server. Thông tin kết nối đọc từ file cấu hình {@code db.properties}
 * (không đưa lên git), mặc định nằm ở thư mục chạy ứng dụng (thư mục gốc project khi chạy từ Eclipse).
 * Có thể chỉ định file khác bằng tham số JVM {@code -Ddb.config=đường/dẫn/db.properties}.
 */
public class DatabaseConnection
{
    private static final String CONFIG_PROPERTY = "db.config";
    private static final String DEFAULT_CONFIG_FILE = "db.properties";

    private static Properties config;

    static
    {
        try
        {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        }
        catch (ClassNotFoundException e)
        {
            e.printStackTrace();
        }
    }

    private static synchronized Properties loadConfig() throws SQLException
    {
        if (config != null) return config;

        Path path = Paths.get(System.getProperty(CONFIG_PROPERTY, DEFAULT_CONFIG_FILE)).toAbsolutePath();
        if (!Files.isRegularFile(path))
        {
            throw new SQLException("Không tìm thấy file cấu hình CSDL: " + path
                    + " (hãy sao chép db.properties.example thành db.properties và điền thông tin)");
        }

        Properties props = new Properties();
        try (Reader in = Files.newBufferedReader(path, StandardCharsets.UTF_8))
        {
            props.load(in);
        }
        catch (IOException e)
        {
            throw new SQLException("Không đọc được file cấu hình CSDL: " + path, e);
        }

        for (String key : new String[]{"db.url", "db.user", "db.password"})
        {
            if (props.getProperty(key) == null)
            {
                throw new SQLException("File cấu hình " + path + " thiếu khoá '" + key + "'");
            }
        }
        config = props;
        return config;
    }

    public static Connection getConnection() throws SQLException
    {
        Properties props = loadConfig();
        return DriverManager.getConnection(
                props.getProperty("db.url").trim(),
                props.getProperty("db.user").trim(),
                props.getProperty("db.password"));
    }
}
