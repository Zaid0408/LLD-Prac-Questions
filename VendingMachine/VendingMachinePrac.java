package VendingMachine;
import java.util.*;
/*
1. Problem statement
Design a Vending Machine that allows customers to purchase products such as snacks and beverages.

The machine should maintain product inventory, accept payments, process purchases, and dispense products.
2. Initial functional requirements
1. The machine should display available products along with their prices.
2. Each product should have an identifier, name, price, and available quantity.
3. Customers should be able to select a product.
4. The machine should accept cash payments.
5. The machine should support card payments.
6. The machine should verify whether sufficient payment has been received.
7. If payment is successful, the machine should dispense the selected product.
8. If the payment exceeds the product price, the machine should return the change.
9. If a product is unavailable, the purchase should not proceed.
10. The machine should maintain updated inventory after every successful purchase.

Implement STATE Pattern to manage the different states for the vending Machine . The states are as follows :
1. Idle State : The machine is waiting for a customer to select a product.
2. Has Selection State : The customer has selected a product, and the machine is waiting for payment.
3. Has Payment State : The customer has made a payment, and the machine is ready to dispense the product.
4. Dispensing State : The machine is dispensing the selected product to the customer.
5. Out of Stock State : The selected product is out of stock, and the machine

Strategy to handle Payment:
1. Cash payment : Assume sufficient cash is available in the machine to return change. The machine should accept cash payments and verify whether sufficient payment has been received.
2. Card payment : The machine should support card payments and verify whether sufficient payment has been received
*/

//Entities :
// 1. Product 
class Product {
    private long id;
    private String name;
    private double price;

    public Product(long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}

class Inventory{
    private Map<Long, Integer> productQuantities; // Map of product ID to available quantity

    public Inventory() {
        this.productQuantities = new HashMap<>();
    }
    void addProduct(Product product, int quantity) {
        productQuantities.put(product.getId(), quantity);
    }
    void removeproduct(Product product, int quantity)
    {
        if(!productQuantities.containsKey(product.getId()))
        {
            throw new IllegalArgumentException("Product not found in inventory");
        }
        int currentQuantity= productQuantities.getOrDefault(product.getId(), 0);
        if(currentQuantity<quantity)
        {
            throw new IllegalArgumentException("Insufficient quantity in inventory");
        }
        System.out.println("Removing "+quantity+" of product "+product.getName()+" from inventory");
        productQuantities.put(product.getId(), currentQuantity-quantity);
    }
}

class Cart{
    private Map<Product, Integer> items; // Map of product to quantity
    private double total=0.0;

    public Cart() {
        this.items = new HashMap<>();
    }
    void addItem(Product product, int quantity) {
        items.put(product, items.getOrDefault(product, 0) + quantity);
    }
    void removeItem(Product product, int quantity) {
        if (!items.containsKey(product)) {
            throw new IllegalArgumentException("Product not found in cart");
        }
        int currentQuantity = items.get(product);
        if (currentQuantity < quantity) {
            throw new IllegalArgumentException("Insufficient quantity in cart");
        }
        System.out.println("Removing " + quantity + " of product " + product.getName() + " from cart");
        items.put(product, currentQuantity - quantity);
    }
    double calculateTotal(){
        
        for(Map.Entry<Product,Integer> ent: items.entrySet())
        {
            total += ent.getKey().getPrice() * ent.getValue();
        }
        return total;
    }
}

// strategy for Payment:
interface PaymentStrategy {
    boolean pay(double amount);
}

class CashPaymentStrategy implements PaymentStrategy{
    @Override
    public boolean pay(double amount)
    {
        // Implement cash payment logic here
        System.out.println("Processing cash payment of amount: " + amount);
        System.out.println("Returning the change if any");
        System.out.println("Payment successful");
        return true; // Assume payment is successful
    }
}

class CardPaymentStrategy implements PaymentStrategy{
    @Override
    public boolean pay(double amount)
    {
        // Implement card payment logic here
        System.out.println("Processing card payment of amount: " + amount);
        System.out.println("Returning the change if any");
        System.out.println("Payment successful");
        return true; // Assume payment is successful
    }
}

class PaymentStrategyFactory{
    private PaymentStrategy instance;
    public PaymentStrategyFactory(PaymentStrategy strategy)
    {
        this.instance=strategy;
    }
    public PaymentStrategy getPaymentStrategy()
    {
        return this.instance;
    }
    public void setPaymentStrategy(PaymentStrategy strategy)
    {
        this.instance=strategy;
    }

}

public class VendingMachinePrac {
    public static void main(String[] args)
    {

    }
}
