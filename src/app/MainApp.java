package app;

import javax.swing.*;

import UI.AudioMergerUI;
import UI.FileUploadUI;

import java.awt.*;
import java.awt.event.*;

public class MainApp extends JFrame {
    public MainApp() {
        setTitle("MP3 Editor");
        setSize(900, 180);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Chọn chức năng muốn thực hiện", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.PLAIN, 24));
        titleLabel.setForeground(Color.BLUE);
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        centerPanel.add(createButtonPanel("Trích Xuất File MP3", e -> {
            new FileUploadUI().setVisible(true);
            dispose();
        }));

        centerPanel.add(createButtonPanel("Ghép File MP3", e -> {
            new AudioMergerUI().setVisible(true);
            dispose();
        }));
        
        add(centerPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createButtonPanel(String text, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Serif", Font.PLAIN, 18));
        button.setForeground(Color.RED);
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
//        panel.setPreferredSize(new Dimension(600, 200));
        panel.add(button);
        button.addActionListener(action);
        return panel;
    }

    public static void main(String[] args) {
        new MainApp();
    }
}