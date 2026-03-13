/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import engine.graphics.Textures;
import engine.logic.Calcs;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

/**
 *
 * @author cookiebot
 */
public final class Images {
    
    public static ArrayList<BufferedImage> all;
    public static ArrayList<Point> cuts;
    public static ArrayList<BufferedImage> tints;
    private static BufferedImage eraser;
    
    public static Integer[][] idle = new Integer[3][];
    public static Integer[][] light = new Integer[3][];
    public static Integer[][] med = new Integer[3][];
    public static Integer[][] hard = new Integer[3][];
    public static Integer[][] lightMiss = new Integer[3][];
    public static Integer[][] medMiss = new Integer[3][];
    public static Integer[][] hardMiss = new Integer[3][];
    public static Integer[][] dodge = new Integer[3][];
    public static Integer[][][] hit = new Integer[3][][];
    public static Integer[][] forward = new Integer[3][];
    public static Integer[][] backward = new Integer[3][];
    public static Integer[] none = new Integer[0];
    
    public static Integer[][] hits;
    public static Integer[][] knockout;
    public static Integer[][] healthbars;
    public static Integer[][] powerUps;
    public static Integer[] bars;
    
    public static void load(){
        
        all = new ArrayList<>();
        cuts = new ArrayList<>();
        tints = new ArrayList<>();
        eraser = Textures.loadImage("animations/eraser.png");
        
        idle[0] = LoadAnimation("up/idle/", 6);
        light[0] = LoadAnimation("up/light/", 3);
        lightMiss[0] = LoadAnimation("up/lightMiss/", 4);
        med[0] = LoadAnimation("up/medium/", 4);
        medMiss[0] = LoadAnimation("up/mediumMiss/", 4);
        hard[0] = LoadAnimation("up/hard/", 6);
        hardMiss[0] = LoadAnimation("up/hardMiss/", 5);
        dodge[0] = LoadAnimation("up/dodge/", 3);
        hit[0] = new Integer[2][];
        hit[0][0] = LoadAnimation("up/head/", 2);
        hit[0][1] = LoadAnimation("up/body/", 2);
        forward[0] = LoadAnimation("up/forward/", 4);
        backward[0] = LoadAnimation("up/backward/", 4);
        
        idle[1] = LoadAnimation("middle/idle/", 6);
        light[1] = LoadAnimation("middle/light/", 2);
        lightMiss[1] = LoadAnimation("middle/lightMiss/", 4);
        med[1] = LoadAnimation("middle/medium/", 4);
        medMiss[1] = LoadAnimation("middle/mediumMiss/", 4);
        hard[1] = LoadAnimation("middle/hard/", 6);
        hardMiss[1] = LoadAnimation("middle/hardMiss/", 4);
        dodge[1] = LoadAnimation("middle/dodge/", 2);
        hit[1] = new Integer[4][];
        hit[1][0] = LoadAnimation("middle/head/", 2);
        hit[1][1] = LoadAnimation("middle/body/", 2);
        hit[1][2] = LoadAnimation("middle/legs/", 3);
        hit[1][3] = LoadAnimation("middle/crotch/", 3);
        forward[1] = forward[0];
        backward[1] = backward[0];
        
        idle[2] = LoadAnimation("down/idle/", 4);
        light[2] = LoadAnimation("down/light/", 1);
        lightMiss[2] = LoadAnimation("down/lightMiss/", 2);
        med[2] = LoadAnimation("down/medium/", 3);
        medMiss[2] = LoadAnimation("down/mediumMiss/", 4);
        hard[2] = LoadAnimation("down/hard/", 4);
        hardMiss[2] = LoadAnimation("down/hardMiss/", 2);
        dodge[2] = LoadAnimation("down/dodge/", 4);
        hit[2] = new Integer[1][];
        hit[2][0] = LoadAnimation("down/head/", 2);
        forward[2] = LoadAnimation("down/forward/", 2);
        backward[2] = LoadAnimation("down/backward/", 2);
        
        knockout = new Integer[2][];
        knockout[0] = LoadAnimation("knockout/start/",12);
        knockout[1] = LoadAnimation("knockout/loop/",6);
        
        hits = new Integer[6][];
        hits[0] = LoadRegularAnimation("hits/bam1/",4);
        hits[1] = LoadRegularAnimation("hits/bam2/",5);
        hits[2] = LoadRegularAnimation("hits/pow/",4);
        hits[3] = LoadRegularAnimation("hits/wham/",4);
        hits[4] = LoadRegularAnimation("hits/kapow/",4);
        hits[5] = LoadRegularAnimation("hits/kablammers/",4);
        
        healthbars = new Integer[2][];
        healthbars[0] = LoadRegularAnimation("healthbars/p1/",3);
        healthbars[1] = LoadRegularAnimation("healthbars/p2/",3);
        
        powerUps = new Integer[2][];
        powerUps[0] = new Integer[]{LoadRegularImage("powerups/SuperAttack"),
                                    LoadRegularImage("powerups/SuperTank"),
                                    LoadRegularImage("powerups/SuperSlider"),
                                    LoadRegularImage("powerups/SuperStretch"),
                                    LoadRegularImage("powerups/InvisiJoe"),
                                    LoadRegularImage("powerups/TurboJoe"),
                                    LoadRegularImage("powerups/MultiJoe"),
                                    LoadRegularImage("powerups/OmniJoe")};
        powerUps[1] = new Integer[]{LoadRegularImage("powerups/SuperAttackFlipped"),
                                    LoadRegularImage("powerups/SuperTankFlipped"),
                                    LoadRegularImage("powerups/SuperSliderFlipped"),
                                    LoadRegularImage("powerups/SuperStretchFlipped"),
                                    LoadRegularImage("powerups/InvisiJoeFlipped"),
                                    LoadRegularImage("powerups/TurboJoeFlipped"),
                                    LoadRegularImage("powerups/MultiJoeFlipped"),
                                    LoadRegularImage("powerups/OmniJoeFlipped")};
        bars = new Integer[]{LoadRegularImage("powerups/bar"),LoadRegularImage("powerups/barFlipped")};
        
    }
    
    private static Integer[] LoadAnimation(String name, int frames){
        
        Integer[] anim = new Integer[frames];
        
        try(BufferedReader br = new BufferedReader(new FileReader("resources/animations/"+name+"cuts.txt"))) {
            String[] points = br.readLine().split("-");
            for(int i = 0; i < points.length; i ++){
                int x = Integer.parseInt(points[i].split(",")[0]);
                int y = Integer.parseInt(points[i].split(",")[1]);
                cuts.add(new Point(x,y));
            }
        } catch (FileNotFoundException ex) {
            Logger.getLogger(Images.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(Images.class.getName()).log(Level.SEVERE, null, ex);
        }


        for(int i = 0; i < frames; i ++){
            File imageFile1 = new File("resources/animations/"+name+Calcs.fillInt(i) + "converted.png");
            File imageFile2 = new File("resources/animations/"+name+Calcs.fillInt(i) + "flipped.png");
            if(imageFile1.exists() && imageFile2.exists()){
                try {
                    all.add(toCompatibleImage(ImageIO.read(imageFile1)));
                    tints.add(toCompatibleImage(tint(all.getLast(),false)));
                    all.add(toCompatibleImage(ImageIO.read(imageFile2)));
                    tints.add(toCompatibleImage(tint(all.getLast(),true)));
                } catch (IOException ex) {
                    Logger.getLogger(Images.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            anim[i] = all.size()-2;
        }
        return anim;
    }
    
    private static BufferedImage tint(BufferedImage original, boolean left){
        Point cut = cuts.get((all.size()-(all.size()-1)%2 )/2);
        int x = cut.x;
        if(left)x = 400-original.getWidth()-cut.x;
        BufferedImage img2 = new BufferedImage(original.getWidth(),original.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img2.createGraphics();
        g.drawImage(original,0,0,null);
        g.setComposite(AlphaComposite.DstOut);
        g.drawImage(eraser, -x,-cut.y,400,400,null);
        g.dispose();
        return img2;
    }
    
    private static Integer[] LoadRegularAnimation(String name, int frames){
        
        Integer[] anim = new Integer[frames];
        
        for(int i = 0; i < frames; i ++){
            File imageFile1 = new File("resources/animations/"+name+Calcs.fillInt(i) + ".png");
            if(imageFile1.exists()){
                try {
                    all.add(toCompatibleImage(ImageIO.read(imageFile1)));
                } catch (IOException ex) {
                    Logger.getLogger(Images.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            anim[i] = all.size() -1;
        }
        return anim;
    }
    
    private static Integer LoadRegularImage(String name){
        
        Integer image;
        
        File imageFile1 = new File("resources/animations/"+name + ".png");
        if(imageFile1.exists()){
            try {
                all.add(toCompatibleImage(ImageIO.read(imageFile1)));
            } catch (IOException ex) {
                Logger.getLogger(Images.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        image = all.size() -1;
        return image;
    }
    public static BufferedImage toCompatibleImage(BufferedImage src) {

        GraphicsConfiguration gc =
            GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice()
                .getDefaultConfiguration();

        BufferedImage compatible =
            gc.createCompatibleImage(
                src.getWidth(),
                src.getHeight(),
                src.getTransparency()
            );

        Graphics2D g = compatible.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();

        return compatible;
    }
    
}
