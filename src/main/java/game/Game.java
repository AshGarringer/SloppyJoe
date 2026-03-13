package game;

import engine.framework.Engine;
import engine.graphics.Text;
import engine.graphics.Textures;
import engine.input.SnesController;
import engine.sound.LwjglAudioManager;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

/**
 *
 * @author cookibot
 */
public class Game extends Engine {
    
    Thread load;
    boolean loaded = false;
    ActualGame actualGame;
    GraphicsConfiguration gc =
    GraphicsEnvironment.getLocalGraphicsEnvironment()
                       .getDefaultScreenDevice()
                       .getDefaultConfiguration();

    private final BufferedImage framebuffer =
        gc.createCompatibleImage(1500, 600, Transparency.OPAQUE);
    
    BufferedImage background;
    
    public LwjglAudioManager audioManager;
    
    ArrayList<SnesController> controllers;
    Text text;
    Text tinyText;
    Text titleText;
    Text highlightText;
    
    int selected = 0;
    
    boolean startingMeters = true;
    boolean comebackMeters = true;
    int bestof = 2;
    
    boolean p1ready = false;
    boolean p2ready = false;
    
    int p1powerup = ActualGame.random.nextInt(8);
    int p2powerup = ActualGame.random.nextInt(8);
    
    Integer[] powerups;
    
    
    public Game(){
        state = 0;
        //tmp
        try {
            background = Images.toCompatibleImage(ImageIO.read(new File("resources/Healthbar.png")));
        } catch (IOException ex) {
            Logger.getLogger(Game.class.getName()).log(Level.SEVERE, null, ex);
        }
        text = new Text("Blue Winter", 50, Color.white);
        tinyText = new Text("Blue Winter", 30, Color.white);
        highlightText = new Text("Blue Winter", 50, Color.white, 8, Color.magenta, true);
        titleText = new Text("Blue Winter", 80, Color.white);
        controllers = new ArrayList<>();
        actualGame = new ActualGame();
        audioManager = new LwjglAudioManager();
        SnesController.init();
        init();
        this.start("Sloppy Joe", 1600, 900, false);
    }
    
    public final void init(){
        load = new Thread(){
            @Override
            public void run(){
                Images.load();
                Hitboxes.load();
                loaded = true;
            }
        };
        load.start();
    }

    @Override
    public void tick() {
        
        ArrayList<Integer> controllerIds = SnesController.updateControllers();
        if(controllers.size() != controllerIds.size()){
            controllers = new ArrayList<>();
            for(int i = 0; i < controllerIds.size(); i ++){
                controllers.add(new SnesController(controllerIds.get(i)));
            }
        }
        boolean startPressed = false;
        boolean backPressed = false;
        if(state != 3){
            for(int i = 0; i < controllerIds.size(); i ++){
                controllers.get(i).clearPressed();
                controllers.get(i).update();
                if(controllers.get(i).pressed(SnesController.START, false))startPressed = true;
                if(controllers.get(i).pressed(SnesController.B))backPressed = true;
            }
        }
        
        switch(state){
            case 0:
                if(startPressed)state ++;
                if(backPressed)state --;
                break;
            case 1:
                if(startPressed)state ++;
                if(backPressed)state --;
                if(!controllers.isEmpty()){
                    SnesController c = controllers.get(0);
                    if(c.pressed(SnesController.RIGHT)){
                        selected = 2;
                    }
                    if(c.pressed(SnesController.LEFT)){
                        if(selected == 2)selected = 0;
                    }
                    if(c.pressed(SnesController.UP)){
                        if(selected != 2)selected = 0;
                        else bestof = (bestof+1)%5;
                    }
                    if(c.pressed(SnesController.DOWN)){
                        if(selected != 2)selected = 1;
                        else bestof = (5+bestof-1)%5;
                    }
                    if(c.pressed(SnesController.A) || c.pressed(SnesController.SELECT)){
                        switch(selected){
                            case 0:
                                startingMeters = !startingMeters;
                                break;
                            case 1:
                                comebackMeters = !comebackMeters;
                                break;
                            case 2:
                                bestof = (bestof+1)%5;
                                break;
                        }
                    }
                }
                break;
            case 2:
                if(p1ready && p2ready &&startPressed && loaded){
                    state ++;
                    actualGame.reset(this);
                }
                if(backPressed)state --;
                if(!controllers.isEmpty()){
                    SnesController c = controllers.get(0);
                    if(c.pressed(SnesController.UP)){
                        p1powerup = (p1powerup +1)%8;
                    }
                    if(c.pressed(SnesController.DOWN)){
                        p1powerup = (p1powerup +7)%8;
                    }
                    if(c.pressed(SnesController.A) || c.pressed(SnesController.START)){
                        p1ready = !p1ready;
                    }
                }
                if(controllers.size() > 1){
                    SnesController c = controllers.get(1);
                    if(c.pressed(SnesController.UP)){
                        p2powerup = (p2powerup +1)%8;
                    }
                    if(c.pressed(SnesController.DOWN)){
                        p2powerup = (p2powerup +7)%8;
                    }
                    if(c.pressed(SnesController.A) || c.pressed(SnesController.START)){
                        p2ready = !p2ready;
                    }
                }
                else{
                    p2powerup = ActualGame.random.nextInt(8);
                    p2ready = true;
                }
                break;
            case 3:
                audioManager.update();
                actualGame.tick();
                break;
            case 4:
                if(p1ready && p2ready && startPressed){
                    state --;
                    if(actualGame.loser == 0)
                        actualGame.p1PowerUps.add(powerups[selected]);
                    else 
                        actualGame.p2PowerUps.add(powerups[selected]);
                    actualGame.reset(this);
                }
                if(actualGame.loser == 0 && !controllers.isEmpty()){
                    SnesController c = controllers.get(0);
                    
                    if(c.pressed(SnesController.LEFT)){
                        if(selected > 0)selected --;
                        p1powerup = powerups[selected];
                    }
                    if(c.pressed(SnesController.RIGHT)){
                        if(selected < 2)selected ++;
                        p1powerup = powerups[selected];
                    }
                    if(c.pressed(SnesController.A) || c.pressed(SnesController.START)){
                        p1ready = !p1ready;
                    }
                }
                if(actualGame.loser == 1){
                    if(controllers.size() > 1){
                        SnesController c = controllers.get(1);

                        if(c.pressed(SnesController.LEFT)){
                            if(selected > 0)selected --;
                            p2powerup = powerups[selected];
                        }
                        if(c.pressed(SnesController.RIGHT)){
                            if(selected < 2)selected ++;
                            p2powerup = powerups[selected];
                        }
                        if(c.pressed(SnesController.A) || c.pressed(SnesController.START)){
                            p2ready = !p2ready;
                        }
                    }
                    else{
                        p2ready = true;
                        selected = (selected +1)%3;
                        p2powerup = powerups[selected];
                    }
                }
                break;
            case 5:
                if(startPressed){
                    state = 1;
                    p1ready = false;
                    p2ready = false;
                    actualGame = new ActualGame();
                }
                break;
        }
    }

    @Override
    public void render(Graphics2D g) {
        int w = window.getWidth();
        int h = window.getHeight();
        switch(state){
            case 0:
                this.setHints(g);
                Textures.fillRect(0, 0, w, h, Color.darkGray, g);
                titleText.drawString(w/2, h/2-50, "There is no main menu", g);
                break;
            case 1:
                this.setHints(g);
                Textures.fillRect(0, 0, w, h, Color.darkGray, g);
                titleText.drawString(w/2, h/5-50, "Choose your gamemode", g);
                String stMeter = "off"; if(startingMeters) stMeter = "On";
                String cbMeter = "off"; if(comebackMeters) cbMeter = "On";
                String matches = ""+(2*bestof-1); if(bestof == 0) matches = "Infinity"; 
                text.drawString(2*w/7, h/2-50, "Starting Meters "+stMeter, g);
                text.drawString(2*w/7, h/2+50, "Comeback Meters "+cbMeter, g);
                text.drawString(4*w/7, h/2, "Best of "+matches,1,0 , g);
                
                switch(selected){
                    case 0:
                        highlightText.drawString(2*w/7, h/2-50, "Starting Meters "+stMeter, g);
                        break;
                    case 1:
                        highlightText.drawString(2*w/7, h/2+50, "Comeback Meters "+cbMeter, g);
                        break;
                    case 2:
                        highlightText.drawString(4*w/7, h/2, "Best of "+matches,1,0 , g);
                        break;
                }
                tinyText.drawString(w/2, 8*h/9, "(Press start to continue)", g);
                break;
            case 2:
                this.setHints(g);
                Textures.fillRect(0, 0, w, h, Color.darkGray, g);
                if(startingMeters){
                    titleText.drawString(w/2, h/5-50, "Choose your powerups", g);
                    text.drawString(2*w/7, h/2-100, "Player 1", g);
                    text.drawString(5*w/7, h/2-100, "Player 2", g);
                    text.drawString(2*w/7, h/2-20, PowerUp.getString(p1powerup), g);
                    text.drawString(5*w/7, h/2-20, PowerUp.getString(p2powerup), g);
                    if(p1ready)
                        text.drawString(2*w/7, h/2+50, "Ready", g);
                    if(p2ready)
                        text.drawString(5*w/7, h/2+50, "Ready", g);
                }
                else {
                    titleText.drawString(w/2, h/5-50, "Ready up", g);
                    text.drawString(2*w/7, h/2-50, "Player 1", g);
                    text.drawString(5*w/7, h/2-50, "Player 2", g);
                    if(p1ready)
                        text.drawString(2*w/7, h/2+50, "Ready", g);
                    if(p2ready)
                        text.drawString(5*w/7, h/2+50, "Ready", g);
                }
                if(p1ready && p2ready)
                    tinyText.drawString(w/2, 8*h/9, "(Press start to continue)", g);
                
                break;
            case 3:
                Graphics2D fg = framebuffer.createGraphics();

                fg.setColor(Color.BLACK);

                fg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_OFF);
                fg.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                fg.setRenderingHint(RenderingHints.KEY_RENDERING,
                                    RenderingHints.VALUE_RENDER_SPEED);

                actualGame.render(fg);

                fg.dispose();

                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                   RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

                int screenW = Math.round(1500*(h/600f));
                int screenH = h;

                g.drawImage(framebuffer, (-screenW+w)/2, 0, screenW, screenH, null);
                break;
            case 4:
                
                this.setHints(g);
                Textures.fillRect(0, 0, w, h, Color.darkGray, g);
                
                titleText.drawString(w/2, h/5-50, "Player "+(2-actualGame.loser) + " wins!", g);
                
                titleText.drawString(w/2, h/3+10, actualGame.p1wins + " - "+actualGame.p2wins, g);
                
                if(comebackMeters){
                    if(actualGame.loser == 0){
                        text.drawString(w/2, 2*h/3-80, "Player 1 chooses a power up", g);
                        if(p1ready)
                            text.drawString(w/2, 2*h/3+60, "Ready", g);
                    }
                    else{
                        text.drawString(w/2, 2*h/3-80, "Player 2 chooses a power up", g);
                        text.drawString(w/2, 2*h/3, PowerUp.getString(p2powerup), g);
                        if(p2ready)
                            text.drawString(w/2, 2*h/3+60, "Ready", g);
                        }
                    }
                    for(int i = 0; i < 3; i ++){
                        if(selected == i)
                            highlightText.drawString(w/4 +(w/4)*i,
                                    2*h/3, PowerUp.getString(powerups[i]), g);
                        else
                            text.drawString(w/4 +(w/4)*i,
                                    2*h/3, PowerUp.getString(powerups[i]), g);
                    }
                
                if(p1ready && p2ready)
                    tinyText.drawString(w/2, 8*h/9, "(Press start to continue)", g);
                break;
            case 5:
                this.setHints(g);
                Textures.fillRect(0, 0, w, h, Color.darkGray, g);
                
                String matches2 = ""+(2*bestof-1); if(bestof == 0) matches2 = "Infinity"; 
                titleText.drawString(w/2, h/3-50,
                        "Player "+(2-actualGame.loser), g);
                titleText.drawString(w/2, h/3+50,
                        "wins the best of "+matches2, g);
                
                tinyText.drawString(w/2, 8*h/9, "(Press start to continue)", g);
                break;
        }
        
    }
}