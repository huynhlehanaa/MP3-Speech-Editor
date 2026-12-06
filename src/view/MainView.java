package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class MainView extends JFrame {
    private final JButton btnExtract;
    private final JButton btnMerge;

    public MainView() {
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

        btnExtract = createButton("Trích Xuất File MP3");
        btnMerge = createButton("Ghép File MP3");
        centerPanel.add(wrap(btnExtract));
        centerPanel.add(wrap(btnMerge));

        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Serif", Font.PLAIN, 18));
        button.setForeground(Color.RED);
        return button;
    }

    private JPanel wrap(JButton button) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.add(button);
        return panel;
    }

    public void addExtractListener(ActionListener listener) {
        btnExtract.addActionListener(listener);
    }

    public void addMergeListener(ActionListener listener) {
        btnMerge.addActionListener(listener);
    }
}
