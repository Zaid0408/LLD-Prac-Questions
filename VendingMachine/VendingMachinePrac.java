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
    void removeProduct(Product product, int quantity)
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
    boolean checkAvailablity(Product product, int quantity)
    {
        if(!productQuantities.containsKey(product.getId()))
        {
            System.out.println("Product not found in inventory");
            return false;
        }
        int currentQuantity= productQuantities.getOrDefault(product.getId(), 0);
        if(currentQuantity<quantity)
        {
            System.out.println("Insufficient quantity in inventory for product "+product.getName());
            return false;
        }
        return true;
    }
}

class Cart{
    private Map<Product, Integer> items; // Map of product to quantity
    // This map is incorrect because we are using Product as key and Product is not immutable and also we are not overriding equals and hashcode methods in Product class. 
    // So , we will use Inventory class to check the availability of product in inventory and then add it to cart.
    private Inventory inventory;

    public Cart(Inventory inventory) {
        this.items = new HashMap<>();
        this.inventory = inventory;
    }
    void addItem(Product product, int quantity) {
        if (!inventory.checkAvailablity(product, quantity)) {
            throw new IllegalArgumentException("Insufficient quantity in inventory for product " + product.getName());
        }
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
        int newQuantity = currentQuantity - quantity;
        if(newQuantity == 0) {
            items.remove(product);
        } else {
            items.put(product, newQuantity);
        }
        // think of a way to solve : For every removal of quantity from cart , do we need to update inventory everytime?
        // For now , we will return the removed quantity back to inventory , but not sure if this is the best approach.
        inventory.addProduct(product, quantity); // Return the removed quantity back to inventory
    }
    double calculateTotal(){
        double total=0.0;
        for(Map.Entry<Product,Integer> ent: items.entrySet())
        {
            if(!inventory.checkAvailablity(ent.getKey(), ent.getValue()))
            {
                throw new IllegalStateException("Insufficient quantity in inventory for product, Cannot calculate amount " + ent.getKey().getName());
            }
            total += ent.getKey().getPrice() * ent.getValue();
        }
        if(total<=0.0){
            System.out.println("Cart is empty or total amount is invalid");
            return -1;
        }
        return total;
    }
    Map<Product, Integer> getItems() {
        return items;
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
        System.out.println("Cash payment accepted.");
        return true; // Assume payment is successful
    }
}

class CardPaymentStrategy implements PaymentStrategy{
    @Override
    public boolean pay(double amount)
    {
        // Implement card payment logic here
        System.out.println("Processing card payment of amount: " + amount);
        System.out.println("Card payment approved.");
        return true; // Assume payment is successful
    }
}

class PaymentProcessor{
    private PaymentStrategy instance;
    public PaymentProcessor(PaymentStrategy strategy)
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

    public boolean pay(double amount)
    {
        return this.instance.pay(amount);
    }

}

interface VendingState {
    VendingState idleState(VendingMachine machine);
    VendingState selectingProductState(VendingMachine machine, Product product, int quantity);
    VendingState hasPaymentState(VendingMachine machine);
    VendingState dispenseProduct(VendingMachine machine);
}

class VendingMachine{
    private VendingState currentState;
    private Inventory inventory;
    private Cart cart;
    private PaymentProcessor paymentProcessor;

    private VendingState idleState;
    private VendingState selectingProductState;
    private VendingState hasPaymentState;
    private VendingState dispenseProductState;

    public VendingMachine(Inventory inventory, PaymentStrategy paymentStrategy) {
        this.inventory = inventory;
        this.cart = new Cart(inventory);
        this.paymentProcessor = new PaymentProcessor(paymentStrategy);

        this.idleState = new IdleState();
        this.selectingProductState = new SelectingProductState();
        this.hasPaymentState = new HasPaymentState();
        this.dispenseProductState = new DispenseProductState();

        this.currentState = idleState; // Initial state is Idle
    }
    VendingState getCurrentState() {
        return currentState;
    }
    VendingState getIdleState() {
        return idleState;
    }
    VendingState getSelectingProductState() {
        return selectingProductState;
    }
    VendingState getHasPaymentState() {
        return hasPaymentState;
    }
    VendingState getDispenseProductState() {
        return dispenseProductState;
    }
    void setState(VendingState state) {
        this.currentState = state;
    }
    void idleState() {
        currentState= currentState.idleState(this);
    }
    void selectingProductState(Product product, int quantity) {
        currentState= currentState.selectingProductState(this, product, quantity);
    }
    void addToCart(Product product, int quantity) {
        cart.addItem(product, quantity);
    }

    void hasPaymentState() {
        currentState= currentState.hasPaymentState(this);
    }
    boolean processPayment() {
        double totalAmount = cart.calculateTotal();
        if(totalAmount <= 0) {
            throw new IllegalStateException("Cart is empty or total amount is invalid");
        }
        return paymentProcessor.pay(totalAmount);
    }

    void dispenseProductState() {
        currentState= currentState.dispenseProduct(this);
    }
    void dispenseProducts()
    {
        Map<Product, Integer> items = cart.getItems();
        for(Map.Entry<Product, Integer> entry : items.entrySet()) {
            Product product = entry.getKey();
            int quantity = entry.getValue();
            inventory.removeProduct(product, quantity);
            System.out.println("Dispensed " + quantity + " of product " + product.getName());
        }
        cart = new Cart(inventory); // Reset the cart after dispensing
    }

}

class IdleState implements VendingState {
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Machine is already in Idle State and is waiting for product selection.");
        return this;
    }

    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Product selected. Adding it to the cart and transitioning to Selecting Product State.");
        machine.addToCart(product, quantity);
        return machine.getSelectingProductState();
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Cannot enter Has Payment State while in Idle State; select a product first.");
        return this;
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Cannot dispense a product while in Idle State; complete selection and payment first.");
        return this;
    }

}

class SelectingProductState implements VendingState{
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Cannot transition to Idle State while a selection is active; the current state remains unchanged.");
        return this;
    }


    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Another product was selected. Adding it to the cart and remaining in Selecting Product State.");
        machine.addToCart(product, quantity);
        return machine.getSelectingProductState();
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Customer requested payment. Processing payment for the selected products.");
        boolean success=machine.processPayment();
        if(success)
        {
            System.out.println("Payment successful. Transitioning to Has Payment State.");
            return machine.getHasPaymentState();
        }
        else
        {
            System.out.println("Payment failed. Transitioning to Idle State.");
            return machine.getIdleState();
        }
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Cannot dispense products while in Selecting Product State; payment must be confirmed first.");
        return this;
    }

}
class HasPaymentState implements VendingState{
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Cannot return to Idle State before the paid products have been dispensed.");
        return this;
    }

    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Cannot change the cart after payment has been accepted; waiting for a dispense request.");
        return this;
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Payment has already been confirmed. Waiting for the customer to request dispensing.");
        return this; 
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Customer requested dispensing. Dispensing the purchased products and transitioning to Dispense Product State.");
        machine.dispenseProducts();
        return machine.getDispenseProductState();
    }
}
class DispenseProductState implements VendingState{
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Dispensing is complete. Transitioning to Idle State for the next customer.");
        return machine.getIdleState();
    }

    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Cannot select another product while dispensing; remaining in Dispense Product State.");
        return this;
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Cannot return to Has Payment State after dispensing; remaining in Dispense Product State.");
        return this;
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Products have already been dispensed; remain in Dispense Product State until returning to Idle State.");
        return this;
    }

}
public class VendingMachinePrac {
    public static void main(String[] args)
    {

    }
}
