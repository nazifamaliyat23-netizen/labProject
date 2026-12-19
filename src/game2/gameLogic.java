package game2;

//import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Set;
import javax.swing.JOptionPane;


public class gameLogic {
    
    static boolean gameOver = false;

    static BufferedImage carImg;
    static BufferedImage track;


    // Initialize track and car
    public static boolean initializeTrack(BufferedImage img, BufferedImage car) {

        if (img == null || car == null) {
            System.out.println("Images not found!");
            return false;
        }

        track = img;
        carImg = car;

        gameOver = false;

        return true;
    }


    // Check whether a pixel belongs to the gray road
    public static boolean isRoadPixel(int x, int y) {

        if (x < 0 || y < 0 ||
            x >= track.getWidth() ||
            y >= track.getHeight()) {

            return false;
        }

        int rgb = track.getRGB(x, y);

        int r = (rgb >> 16) & 0xff;
        int g = (rgb >> 8) & 0xff;
        int b = rgb & 0xff;

        // Gray road color detection
        return Math.abs(r - 89) <= 15&& Math.abs(g - 90) <= 15&& Math.abs(b - 99) <= 15;
    }


    // Collision detection
    public static boolean isOnTrack(int viewW,int viewH) {

        double carX =variables.camX + viewW / 2.0;

        double carY =variables.camY + viewH / 2.0;


        // Car collision dimensions
        double halfW =carImg.getWidth() * 0.45;

        double halfH =carImg.getHeight() * 0.45;


        double cos = Math.cos(variables.angle);
        double sin = Math.sin(variables.angle);


        // Check 77 points on the car
        for (int i = 0; i <= 10; i++) {

            for (int j = 0; j <= 6; j++) {

                double localX =(-halfW + (2 * halfW * i / 10.0));

                double localY =(-halfH + (2 * halfH * j / 6.0));


                // Rotate collision points
                double rotatedX =localX * cos - localY * sin;

                double rotatedY =localX * sin + localY * cos;
 

                int x = (int) Math.round(carX + rotatedX);

                int y = (int) Math.round(carY + rotatedY);


                // Check whether car touches the border
                if (!isRoadPixel(x, y)) {
                    return false;
                }

            }
        }

        return true;
    }


    // Game update
    public static void gameUpdate(Set<String> pressedKeys,double speed, int viewW,int viewH) {

        if (gameOver) {
            return;
        }

        int dx = 0;
        int dy = 0;


        // WASD controls
        if (pressedKeys.contains("W")) {
            dy -= speed;
        }

        if (pressedKeys.contains("S")) {
            dy += speed;
        }

        if (pressedKeys.contains("A")) {
            dx -= speed;
        }

        if (pressedKeys.contains("D")) {
            dx += speed;
        }


        // Do not check collision when stationary
        if (dx == 0 && dy == 0) {
            return;
        }


        // Normalize diagonal movement
        if (dx != 0 && dy != 0) {

            dx = (int) Math.round(dx / Math.sqrt(2));

            dy = (int) Math.round(dy / Math.sqrt(2));
        }


        // Save previous position
        int oldX = variables.camX;
        int oldY = variables.camY;

        double oldAngle = variables.angle;


        // Change car direction
        variables.angle = Math.atan2(dy, dx);


        // Move the track
        variables.camX += dx;
        variables.camY += dy;


        // Detect collision
        if (!isOnTrack(viewW, viewH)) {

            // Restore previous position
            variables.camX = oldX;
            variables.camY = oldY;

            variables.angle = oldAngle;


            // Game Over
            gameOver = true;

            JOptionPane.showMessageDialog(
                    null,
                    "GAME OVER!\n"
                    + "Your car touched the track boundary!",
                    "Race Over",
                    JOptionPane.INFORMATION_MESSAGE);

        }

    }

}
