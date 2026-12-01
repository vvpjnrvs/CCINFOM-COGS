import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameDAO {
    /**
     *game functions
     */
    public int insertGame(String game_name, String genre, String status, Date release_date, int developer_id) throws SQLException {
        String sql = "INSERT INTO Game_Record (game_name, genre, status, release_date, developer_id) VALUES " +
                "(?,?,?,CURDATE(),?);";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, game_name);
            ps.setString(2, genre);
            ps.setString(3, status);
            ps.setDate(4, release_date);
            ps.setInt(5, developer_id);
            return ps.executeUpdate();
        }
    }
    public int updateGame(String status, int game_id) throws SQLException{
        String sql = "UPDATE game_record SET status=(?) WHERE game_id=(?)";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, game_id);
            return ps.executeUpdate();
        }
    }
    public int deleteGame(int game_id) throws SQLException{
        String sql = "DELETE FROM game_record WHERE game_id=(?)";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, game_id);
            return ps.executeUpdate();
        }
    }

    /**
     * GAME LIBRARY REPORT
     */
    public List<Object[]> gameLibReport(Date release_date_start, Date release_date_end) throws SQLException{
        String sql = "SELECT gr.game_id, gr.game_name, d.developer_name, gr.genre, gr.status, gr.release_date FROM\n" +
                "game_record gr JOIN developer_record d ON\n" +
                "gr.developer_id = d.developer_id\n" +
                "WHERE gr.release_date BETWEEN (?) AND (?)\n" +
                "ORDER BY gr.release_date ASC;";

        List<Object[]> gameList = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();){
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDate(1, release_date_start);
            ps.setDate(2, release_date_end);

            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    rs.getInt("game_id");
                    rs.getString("game_name");
                    rs.getString("developer_name");
                    rs.getString("genre");
                    rs.getString("status");
                    rs.getDate("release_date");
                }
            }
            return gameList;
        }
    }
}
