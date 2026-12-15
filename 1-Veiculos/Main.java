public class Main{
    public static void main(String[] args){

        Vehicle car = new Vehicle(7, 20, 30);
        System.out.println("\n-- Info para Carro --");
        System.out.println("Capacidade de passageiros: " + car.getPassengers());
        System.out.println("Capacidade de combustivel: " + car.getFuelCap());
        System.out.println("Consumo de combustivel: " + car.getMpg());


        Truck caminhao = new Truck(2, 150.0f, 8.0f, 3500.0f);
        System.out.println("\n-- Info para Caminhao --");
        System.out.println("Capacidade de passageiros: " + caminhao.getPassengers());
        System.out.println("Capacidade de combustivel: " + caminhao.getFuelCap());
        System.out.println("Consumo de combustivel: " + caminhao.getMpg());
        System.out.println("Capacidade de carga: " + caminhao.getCargoCap());

        Offroad jipe = new Offroad(5, 60.0f, 12.0f, 22.5f);
        System.out.println("\n-- Info para Jipe --");
        System.out.println("Capacidade de passageiros: " + jipe.getPassengers());
        System.out.println("Capacidade de combustivel: " + jipe.getFuelCap());
        System.out.println("Consumo de combustivel: " + jipe.getMpg());
        System.out.println("Altura do solo: " + jipe.getGroundClearance());
    }
}