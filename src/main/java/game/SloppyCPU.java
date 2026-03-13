/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import engine.input.SnesController;
import java.util.Random;
import org.lwjgl.glfw.GLFW;

/**
 *
 * @author cookiebot
 */
public class SloppyCPU {
    
    int nextRunChange;
    int nextStanceChange;
    private static Random random = new Random();
    public SnesController controller;
    
    public SloppyCPU(){
        nextStanceChange = 10;
        nextRunChange = 10;
        controller = new SnesController();
    }
    
    public void update(SloppyJoeState me, SloppyJoeState opponent){
        
        int far = 1;
        if(Math.abs(me.x-opponent.x) > 600)far = 2;
        controller.set(0, random.nextInt(20*far) == 0);
        controller.set(1, random.nextInt(50*far) == 0);
        controller.set(2, random.nextInt(60*far) == 0);
        controller.set(3, random.nextInt(50*far) == 0);
        
        nextRunChange --;
        if(nextRunChange == 0){
            nextRunChange = 5+random.nextInt(20);
            int rand = random.nextInt(8);
            int dir;
            if(rand == 0){
                dir = -1;
            }
            else if(rand <= 2){
                dir = 0;
            }
            else {
                dir = 1;
            }
            if(me.x > opponent.x ){
                dir *= -1;
            }
            switch(dir){
                case -1:
                    controller.set(SnesController.LEFT, true);
                    controller.set(SnesController.RIGHT, false);
                    break;
                case 0:
                    controller.set(SnesController.LEFT, true);
                    controller.set(SnesController.RIGHT, true);
                    break;
                case 1:
                    controller.set(SnesController.LEFT, false);
                    controller.set(SnesController.RIGHT, true);
                    break;
            }
        }
        
        nextStanceChange --;
        if(nextStanceChange == 0){
            nextStanceChange = 5+random.nextInt(20);
            int dir = random.nextInt(6);
            int newStance;
            if(dir == 1){
                newStance = (opponent.stance -1)%3;
            }
            else if(dir <= 3){
                newStance = opponent.stance;
            }
            else {
                newStance = (opponent.stance +1)%3;
            }
            switch(newStance){
                case 0:
                    controller.set(SnesController.UP, true);
                    controller.set(SnesController.DOWN, false);
                    break;
                case 1:
                    controller.set(SnesController.UP, true);
                    controller.set(SnesController.DOWN, true);
                    break;
                case 2:
                    controller.set(SnesController.UP, false);
                    controller.set(SnesController.DOWN, true);
                    break;
            }
        }
    }
}
