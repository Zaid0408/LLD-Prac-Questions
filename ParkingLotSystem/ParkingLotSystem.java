package ParkingLotSystem;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/*
Parking Lot — Final Requirements
Functional Requirements (FRs)
1. The parking lot supports three vehicle types: BIKE, CAR, and TRUCK. No subtypes are required.
- done
2. The parking lot has a single floor, with separate parking slots for each vehicle type.
- done
3. When a vehicle enters, the system should automatically allocate an available compatible parking slot.

4. When a vehicle successfully parks, the system should generate a unique parking ticket containing the information required to identify the parking session and assigned slot.

5. A vehicle should be able to exit using its parking ticket. The system should validate the ticket and release the associated parking slot.

6. The system should calculate parking fees based on:
- Vehicle type.
- Duration of parking (hourly billing).
7. The system should display the number of available parking slots for each vehicle type.

8. If no compatible slot is available, the system should reject the parking request with an appropriate message.

9. If an invalid or already-used ticket is presented during exit, the system should reject the exit request.

Non-Functional Requirements (NFRs)
1. Consistency: A parking slot must never be assigned to multiple vehicles simultaneously.

2. Uniqueness: Every active parking session must have a unique ticket.

3. Maintainability: The design should allow new vehicle types or pricing rules to be introduced without major changes.

Assumptions and Out of Scope
- One entry gate and one exit gate.
- No multiple floors or complex slot dimensions.
- No vehicle subtypes.
- No ticket-loss handling. Assume the customer has a valid ticket.
- No payment processing or payment gateway integration. Only calculate and return the fee.
- No physical gate automation, cameras, sensors, or number-plate recognition.
- No database or distributed-system implementation. Use in-memory data structures.
- No reservation or advance booking system.

Considerations for space allocation:
1. List : 
   - Pros: Simple to implement, easy to iterate over.
   - Cons: Searching for available slots can be O(n) in the worst case. same for while releasing a slot.

2. HashMap:
   - Pros: Fast lookups for available slots, can use slot ID as key.
   - Cons: To find allocation or free spots we might need to maintain additional data structures or lists, which can complicate the design.
    and iterate over them so looking up is still O(n) in worst case.
*/

class Idgenerator{ // Remeber this pattern for id generation , it is thread safe and can be used in distributed systems as well.
    private static AtomicLong spotCounter = new AtomicLong(0);
    private static AtomicLong ticketCounter = new AtomicLong(0);
    public static long generateSpotId() {
        return spotCounter.incrementAndGet();
    }
    public static long generateTicketId() {
        return ticketCounter.incrementAndGet();
    }

}
enum VehicleType {
    BIKE, CAR, TRUCK
}
class Vehicle{
    private VehicleType type;
    private String licensePlate;
    public Vehicle(VehicleType type, String licensePlate){
        this.type=type;
        this.licensePlate=licensePlate;
    }
    void setType(VehicleType type){
        this.type=type;
    }
    void setLicensePlate(String licensePlate){
        this.licensePlate=licensePlate;
    }
    VehicleType getType(){
        return type;
    }
    String getLicensePlate(){
        return licensePlate;
    }
}
class ParkingSpot{
    private long id;
    private VehicleType type;
    private boolean isOccupied;
    public ParkingSpot(VehicleType type){
        this.type=type;
        this.isOccupied=false;
    }
    void setId(long id){
        this.id=id;
    }
    long getId(){
        return id;
    }
    boolean isOccupied(){
        return isOccupied;
    }
    void setOccupied(boolean isOccupied){
        this.isOccupied=isOccupied;
    }
    VehicleType getType(){
        return type;
    }

}
// Strategy for billing based on vehicle type and duration
interface BillingStrategy {
    int calculateFee(LocalTime durationTime);
}

class BikeBillingStrategy implements BillingStrategy {
    private final int bikePrice = 10; // Price per hour for bikes
    @Override
    public int calculateFee(LocalTime durationTime) {
        if((durationTime.getMinute()>0 || durationTime.getSecond()>0)) {
            return (durationTime.getHour() + 1) * bikePrice; // Round up to the next hour if there are minutes
        }
        return durationTime.getHour() * bikePrice;
    }
}
class CarBillingStrategy implements BillingStrategy {
    private final int carPrice = 20; // Price per hour for cars
    @Override
    public int calculateFee(LocalTime durationTime) {
        if((durationTime.getMinute()>0 || durationTime.getSecond()>0)) {
            return (durationTime.getHour() + 1) * carPrice; // Round up to the next hour if there are minutes
        }
        return durationTime.getHour() * carPrice;
    }
}
class TruckBillingStrategy implements BillingStrategy {
    private final int truckPrice = 50; // Price per hour for trucks
    @Override
    public int calculateFee(LocalTime durationTime) {
        if((durationTime.getMinute()>0 || durationTime.getSecond()>0)) {
            return (durationTime.getHour() + 1) * truckPrice; // Round up to the next hour if there are minutes
        }
        return durationTime.getHour() * truckPrice;
    }
}
// Strategy factory to create appropriate billing strategy based on vehicle type, will be exposed to the parking ticket
class BillingService{
    private BillingStrategy billingStrategy;
    public BillingService(BillingStrategy billingStrategy) {
        this.billingStrategy = billingStrategy;
    }
    void setBillingStrategy(BillingStrategy billingStrategy) {
        this.billingStrategy = billingStrategy;
    }
    int calculateFee(LocalTime durationTime) {
        return billingStrategy.calculateFee(durationTime);
    }
}

class ParkingLot{
    private Map<Long, ParkingSpot> parkingSpots=new HashMap<>(); // Map of parking spot ID to ParkingSpot
    private Map<VehicleType, Queue<ParkingSpot>> availableSpots=new HashMap<>(); // Map of spot type to available spots
    // we can also use EnumMap here which will make it faster.
    /*
    • When a TRUCK arrives, you shouldn't waste time scanning BIKE or COMPACT spots. 
    The map jumps straight to the LARGE bucket in O(1).
• Why Queue<ParkingSpot> inside each bucket?
 You only ever need one free spot at a time. A Queue lets you grab the next available spot with poll() in O(1) 
 and return it with offer() in O(1) when a car leaves—no loops, no isOccupied checks needed.
    */
    public ParkingLot(int bikeCount, int carCount, int truckCount){
        for(VehicleType type: VehicleType.values()){
            availableSpots.put(type, new LinkedList<>());
        }
        // VehicleType.values() is an array Java automatically provides for every enum. 
        // It contains all the enum constants, in the order they were declared. 
        for(int i=0;i<bikeCount;i++)
        {
            ParkingSpot spot=new ParkingSpot(VehicleType.BIKE);
            spot.setId(Idgenerator.generateSpotId());
            parkingSpots.put(spot.getId(), spot);
            availableSpots.get(VehicleType.BIKE).offer(spot);
        }
        for(int i=0;i<carCount;i++)
        {
            ParkingSpot spot=new ParkingSpot(VehicleType.CAR);
            spot.setId(Idgenerator.generateSpotId());
            parkingSpots.put(spot.getId(), spot);
            availableSpots.get(VehicleType.CAR).offer(spot);
        }
        for(int i=0;i<truckCount;i++)
        {
            ParkingSpot spot=new ParkingSpot(VehicleType.TRUCK);
            spot.setId(Idgenerator.generateSpotId());
            parkingSpots.put(spot.getId(), spot);
            availableSpots.get(VehicleType.TRUCK).offer(spot);
        }
    }

}

public class ParkingLotSystem{

    public static void main(String[] args) {
        // ParkingLot parkingLot = new ParkingLot(5, 3, 2); // 5 car spaces, 3 bike spaces, 2 truck spaces

        // Vehicle car1 = new Vehicle("Car", "ABC123");
        // Vehicle bike1 = new Vehicle("Bike", "XYZ789");
        // Vehicle truck1 = new Vehicle("Truck", "TRK456");

        // parkingLot.parkVehicle(car1);
        // parkingLot.parkVehicle(bike1);
        // parkingLot.parkVehicle(truck1);

        // parkingLot.displayAvailableSpaces();

        // parkingLot.exitVehicle(car1);
        // parkingLot.exitVehicle(bike1);

        //parkingLot.displayAvailableSpaces();
    }
}