package ElevatorSystem;
import java.util.*;

/*
1. Interview Problem Statement
Design an Elevator System for a building.

You are required to design an elevator management system that allows users to request elevators, select destination floors, and travel between floors.

The system should manage elevator movement, track its current state, and process incoming requests efficiently.

For this exercise, assume the building has one elevator and multiple floors.
2. Functional Requirements
Your system should support the following functionalities:

1. Elevator Movement
- The elevator should move up and down between floors.
- It should maintain its current floor.
- It should not move beyond the building's floor boundaries.
2. User Requests
- Users can request an elevator from any floor.
- Users can select their destination floor once inside.
- Requests should be processed by the elevator.
3. Elevator States
- The elevator can be IDLE, MOVING_UP, MOVING_DOWN or STOPPED.
- The elevator should transition between states appropriately.
4. Request Management
- The system should maintain pending requests.
- The elevator should process requests based on its current direction.
- It should stop at floors where it needs to pick up or drop off passengers.
5. Basic Validation
- Reject invalid floor requests.
- Do not accept a destination equal to the current floor.
- Handle requests when the elevator is already moving.
3. Scope and Constraints
Let's deliberately keep this beginner-friendly.
Feature	Scope
Number of elevators	1
Number of floors	Configurable
Elevator scheduling	Basic directional scheduling
Passenger tracking	Not required
Weight capacity	Not required
Emergency handling	Not required
Multiple elevator optimization	Not required
Door open/close simulation	Optional, skip initially

Scenarios your implementation should support
1. Elevator is IDLE and receives an upward request.
2. Elevator is IDLE and receives a downward request.
3. Multiple requests arrive while the elevator is moving.
4. Elevator picks up a passenger travelling in its current direction.
5. Elevator ignores an incompatible request during its current journey.
6. Elevator changes direction when there are no more eligible requests ahead.
7. Elevator becomes IDLE when all requests are completed.
8. Invalid floor requests are rejected.


- Elevator
- Request
- RequestManager
- ElevatorController
- ElevatorState
*/

class Request{

    private int dest,source;
    public Request(int source,int dest)
    {
        this.dest=dest;this.source=source;
    }
    public int getDest() { return dest; }
    public int getSource(){ return source;}
}

class RequestManager{
    private Queue<Request> requests;
    public RequestManager()
    {
        requests=new LinkedList<>();
    }
    public void addRequest(Request req)
    {
        requests.add(req);
    }
    public Request getLatestRequest()
    {
        return requests.poll();
    }
    public boolean isIdle()
    {
        return requests.isEmpty();
    }

}

class Elevator{
    private int currentFloor;
    public Elevator()
    {
        currentFloor=0;// always initialize the elevator from the ground floor
    }
    public void setFloor(int floor)
    {
        this.currentFloor=floor;
    }
    public int getFloor(){ return currentFloor;}
}

interface ElevatorState{
    ElevatorState idleState(ElevatorController e);
    ElevatorState movingUpState(ElevatorController e,Request req);
    ElevatorState movingDownState(ElevatorController e,Request req);
    ElevatorState stopState(ElevatorController e);
}

class ElevatorController{
    private ElevatorState currenState,idleState,movingUpState,movingDownState,stopState;
    private Elevator elevator;
    private RequestManager requestManager;
    private final int ground=0,last=10;

    public ElevatorController()
    {
        idleState=new IdleState(); movingDownState=new MovingDownState();
        movingUpState=new MovingUpState(); stopState=new StopState();
        currenState=new IdleState();
    }
    public ElevatorState getElevatorState() { return  currenState;}
    public ElevatorState getIdleState() { return  idleState;}
    public ElevatorState getMovingUpState() { return  movingUpState;}
    public ElevatorState getMovingDownState() { return  movingDownState;}
    public ElevatorState getStopState() { return  stopState;}

    public void setState(ElevatorState state){ this.currenState=state;}

    // actual lift helper methods
    void addRequestToList(Request req)
    {
        if(req.getSource()<ground || req.getDest()>last)
            throw new IllegalStateException("Request to be in the limit of the floors");
        requestManager.addRequest(req);
    }

    void MoveElevator(Request req,int way)
    {
        this.addRequestToList(req);
        int src=req.getSource();int dest=req.getDest();
        if(src>elevator.getFloor())
        {
            currenState= currenState.movingUpState(this,req);
        }
        else if(src<elevator.getFloor())
        {
            currenState= currenState.movingDownState(this,req);
        }
        elevator.setFloor(src);// reach the source first
        // way=1 means move up and dest is above src , way=0 means move down and src is above dest
        if(way==1)
            currenState= currenState.movingUpState(this,req);
        else
            currenState= currenState.movingDownState(this,req);
        elevator.setFloor(dest);
        currenState= currenState.stopState(this);
        if(requestManager.isIdle())
            currenState= currenState.idleState(this);
    }
}

class IdleState implements ElevatorState{
    @Override 
    public ElevatorState idleState(ElevatorController e){return this;}

    @Override 
    public ElevatorState movingUpState(ElevatorController e,Request req)
    {

        return e.getMovingUpState();
    }

    @Override 
    public ElevatorState movingDownState(ElevatorController e,Request req)
    {

        return e.getMovingDownState();
    }

    @Override 
    public ElevatorState stopState(ElevatorController e){return this;}

}
class MovingUpState implements ElevatorState{
    @Override 
    public ElevatorState idleState(ElevatorController e){return this;}

    @Override 
    public ElevatorState movingUpState(ElevatorController e,Request req){return this;}

    @Override 
    public ElevatorState movingDownState(ElevatorController e,Request req){return this;}

    @Override 
    public ElevatorState stopState(ElevatorController e){return this;}
}
class MovingDownState implements ElevatorState{
    @Override 
    public ElevatorState idleState(ElevatorController e){return this;}

    @Override 
    public ElevatorState movingUpState(ElevatorController e,Request req){return this;}

    @Override 
    public ElevatorState movingDownState(ElevatorController e,Request req){return this;}

    @Override 
    public ElevatorState stopState(ElevatorController e){return this;}
}
class StopState implements ElevatorState{
    @Override 
    public ElevatorState idleState(ElevatorController e){return this;}

    @Override 
    public ElevatorState movingUpState(ElevatorController e,Request req){return this;}

    @Override 
    public ElevatorState movingDownState(ElevatorController e,Request req){return this;}

    @Override 
    public ElevatorState stopState(ElevatorController e){return this;}

}
public class ElevatorSystem {
    public static void main(String[] args) {
        
    }
}
