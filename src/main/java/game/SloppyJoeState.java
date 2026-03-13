/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import engine.input.SnesController;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 *
 * @author cookiebot
 */
public final class SloppyJoeState {

    public static Random random = new Random();
    private static boolean sound = true;
    
    int x;
    int playernum;
    int idleFrame = 0;
    int runningFrame = 0;
    int frameTimer = 10;
    int stance = 1;
    int facing = 1;
    int runningDir = 0;
    float xSpeed = 0;
    int accFrame = 1;
    float dodge = 0;
    float knockback = 0;
    int pause = 0;
    int jitter;
    ActualGame game;
    boolean attackDisabled;
    
    ArrayList<PowerUp> powerUps;
    
    boolean dead;
    int health;
    
    int runningtime;

    Integer[] animation;
    int frame;
    ArrayList<Integer> stun;
    Integer lastFrame = -1;
    int heldBuffer;
    
    SloppyJoeState parent;
    boolean copy = false;

    public SloppyJoeState(int playernum, ActualGame game, ArrayList<Integer> powerUps) {
        facing = 1;
        x = -300;
        this.game = game;
        this.playernum = playernum;
        if (playernum % 2 == 0) {
            facing *= -1;
            x *= -1;
        }
        attackDisabled = false;
        health = 100;
        heldBuffer = 0;
        this.powerUps = new ArrayList<>();
        for(int i = 0; i < powerUps.size(); i ++){
            this.powerUps.add(new PowerUp(powerUps.get(i),i));
        }
        clearAnim();
        stun = new ArrayList<>();
    }
    
    public SloppyJoeState(SloppyJoeState copy){
        playernum = copy.playernum;
        idleFrame = copy.idleFrame;
        runningFrame = copy.runningFrame;
        frameTimer = copy.frameTimer;
        stance = copy.stance;
        facing = copy.facing;
        runningDir = copy.runningDir;
        xSpeed = copy.xSpeed;
        accFrame = copy.accFrame;
        dodge = copy.dodge;
        knockback = copy.knockback;
        pause = copy.pause;
        jitter = copy.jitter;
        game = copy.game;
        attackDisabled = copy.attackDisabled;
        powerUps = new ArrayList<>();
        health = 1000;
        runningtime = copy.runningtime;
        animation = copy.animation;
        frame = copy.frame;
        stun = copy.stun;
        lastFrame = copy.lastFrame;
        heldBuffer = copy.heldBuffer;
        x= copy.x - 100*facing;
        this.copy = true;
        parent = copy;
    }
    public void update(SnesController controller, SloppyJoeState opponent) {
        ArrayList<SloppyJoeState> list = new ArrayList<>();
        list.add(opponent);
        update(controller,list);
    }
    public void update(SnesController controller, SloppyJoeState opponent, ArrayList<SloppyJoeState> duplicates) {
        ArrayList<SloppyJoeState> list = new ArrayList<>(duplicates);
        list.add(opponent);
        update(controller,list);
    }

    public void update(SnesController controller, ArrayList<SloppyJoeState> opponents) {
        
        controller.clearPressed();
        controller.update();
        
        if(pause >= 0){
            pause --;
            return;
        }
        if(dead){
            frameTimer--;
            if (frameTimer <= 0) {
                frameTimer = 10;
                frame ++;
                if(frame >= animation.length){
                    frame = 0;
                    animation = Images.knockout[1];
                }
            }
            return;
        }
        
        for(int i = 0; i < powerUps.size(); i ++){
            PowerUp p = powerUps.get(i);
            p.update();
            if(p.type == PowerUp.MULTIJOE){
                
                if(p.active  && p.activeLength == p.maxActiveLength){
                    if(playernum == 1){
                        game.player1Extras = new ArrayList<>();
                        game.player1Extras.add(new SloppyJoeState(this));
                    }
                    if(playernum == 2){
                        game.player2Extras = new ArrayList<>();
                        game.player2Extras.add(new SloppyJoeState(this));
                    }
                }
                else if(p.activeLength == -1){
                    if(playernum == 1){
                        game.player1Extras = new ArrayList<>();
                    }
                    if(playernum == 2){
                        game.player2Extras = new ArrayList<>();
                    }
                }
            }
            if(p.type == PowerUp.OMNIJOE){
                
                if(p.active  && p.activeLength == p.maxActiveLength){
                    if(playernum == 1){
                        game.player1Extras = new ArrayList<>();
                        game.player1Extras.add(new SloppyJoeState(this));
                        game.player1Extras.add(new SloppyJoeState(this));
                    }
                    if(playernum == 2){
                        game.player2Extras = new ArrayList<>();
                        game.player2Extras.add(new SloppyJoeState(this));
                        game.player2Extras.add(new SloppyJoeState(this));
                    }
                }
                else if(p.activeLength == -1){
                    if(playernum == 1){
                        game.player1Extras = new ArrayList<>();
                    }
                    if(playernum == 2){
                        game.player2Extras = new ArrayList<>();
                    }
                }
            }
        }
        
        boolean up = controller.held(SnesController.UP)  || controller.held(SnesController.LTRIGGER);
        boolean down = controller.held(SnesController.DOWN)  || controller.held(SnesController.RTRIGGER);
        
        if (animation == Images.none) {
            if (up == down) {
                stance = 1;
            } else if (up) {
                stance = 0;
            } else if (down) {
                stance = 2;
            }
        }
        if(active(PowerUp.OMNIJOE) ||(copy && parent.active(PowerUp.OMNIJOE))){
            if(!copy) stance = 2;
            
            if(copy){
                if(playernum == 1){
                    stance = game.player1Extras.indexOf(this);
                }
                if(playernum == 2){
                    stance = game.player2Extras.indexOf(this);
                }
            }
        }
        
        SloppyJoeState opponent = opponents.get(0);

        float move = 0;

        if (controller.held(SnesController.LEFT) == controller.held(SnesController.RIGHT)) {
            runningDir = 0;
        } else if (controller.held(SnesController.LEFT)) {
            if(opponent.x < x){
                facing = -1;
            }
            if (facing == -1) {
                runningDir = 1;
            } else {
                runningDir = -1;
            }
            move = 10 * facing * runningDir;
        } else if (controller.held(SnesController.RIGHT)) {
            if(opponent.x > x){
                facing = 1;
            }
            if (facing == -1) {
                runningDir = -1;
            } else {
                runningDir = 1;
            }
            move = 10 * facing * runningDir;
        }
        if(active(PowerUp.SUPERSLIDER) || active(PowerUp.TURBOJOE))move *= 1.8f;
        
        if (runningDir != -1 && runningtime > 0 && dodge <= 0) 
            runningtime --;
        float backslow = 1;
        if(runningtime > 40)backslow = 0.4f;
        
        if (runningDir == -1) {
            if (runningtime < 60) {
                runningtime ++;
            }
            move *= backslow;
        }

        if (animation != Images.none && !active(PowerUp.SUPERSLIDER)) {
            if(animation == Images.light[1] && frame == 0){
                move = facing * 3;
            }
            else{
                move = 0;
            }
        }
        if (runningDir == 0 && animation == Images.none) {
            
            if(active(PowerUp.SUPERSLIDER))
                    xSpeed += (move - xSpeed) * 0.02f;
            else
                xSpeed = move;
            accFrame = 0;
        } else {
            if(runningDir == 0)
                xSpeed += (move - xSpeed) * 0.02f;
            else
                xSpeed += (move - xSpeed) * 0.9f;
        }
        if(dodge > 0){
            xSpeed = -(int)(facing*dodge*backslow);
            if(stance == 2)xSpeed = -(int)(xSpeed*3f);
            if(runningDir == -1)xSpeed *= -1;
            dodge *= 0.95f;
        }
        if(animation == Images.none){
            dodge = 0;
            if(heldBuffer > 0)heldBuffer --;
        }else{
            heldBuffer = 6;
        }
        
        for(int i = 0; i < opponents.size(); i ++){
            checkCollision(opponents.get(i));
        }
        if(dead)return;
        
        if(!stun.isEmpty()){
            xSpeed = -(int)(facing*knockback);
            knockback *= 0.95f;
        }
        else knockback = 0;
        
        int myX = x + -facing * 38;
        int oppX = opponent.x + -opponent.facing *38;
        
        if(Math.abs(myX + xSpeed - oppX) < 153 && Math.abs(myX + xSpeed - oppX) < Math.abs(myX - oppX)
                && !(dodge > 0 && stance == 2) && !(opponent.dodge > 0 && opponent.stance == 2)){
            xSpeed = xSpeed /2;
            opponent.x += xSpeed;
            if(Math.abs(myX + xSpeed - oppX) < 150){
                x += 10 * (myX-oppX)/Math.abs(myX-oppX);
            }
        }
        
        if(copy&&parent.active(PowerUp.OMNIJOE)){
            parent.x += (int)(xSpeed*1f/3);
            x = parent.x;
            if(parent.frame == 0 && parent.frameTimer == 9){
//                clearAnim();
            }
        }else if(active(PowerUp.OMNIJOE)){
            x += (int)(xSpeed*1f/3);
        }else{
            x += xSpeed;
        }

        if (animation == Images.none && stun.isEmpty()) {
            Integer[] add = new Integer[0];
            if (controller.pressed(SnesController.X) || (heldBuffer == 0 && controller.held(SnesController.X))) {
                add = Images.light[stance];
            }
            if (controller.pressed(SnesController.A) || (heldBuffer == 0 && controller.held(SnesController.A))) {
                if(facing == 1){
                    add = Images.med[stance];
                }
                else{
                    add = Images.dodge[stance];
                    dodge = 8;
                }
            }
            if (controller.pressed(SnesController.B) || (heldBuffer == 0 && controller.held(SnesController.B))) {
                add = Images.hard[stance];
            }
            if (controller.pressed(SnesController.Y) || (heldBuffer == 0 && controller.held(SnesController.Y))) {
                if(facing == 1){
                    add = Images.dodge[stance];
                    dodge = 8;
                }
                else{
                    add = Images.med[stance];
                }
            }

            if (add.length != 0) {
                if(sound)game.game.audioManager.playSFX("Whoosh" + random.nextInt(1,4) + ".ogg");
                frameTimer = 10;
                if(active(PowerUp.TURBOJOE))frameTimer = 6;
                animation = add;
            }
        }

        frameTimer--;
        if (frameTimer <= 0) {
            frameTimer = 10;
            if(active(PowerUp.TURBOJOE))frameTimer = 6;
            if(!stun.isEmpty()){
                stun.remove(0);
            }
            else if (animation != Images.none) {
                frame ++;
                if(frame >= animation.length){
                    clearAnim();
                }
            } else {
                if (runningDir != 0) {
                    accFrame = 0;
                }
                idleFrame++;
                if (idleFrame >= Images.idle[stance].length) {
                    idleFrame = 0;
                }
                runningFrame++;
                if (runningFrame >= Images.forward[stance].length) {
                    runningFrame = 0;
                }
            }
        }
        
        limitFrame();
    }

    public void limitFrame() {
        if (idleFrame >= Images.idle[stance].length) {
            idleFrame = 0;
        }
        if (runningFrame >= Images.forward[stance].length) {
            runningFrame = 0;
        }
    }
    
    public void clearAnim(){
        animation = Images.none;
        attackDisabled = false;
        frame = 0;
    }
    
    public void render(Graphics2D g) {
        
        if(active(PowerUp.INVISIJOE))return;
        
        int frame2 = getFrame();
        
        if(lastFrame == -1 || !stun.isEmpty() || dead || animation == Images.none){
            lastFrame = frame2;
        }
        
        if(dead){
            BufferedImage image =Images.all.get(animation[frame] + (1 - facing) / 2);
            Point cut = Images.cuts.get(animation[frame] / 2);
            int drawX = x + (int) cut.getX() - 310;
            if (facing == -1) {
                drawX = x + 310 - (image.getWidth()) - (int) cut.getX();
            }

            g.drawImage(image, drawX, -160+cut.y, null);
            return;
        }
        
        renderFrame(lastFrame,g);
        
//        if(playernum == 1){
//            scale = new float[]{1f, 1f, 1f, 1f};
//            offset = new float[]{0, 100f, 255f, 0f};
//        }
//        RescaleOp tint = new RescaleOp(scale, offset, null);
//        
//        g.drawImage(tintImg, tint,drawX + jitter, -200 + (int) cut.getY());
        
//        if(false){
//            Rectangle[] hitboxes = Hitboxes.hitboxes[frame2/2];
//            Rectangle[] hurtboxes = Hitboxes.hurtboxes[frame2/2];
//            g.setColor(new Color(0,100,255,100));
//            for(int i = 0; i < hurtboxes.length; i ++){
//                Rectangle r = hurtboxes[i];
//
//                int hdrawX = x + (int)(r.x*ss) - playerWidth/2;
//                if(facing == -1)hdrawX = x + playerWidth/2 - (int)(r.x*ss) -(int)(r.width* ss);
//
//                g.fillRect(hdrawX, r.y -200, (int)(r.width* ss), r.height);
//            }
//            g.setColor(new Color(255,255,0,100));
//            for(int i = 0; i < hitboxes.length; i ++){
//                Rectangle r = hitboxes[i];
//
//                int hdrawX = x + (int)(r.x*ss) - playerWidth/2;
//                if(facing == -1)hdrawX = x + playerWidth/2 - (int)(r.x*ss) -(int)(r.width* ss);
//
//                g.fillRect(hdrawX, r.y -200, (int)(r.width* ss), r.height);
//            }
//        }
        
        lastFrame = getFrame();
    }
    public void renderFrame(int frame,Graphics2D g){
        
        Point cut = Images.cuts.get(frame / 2);
        int cutX = cut.x;

        BufferedImage image = Images.all.get(frame + (1 - facing) / 2);
        
        int width = image.getWidth();
        float ss = 1;
        int playerWidth = 400;
        if(active(PowerUp.SUPERSTRETCH)){
            width = (int)(width*1.5f);
            playerWidth = (int)(playerWidth*1.5f);
            ss = 1.5f;
            cutX = (int)(cutX*1.5f);
        }
        
        int drawX = x + (int) cutX - playerWidth/2;
        if (facing == -1) {
            drawX = x + playerWidth/2 - (width) -  cutX;
        }
        
        if(!stun.isEmpty()){
            if(frameTimer % 2 == 0){
                jitter = Math.round((random.nextInt(2)*2-1)*stun.size()*2);
            }
        }
        else jitter = 0;
        
        if(!active(PowerUp.SUPERSTRETCH))
            g.drawImage(image, drawX + jitter, -200 + (int) cut.getY(),null);
        else
            g.drawImage(image, drawX + jitter, -200 + (int) cut.getY(),width, image.getHeight(),null);
    }
    
    public int getFrame(){
        int frame2;
        
        if(!stun.isEmpty()){
            frame2 = stun.getFirst();
        }
        else if (animation != Images.none) {
            frame2 = animation[frame];
        }
        else {
            if(idleFrame >= Images.idle[stance].length)idleFrame = 0;
            if(runningFrame >= Images.forward[stance].length)runningFrame = 0;
            
            if(runningDir != 0 && accFrame != 1 && runningFrame > Images.forward[stance].length)runningFrame = 0;
            frame2 = Images.idle[stance][idleFrame];
            if (runningDir == -1 && accFrame != 1) {
                frame2 = Images.backward[stance][runningFrame];
            } else if (runningDir == 1 && accFrame != 1) {
                frame2 = Images.forward[stance][runningFrame];
            }
        }
        return frame2;
    }
    
    public boolean checkCollision(SloppyJoeState opponent){
        
        
        float ss = 1;
        if(active(PowerUp.SUPERSTRETCH))ss = 1.5f;
        float oss = 1;
        if(opponent.active(PowerUp.SUPERSTRETCH))oss = 1.5f;
        
        Rectangle[] hitboxes = Hitboxes.hitboxes[opponent.getFrame()/2];
        if(hitboxes.length == 0)return false;
        
        Rectangle[] hurtboxes = Hitboxes.hurtboxes[getFrame()/2];
        
        for(int i = 0; i < hitboxes.length; i ++){
            Rectangle hitbox = new Rectangle(hitboxes[i]);
            
            hitbox.width = (int)(hitbox.width*oss);
            
            if(opponent.facing == 1) hitbox.x =  opponent.x + (int)(oss*hitbox.x) - (int)(oss*200);
            else hitbox.x = opponent.x + (int)(oss*200) - (int)(oss*hitbox.x) - (int)(oss*hitbox.width);

            for(int j = 0; j < hurtboxes.length; j ++){
                Rectangle hurtbox = new Rectangle(hurtboxes[j]);
                
                hurtbox.width = (int)(hurtbox.width*ss);
                
                if(facing == 1) hurtbox.x =  x + (int)(ss*hurtbox.x) - (int)(ss*200f);
                else hurtbox.x = x + (int)(ss*200f) - (int)(ss*hurtbox.x) -(int)(ss*hurtbox.width);

                if(hurtbox.intersects(hitbox)){
                    getHit(opponent, new Point(((hurtbox.x+hurtbox.width/2)*2+hitbox.x+hitbox.width/2)/3,
                            (hurtbox.y+hurtbox.height+hitbox.y+hitbox.height)/2));
                }
            }
        }
        
        return false;
    }
    public void getHit(SloppyJoeState opponent, Point intersection){
        if(!stun.isEmpty() || opponent.pause > 0 || opponent.attackDisabled || opponent.animation == Images.none)return;
        int oppStance = opponent.stance;
        int oppFrame = opponent.animation[opponent.frame];
        int hardness = 0;
        if(Arrays.asList(Images.med[oppStance]).contains(oppFrame))hardness = 1;
        if(Arrays.asList(Images.hard[oppStance]).contains(oppFrame))hardness = 2;
        if(animation != Images.none && Images.dodge[stance] == animation){
            opponent.clearAnim();
            switch(hardness){
                case 0:
                    opponent.animation = Images.lightMiss[oppStance];
                    break;
                case 1:
                    opponent.animation = Images.lightMiss[oppStance];
                    break;
                case 2:
                    opponent.animation = Images.lightMiss[oppStance];
                    break;
            }
            frameTimer = 10;
            opponent.frameTimer = 10;
            if(sound)game.game.audioManager.playSFX("Dodge.ogg");
            return;
        }
        
        int dmg = 0;
        String sfx = "";
        ArrayList<Integer> add = new ArrayList<>();
        
        switch (oppStance) {
            case 0:
                switch(hardness){
                    case 0:
                        sfx = "FrontKick" + random.nextInt(1,3);
                        switch(stance){
                            default:
                                dmg = 2;
                                add.addAll(Arrays.asList(Images.hit[stance][1]));
                                break;
                            case 2:
                                dmg = 3;
                                add.addAll(Arrays.asList(Images.hit[2][0]));
                                break;
                        }
                        break;
                    case 1:
                        sfx = "RoundKick";
                        switch(stance){
                            default:
                                dmg = 3;
                                add.addAll(Arrays.asList(Images.hit[stance][1]));
                                break;
                            case 2:
                                dmg = 6;
                                add.addAll(Arrays.asList(Images.hit[2][0]));
                                break;
                        }
                        break;
                    default:
                        switch(stance){
                            default:
                                sfx = "JumpKick1";
                                dmg = 5;
                                add.addAll(Arrays.asList(Images.hit[stance][1]));
                                break;
                            case 2:
                                sfx = "JumpKick2";
                                dmg = 18;
                                add.addAll(Arrays.asList(Images.hit[2][0]));
                                break;
                        }
                        break;
                    }
                break;
            case 1:
                switch(hardness){
                    case 0:
                        sfx = "Jab" + random.nextInt(1,4);
                        dmg = 1;
                        add.addAll(Arrays.asList(Images.hit[stance][0]));
                        break;
                    case 1:
                        sfx = "Cross";
                        dmg = 4;
                        add.addAll(Arrays.asList(Images.hit[stance][0]));
                        break;
                    case 2:
                        sfx = "Hook";
                        dmg = 8;
                        add.addAll(Arrays.asList(Images.hit[stance][0]));
                        break;
                }
                break;
            case 2:
                switch(hardness){
                    case 0:
                        sfx = "LowJab" + random.nextInt(1,4);
                        dmg = 2;
                        switch(stance){
                            case 1:
                                dmg = 1;
                                add.addAll(Arrays.asList(Images.hit[1][2]));
                                break;
                            default:
                                dmg = 1;
                                add.add(Images.idle[stance][0]);
                                break;
                        }
                        break;
                    case 1:
                        sfx = "Sweep" + random.nextInt(1,3);
                        switch(stance){
                            case 1:
                                dmg = 3;
                                add.addAll(Arrays.asList(Images.hit[1][2]));
                                break;
                            default:
                                add.add(Images.idle[stance][0]);
                                dmg = 1;
                                break;
                        }
                        break;
                    default:
                        switch(stance){
                            case 0:
                                sfx = "Uppercut1";
                                add.add(Images.idle[stance][0]);
                                dmg = 4;
                                break;
                            case 1:
                                sfx = "Uppercut2";
                                dmg = 10;
                                add.addAll(Arrays.asList(Images.hit[1][3]));
                                knockback = -1;
                                break;
                            default:
                                sfx = "Uppercut1";
                                dmg = 5;
                                add.addAll(Arrays.asList(Images.hit[2][0]));
                                break;
                        }
                        break;
                }
                break;
            default:
                break;
        }
        
        if(!add.isEmpty()){
            if(sound)game.game.audioManager.playSFX(sfx+".ogg");
            
            opponent.attackDisabled = true;
            
            boolean tank = false;
            boolean multi = false;
            for(int i = 0; i < powerUps.size(); i ++){
                PowerUp p = powerUps.get(i);
                tank = p.active && p.type == PowerUp.SUPERTANK;
                multi = p.active && p.type == PowerUp.MULTIJOE;
                p.add(4-dmg/6);
                
            }
            for(int i = 0; i < opponent.powerUps.size(); i ++){
                PowerUp p = opponent.powerUps.get(i);
                if(p.active && p.type == PowerUp.SUPERATTACK){
                    dmg = dmg*5+10;
                    p.active = false;
                    opponent.pause += 20;
                    game.screenShake = 20;
                    pause += 20;
                }
                opponent.powerUps.get(i).add(dmg/4);
            }
            
            if(tank)dmg = (dmg+1)/2;
            if(multi)dmg = Math.round((dmg)*2f/3f);
            
            if(!tank){
                stun.addAll(add);
            }

            if(opponent.x < x){
                facing = -1;
            }
            if(opponent.x > x){
                facing = 1;
            }
            if(!stun.contains(Images.idle[0][0])){
                if(!tank)
                    clearAnim();
                else{
                    pause = 5;
                    opponent.pause = 5;
                    game.screenShake = 8;
                }
            }
            else{
                if(animation != Images.none && animation.length > frame){
                    frame ++;
                    if(frame == animation.length){
                        clearAnim();
                    }
                }
            }
            frameTimer = 10;
            if(knockback >= 0)  knockback = 10;
            else knockback = 3;
            
            switch (hardness) {
                case 0:
                    if(random.nextInt(2) == 0)
                        game.hits.add(new ArrayList<>(Arrays.asList(Images.hits[0])));
                    else
                        game.hits.add(new ArrayList<>(Arrays.asList(Images.hits[2])));
                    break;
                case 1:
                    if(random.nextInt(2) == 0)
                        game.hits.add(new ArrayList<>(Arrays.asList(Images.hits[3])));
                    else
                        game.hits.add(new ArrayList<>(Arrays.asList(Images.hits[4])));
                    break;
                default:
                    if(random.nextInt(2) == 0)
                        game.hits.add(new ArrayList<>(Arrays.asList(Images.hits[5])));
                    else
                        if(random.nextInt(2) == 0)
                            game.hits.add(new ArrayList<>(Arrays.asList(Images.hits[3])));
                        else
                            game.hits.add(new ArrayList<>(Arrays.asList(Images.hits[4])));
                    break;
            }
            game.hitCenters.add(new Point(intersection.x+ random.nextInt(100)-50,intersection.y - 280 + random.nextInt(100)));
            
            if(copy) parent.takeDamage(dmg,opponent);
            else takeDamage(dmg,opponent);
                
        }
    }
    
    public void takeDamage(int damage, SloppyJoeState opp){
        health -= damage;
        if(!game.songStarted){
            
            if(sound)game.game.audioManager.playMusic("SloppyJoeSong1Intro.ogg", "SloppyJoeSong1Loop.ogg");
            game.songStarted = true;
        }
        if(health <= 0){
            if(playernum == 1)game.player1Extras = new ArrayList<>();
            else game.player2Extras = new ArrayList<>();
            game.game.audioManager.stopMusic();
            if(sound)game.game.audioManager.playSFX("SloppyJoeSong1Outro.ogg");
            health = 0;
            dead = true;
            pause = 30;
            opp.pause = 60;
            x+=-300*facing;
            clearAnim();
            animation = Images.knockout[0];
        }
    }
    
    public boolean active(int type){
        
        for(int i = 0; i < powerUps.size(); i ++){
            PowerUp p = powerUps.get(i);
            if(p.active && p.type == type)return true;
        }
        return false;
    }
}
