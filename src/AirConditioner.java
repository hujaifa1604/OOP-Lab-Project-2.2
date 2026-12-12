public class AirConditioner extends Appliance {

    public AirConditioner(String name, double wattage, int quantity, double hoursUsed) {
        super(name, wattage, quantity, hoursUsed);
    }

    @Override
    public String getApplianceType() {
        return "Air Conditioner";
    }
}
