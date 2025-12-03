package Main;

import java.util.ArrayList;

public class Order {
    private ArrayList<CakePicture> items; 
    private double discountPercentage = 0.0;
    
    public Order() {
        items = new ArrayList<>();
    }
    
    public void addItem(CakePicture cake) {
        items.add(cake);
    }
    
    public ArrayList<CakePicture> getItems() {
        return items;
    }

    public void clearItems() {
        items.clear();
        discountPercentage = 0.0;
    }

    public void setDiscountPercentage(double percentage) {
        this.discountPercentage = percentage;
    }
    
    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public double calculateSubtotal() {
        double subtotal = 0.0;
        for (CakePicture cake : items) {
            subtotal += cake.getPrice();
        }
        return subtotal;
    }
    
    public double calculateTotal() {
        double subtotal = calculateSubtotal();
        double discountAmount = subtotal * discountPercentage;
        return subtotal - discountAmount;
    }
}