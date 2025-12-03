package Main;

import java.awt.*;
import javax.swing.*;
import java.util.ArrayList;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class BarakahBakes {

    // --- GLOBAL/CLASS VARIABLES ---
    private static Order currentOrder = new Order(); 
    private static JTextArea cartTextArea;
    private static JLabel subtotalLabel;
    private static JLabel totalLabel;
    private static JTextField discountCodeField;

    // Helper method to create the list of cake data (The Model Data)
    private static ArrayList<CakePicture> initializeMenu() {
        ArrayList<CakePicture> cakes = new ArrayList<>();
        
        // Cake Name, Flavor, Price (in Taka), Image Path
        cakes.add(new CakePicture("Chocolate Truffle", "Chocolate", 1200.0, "images/Truffles.jpg"));
        cakes.add(new CakePicture("Roshmalai Cake", "Roshmolai", 1100.0, "images/roshmolai.jpg"));
        cakes.add(new CakePicture("Black Forest", "Cherry & Cream", 1050.0, "images/Blackforest.jpg"));
        cakes.add(new CakePicture("Vanilla Cake", "Vanilla", 800.0, "images/vanilla.jpg"));
        cakes.add(new CakePicture("Butterscotch Delight", "Butterscotch", 950.0, "images/Butterscotch.jpg"));
        cakes.add(new CakePicture("Caramel Crunch", "Caramel", 1300.0, "images/caramel.jpg"));
        cakes.add(new CakePicture("White Forest", "Cherry & WhiteChocolate", 1150.0, "images/white.jpg"));
        cakes.add(new CakePicture("Mini Tub Cakes", "Chocolate", 290.0, "images/tub cake.jpg"));
        cakes.add(new CakePicture("Brownie Box", "Chocolaty & Nutty", 350.0, "images/brownie.jpg"));
        
        return cakes;
    }

    // --- Helper function to refresh the order display ---
    private static void updateOrderSummary() {
        // 1. Update the list of items
        StringBuilder cartContent = new StringBuilder("ITEMS:\n");
        for (CakePicture cake : currentOrder.getItems()) {
            cartContent.append("- ").append(cake.getName()).append(" (৳").append(String.format("%.2f", cake.getPrice())).append(")\n");
        }
        cartTextArea.setText(cartContent.toString());

        // 2. Update the totals
        double subtotal = currentOrder.calculateSubtotal();
        double total = currentOrder.calculateTotal();
        
        subtotalLabel.setText("Subtotal: ৳" + String.format("%.2f", subtotal));

        // Display applied discount if applicable
        String discountText = "";
        if (currentOrder.getDiscountPercentage() > 0) {
             discountText = String.format(" (%.0f%% off)", currentOrder.getDiscountPercentage() * 100);
        }

        totalLabel.setText("FINAL TOTAL" + discountText + ": ৳" + String.format("%.2f", total));
    }
    
    // --- FEEDBACK DIALOG METHOD WITH FILE SAVING ---
    private static void showFeedbackDialog(JFrame parentFrame) {
        JDialog feedbackDialog = new JDialog(parentFrame, "🍰 Give Feedback", true);
        feedbackDialog.setSize(400, 300);
        feedbackDialog.setLayout(new BorderLayout(10, 10));
        
        JPanel inputPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(20);
        inputPanel.add(new JLabel("Your Name (Optional):"));
        inputPanel.add(nameField);
        
        JTextArea commentArea = new JTextArea(5, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JScrollPane commentScrollPane = new JScrollPane(commentArea);
        
        JButton submitButton = new JButton("Submit Feedback");
        
        submitButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String comment = commentArea.getText().trim();
            
            if (comment.isEmpty()) {
                JOptionPane.showMessageDialog(feedbackDialog, 
                    "Please enter your comments before submitting.", 
                    "Missing Comment", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // --- FILE SAVING LOGIC (Appends to feedback_log.txt) ---
            String feedbackEntry = "--- Feedback ---\n"
                                 + "Timestamp: " + new java.util.Date() + "\n"
                                 + "Name: " + (name.isEmpty() ? "Anonymous" : name) + "\n"
                                 + "Comment: " + comment + "\n";
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("feedback_log.txt", true))) {
                writer.write(feedbackEntry);
                writer.newLine(); 
                
                String thanksMessage = "Thank you for your valuable feedback, ";
                thanksMessage += name.isEmpty() ? "customer!" : name + "!";

                JOptionPane.showMessageDialog(parentFrame, 
                    thanksMessage + "\nYour comment has been recorded and saved.", 
                    "Feedback Received", JOptionPane.INFORMATION_MESSAGE);
                    
                feedbackDialog.dispose();

            } catch (Exception fileException) {
                JOptionPane.showMessageDialog(parentFrame, 
                    "Error saving feedback to file: " + fileException.getMessage(), 
                    "File Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        feedbackDialog.add(inputPanel, BorderLayout.NORTH);
        feedbackDialog.add(commentScrollPane, BorderLayout.CENTER);
        feedbackDialog.add(submitButton, BorderLayout.SOUTH);
        
        feedbackDialog.setLocationRelativeTo(parentFrame);
        feedbackDialog.setVisible(true);
    }
    // ------------------------------------

    // --- NEW METHOD TO DISPLAY SAVED FEEDBACK LOG ---
    private static void showFeedbackLog(JFrame parentFrame) {
        JDialog logDialog = new JDialog(parentFrame, "Saved Feedback Log", true);
        logDialog.setSize(500, 400);
        logDialog.setLayout(new BorderLayout());

        JTextArea logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        try (BufferedReader reader = new BufferedReader(new FileReader("feedback_log.txt"))) {
            StringBuilder content = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            
            if (content.length() == 0) {
                logArea.setText("No feedback records found yet.");
            } else {
                logArea.setText(content.toString());
            }

        } catch (java.io.FileNotFoundException e) {
            logArea.setText("The feedback log file (feedback_log.txt) has not been created yet.");
        } catch (IOException e) {
            logArea.setText("Error reading the feedback log file: " + e.getMessage());
        }

        logDialog.add(new JScrollPane(logArea), BorderLayout.CENTER);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> logDialog.dispose());
        logDialog.add(closeButton, BorderLayout.SOUTH);

        logDialog.setLocationRelativeTo(parentFrame);
        logDialog.setVisible(true);
    }
    // ------------------------------------


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("🍰 Barakah Bakes");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 750); 
            frame.setLayout(new BorderLayout());

            ArrayList<CakePicture> cakeList = initializeMenu();
            
            Color bakeryBackground = new Color(255, 192, 203); // Pink background

            // --- 1. Menu Panel (Left/Center) ---
            JPanel menuWrapperPanel = new JPanel(new BorderLayout());
            menuWrapperPanel.setBackground(bakeryBackground); 
            
            // --- HEADER PANEL (TITLE + FEEDBACK BUTTONS) ---
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(255, 248, 220)); 

            JLabel titleLabel = new JLabel("Our Premium Cakes and Prices", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
            titleLabel.setForeground(new Color(51, 0, 0)); 
            titleLabel.setOpaque(true);
            titleLabel.setBackground(headerPanel.getBackground());
            headerPanel.add(titleLabel, BorderLayout.CENTER); 
            
            // Panel to hold buttons on the East side
            JPanel eastButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
            eastButtonPanel.setBackground(headerPanel.getBackground());
            
            // 1. Give Feedback Button
            JButton feedbackButton = new JButton("⭐ Give Feedback");
            feedbackButton.setFont(new Font("Arial", Font.PLAIN, 14));
            feedbackButton.addActionListener(e -> showFeedbackDialog(frame));
            eastButtonPanel.add(feedbackButton);

            // 2. View Feedback Log Button
            JButton viewLogButton = new JButton("📄 View Feedback Log");
            viewLogButton.setFont(new Font("Arial", Font.PLAIN, 14));
            viewLogButton.addActionListener(e -> showFeedbackLog(frame)); 
            eastButtonPanel.add(viewLogButton);
            
            headerPanel.add(eastButtonPanel, BorderLayout.EAST); 
            menuWrapperPanel.add(headerPanel, BorderLayout.NORTH);
            // --- END HEADER PANEL ---


            JPanel contentPanel = new JPanel(new GridLayout(0, 3, 20, 20));
            contentPanel.setBackground(bakeryBackground); 
            contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            for (CakePicture cake : cakeList) {
                JPanel itemPanel = new JPanel();
                itemPanel.setLayout(new BorderLayout()); 
                itemPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 160), 2)); 
                itemPanel.setBackground(Color.WHITE); 

                JLabel imageLabel = new JLabel(cake.getScaledIcon(), SwingConstants.CENTER);
                
                String details = "<html><center><b>" + cake.getName() + "</b> (" + cake.getFlavor() + ")<br>" 
                               + "<span style='color: green; font-size: 14pt;'>৳" + String.format("%.2f", cake.getPrice()) + "</span></center></html>";
                            
                JLabel detailLabel = new JLabel(details, SwingConstants.CENTER);
                detailLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));

                // Add to Cart Button with Color
                JButton addButton = new JButton("Add to Cart");
                addButton.setBackground(new Color(255, 255, 255)); // Forest Green
                addButton.setForeground(Color.BLACK); 
                addButton.setFont(new Font("Arial", Font.BOLD, 12));
                
                addButton.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        currentOrder.addItem(cake);
                        updateOrderSummary();
                    }
                });
                
                itemPanel.add(imageLabel, BorderLayout.CENTER);
                itemPanel.add(detailLabel, BorderLayout.SOUTH);
                itemPanel.add(addButton, BorderLayout.NORTH); 
                
                contentPanel.add(itemPanel);
            }

            menuWrapperPanel.add(new JScrollPane(contentPanel), BorderLayout.CENTER); 
            frame.add(menuWrapperPanel, BorderLayout.CENTER);


            // --- 2. Order Summary Panel (Right Side - Update 3) ---
            JPanel orderPanel = new JPanel();
            orderPanel.setLayout(new BoxLayout(orderPanel, BoxLayout.Y_AXIS));
            orderPanel.setPreferredSize(new Dimension(300, 700)); 
            orderPanel.setBorder(BorderFactory.createTitledBorder("🛒 Order Summary"));
            orderPanel.setBackground(new Color(255, 248, 220)); 

            cartTextArea = new JTextArea(15, 25);
            cartTextArea.setEditable(false);
            cartTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane cartScrollPane = new JScrollPane(cartTextArea);
            cartScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

            // Discount Input
            JPanel discountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            discountPanel.setBackground(orderPanel.getBackground()); 
            discountPanel.add(new JLabel("Offer Code:"));
            discountCodeField = new JTextField(10);
            JButton applyDiscountButton = new JButton("Apply");
            applyDiscountButton.setBackground(new Color(139, 0, 0)); 
            applyDiscountButton.setForeground(Color.WHITE);          
            discountPanel.add(discountCodeField);
            discountPanel.add(applyDiscountButton);
            discountPanel.setAlignmentX(Component.LEFT_ALIGNMENT); // Critical for visibility

            subtotalLabel = new JLabel("Subtotal: ৳0.00");
            totalLabel = new JLabel("FINAL TOTAL: ৳0.00");
            totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
            
            subtotalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            applyDiscountButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String code = discountCodeField.getText().trim();
                    if (code.equalsIgnoreCase("BARAKAH10")) {
                        currentOrder.setDiscountPercentage(0.10);
                        JOptionPane.showMessageDialog(frame, "🎉 10% Discount Applied!", "Offer Accepted", JOptionPane.INFORMATION_MESSAGE);
                    } else if (code.equalsIgnoreCase("BARAKAH20")) {
                        currentOrder.setDiscountPercentage(0.20);
                        JOptionPane.showMessageDialog(frame, "🎉 20% Discount Applied!", "Offer Accepted", JOptionPane.INFORMATION_MESSAGE);
                    } 
                    else {
                        currentOrder.setDiscountPercentage(0.0);
                        JOptionPane.showMessageDialog(frame, "Invalid or Expired Code.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    updateOrderSummary();
                }
            });

            // Final components added to the Order Panel
            orderPanel.add(cartScrollPane);
            orderPanel.add(Box.createVerticalStrut(10)); 
            
            // FIX: Ensure alignment and adding is correct for the Discount Panel
            discountPanel.setAlignmentX(Component.LEFT_ALIGNMENT); 
            orderPanel.add(discountPanel); 
            
            orderPanel.add(Box.createVerticalStrut(20)); // Large spacer after discount input
            orderPanel.add(subtotalLabel);
            orderPanel.add(Box.createVerticalStrut(5));
            orderPanel.add(totalLabel);

            JButton checkoutButton = new JButton("Proceed to Checkout");
            checkoutButton.setFont(new Font("Arial", Font.BOLD, 14)); 
            checkoutButton.setBackground(new Color(255, 165, 0)); 
            checkoutButton.setForeground(new Color(50, 50, 50));     
            checkoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            orderPanel.add(Box.createVerticalStrut(20)); 
            orderPanel.add(checkoutButton);
            
            checkoutButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    double finalTotal = currentOrder.calculateTotal();
                    
                    if (finalTotal > 0 && currentOrder.getItems().size() > 0) {
                        String confirmationMessage = "Order Confirmed!\n"
                                + "-------------------------------\n"
                                + "Total Items: " + currentOrder.getItems().size() + "\n"
                                + "Final Amount Due: ৳" + String.format("%.2f", finalTotal) + "\n"
                                + "Thank you for shopping with Barakah Bakes!";
                        
                        JOptionPane.showMessageDialog(frame, confirmationMessage, 
                                "Order Successful! 🎉", JOptionPane.INFORMATION_MESSAGE);

                        currentOrder.clearItems();
                        discountCodeField.setText("");
                        updateOrderSummary();
                        
                    } else if (currentOrder.getItems().size() == 0) {
                        JOptionPane.showMessageDialog(frame, "Your cart is empty. Please add some delicious cakes!", 
                                "Checkout Error", JOptionPane.WARNING_MESSAGE);
                    }
                }
            });
            
            frame.add(orderPanel, BorderLayout.EAST);
            
            updateOrderSummary(); 

            frame.setLocationRelativeTo(null); 
            frame.setVisible(true);
        });
    }
}