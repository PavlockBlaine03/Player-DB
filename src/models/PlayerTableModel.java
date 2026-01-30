package models;

import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.util.ArrayList;

public class PlayerTableModel extends AbstractTableModel {
    private final String[] columns = {"Player ID", "Username", "Level", "Account Created"};
    private List<Player> data = new ArrayList<>();

    public void setData(List<Player> players) {
        this.data = players;
        fireTableDataChanged();
    }

    public Player getPlayerAt(int row) {
        return data.get(row);
    }

    @Override public int getRowCount() { return data.size();  }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int col) { return columns[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        Player p = data.get(row);
        return switch (col) {
            case 0 -> p.id;
            case 1 -> p.username;
            case 2 -> p.level;
            case 3 -> p.created;
            default -> "";
        };
    }
}
