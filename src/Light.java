public class Light extends Appliance {

    public Light(String name, double wattage, int quantity, double hoursUsed) {
        super(name, wattage, quantity, hoursUsed);
    }

    @Override
    public String getApplianceType() {
        return "Light";
    }
}
