package Main;

import javax.swing.*;
import java.awt.Image; 

public class CakePicture {

    private String name;
    private String flavor;
    private double price;
    private String imagePath;
    private ImageIcon scaledIcon; // Cache the scaled image

    public CakePicture(String name, String flavor, double price, String imagePath) {
        this.name = name;
        this.flavor = flavor;
        this.price = price;
        this.imagePath = imagePath;
    }

    public String getName() {
        return name;
    }

    public String getFlavor() {
        return flavor;
    }

    public double getPrice() {
        return price;
    }

    public String getImagePath() {
        return imagePath;
    }

    // Corrected method to load and scale the image only once.
    public ImageIcon getScaledIcon() {
        // If the icon hasn't been created yet, create it.
        if (scaledIcon == null) {
            // Load the original image
            ImageIcon original = new ImageIcon(imagePath);

            // Check if the image was loaded successfully (width > 0)
            if (original.getIconWidth() > 0) {
                scaledIcon = new ImageIcon(
                    original.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH)
                );
            } else {
                // Return null or a placeholder image if loading failed
                System.err.println("Error: Image not found at path: " + imagePath);
                scaledIcon = null; 
            }
        }
        return scaledIcon;
    }
}