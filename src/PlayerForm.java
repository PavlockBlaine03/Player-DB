import javax.swing.*;

import DAO.PlayerDao;

import java.awt.*;
import java.sql.Date;

public class PlayerForm extends JFrame {
    private final JTextField usernameField = new JTextField(20);
    private final JTextField levelField = new JTextField(20);
    private final JTextField createdField = new JTextField(20);
    private final JLabel statusLabel = new JLabel(" ");
    
    public PlayerForm() {
        super("Add New Player");

        JButton addButton = new JButton("Add Player");
        JButton viewPlayersButton = new JButton("View Players");

        createdField.setText("2026-01-29");

        addButton.addActionListener(e -> onAddPlayer());
        viewPlayersButton.addActionListener(e -> {
            setVisible(false);
            new PlayerListForm(PlayerForm.this);
        }); 

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Account Level:"), gbc);
        gbc.gridx = 1;
        panel.add(levelField, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Account Created (YYYY-MM-DD)"), gbc);
        gbc.gridx = 1;
        panel.add(createdField, gbc);

        // Row 3 button
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(addButton, gbc);

        // Row 4 status
        gbc.gridy = 4;
        panel.add(statusLabel, gbc);
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(viewPlayersButton, gbc);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        
    }
    private void onAddPlayer() {
        String username = usernameField.getText().trim();
        String levelText = levelField.getText().trim();
        String createdText = createdField.getText().trim();

        // Basic validation
        if(username.isEmpty()) {
            setStatus("Username cannot be empty.");
            return;
        }

        int level;
        try {
            level = Integer.parseInt(levelText);
            if (level < 0) {
                throw new NumberFormatException();
            } 
        } catch (NumberFormatException ex) {
            setStatus("Account Level must be a non-negative integer.");
            return;
        }

        Date createdDate;
        try {
            // Must be in "YYYY-MM-DD" format
            createdDate = Date.valueOf(createdText);
        } catch (IllegalArgumentException ex) {
            setStatus("Account Created date must be in YYYY-MM-DD format.");
            return;
        }

        int newId = PlayerDao.insertPlayer(username, level, createdDate);
        if(newId != -1) {
            setStatus("Insert failed. Check console for SQL errors.");
        }

        setStatus("Player added with ID: " + newId);

        usernameField.setText("");
        levelField.setText("");
        createdField.setText("2026-01-29");
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }
}
