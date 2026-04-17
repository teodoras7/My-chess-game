package src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginPanel extends JPanel {
    private Main mainFrame;

    private JTextField emailField;
    private JPasswordField passField;
    private JLabel messageLabel;
    private Image backgroundImage;

    public LoginPanel(Main frame) {
        this.mainFrame = frame;
        try {
            backgroundImage = new ImageIcon("background.jpg").getImage();
        } catch (Exception e) {
            System.out.println("Nu s-a gasit imaginea de fundal.");
        }

        setLayout(new GridBagLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        formPanel.setBackground(new Color(255, 255, 255, 220));
        formPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel titleLabel = new JLabel("Chess Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(75, 0, 130));
        formPanel.add(titleLabel);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(messageLabel);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(emailLabel);

        emailField = new JTextField(20);
        formPanel.add(emailField);

        JLabel passLabel = new JLabel("Parola:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(passLabel);

        passField = new JPasswordField(20);
        formPanel.add(passField);

        formPanel.add(new JLabel(""));

        JButton loginBtn = new JButton("Autentificare");
        styleButton(loginBtn, new Color(76, 175, 80));

        JButton registerBtn = new JButton("Creează Cont Nou");
        styleButton(registerBtn, new Color(33, 150, 243));

        loginBtn.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passField.getPassword());

            messageLabel.setText("Se verifică...");
            messageLabel.setForeground(Color.BLUE);

            if (mainFrame.login(email, pass)) {
                messageLabel.setText("");
                emailField.setText("");
                passField.setText("");
                mainFrame.showMenu();
            } else {
                messageLabel.setText("Email sau parolă greșită!");
                messageLabel.setForeground(Color.RED);
            }
        });

        registerBtn.addActionListener(e -> {
            String email = emailField.getText();
            String pass = new String(passField.getPassword());

            if (email.isEmpty() || pass.isEmpty()) {
                messageLabel.setText("Completează ambele câmpuri!");
                messageLabel.setForeground(Color.RED);
                return;
            }

            if (mainFrame.register(email, pass)) {
                messageLabel.setText("Cont creat cu succes!");
                messageLabel.setForeground(new Color(0, 150, 0));

                Timer t = new Timer(1000, evt -> mainFrame.showMenu());
                t.setRepeats(false);
                t.start();
            } else {
                messageLabel.setText("Acest email există deja!");
                messageLabel.setForeground(Color.RED);
            }
        });

        formPanel.add(loginBtn);
        formPanel.add(registerBtn);
        add(formPanel);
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

    private void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setOpaque(true);
    }
}
