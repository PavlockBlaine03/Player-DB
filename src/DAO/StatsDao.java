package DAO;
import java.sql.*;
import models.Stats;
import Database.DB;

public class StatsDao {
    public static Stats getStatsByPlayerId(int pID) {
        String sql = "SELECT pID, accountLvl, accountClass, accountMoney FROM Stats WHERE pID = ?";

        try (
            Connection conn = DB.connect();
            PreparedStatement stmt = conn.prepareStatement(sql);
        ) {
            stmt.setInt(1, pID);

            try (ResultSet rs = stmt.executeQuery()) {
                if(rs.next()) {
                    return new Stats(
                        rs.getInt("pID"),
                        rs.getInt("accountLvl"),
                        rs.getString("accountClass"),
                        rs.getDouble("accountMoney")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Upsert means insert if missing otherwise update
    public static boolean upsertStats(int pID, int level, String clazz, double money) {
        String upsertStats = """
                INSERT INTO Stats (pID, accountLvl, accountClass, accountMoney)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    accountLvl = VALUES(accountLvl),
                    accountClass = VALUES(accountClass),
                    accountMoney = VALUES(accountMoney)
                """;
        String updatePlayer = "UPDATE Players SET accountLvl = ? WHERE pID = ?";

        try(Connection conn = DB.connect()) {
            conn.setAutoCommit(false);

            try (
                PreparedStatement s1 = conn.prepareStatement(upsertStats);
                PreparedStatement s2 = conn.prepareStatement(updatePlayer)) {
                    s1.setInt(1, pID);
                    s1.setInt(2, level);
                    s1.setString(3, clazz);
                    s1.setDouble(4, money);
                    s1.executeUpdate();

                    s2.setInt(1, level);
                    s2.setInt(2, pID);
                    s2.executeUpdate();

                    conn.commit();
                    return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
