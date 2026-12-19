package game2;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.io.InputStream;

public interface Assets {
   
    
      static BufferedImage load(String path){
          try {

            // Check project folder
            File file = new File(path);

            if (file.exists()) {

                BufferedImage image = ImageIO.read(file);

                if (image != null) {
                    System.out.println("Loaded: " + file.getAbsolutePath());
                    return image;
                }
            }


            // Check game2 package
            try (InputStream input =Assets.class.getResourceAsStream("/game2/" + path)) {

                if (input != null) {
                    return ImageIO.read(input);
                }
            }


            System.out.println("Image not found: " + path);

            return null;

        } catch (IOException e) {

            e.printStackTrace();
            return null;

        }
      }
    
}
