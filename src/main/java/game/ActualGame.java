/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import engine.graphics.Textures;
import engine.input.SnesController;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

/**
 *
 * @author cookiebot
 */
public class ActualGame {
    
    SloppyJoeState player1;
    SloppyJoeState player2;
    ArrayList<Integer> p1PowerUps = new ArrayList<>();
    ArrayList<Integer> p2PowerUps = new ArrayList<>();
    ArrayList<SloppyJoeState> player1Extras;
    ArrayList<SloppyJoeState> player2Extras;
    SloppyCPU cpu1;
    SloppyCPU cpu2;
    Game game;
    float offset = 0;
    ArrayList<ArrayList<Integer>> hits;
    ArrayList<Point> hitCenters;
    int frameTimer = 0;
    
    float screenShake;
    public static Random random = new Random();
    
    Color p1col = new Color(255,0,0,180);
    Color p2col = new Color(0,40,255,180);
    
    public boolean songStarted;
    
    int healthFrameTimer;
    
    int p1wins = 0;
    int p2wins = 0;
    
    int loser = 0;
    
    public void reset(Game game){
        this.game = game;
        songStarted = false;
        hits = new ArrayList<>();
        hitCenters = new ArrayList<>();
        player1Extras = new ArrayList<>();
        player2Extras = new ArrayList<>();
        
        if(game.startingMeters && p1PowerUps.isEmpty() && p1PowerUps.isEmpty()){
            p1PowerUps.add(game.p1powerup);
            p2PowerUps.add(game.p2powerup);
        }
        player1 = new SloppyJoeState(1, this, p1PowerUps);
        player2 = new SloppyJoeState(2, this, p2PowerUps);
        cpu1 = new SloppyCPU();
        cpu2 = new SloppyCPU();
    }
    
    public void tick(){
        
        
        if(!game.controllers.isEmpty()){
            player1.update(game.controllers.get(0), player2, player2Extras);
            for(int i = 0;i < player1Extras.size(); i ++){
                player1Extras.get(i).update(game.controllers.get(0), player2, player2Extras);
            }
        }
        else{
            cpu1.update(player1,player2);
            player1.update(cpu1.controller, player2, player2Extras);
        }
        if(game.controllers.size() > 1){
            player2.update(game.controllers.get(1), player1, player1Extras);
            for(int i = 0;i < player2Extras.size(); i ++){
                player2Extras.get(i).update(game.controllers.get(1), player1);
            }
        }
        else{
            cpu2.update(player2,player1);
            player2.update(cpu2.controller, player1, player1Extras);
        }
        if(player1.dead || player2.dead){
            for(int i = 0; i < game.controllers.size(); i ++){
                if(game.controllers.get(i).pressed(SnesController.START)){
                    game.state = 4;

                    
                    
                    if(player1.dead){
                        loser = 0;
                        p2wins ++;
                        game.p1ready = false;
                        game.p2ready = true;
                    }
                    else if(player2.dead){
                        loser = 1;
                        p1wins ++;
                        game.p2ready = false;
                        game.p1ready = true;
                    }
                    
                    if(p1wins >= game.bestof){
                        loser = 1;
                        game.state = 5;
                        return;
                    }
                    else if(p2wins >= game.bestof){
                        loser = 0;
                        game.state = 5;
                        return;
                    }
                    game.powerups = new Integer[]{random.nextInt(8),random.nextInt(8),random.nextInt(8)};
                    game.selected = 0;
                    game.p1powerup = game.powerups[0];
                }
            }
        }
    }
    
    //render variables
    
    public void render(Graphics2D g){
        int w = game.window.getWidth();
        int h = game.window.getHeight();
        float scW = (w*(600f/h));
        int scH = 600;
        Textures.fillRect(0,0, w,h, new Color(150,150,150), g);
        g.setClip(0,0,1500,600);
        
        float newoff = (player1.x + player2.x)/2f-offset;
        
        screenShake *= 0.90f;
        if(screenShake < 0.2f) screenShake = 0;
        double angle = random.nextDouble(0,20);
        
        offset += newoff*0.2f;
        
        AffineTransform old = g.getTransform();
        g.translate(-offset+Math.cos(angle)*screenShake+750,Math.sin(angle)*screenShake+300);
        
        int mod = ((int)offset % 1500 + 1500) % 1500;
        int base = (int)offset - mod;
        
        g.drawImage(game.background, base-750, -300, null);
        g.drawImage(game.background, base + 1500-750, -300, null);
        
        frameTimer --;
        if(frameTimer <= 0){
            frameTimer = 10;
            for(int i = 0; i < hits.size(); i ++){
                if(!hits.get(i).isEmpty())
                    hits.get(i).removeFirst();
            }
            if(!hits.isEmpty() && hits.get(0).isEmpty()){
                hits.removeFirst();
                hitCenters.removeFirst();
            }
        }
        for(int i = 0; i < hits.size(); i ++){
            if(!hits.get(i).isEmpty()){
                BufferedImage hit = Images.all.get(hits.get(i).getFirst());
                Point pos = hitCenters.get(i);
                g.drawImage(hit, pos.x - hit.getWidth()/2,pos.y - hit.getHeight()/2, null);
            }
        }
        
       
        g.setColor(p1col);
        if(!player1.dead){
            g.fillOval(player1.x-100-20*player1.facing,180,200,20);
            for(int i = 0;i < player1Extras.size(); i ++)
                g.fillOval(player1Extras.get(i).x-100-20*player1.facing,180,200,20);
            
        }
        g.setColor(p2col);
        if(!player2.dead){
            g.fillOval(player2.x-100-20*player2.facing,180,200,20);
            for(int i = 0;i < player2Extras.size(); i ++)
                g.fillOval(player2Extras.get(i).x-100-20*player1.facing,180,200,20);
        }
        
        
        
        for(int i = 0;i < player1Extras.size(); i ++)
            player1Extras.get(i).render(g);
        for(int i = 0;i < player2Extras.size(); i ++)
            player2Extras.get(i).render(g);
        player1.render(g);
        player2.render(g);
        
        g.setTransform(old);
        
        healthFrameTimer ++;
        if(healthFrameTimer>=40)healthFrameTimer = 0;
        
        int diff = Math.round((1500-scW)/2);
        
//        g.setClip(new Rectangle(diff+12,15,(int)(scW)-26,110));
        
        for(int i = player1.powerUps.size() -1; i >= 0; i --){
            PowerUp p = player1.powerUps.get(i);
            drawBarTint(g,Images.all.get(Images.bars[1]),diff+5+9,569 - 40*i,(int)(421*(1-p.getMeter())),p.getColor2());
        }
        for(int i = player2.powerUps.size() -1; i >= 0; i --){
            PowerUp p = player2.powerUps.get(i);
            
            drawBarTint(g,Images.all.get(Images.bars[0]),diff+(int)(scW)-421-15,569 - 40*i,-(int)(421*(1-p.getMeter())),p.getColor2());
        }
        for(int i = player1.powerUps.size() -1; i >= 0; i --){
            PowerUp p = player1.powerUps.get(i);
            g.drawImage(Images.all.get(Images.powerUps[0][player1.powerUps.get(i).type]),p.getColor(),diff+5,530 - 40*i);
        }
        for(int i = player2.powerUps.size() -1; i >= 0; i --){
            PowerUp p = player2.powerUps.get(i);
            g.drawImage(Images.all.get(Images.powerUps[1][player2.powerUps.get(i).type]),p.getColor(),diff+(int)(scW)-450,530 - 40*i);
        }
        
        drawBar(g,Images.all.get(Images.healthbars[0][2]),diff+11,13,Math.round((100-player1.health)*2.53f));
        drawBar(g,Images.all.get(Images.healthbars[1][2]),diff+(int)scW-14-255,13,-Math.round((100-player2.health)*2.53f));
        
        g.drawImage(Images.all.get(Images.healthbars[0][healthFrameTimer/20]),diff+5,5,null);
        g.drawImage(Images.all.get(Images.healthbars[1][healthFrameTimer/20]),diff+Math.round(w*(600f/h))-280,5,null);
    }
    public static void drawBar(Graphics2D g, BufferedImage img, int x, int y, int offset) {

        int imgW = img.getWidth();
        int imgH = img.getHeight();

        int sx1 = Math.max(0, offset);
        int sx2 = Math.min(imgW, imgW + offset);

        int visibleWidth = sx2 - sx1;
        if (visibleWidth <= 0) return;

        int dx1 = x + Math.max(0, -offset);
        int dx2 = dx1 + visibleWidth;

        g.drawImage(img,
            dx1, y, dx2, y + imgH,
            sx1, 0, sx2, imgH,
            null
        );
    }public static void drawBarTint(Graphics2D g, BufferedImage img, int x, int y, int offset, Color tint) {

    int imgW = img.getWidth();
    int imgH = img.getHeight();

    int sx1 = Math.max(0, offset);
    int sx2 = Math.min(imgW, imgW + offset);

    int visibleWidth = sx2 - sx1;
    if (visibleWidth <= 0) return;

    int dx1 = x + Math.max(0, -offset);

    // draw the clipped part of the image
    g.drawImage(img,
        dx1, y, dx1 + visibleWidth, y + imgH,
        sx1, 0, sx2, imgH,
        null
    );

    Composite old = g.getComposite();

    // multiply tint strength by its alpha
    float alpha = tint.getAlpha() / 255f;
    g.setComposite(AlphaComposite.SrcAtop.derive(alpha));

    // draw tint color without its own alpha
    g.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue()));
    g.fillRect(dx1, y, visibleWidth, imgH);

    g.setComposite(old);
}
}