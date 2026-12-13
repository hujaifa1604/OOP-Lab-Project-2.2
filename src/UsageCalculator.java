import java.util.ArrayList;
public class UsageCalculator {

    public static double calculateApplianceDaily(Appliance appliance) {
        return appliance.calculateDailyUsage();
    }

    public static double calculateApplianceMonthly(Appliance appliance) {
        return appliance.calculateMonthlyUsage();
    }

    public static double calculateTotalDaily(ArrayList<Appliance> appliances) {
        double total = 0;
        for (Appliance a : appliances) {
            total += a.calculateDailyUsage();
        }
        return total;
    }

    public static double calculateTotalMonthly(ArrayList<Appliance> appliances) {
        double total = 0;
        for (Appliance a : appliances) {
            total += a.calculateMonthlyUsage();
        }
        return total;
    }

    public static Appliance findHighestConsumer(ArrayList<Appliance> appliances) {
        Appliance highest = null;
        for (Appliance a : appliances) {
            if (highest == null || a.calculateMonthlyUsage() > highest.calculateMonthlyUsage()) {
                highest = a;
            }
        }
        return highest;
    }
}
