package src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class MenuPanel extends JPanel {
    private Main mainFrame;

    private JLabel welcomeLabel;
    private JLabel statsLabel;
    private Image backgroundImage;
    private JLabel errorLabel;

    public MenuPanel(Main frame) {
        this.mainFrame = frame;
        try {
            backgroundImage = new ImageIcon("background.jpg").getImage();
        } catch (Exception e) {
            System.out.println("Nu s-a gasit imaginea de fundal.");
        }

        setLayout(new GridBagLayout());
        setOpaque(false);

        JPanel menuBox = new JPanel(new GridLayout(0, 1, 15, 15));
        menuBox.setBackground(new Color(255, 255, 255, 220));
        menuBox.setBorder(new EmptyBorder(40, 50, 40, 50));

        menuBox.setPreferredSize(new Dimension(550, 420));

        welcomeLabel = new JLabel("Bine ai venit!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(new Color(75, 0, 130)); // Mov Indigo
        menuBox.add(welcomeLabel);

        statsLabel = new JLabel("Se încarcă...", SwingConstants.CENTER);
        statsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statsLabel.setForeground(new Color(80, 80, 80));
        menuBox.add(statsLabel);

        errorLabel = new JLabel(" ", SwingConstants.CENTER); // Spațiu gol inițial
        errorLabel.setForeground(new Color(255, 82, 82)); // Roșu deschis/vizibil
        errorLabel.setFont(new Font("Arial", Font.BOLD, 12));
        menuBox.add(errorLabel);

        menuBox.add(new JLabel(""));

        JButton btnNewGame = new JButton("Joc Nou");
        styleButton(btnNewGame, new Color(76, 175, 80));

        JButton btnResume = new JButton("Continuă Joc");
        styleButton(btnResume, new Color(255, 152, 0));

        JButton btnLogout = new JButton("Delogare");
        styleButton(btnLogout, new Color(244, 67, 54));

        btnNewGame.addActionListener(e -> {
            Color colorLight = new Color(255, 206, 158);
            Color colorDark  = new Color(209, 140, 79);

            JButton btnCustomWhite = new JButton("ALB");
            JButton btnCustomBlack = new JButton("NEGRU");

            styleCustomButton(btnCustomWhite, colorLight, Color.WHITE);
            styleCustomButton(btnCustomBlack, colorDark, Color.BLACK);

            btnCustomWhite.addActionListener(ev -> {
                Window w = SwingUtilities.getWindowAncestor(btnCustomWhite);
                if (w != null) w.dispose();
                mainFrame.startNewGame("WHITE");
            });

            btnCustomBlack.addActionListener(ev -> {
                Window w = SwingUtilities.getWindowAncestor(btnCustomBlack);
                if (w != null) w.dispose();
                mainFrame.startNewGame("BLACK");
            });

            Object[] options = {btnCustomBlack, btnCustomWhite};

            JOptionPane.showOptionDialog(
                    this,
                    "Alege ce culoare vrei sa fii:",
                    "Joc Nou",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[1]
            );
        });

        btnResume.addActionListener(e -> {
            errorLabel.setText(" ");

            User u = mainFrame.getUserCurent();
            List<Integer> ids = u.getGame();

            if (ids.isEmpty()) {
                errorLabel.setText("Nu ai niciun joc început!");
                return;
            }

            Object[] choices = ids.toArray();
            Object selectedValue = JOptionPane.showInputDialog(this,
                    "Alege ID-ul jocului pe care vrei să îl continui:",
                    "Selectează Joc",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    choices,
                    choices[0]);

            if (selectedValue != null) {
                int id = (Integer) selectedValue;
                if (mainFrame.getJocuri().containsKey(id)) {
                    Game game = mainFrame.getJocuri().get(id);
                    mainFrame.startGame(game);
                } else {
                    errorLabel.setText("Eroare: Jocul nu mai există.");
                }
            }
        });

        btnLogout.addActionListener(e -> mainFrame.showCard("LOGIN"));

        menuBox.add(btnNewGame);
        menuBox.add(btnResume);
        menuBox.add(btnLogout);

        add(menuBox);
    }

    public void updateUserInfo() {
        User u = mainFrame.getUserCurent();
        if (u != null) {
            List<Integer> ids = u.getGame();
            int nrJocuri = ids.size();
            welcomeLabel.setText((nrJocuri == 0 ? "Bine ai venit, " : "Bine ai revenit, ") + u.getEmail() + "!");
            String statusText = "Puncte: " + u.getPoints() + " | Jocuri active: " + nrJocuri;
            statsLabel.setText(statusText);
        }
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
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void styleCustomButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setHorizontalAlignment(SwingConstants.CENTER);
    }
}
