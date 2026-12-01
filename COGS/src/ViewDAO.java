import java.sql.*;
import java.util.*;

public class ViewDAO {

    // Runs SELECT and returns each row as a column-name
    private List<Map<String, Object>> query(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int c = 1; c <= meta.getColumnCount(); c++) {
                        Object v = rs.getObject(c);
                        if (v instanceof java.util.Date || v instanceof java.time.temporal.TemporalAccessor) {
                            v = v.toString(); // dates become "2025-02-02"
                        }
                        row.put(meta.getColumnLabel(c), v);
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    // username checker
    public Map<String, Object> login(String username) throws SQLException {
        List<Map<String, Object>> rows = query(
            "SELECT steam_id, username FROM user_record WHERE username = ?", username);
        return rows.isEmpty() ? null : rows.get(0);
    }

    //list library
    public List<Map<String, Object>> library(int steamId) throws SQLException {
        return query(
            "SELECT gr.game_id, gr.game_name, gr.genre, ul.date_added, ul.lib_status " +
            "FROM user_library ul JOIN game_record gr ON ul.game_id = gr.game_id " +
            "WHERE ul.steam_id = ? ORDER BY gr.game_name ASC", steamId);
    }

    //list transactions
    public List<Map<String, Object>> transactions(int steamId) throws SQLException {
        return query(
            "SELECT tr.receipt_no, gr.game_name, tr.purchase_date, tr.payment_method, " +
            "tr.game_price, tr.transaction_status " +
            "FROM transaction_record tr JOIN game_record gr ON tr.game_id = gr.game_id " +
            "WHERE tr.steam_id = ? ORDER BY tr.purchase_date ASC", steamId);
    }

    //list top games
    public List<Map<String, Object>> topGames() throws SQLException {
        return query(
            "SELECT gr.game_name, d.developer_name, COUNT(tr.receipt_no) AS total_sales, " +
            "SUM(tr.game_price) AS total_earnings " +
            "FROM transaction_record tr " +
            "JOIN game_record gr ON tr.game_id = gr.game_id " +
            "JOIN developer_record d ON gr.developer_id = d.developer_id " +
            "WHERE tr.transaction_status = 'Completed' " +
            "GROUP BY gr.game_id, gr.game_name, d.developer_name " +
            "ORDER BY total_sales DESC, total_earnings DESC LIMIT 10");
    }
}