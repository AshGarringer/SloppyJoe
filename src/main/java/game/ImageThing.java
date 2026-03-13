package game;

import engine.files.FileLoader;
import engine.logic.Calcs;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.*;
import java.io.File;
import java.io.IOException;

public class ImageThing {

    public static void main(String[] args) {
        
        convertAnimation("up/idle/", 6);
        convertAnimation("up/light/", 3);
        convertAnimation("up/lightMiss/", 4);
        convertAnimation("up/medium/", 4);
        convertAnimation("up/mediumMiss/", 4);
        convertAnimation("up/hard/", 6);
        convertAnimation("up/hardMiss/", 5);
        convertAnimation("up/dodge/", 4);
        convertAnimation("up/head/", 2);
        convertAnimation("up/body/", 2);
        convertAnimation("up/forward/", 4);
        convertAnimation("up/backward/", 4);
        
        convertAnimation("middle/idle/", 6);
        convertAnimation("middle/light/", 2);
        convertAnimation("middle/lightMiss/", 4);
        convertAnimation("middle/medium/", 4);
        convertAnimation("middle/mediumMiss/", 4);
        convertAnimation("middle/hard/", 6);
        convertAnimation("middle/hardMiss/", 4);
        convertAnimation("middle/dodge/", 2);
        convertAnimation("middle/head/", 2);
        convertAnimation("middle/body/", 2);
        convertAnimation("middle/legs/", 3);
        convertAnimation("middle/crotch/", 3);
        
        convertAnimation("down/idle/", 4);
        convertAnimation("down/light/", 1);
        convertAnimation("down/lightMiss/", 2);
        convertAnimation("down/medium/", 3);
        convertAnimation("down/mediumMiss/", 4);
        convertAnimation("down/hard/", 4);
        convertAnimation("down/hardMiss/", 2);
        convertAnimation("down/dodge/", 4);
        convertAnimation("down/head/", 2);
        convertAnimation("down/forward/", 2);
        convertAnimation("down/backward/", 2); 
        
        convertAnimation("knockout/start/", 12);  
        convertAnimation("knockout/loop/", 6);  
        convertAnimation("healthbars/p1/", 3);  
        convertAnimation("healthbars/p2/", 3);  
    }
    
    public static void convertAnimation(String path, int length){
        String output = ""; 
        for(int i = 0; i < length; i ++){
            output = output + convertFile("resources/animations/"+path+Calcs.fillInt(i));
        }
        output = output.substring(0, output.length()-1);
        FileLoader.reWriteLocalFile(output,"resources/animations/"+path+"cuts.txt");
    }
    
    public static String convertFile(String path){
        System.out.println(path+".png");
        File inputFile = new File(path + ".png");
        File outputFile = new File(path + "converted.png");
        File flippedOutputFile = new File(path + "flipped.png");
        
        try {
            // 1. Load original image
            BufferedImage original = ImageIO.read(inputFile);
            if (original == null) {
                throw new IOException("Could not read image.png");
            }

            int width = original.getWidth();
            int height = original.getHeight();
            
            int startx = 400;
            int starty = 400;
            int endx = 0;
            int endy = 0;
            
            for(int x = 0; x < original.getWidth(); x ++){
                for(int y = 0; y < original.getHeight(); y ++){
                    if(new Color(original.getRGB(x, y),true).getAlpha() >= 10){
                        if(startx > x)startx = x;
                        if(starty > y)starty = y;
                        if(endx < x)endx = x;
                        if(endy < y)endy = y;
                    }
                }
            }

            // 2. Create a grayscale + alpha image (8-bit gray, 8-bit alpha)
            ColorSpace grayCS = ColorSpace.getInstance(ColorSpace.CS_GRAY);
            int[] nBits = {8, 8}; // gray + alpha

            ColorModel colorModel = new ComponentColorModel(
                    grayCS,
                    nBits,
                    true,              // has alpha
                    false,             // not premultiplied
                    Transparency.TRANSLUCENT,
                    DataBuffer.TYPE_BYTE
            );

            WritableRaster raster = Raster.createInterleavedRaster(
                    DataBuffer.TYPE_BYTE,
                    endx-startx,
                    endy-starty,
                    2,                  // gray + alpha
                    null
            );

            BufferedImage grayAlphaImage = new BufferedImage(
                    colorModel,
                    raster,
                    false,
                    null
            );

            Graphics2D g = grayAlphaImage.createGraphics();
            
            g.drawImage(original, -startx, -starty, null);
            g.dispose();
            
            ImageIO.write(grayAlphaImage, "png", outputFile);
            
            
            WritableRaster raster2 = Raster.createInterleavedRaster(
                    DataBuffer.TYPE_BYTE,
                    endx-startx,
                    endy-starty,
                    2,                  // gray + alpha
                    null
            );

            BufferedImage flippedGrayAlphaImage = new BufferedImage(
                    colorModel,
                    raster2,
                    false,
                    null
            );

            Graphics2D g2 = flippedGrayAlphaImage.createGraphics();
            g2.scale(-1, 1);
            
            g2.drawImage(original, -endx, -starty, null);
            g2.dispose();
            
            ImageIO.write(flippedGrayAlphaImage, "png", flippedOutputFile);

            return startx + "," + starty + "-";

        } catch (IOException e) {
            return "";
        }
    }
}