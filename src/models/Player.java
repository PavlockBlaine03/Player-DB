package models;
import java.sql.Date;

public class Player {
    public int id;
    public String username;
    public int level;
    public Date created;

    public Player(int id, String username, int level, Date created) {
        this.id = id;
        this.username = username;
        this.level = level;
        this.created = created;
    }
}
