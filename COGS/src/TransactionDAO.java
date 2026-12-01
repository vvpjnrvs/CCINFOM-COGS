import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public int insertTr(Date purchase_date, String payment_method, BigDecimal game_price,
                        String transaction_status, int steam_id, int game_id) throws SQLException {
        String sql = "INSERT INTO transaction_record" +
                "(purchase_date, payment_method,game_price, transaction_status, steam_id, game_id) " +
                "VALUES (CURDATE(), ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDate(1, purchase_date);
            ps.setString(2, payment_method);
            ps.setBigDecimal(3, game_price);
            ps.setString(4, transaction_status);
            ps.setInt(5, steam_id);
            ps.setInt(6, game_id);
            return ps.executeUpdate();
        }
    }
    public int updateTr(String payment_method, String transaction_status, int receipt_no) throws SQLException{
        String sql = "UPDATE transaction_record SET payment_method=(?), transaction_status=(?)" +
                "WHERE receipt_no=(?)";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, payment_method);
            ps.setString(2, transaction_status);
            ps.setInt(3, receipt_no);
            return ps.executeUpdate();
        }
    }
    public int deleteTr(int receipt_no) throws SQLException{
        String sql = "DELETE FROM transaction_record WHERE receipt_no=(?) AND transaction_status='Cancelled'";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, receipt_no);
            return ps.executeUpdate();
        }
    }
    public List<Object[]> trReport(String devName, String trStatus) throws SQLException {
        String sql = "SELECT game_id, developer_id, game_name, genre, total_purchases, total_earnings\n" +
                "FROM(\n" +
                "SELECT gr.game_id, d.developer_id, gr.game_name, gr.genre, COUNT(tr.receipt_no) AS total_purchases,\n" +
                "sum(tr.game_price) AS total_earnings, 0 AS sort_order FROM\n" +
                "transaction_record tr JOIN game_record gr ON\n" +
                "tr.game_id = gr.game_id JOIN\n" +
                "developer_record d ON\n" +
                "gr.developer_id = d.developer_id\n" +
                "WHERE d.developer_name = (?) AND\n" +
                "tr.transaction_status = (?)\n" +
                "GROUP BY gr.game_id, d.developer_id, gr.game_name, gr.genre\n" +
                "\n" +
                "UNION ALL\n" +
                "\n" +
                "SELECT NULL AS game_id, NULL AS developer_id, NULL AS game_name,\n" +
                "'Totals' AS genre, COUNT(tr.receipt_no) AS total_purchases, SUM(tr.game_price) AS total_earnings, 1 AS sort_order FROM\n" +
                "transaction_record tr JOIN game_record gr ON\n" +
                "tr.game_id = gr.game_id JOIN\n" +
                "developer_record d ON\n" +
                "gr.developer_id = d.developer_id\n" +
                "WHERE d.developer_name = (?) AND\n" +
                "tr.transaction_status = (?)\n" +
                ") AS transactions_result\n" +
                "ORDER BY sort_order, total_purchases";

        List<Object[]> devList = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, devName);
            ps.setString(2, trStatus);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rs.getInt("game_id");
                    rs.getInt("developer_id");
                    rs.getString("game_name");
                    rs.getString("genre");
                    rs.getInt("total_purchases");
                    rs.getBigDecimal("total_earnings");
                }
            }
            return devList;
        }
    }
}
