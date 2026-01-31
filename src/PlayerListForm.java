import javax.swing.*;

import DAO.PlayerDao;

import java.awt.*;
import java.sql.Date;
import models.PlayerTableModel;
import models.Player;

public class PlayerListForm extends JFrame {
    private final PlayerForm parent;
    private final PlayerTableModel model = new PlayerTableModel();
    private final JTable table = new JTable(model);
    private final JLabel status = new JLabel(" ");

    public PlayerListForm(PlayerForm parent) {
        super("Players");

        this.parent = parent;

        // Table settings
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if(e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = table.getSelectedRow();
                    if(row >= 0) {
                        Player p = model.getPlayerAt(row);
                        PlayerListForm.this.setVisible(false);
                        new StatsForm(PlayerListForm.this, p);
                    }
                }
            }
        });

        // Buttons
        JButton refreshBtn = new JButton("Refresh");
        JButton deletebtn = new JButton("Delete Selected");
        JButton editBtn = new JButton("Edit Selected");
        JButton backBtn = new JButton("Back");

        refreshBtn.addActionListener(e -> onRefresh());
        deletebtn.addActionListener(e -> onDelete());
        editBtn.addActionListener(e -> onEdit());
        backBtn.addActionListener(e -> onBack());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(refreshBtn);
        top.add(editBtn);
        top.add(deletebtn);
        top.add(backBtn);
        
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(status, BorderLayout.CENTER);

        setLayout(new BorderLayout(8, 8));
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        onRefresh();
        setVisible(true);
    }

    protected void onRefresh() {
        model.setData(PlayerDao.getAllPlayers());
        status.setText("Loaded " + model.getRowCount() + " players.");
    }
    private Integer getSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            status.setText("Select a player first");
            return null;
        }
        return row;
    }
    private void onDelete() {
        Integer row = getSelectedRow();
        if (row == null) return;

        Player p = model.getPlayerAt(row);

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Delete player pID= " + p.id + " (" + p.username + ")?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        if (choice != JOptionPane.YES_OPTION) return;

        boolean ok = PlayerDao.deletePlayer(p.id);
        status.setText(ok ? "Deleted pID=" + p.id : "Delete failed for pID=" + p.id);
        onRefresh();
    }
    private void onEdit() {
        Integer row = getSelectedRow();
        if (row == null) return;

        Player p = model.getPlayerAt(row);

        JTextField usernameField = new JTextField(p.username, 20);
        JTextField levelField = new JTextField(String.valueOf(p.level), 20);
        JTextField createdField = new JTextField(p.created.toString(), 20);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Level:"));
        panel.add(levelField);
        panel.add(new JLabel("Account Created (YYYY-MM-DD):"));
        panel.add(createdField);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Edit Player pID=" + p.id,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        String newUsername = usernameField.getText().trim();
        String levelText = levelField.getText().trim();
        String createdText = createdField.getText().trim();

        if (newUsername.isEmpty()) {
            status.setText("Username cannot be empty.");
            return;
        }

        int newLevel;

        try {
            newLevel = Integer.parseInt(levelText);
            if(newLevel < 0) throw new NumberFormatException("Negative level");
        } catch (NumberFormatException e) {
            status.setText("Invalid level: " + levelText);
            return;
        }

        Date newCreated;
        try {
            newCreated = Date.valueOf(createdText);
        } catch (IllegalArgumentException e) {
            status.setText("Date must be YYYY-MM-DD");
            return;
        }

        boolean ok = PlayerDao.updatePlayer(p.id, newUsername, newLevel, newCreated);
        status.setText(ok ? "Updated pID=" + p.id : "Update failed for pID=" + p.id);
        onRefresh();
    }

    private void onBack() {
        parent.setVisible(true);

        dispose();
        if (parent != null) {
            parent.toFront();
            parent.requestFocus();
        }
    }
} 

