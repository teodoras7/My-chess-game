package src;

import java.util.ArrayList;
import java.util.List;

public class User{
    private String email;
    private String parola;
    private List<Game> jocuri=new ArrayList<>();
    private int puncte;
    public User(){ //pentru JSON

    }
    public User(String email, String parola){
        this.email=email;
        this.parola=parola;
        this.puncte=0;
    }
    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email=email;
    }
    public String getPassword(){
        return parola;
    }
    public void setPassword(String parola){
        this.parola=parola;
    }

    public void addGame(Game game){
        if (!this.jocuri.contains(game)) {
            this.jocuri.add(game);
        }
        if (!this.Ids.contains(game.getId())) {
            this.Ids.add(game.getId());
        }
    }
    public void removeGame(Game game){
        this.jocuri.remove(game);
        this.Ids.remove(Integer.valueOf(game.getId()));
    }
    public List<Game> getActiveGames(){
        return jocuri;
    }
    public int getPoints(){
        return puncte;
    }
    public void setPoints(int points){
        puncte=points;
    }

    //pentru JSON
    private List<Integer> Ids=new ArrayList<>();
    public void setGames(List<Integer> Ids){
        this.Ids=Ids;
    }
    public List<Integer> getGame() {
        return Ids;
    }
}
