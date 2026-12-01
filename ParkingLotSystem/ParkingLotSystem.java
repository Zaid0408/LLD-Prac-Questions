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

6. The system should calculate parking fees based on: Implemented strategy pattern for this 
- Vehicle type.
- Duration of parking (hourly billing).
7. The system should display the number of available parking slots for each vehicle type.

8. If no compatible slot is available, the system should reject the parking request with an appropriate message.

9. If an invalid or already-used ticket is presented during exit, the system should reject the exit request.

Non-Functional Requirements (NFRs)
1. Consistency: A parking slot must never be assigned to multiple vehicles simultaneously.
-done 
2. Uniqueness: Every active parking session must have a unique ticket.
- done
3. Maintainability: The design should allow new vehicle types or pricing rules to be introduced without major changes.
- done 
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
   - To Overcome the cons of HashMap we can use a combination of HashMap and Queue, where we maintain a queue of available slots for each vehicle type. 
   This way, we can quickly allocate and release slots in O(1) time.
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

class ParkingLot{ // this class is responsible for managing parking spots, allocating and releasing them, and keeping track of available spaces.
    // Not responsible for billing or ticket management , done to preserve SRP 
    private Map<Long, ParkingSpot> parkingSpots=new HashMap<>(); // Map of parking spot ID to ParkingSpot
    private Map<VehicleType, Queue<ParkingSpot>> availableSpots=new HashMap<>(); // Map of spot type to available spots
    // we can also use EnumMap here which will make it faster.
    /* Important decision for available spots data structure:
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
            ParkingSpot spot=new ParkingSpot(VehicleType.BIKE); // new spot for bike
            spot.setId(Idgenerator.generateSpotId());// generate id for the spot
            parkingSpots.put(spot.getId(), spot); // add the spot to the parkingSpots map
            availableSpots.get(VehicleType.BIKE).offer(spot); // add the spot to the availableSpots queue for bikes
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

    public long allocateParkingSpot(Vehicle vehicle)
    {
        VehicleType type=vehicle.getType();
        Queue<ParkingSpot> spotsQ=availableSpots.get(type);
        if(spotsQ.isEmpty())
        {
            System.out.println("No available parking spots for vehicle type: "+type);
            return -1; // indicate failure to allocate a spot
        }
        ParkingSpot spot=spotsQ.poll(); // get the next available spot with id
        long spotId=spot.getId();
        spot.setOccupied(true); // mark the spot as occupied
        // why not loop through the parkingSpots map to find the spot by id? 
        // Because we already have a direct reference to the ParkingSpot object from the queue, 
        // so we can just mark it as occupied without searching.
        System.out.println("Allocated parking spot ID: "+spotId+" for vehicle type: "+type);
        return spotId;
    }
    public boolean releaseParkingSpot(long spotId)
    {
        ParkingSpot spot=parkingSpots.get(spotId);
        if(spot==null)
        {
            System.out.println("Invalid parking spot ID: "+spotId);
            return false;
        }
        if (!spot.isOccupied()) {
            System.out.println("Parking spot ID: "+spotId+" is not occupied.");
            return false;
        }
        spot.setOccupied(false); // mark the spot as available
        availableSpots.get(spot.getType()).offer(spot); // add the spot back to the availableSpots queue
        System.out.println("Released parking spot ID: "+spotId+" for vehicle type: "+spot.getType());
        return true;
    }

    public void displayAvailableSpaces() {
        System.out.println("Available parking spaces:");
        for (VehicleType type : VehicleType.values()) {
            int availableCount = availableSpots.get(type).size();
            System.out.println(type + ": " + availableCount);
        }
    }

}

class EntryGate{
    private ParkingLot parkingLot;
    public EntryGate(ParkingLot parkingLot) {
        this.parkingLot = parkingLot;
    }

    public ParkingTicket parkVehicle(Vehicle vehicle )
    {
        long spotId=parkingLot.allocateParkingSpot(vehicle);
        if(spotId==-1)
        {
            throw new IllegalStateException("Parking failed for vehicle with license plate: " + vehicle.getLicensePlate());
        }
        LocalTime  entryTime=LocalTime.now();
        ParkingTicket ticket=new ParkingTicket(vehicle.getType(),spotId,entryTime);
        System.out.println("Parking ticket generated with ID: "+ticket.getTicketId()+" for vehicle with license plate: "+vehicle.getLicensePlate());
        return ticket;
    }
}

class ExitGate{
    private ParkingLot parkingLot;
    private BillingService billingService;
    private BillingStrategy billingStrategy;
    public ExitGate(ParkingLot parkingLot) {
        this.parkingLot = parkingLot;
    }
    public int calculateFee(ParkingTicket ticket)
    {
        VehicleType type=ticket.getVehicleType();
        switch(type){ // violates : Open/Closed Principle (OCP) because adding a new vehicle type requires modifying this method.
            case VehicleType.BIKE:
                billingStrategy=new BikeBillingStrategy();
                break;
            case VehicleType.CAR:
                billingStrategy=new CarBillingStrategy();
                break;
            case VehicleType.TRUCK:
                billingStrategy=new TruckBillingStrategy();
                break;
            default:
                throw new IllegalArgumentException("Invalid vehicle type: " + type);
        }
        billingService=new BillingService(billingStrategy);
        LocalTime exitTime=LocalTime.now();
        ticket.updateEndTime(exitTime);
        LocalTime durationTime=LocalTime.of( // get the duration of parking hours in hh mm and ss and bill accordingly
            ticket.getEndTime().getHour()-ticket.getEntryTime().getHour(),
            ticket.getEndTime().getMinute()-ticket.getEntryTime().getMinute(),
            ticket.getEndTime().getSecond()-ticket.getEntryTime().getSecond()
        );
        int fee=billingService.calculateFee(durationTime);
        return fee;
    }
    public boolean exitVehicle(ParkingTicket ticket)
    {
        if(ticket==null || !ticket.isActive()){
            throw new IllegalStateException("Invalid or already-used ticket with ID: " + (ticket != null ? ticket.getTicketId() : "null"));
        }
        long spotId=ticket.getParkingSpotId();
        int fee=calculateFee(ticket);
        boolean released=parkingLot.releaseParkingSpot(spotId);
        if(!released){
            throw new IllegalStateException("Failed to release parking spot with ID: " + spotId);
        }
        ticket.expireTicket(LocalTime.now());
        System.out.println("Vehicle exited. Parking fee: "+fee+" for ticket ID: "+ticket.getTicketId());
        return true;
    }
}

class ParkingTicket{
    private long ticketId;
    private VehicleType vehicleType;
    private long parkingSpotId;
    private LocalTime entryTime,endTime;
    private boolean isActive;

    public ParkingTicket(VehicleType vehicle,long parkingSpotId, LocalTime entryTime){
        this.ticketId=Idgenerator.generateTicketId();
        this.vehicleType=vehicle;
        this.parkingSpotId=parkingSpotId;
        this.entryTime=entryTime;
        this.isActive=true;
    }

    public long getTicketId() {
        return ticketId;
    }
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    public long getParkingSpotId() {
        return parkingSpotId;
    }
    public boolean isActive() {
        return isActive;
    }

    public boolean expireTicket(LocalTime exitTime){
        if(!isActive){
            throw new IllegalStateException("Ticket is already expired");
        }
        this.endTime=exitTime;
        this.isActive=false;
        return true;
    }
    public void updateEndTime(LocalTime exitTime){
        this.endTime=exitTime;
    }

    public LocalTime getEntryTime() {
        return entryTime;
    }
    public LocalTime getEndTime() {
        return endTime;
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