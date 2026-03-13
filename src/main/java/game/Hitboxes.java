/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import engine.files.FileLoader;
import java.awt.Rectangle;
import java.util.ArrayList;

/**
 *
 * @author cookiebot
 */
public class Hitboxes {
    
    public static Rectangle[][] hitboxes;
    public static Rectangle[][] hurtboxes;
    
    public static void load(){
        ArrayList<String> input = FileLoader.readLocalFile("/animations/hitboxes.txt");
        
        hurtboxes = new Rectangle[Images.all.size()][];
        hitboxes = new Rectangle[Images.all.size()][];
        
        for(int i = 0; i < input.size() && i < hitboxes.length; i ++){
            if(input.get(i).split("/").length > 0){
                String[] frameHurtboxes = input.get(i).split("/")[0].split(",");

                hurtboxes[i] = new Rectangle[frameHurtboxes.length];
                for(int j = 0; j < frameHurtboxes.length; j ++){
                    String[] rect = frameHurtboxes[j].split("-");
                    hurtboxes[i][j] = new Rectangle(Integer.parseInt(rect[0]),Integer.parseInt(rect[1]),
                            Integer.parseInt(rect[2]),Integer.parseInt(rect[3]));
                }
            }else{
                hurtboxes[i] = new Rectangle[0];
                hitboxes[i] = new Rectangle[0];
                continue;
            }
            if(input.get(i).split("/").length > 1){
                String[] frameHitboxes = input.get(i).split("/")[1].split(",");
                hitboxes[i] = new Rectangle[frameHitboxes.length];
                for(int j = 0; j < frameHitboxes.length; j ++){
                    String[] rect = frameHitboxes[j].split("-");
                    hitboxes[i][j] = new Rectangle(Integer.parseInt(rect[0]),Integer.parseInt(rect[1]),
                            Integer.parseInt(rect[2]),Integer.parseInt(rect[3]));
                }
            }
            else{
                hitboxes[i] = new Rectangle[0];
            }
        }
        for(int i = input.size(); i < Images.all.size(); i ++){
            hurtboxes[i] = new Rectangle[0];
            hitboxes[i] = new Rectangle[0];
        }
    }
    
}
