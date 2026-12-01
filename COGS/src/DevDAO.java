import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DevDAO {
    public int insertDev(String developer_name) throws SQLException {
        String sql = "INSERT INTO developer_record (developer_name) VALUES (?)";

        try (Connection conn = DBConnection.getConnection();) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, developer_name);
            return ps.executeUpdate();
        }
    }

    public int updateDev(int developer_id, String developer_name) throws SQLException {
        String sql = "UPDATE developer_record SET developer_name=(?) WHERE developer_id=(?)";

        try (Connection conn = DBConnection.getConnection();) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, developer_name);
            ps.setInt(2, developer_id);
            return ps.executeUpdate();
        }
    }

    public int deleteDev(int developer_id) throws SQLException {
        String sql = "DELETE FROM developer_record WHERE developer_id=(?)";

        try (Connection conn = DBConnection.getConnection();) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, developer_id);
            return ps.executeUpdate();
        }
    }

    /**
     * GAME DEVELOPER REPORT
     */
    public List<Object[]> devReport(String devName) throws SQLException {
        String sql = "SELECT developer_id, developer_name, game_name, published_count\n" +
                "FROM(\n" +
                "SELECT d.developer_id, d.developer_name, gr.game_name, NULL AS published_count, 0 AS sort_order FROM\n" +
                "developer_record d JOIN game_record gr ON\n" +
                "d.developer_id = gr.developer_id\n" +
                "WHERE d.developer_name = 'Valve'\n" +
                "UNION ALL\n" +
                "SELECT NULL AS developer_id, NULL as developer_name, 'Published Count' AS game_name,\n" +
                "COUNT(*) as published_count, 1 AS sort_order FROM\n" +
                "developer_record d JOIN game_record gr ON\n" +
                "d.developer_id = gr.developer_id\n" +
                "WHERE d.developer_name = 'Valve'\n" +
                ") AS dev_result\n" +
                "ORDER BY sort_order, game_name;";

        List<Object[]> devList = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, devName);
            ps.setString(2, devName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rs.getInt("developer_id");
                    rs.getString("developer_name");
                    rs.getString("game_name");
                    rs.getInt("published_count");
                }
            }
            return devList;
        }
    }
}
