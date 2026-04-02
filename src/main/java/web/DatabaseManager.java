package web;


import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class DatabaseManager {
    private static final String URL = Constants.DB_ADDRESS;
    private static final String USER = Constants.DB_USER;
    private static final String PASSWORD = Constants.DB_PASSWORD;

    // Сохраняем текст в базе данных
    public void saveDocument(String fileName, String content, String neyroText, String filePath) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO public.files (file_name, file_text, file_content, file_path) VALUES (?,?,?,?)");
            stmt.setString(1, fileName);
            stmt.setString(2, content);
            stmt.setString(3, neyroText);
            stmt.setString(4, filePath);
            stmt.executeUpdate();
        }
    }
    public Boolean getFileName(String fileName) {
        String sql = "SELECT 1 FROM files WHERE file_name = ? LIMIT 1"; // Запрос для поиска файла

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, fileName);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next(); // Если файл найден, возвращаем true
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Извлекаем весь текст из базы данных
    public String getAllContent() throws SQLException {
        StringBuilder result = new StringBuilder();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT file_text FROM files")) {

            while (rs.next()) {
                result.append(rs.getString("file_text")).append("\n");
            }
        }
        System.out.println(result.length());
        return result.toString();
    }
    public String getFileContent(String fileName) throws SQLException {
        StringBuilder result = new StringBuilder();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT file_content FROM public.files where file_name like  fileName ")) {

            while (rs.next()) {
                result.append(rs.getString("file_content")).append("\n");
            }
        }
        System.out.println(result.length());
        return result.toString();
    }
    public Map<String, String> getFileNameToTextMap() throws SQLException {
        Map<String, String> result = new HashMap<>();

        String query = "SELECT file_name, file_content FROM files";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String fileName = rs.getString("file_name");
                String fileText = rs.getString("file_content");
                result.put(fileName, fileText);
            }
        }

        return result;
    }


}