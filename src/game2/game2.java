package game2;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.*;
import static javax.swing.WindowConstants.*;

public class game2 {
    
    public static void main(String[] args) throws IOException{
        
        final BufferedImage img = Assets.load("track.png");
        final BufferedImage carImg = Assets.load("car.png");
        
        // Check images
        if (img == null || carImg == null) {
            System.out.println("Images could not be loaded!");
            return;
        }

        // Initialize track collision detection
        gameLogic.initializeTrack(img, carImg);

        
        DrawObject gamebg = new DrawObject(img,carImg);
            
        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(EXIT_ON_CLOSE);
        frame.setSize(400, 400);
        frame.add(gamebg);

        
        
        Set<String> pressedKeys = new HashSet<>();
        JComponent root = frame.getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();
        

        String[] keys = {"W", "A", "S", "D"};
        for (String key : keys) {
            String pressName = "press_" + key;
            String releaseName = "release_" + key;

            im.put(KeyStroke.getKeyStroke("pressed " + key), pressName);
            im.put(KeyStroke.getKeyStroke("released " + key), releaseName);

            am.put(pressName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pressedKeys.add(key);
                }
            });

            am.put(releaseName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pressedKeys.remove(key);
                }
            });
        }

        
        int speed = 6;
        Timer gameLoop = new Timer(16, e -> {
            gameLogic.gameUpdate(pressedKeys, speed,gamebg.getWidth(),gamebg.getHeight());
            System.out.println("camx=" +variables.camX);
            System.out.println("camy=" +variables.camY);
            gamebg.repaint();
            
            if (gameLogic.gameOver) {
                ((Timer) e.getSource()).stop();
            }
        });
        frame.setLocationRelativeTo(null);

        frame.setVisible(true);


        // Get actual game panel dimensions
        int viewW = gamebg.getWidth();
        int viewH = gamebg.getHeight();


       // Calculate starting position relative to actual image size
        int startX = (int) (img.getWidth() * 0.315);
        int startY = (int) (img.getHeight() * 0.257);


        // Position camera
        variables.camX = startX - viewW / 2;
        variables.camY = startY - viewH / 2;


        // Initial direction
        variables.angle = 0;


        // Reset game
        gameLogic.gameOver = false;


        // Display initial screen
        gamebg.repaint();


        // Start game
        gameLoop.start();


    }   
        
} 
    
