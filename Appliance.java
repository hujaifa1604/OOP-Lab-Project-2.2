public class Appliance {

    private static final int DAYS_IN_MONTH = 30;

    private String name;
    private double wattage;
    private int quantity;
    private double hoursUsed;

    public Appliance(String name, double wattage, int quantity, double hoursUsed) {
        this.name = name;
        this.wattage = wattage;
        this.quantity = quantity;
        this.hoursUsed = hoursUsed;
    }

    public String getName() {
        return name;
    }

    public double getWattage() {
        return wattage;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getHoursUsed() {
        return hoursUsed;
    }

    // ---------- Setters ----------
    public void setName(String name) {
        this.name = name;
    }

    public void setWattage(double wattage) {
        this.wattage = wattage;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setHoursUsed(double hoursUsed) {
        this.hoursUsed = hoursUsed;
    }

    public double calculateDailyUsage() {
        return (wattage * quantity * hoursUsed) / 1000.0;
    }

    public double calculateMonthlyUsage() {
        return calculateDailyUsage() * DAYS_IN_MONTH;
    }

    public String getApplianceType() {
        return "Other";
    }
}
