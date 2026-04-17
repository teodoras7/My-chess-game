package src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class GameOverPanel extends JPanel {
    private Main mainFrame;
    private JLabel lblResult, lblPointsChange, lblTotal;
    private Image backgroundImage;

    public GameOverPanel(Main frame) {
        this.mainFrame = frame;
        try {
            backgroundImage = new ImageIcon("background.jpg").getImage();
        } catch (Exception e) {
            System.out.println("Nu s-a gasit imaginea de fundal.");
        }
        setLayout(new GridBagLayout());
        setOpaque(false);
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(50, 70, 50, 70));
        content.setBackground(new Color(255, 255, 255, 225));

        lblResult = new JLabel("Rezultat", SwingConstants.CENTER);
        lblResult.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblResult.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblPointsChange = new JLabel("Puncte meci: 0");
        lblPointsChange.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblPointsChange.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPointsChange.setForeground(new Color(60, 60, 60));

        lblTotal = new JLabel("Punctaj Total: 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotal.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnMenu = createStyledButton("Meniu Principal", new Color(76, 175, 80));
        btnMenu.addActionListener(e -> mainFrame.showMenu());

        JButton btnExit = createStyledButton("Închide Aplicația", new Color(244, 67, 54));
        btnExit.addActionListener(e -> System.exit(0));

        content.add(lblResult);
        content.add(Box.createVerticalStrut(25));
        content.add(lblPointsChange);
        content.add(lblTotal);
        content.add(Box.createVerticalStrut(35));
        content.add(btnMenu);
        content.add(Box.createVerticalStrut(15));
        content.add(btnExit);

        add(content);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(new Color(40, 44, 52));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public void updateDetails(String msg, int earned, int total) {
        lblResult.setText(msg);
        lblPointsChange.setText("Puncte acumulate: " + (earned >= 0 ? "+" : "") + earned);
        lblTotal.setText("Punctajul tău total actualizat: " + total);

        if(earned > 0) lblResult.setForeground(new Color(46, 125, 50));
        else if(earned < 0) lblResult.setForeground(new Color(211, 47, 47));
        else lblResult.setForeground(Color.DARK_GRAY);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }
}
