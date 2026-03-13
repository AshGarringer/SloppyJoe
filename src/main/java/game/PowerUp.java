/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import java.awt.Color;
import java.awt.image.RescaleOp;

/**
 *
 * @author cookiebot
 */
public class PowerUp {
    
    public static int SUPERATTACK   = 0;
    public static int SUPERTANK     = 1;
    public static int SUPERSLIDER   = 2;
    public static int SUPERSTRETCH  = 3;
    public static int INVISIJOE     = 4;
    public static int TURBOJOE      = 5;
    public static int MULTIJOE      = 6;
    public static int OMNIJOE       = 7;
    
    int type;
    float meter;
    int meterMax = 100;
    boolean active;
    int activeLength;
    int maxActiveLength;
    int interactionTimer;
    int flashTimer;
    
    public PowerUp(int type, int num){
        this.type = type;
        switch(type){
            case 0:
                maxActiveLength = 400;
                break;
            case 1:
                maxActiveLength = 400;
                break;
            case 2:
                maxActiveLength = 600;
                break;
            case 3:
                maxActiveLength = 600;
                break;
            case 4:
                maxActiveLength = 800;
                break;
            case 5:
                maxActiveLength = 400;
                break;
            case 6:
                maxActiveLength = 800;
                break;
            default:
                maxActiveLength = 800;
                break;
        }
        meter = Math.abs(100-(num)*20);
        
        active = false;
    }
    
    public void update(){
        flashTimer ++;
        if(flashTimer >= 5){
            flashTimer  = 1;
        }
        if(activeLength < 0)activeLength = 0;
        if(active){
            activeLength --;
            if(activeLength < 0){
                active = false;
            }
        }
        else{
            if(interactionTimer > 0){
                interactionTimer --;
                meter += 0.03f;
            }
            if(meter >= meterMax){
                active = true;
                meter = 0;
                activeLength = maxActiveLength;
            }
        }
    }
    
    public void add(int amount){
        interactionTimer = 400;
        if(!active){
            meter += amount;
        }
    }
    
    public float getMeter(){
        if(active)
            return (float)(activeLength)/maxActiveLength;
        return (float)(meter)/meterMax;
    }
    
    public String getString(){
        return getString(type);
    }
    public static String getString(int type){
        switch(type){
            case 0:
                return "SuperAttack";
            case 1:
                return "SuperTank";
            case 2:
                return "SuperSlider";
            case 3:
                return "SuperStretch";
            case 4:
                return "InvisiJoe";
            case 5:
                return "TurboJoe";
            case 6:
                return "MultiJoe";
            default:
                return "OmniJoe";
        }
    }
    
    public RescaleOp getColor(){
        float[] scale;
        float[] offset = {0f, 0f, 0f, 0f};

        switch(type){
            case 0:
                scale = new float[]{1f, 0.3f, 0.1f, 1f}; 
                break;
            case 1:
                scale = new float[]{0.8f, 0.8f, 0.8f, 1f}; 
                break;
            case 2:
                scale = new float[]{0.6f, 0.8f, 1f, 1f}; 
                break;
            case 3:
                scale = new float[]{0.1f, 1f, 0.4f, 1f}; 
                break;
            case 4:
                scale = new float[]{1f, 1f, 1f, 0.9f}; 
                break;
            case 5:
                scale = new float[]{1f, 0.9f, 0.1f, 1f}; 
                break;
            case 6:
                scale = new float[]{1f, 0.5f, 0.5f, 1f}; 
                break;
            default:
                scale = new float[]{0.5f, 0.1f, 0.7f, 1f}; 
                break;
        }
        
        
        if(active){
            if(flashTimer <= 2){
                offset = new float[]{scale[0]*255, scale[1]*255,scale[2]*255, 0f};
                scale = new float[]{0f,0f,0f, 1f};
                if(type == 4){
                    scale = new float[]{0f,0f,0f, 0f};
                }
            }
        }
        
        return new RescaleOp(scale, offset, null);
    }
    public Color getColor2() {

        float r, g, b, a;

        switch(type){
            case 0:
                r = 1f; g = 0.3f; b = 0.1f; a = 1f;
                break;
            case 1:
                r = 0.8f; g = 0.8f; b = 0.8f; a = 1f;
                break;
            case 2:
                r = 0.6f; g = 0.8f; b = 1f; a = 1f;
                break;
            case 3:
                r = 0.1f; g = 1f; b = 0.4f; a = 1f;
                break;
            case 4:
                r = 1f; g = 1f; b = 1f; a = 0.9f;
                break;
            case 5:
                r = 1f; g = 0.9f; b = 0.1f; a = 1f;
                break;
            case 6:
                r = 1f; g = 0.5f; b = 0.5f; a = 1f;
                break;
            default:
                r = 0.5f; g = 0.1f; b = 0.7f; a = 1f;
                break;
        }

        if(active && flashTimer == 0){
            if(type <= 2){
                a = 0f;
            }else{
                r = 1f;
                g = 1f;
                b = 1f;
            }
        }

        return new Color(r, g, b, a);
    }
}
