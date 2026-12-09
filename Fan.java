public class Fan extends Appliance {

    public Fan(String name, double wattage, int quantity, double hoursUsed) {
        super(name, wattage, quantity, hoursUsed);
    }

    @Override
    public String getApplianceType() {
        return "Fan";
    }
}
