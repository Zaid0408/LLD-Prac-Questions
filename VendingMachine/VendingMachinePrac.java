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
        if(total<=0.0){
            System.out.println("Cart is empty or total amount is invalid");
            return -1;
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
    VendingState cancelTransaction(VendingMachine machine);
    VendingState outOfStockState(VendingMachine machine);
}

class VendingMachine{
    private VendingState currentState;
    private Inventory inventory;
    private Cart cart;
    private PaymentStrategyFactory paymentStrategyFactory;

    private VendingState idleState;
    private VendingState selectingProductState;
    private VendingState hasPaymentState;
    private VendingState dispenseProductState;
    private VendingState cancelTransactionState;
    private VendingState outOfStockState;

    public VendingMachine(Inventory inventory, PaymentStrategy paymentStrategy) {
        this.inventory = inventory;
        this.cart = new Cart();
        this.paymentStrategyFactory = new PaymentStrategyFactory(paymentStrategy);

        this.idleState = new IdleState();
        this.selectingProductState = new SelectingProductState();
        this.hasPaymentState = new HasPaymentState();
        this.dispenseProductState = new DispenseProductState();
        this.cancelTransactionState = new CancelTransactionState();
        this.outOfStockState = new OutOfStockState();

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
    VendingState getCancelTransactionState() {
        return cancelTransactionState;
    }
    VendingState getOutOfStockState() {
        return outOfStockState;
    }
    void setState(VendingState state) {
        this.currentState = state;
    }
    void selectingProductState(Product product, int quantity) {
        currentState.selectingProductState(this, product, quantity);
    }
    void addToCart(Product product, int quantity) {
        cart.addItem(product, quantity);
    }

    void hasPaymentState() {
        currentState.hasPaymentState(this);
    }
    boolean processPayment() {
        double totalAmount = cart.calculateTotal();
        if(totalAmount <= 0) {
            throw new IllegalStateException("Cart is empty or total amount is invalid");
        }
        return paymentStrategyFactory.pay(totalAmount);
    }


}

class IdleState implements VendingState {
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Machine is in Idle State. Waiting for customer selection.");
        return this;
    }

    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Customer has selected a product. Transitioning to Add to Cart State.");
        machine.addToCart(product, quantity);
        return machine.getSelectingProductState();
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Cannot transition to Has Payment State from Idle State.");
        return this;
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Cannot dispense product from Idle State.");
        return this;
    }

    @Override
    public VendingState cancelTransaction(VendingMachine machine) {
        System.out.println("No transaction to cancel in Idle State.");
        return this;
    }

    @Override
    public VendingState outOfStockState(VendingMachine machine) {
        System.out.println("Cannot transition to Out of Stock State from Idle State.");
        return this;
    }
}

class SelectingProductState implements VendingState{
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Machine is in Add Product State. Cannot transition to Idle State.");
        return this;
    }


    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Customer has selected a product. Was previously in Add Product State but still Transitioning to Add to Cart State.");
        machine.addToCart(product, quantity);
        return machine.getSelectingProductState();
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Customer has completed selection. Transitioning to Has Payment State.");
        boolean success=machine.processPayment();
        if(success)
        {
            System.out.println("Payment successful. Transitioning to Has Payment State.");
            return machine.getHasPaymentState();
        }
        else
        {
            System.out.println("Payment failed. Returning to Idle State.");
            return machine.getIdleState();
        }
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Cannot dispense product from Idle State.");
        return this;
    }

    @Override
    public VendingState cancelTransaction(VendingMachine machine) {
        System.out.println("No transaction to cancel in Idle State.");
        return this;
    }

    @Override
    public VendingState outOfStockState(VendingMachine machine) {
        System.out.println("Cannot transition to Out of Stock State from Idle State.");
        return this;
    }
}
class HasPaymentState implements VendingState{
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Machine is in Idle State. Waiting for customer selection.");
        return this;
    }

    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Customer has selected a product. Transitioning to Add to Cart State.");
        return this;
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Already in Has Payment State. Waiting for product dispensing.");
        return this;
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Dispensing product.");
        return this;
    }

    @Override
    public VendingState cancelTransaction(VendingMachine machine) {
        System.out.println("No transaction to cancel in Idle State.");
        return this;
    }

    @Override
    public VendingState outOfStockState(VendingMachine machine) {
        System.out.println("Cannot transition to Out of Stock State from Idle State.");
        return this;
    }
}
class DispenseProductState implements VendingState{
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Machine is in Idle State. Waiting for customer selection.");
        return this;
    }

    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Customer has selected a product. Transitioning to Add to Cart State.");
        machine.addToCart(product, quantity);
        return machine.getSelectingProductState();
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Cannot transition to Has Payment State from Idle State.");
        return this;
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Cannot dispense product from Idle State.");
        return this;
    }

    @Override
    public VendingState cancelTransaction(VendingMachine machine) {
        System.out.println("No transaction to cancel in Idle State.");
        return this;
    }

    @Override
    public VendingState outOfStockState(VendingMachine machine) {
        System.out.println("Cannot transition to Out of Stock State from Idle State.");
        return this;
    }
}
class OutOfStockState implements VendingState{
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Machine is in Idle State. Waiting for customer selection.");
        return this;
    }

    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Customer has selected a product. Transitioning to Add to Cart State.");
        machine.addToCart(product, quantity);
        return machine.getSelectingProductState();
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Cannot transition to Has Payment State from Idle State.");
        return this;
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Cannot dispense product from Idle State.");
        return this;
    }

    @Override
    public VendingState cancelTransaction(VendingMachine machine) {
        System.out.println("No transaction to cancel in Idle State.");
        return this;
    }

    @Override
    public VendingState outOfStockState(VendingMachine machine) {
        System.out.println("Cannot transition to Out of Stock State from Idle State.");
        return this;
    }
}

class CancelTransactionState implements VendingState{
    @Override
    public VendingState idleState(VendingMachine machine) {
        System.out.println("Machine is in Idle State. Waiting for customer selection.");
        return this;
    }

    @Override
    public VendingState selectingProductState(VendingMachine machine,Product product, int quantity) {
        System.out.println("Customer has selected a product. Transitioning to Add to Cart State.");
        machine.addToCart(product, quantity);
        return machine.getSelectingProductState();
    }

    @Override
    public VendingState hasPaymentState(VendingMachine machine) {
        System.out.println("Cannot transition to Has Payment State from Idle State.");
        return this;
    }

    @Override
    public VendingState dispenseProduct(VendingMachine machine) {
        System.out.println("Cannot dispense product from Idle State.");
        return this;
    }

    @Override
    public VendingState cancelTransaction(VendingMachine machine) {
        System.out.println("No transaction to cancel in Idle State.");
        return this;
    }

    @Override
    public VendingState outOfStockState(VendingMachine machine) {
        System.out.println("Cannot transition to Out of Stock State from Idle State.");
        return this;
    }
}
public class VendingMachinePrac {
    public static void main(String[] args)
    {

    }
}
