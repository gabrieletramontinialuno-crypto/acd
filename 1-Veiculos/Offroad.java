public class Offroad extends Vehicle {
    private float groundClearance;

    public Offroad(int passengers, float fuelCap, float mpg, float groundClearance){
        super(passengers, fuelCap, mpg);
        this.groundClearance = groundClearance;
    }

    public float getGroundClearance(){
        return this.groundClearance;
    }
    public void setGroundClearence(float groundClearance){
        this.groundClearance = groundClearance;
    }
}
