import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    /**
     * functions
     *user_record
     */
    public int insertUser(String username) throws SQLException {
        String sql = "INSERT INTO user_record (username) VALUES (?)";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            return ps.executeUpdate();
        }
    }
    public int updateUser(int steam_id, String username) throws SQLException{
        String sql = "UPDATE user_record SET username=(?) WHERE steam_id=(?)";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setInt(2, steam_id);
            return ps.executeUpdate();
        }
    }
    public int deleteUser(int steam_id) throws SQLException{
        String sql = "DELETE FROM user_record WHERE steam_id=(?)";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, steam_id);
            return ps.executeUpdate();
        }
    }

    /**
     * functions
     * user_library
     */

    public int addLibrary(int steam_id, int game_id, String lib_status, Date date_added)  throws SQLException{
        String sql = "INSERT INTO User_Library (steam_id, game_id, lib_status, date_added) VALUES (?,?,?, CURDATE())";

        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, steam_id);
            ps.setInt(2, game_id);
            ps.setString(3, lib_status);
            ps.setDate(4, date_added);
            return ps.executeUpdate();
        }
    }
    public int updateLibrary(String lib_status, int steam_id) throws SQLException{
        String sql = "UPDATE user_library SET lib_status=(?) WHERE steam_id=(?)";
        try (Connection conn = DBConnection.getConnection();)
        {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, lib_status);
            ps.setInt(2, steam_id);
            return ps.executeUpdate();
        }
    }

    /**
     * functions
     *user_favorites
     */
    public int addFavorites(int steam_id, int game_id, Date date_added) throws SQLException{
        String sql = "INSERT INTO user_favorites (steam_id, game_id, date_added) VALUES (?,?,CURDATE())";
        try (Connection conn = DBConnection.getConnection();)
            {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, steam_id);
            ps.setInt(2, game_id);
            ps.setDate(3, date_added);
            return ps.executeUpdate();
            }
    }
    public int updateFavorites(int steam_id, int game_id, Date date_added) throws SQLException{
        String sql = "UPDATE user_favorites SET date_added=(?) WHERE steam_id=(?) AND game_id=(?)";
        try (Connection conn = DBConnection.getConnection();)
            {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDate(1, date_added);
            ps.setInt(2, steam_id);
            ps.setInt(3, game_id);
            return ps.executeUpdate();
            }
    }
    public int deleteFavorites(int steam_id, int game_id) throws SQLException{
        String sql = "DELETE FROM user_favorites WHERE steam_id=(?) and game_id=(?)";
        try (Connection conn = DBConnection.getConnection();)
            {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, steam_id);
            ps.setInt(2, game_id);
            return ps.executeUpdate();
            }
    }

    /**
     * functions
     * user_wishlist
     */

    public int addWishlist(int steam_id, int game_id, int priority, Date date_added) throws SQLException{
        String sql = "INSERT INTO User_Wishlist (steam_id, game_id, priority, date_added) VALUES (?,?,?, CURDATE())";
        try (Connection conn = DBConnection.getConnection();)
            {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, steam_id);
            ps.setInt(2, game_id);
            ps.setInt(3, priority);
            ps.setDate(4, date_added);
            return ps.executeUpdate();
            }
    }
    public int updateWishlist(int steam_id, int game_id, int priority) throws SQLException{
        String sql = "UPDATE user_wishlist SET priority = (?) WHERE steam_id=(?) AND game_id=(?)";
        try (Connection conn = DBConnection.getConnection();)
            {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, priority);
            ps.setInt(2, steam_id);
            ps.setInt(3, game_id);
            return ps.executeUpdate();
            }
    }
    public int deleteWishlist(int steam_id, int game_id) throws SQLException{
        String sql = "DELETE FROM user_wishlist WHERE steam_id=(?) AND game_id=(?)";
        try (Connection conn = DBConnection.getConnection();)
            {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, steam_id);
            ps.setInt(2, game_id);
            return ps.executeUpdate();
            }
    }

    /**
     * CUSTOMER OWNERSHIP REPORT
     */
        public List<Object[]> coReport(Date release_date_start, Date release_date_end, String username) throws SQLException{
        String sql = "SELECT ur.steam_id, ur.username, ul.lib_status, gr.game_name, tr.purchase_date FROM\n" +
                "user_record ur JOIN user_library ul ON\n" +
                "ur.steam_id = ul.steam_id JOIN\n" +
                "transaction_record tr ON\n" +
                "ur.steam_id = tr.steam_id JOIN\n" +
                "game_record gr ON\n" +
                "tr.game_id = gr.game_id\n" +
                "WHERE tr.purchase_date BETWEEN (?) AND (?) AND\n" +
                "ur.username = (?);\n";

        List<Object[]> coList = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();){
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDate(1, release_date_start);
            ps.setDate(2, release_date_end);
            ps.setString(3, username);

            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    rs.getInt("steam_id");
                    rs.getString("username");
                    rs.getString("lib_status");
                    rs.getString("game_name");
                    rs.getDate("purchase_date");
                }
            }
            return coList;
        }
    }
}
