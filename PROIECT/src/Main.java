package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main extends JFrame {
    private List<User> listaUseri;
    private Map<Integer, Game> jocuri;
    private User userCurent;

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private LoginPanel loginPanel;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;
    private GameOverPanel gameOverPanel;

    public Main() {
        setTitle("Chess - Varianta mea");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        listaUseri = new ArrayList<>();
        jocuri = new HashMap<>();
        read();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);


        loginPanel = new LoginPanel(this);
        menuPanel = new MenuPanel(this);
        gamePanel = new GamePanel(this);
        gameOverPanel = new GameOverPanel(this);

        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(gamePanel, "GAME");
        mainPanel.add(gameOverPanel, "GAMEOVER");

        add(mainPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                write();
            }
        });

        showCard("LOGIN");

        gameOverPanel = new GameOverPanel(this);
        mainPanel.add(gameOverPanel, "GAMEOVER");
    }

    public void showCard(String cardName) {
        if ("MENU".equals(cardName)) {
            menuPanel.updateUserInfo();
        }
        cardLayout.show(mainPanel, cardName);
    }

    public void showMenu() {
        showCard("MENU");
    }

    public void startGame(Game game) {
        if (game.getHistory().isEmpty()) {
            game.start();
        } else {
            game.resume();
        }
        gamePanel.setGame(game);
        showCard("GAME");
    }

    public boolean login(String email, String password) {
        for (User u : listaUseri) {
            if (u.getEmail().equals(email.trim()) && u.getPassword().equals(password.trim())) {
                this.userCurent = u;
                return true;
            }
        }
        return false;
    }

    public boolean register(String email, String password) {
        for (User u : listaUseri){
            if (u.getEmail().equals(email)){
                return false;
            }
        }
        User nou = new User(email, password);
        this.listaUseri.add(nou);
        this.userCurent = nou;
        return true;
    }

    public void startNewGame(String chosenColor) {
        int id = jocuri.keySet().stream().max(Integer::compare).orElse(0) + 1;
        Player p1, p2;
        if (chosenColor.equals("WHITE")) {
            p1 = new Player(userCurent.getEmail(), Colors.WHITE);
            p2 = new Player("computer", Colors.BLACK);
        } else {
            p1 = new Player("Eu", Colors.BLACK);
            p2 = new Player("computer", Colors.WHITE);
        }

        Game joc = new Game(id, p1, p2);
        jocuri.put(id, joc);
        userCurent.addGame(joc);

        startGame(joc);
    }
    public void read() {
        try {
            this.listaUseri = JsonReaderUtil.readAccounts(Paths.get("input", "accounts.json"));
            this.jocuri = JsonReaderUtil.readGamesAsMap(Paths.get("input", "games.json"));

            for (User u : listaUseri){
                for (Integer id : u.getGame()){
                    Game joc = this.jocuri.get(id);
                    if (joc != null) {
                        u.addGame(joc);
                        if (joc.getPlayer1() == null){
                            Player p1 = new Player(u.getEmail(), Colors.WHITE);
                            Player p2 = new Player("computer", Colors.BLACK);
                            joc.setPlayers(p1, p2);
                        }
                    }
                }
            }
            System.out.println("Date încarcate...");
        } catch (Exception e){
            System.out.println("Nu s-au putut citi datele.");
            if(listaUseri == null) listaUseri = new ArrayList<>();
        }
    }

    public void write(){
        try (BufferedWriter writer=new BufferedWriter(new FileWriter("input/accounts.json"))){
            writer.write("[\n");
            for (int i=0; i<listaUseri.size(); i++){
                User u=listaUseri.get(i);
                writer.write("  {\n");
                writer.write("    \"email\": \""+u.getEmail()+"\",\n");
                writer.write("    \"password\": \""+u.getPassword()+"\",\n");
                writer.write("    \"points\": "+u.getPoints()+",\n");
                writer.write("    \"games\": "+u.getGame().toString()+"\n");
                writer.write("  }");
                if (i<listaUseri.size()-1) writer.write(",");
                writer.write("\n");
            }
            writer.write("]");
            System.out.println("Userii au fost salvati");
        } catch (IOException e) {
            System.out.println("Eroare la salvare:"+e.getMessage());
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("input/games.json"))){
            writer.write("[\n");
            List<Integer> ids=new ArrayList<>(jocuri.keySet());
            for (int i=0; i<ids.size(); i++){
                Game g=jocuri.get(ids.get(i));
                writer.write("  {\n");
                writer.write("    \"id\": " + g.getId() + ",\n");
                writer.write("    \"players\": [\n");
                writer.write("      { \"email\": \"user\", \"color\": \"" + g.getPlayer1().getCuloare() + "\" },\n");
                writer.write("      { \"email\": \"computer\", \"color\": \"" + g.getPlayer2().getCuloare() + "\" }\n");
                writer.write("    ],\n");
                String culoare;
                if (g.getHistory().size() % 2 == 0) {
                    culoare= "WHITE";
                } else {
                    culoare="BLACK";
                }
                writer.write("    \"currentPlayerColor\": \"" + culoare + "\",\n");
                writer.write("    \"board\": [\n");
                List<ChessPair<Position, Piece>> listaPiese = new ArrayList<>(g.getBoard().getPiese());
                for (int j=0; j<listaPiese.size(); j++) {
                    Piece p=listaPiese.get(j).getV();
                    Position pos=listaPiese.get(j).getK();;
                    writer.write("      {\n");
                    writer.write("        \"type\": \"" + p.type() + "\",\n");
                    writer.write("        \"color\": \"" + p.getColor() + "\",\n");
                    writer.write("        \"position\": \"" + pos.toString() + "\"\n");
                    writer.write("      }");
                    if (j<listaPiese.size() - 1) {
                        writer.write(",");
                    }
                    writer.write("\n");
                }
                writer.write("    ],\n");
                writer.write("    \"moves\": [\n");
                for (int k=0; k<g.getHistory().size(); k++) {
                    String move=g.getHistory().get(k);
                    String[] parts=move.split("-");
                    writer.write("      { \"from\": \"" + parts[0] + "\", \"to\": \"" + parts[1] + "\" }");
                    if (k < g.getHistory().size() - 1) writer.write(",");
                    writer.write("\n");
                }
                writer.write("    ],\n");

                writer.write("    \"capturedWhite\": [");
                List<String> cw = g.getCapturateDeWhite();
                for (int k = 0; k < cw.size(); k++) {
                    writer.write("\"" + cw.get(k) + "\"");
                    if (k < cw.size() - 1) writer.write(",");
                }
                writer.write("],\n");
                writer.write("    \"capturedBlack\": [");
                List<String> cb = g.getCapturateDeBlack();
                for (int k = 0; k < cb.size(); k++) {
                    writer.write("\"" + cb.get(k) + "\"");
                    if (k < cb.size() - 1) writer.write(",");
                }
                writer.write("]\n");

                writer.write("  }");
                if (i<ids.size() - 1) writer.write(",");
                writer.write("\n");
            }
            writer.write("]");
            System.out.println("Jocurile au fost salvate");
        } catch (IOException e) {
            System.out.println("Eroare salvare jocuri: " + e.getMessage());
        }
    }

    public User getUserCurent() { return userCurent; }
    public Map<Integer, Game> getJocuri() { return jocuri; }

    public void showLogin() {
        showCard("LOGIN");
    }
    public void showGameOver(String resultMessage, int pointsChange) {
        if (userCurent != null) {
            userCurent.setPoints(userCurent.getPoints() + pointsChange);
            write();
            gameOverPanel.updateDetails(resultMessage, pointsChange, userCurent.getPoints());
            showCard("GAMEOVER");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
