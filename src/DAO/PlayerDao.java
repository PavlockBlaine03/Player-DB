package DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import Database.DB;
import models.Player;

public class PlayerDao {
    public static int insertPlayer(String user_name, int level, Date acc_created) {
        String sql = "INSERT INTO Players (playerUserName, accountLvl, accountCreated) VALUES (?, ?, ?)";

        try (
            Connection conn = DB.connect();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            stmt.setString(1, user_name);
            stmt.setInt(2, level);
            stmt.setDate(3, acc_created);

            int rows = stmt.executeUpdate();

            if (rows == 0) return -1;

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            return -1;

        } catch (SQLException e) { 
            e.printStackTrace();
            return -1;
        }
    }
    public static List<Player> getAllPlayers() {
        String sql = "SELECT pID, playerUserName, accountLvl, accountCreated FROM Players ORDER BY pID";
        List<Player> players = new ArrayList<>();

        try (
            Connection conn = DB.connect();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
        ) {
            while (rs.next()) {
                players.add(new Player(
                rs.getInt("pID"), 
                rs.getString("playerUserName"),
                rs.getInt("accountLvl"), 
                rs.getDate("accountCreated")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }
    public static boolean deletePlayer(int id) {
        String sql = "DELETE FROM Players WHERE pID = ?";

        try (
            Connection conn = DB.connect();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            if(id <= 0) {
                throw new IllegalArgumentException("Invalid player ID: " + id);
            }

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public static boolean updatePlayer(int id, String username, int level, Date created) {
        String sql = "UPDATE Players SET playerUsername = ?, accountLvl = ?, accountCreated = ? WHERE pID = ?";

        try (
            Connection conn = DB.connect();
            PreparedStatement stmt = conn.prepareStatement(sql)) 
            {
                stmt.setString(1, username);
                stmt.setInt(2, level);
                stmt.setDate(3, created);
                stmt.setInt(4, id);

                return stmt.executeUpdate() > 0;
            } catch (SQLException e ) {
                e.printStackTrace();
                return false;
            }
    }
}
