import javax.swing.*;
import java.awt.*;

import DAO.StatsDao;
import models.*;

public class StatsForm extends JFrame {
    private final PlayerListForm parent;
    private final Player player;

    private final JTextField levelField = new JTextField(20);
    private final JTextField classField = new JTextField(20);
    private final JTextField moneyField = new JTextField(20);
    private final JLabel status = new JLabel(" ");

    public StatsForm(PlayerListForm parent, Player player) {
        super("Stats for " + player.username + " (pID=" + player.id + ")");
        this.parent = parent;
        this.player = player;

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if(parent != null) parent.onRefresh();
            }

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if(parent != null) parent.onRefresh();
            }
        });

        JButton saveBtn = new JButton("Save");
        JButton backBtn = new JButton("Back");

        saveBtn.addActionListener(e -> onSave());
        backBtn.addActionListener(e -> onBack());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Account Level:"));
        form.add(levelField);
        form.add(new JLabel("Account Class:"));
        form.add(classField);
        form.add(new JLabel("Account Money:"));
        form.add(moneyField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(saveBtn);
        buttons.add(backBtn);

        setLayout(new BorderLayout(10, 10));
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        add(status, BorderLayout.NORTH);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        loadStats();
        setVisible(true);
    }

    private void loadStats() {
        Stats s = StatsDao.getStatsByPlayerId(player.id);
        if (s == null) {
            // default values if none exist
            levelField.setText(String.valueOf(player.level));
            classField.setText("Warrior");
            moneyField.setText("0");
            status.setText("No stats found. Enter values and save.");
        } else {
            levelField.setText(String.valueOf(s.level));
            classField.setText(s.clazz);
            moneyField.setText(String.valueOf(s.money));
            status.setText("Stats loaded");
        }
    }

    private void onSave() {
        int lvl;
        double money;

        try {
            lvl = Integer.parseInt(levelField.getText().trim());
            if (lvl < 0) throw new NumberFormatException("Level must be non-negative.");
        } catch (NumberFormatException e) {
            status.setText("Invalid level: " + e.getMessage());
            return;
        }

        String clazz = classField.getText().trim();
        if (clazz.isEmpty()) {
            status.setText("Class cannot be empty.");
            return;
        }

        try {
            money = Double.parseDouble(moneyField.getText().trim());
            if (money < 0) throw new NumberFormatException("Money must be non-negative.");
        } catch (NumberFormatException e) {
            status.setText("Invalid money: " + e.getMessage());
            return;
        }

        
        boolean ok = StatsDao.upsertStats(player.id, lvl, clazz, money);
        status.setText(ok ? "Stats saved successfully." : "Failed to save stats.");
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
