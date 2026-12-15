public class Truck extends Vehicle {
    private float cargoCap;

    public Truck(int passengers, float fuelCap, float mpg, float cargoCap){
        super(passengers, fuelCap, mpg);
        this.cargoCap = cargoCap;
    }

    public float getCargoCap(){
        return this.cargoCap;
    }
    public void setCargoCap(float cargoCap){
        this.cargoCap = cargoCap;
    }
}