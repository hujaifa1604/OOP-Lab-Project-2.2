import java.util.ArrayList;


public class EnergyAdvisor {

    private static final double FAN_LIMIT = 10; 
    private static final double LIGHT_LIMIT = 8;
    private static final double AC_LIMIT = 8;
    private static final double COMPUTER_LIMIT = 8;

    public static ArrayList<String> generateTips(ArrayList<Appliance> appliances) {
        ArrayList<String> tips = new ArrayList<>();

        if (appliances.isEmpty()) {
            tips.add("Add some appliances first, then WattWise can suggest ways to save electricity.");
            return tips;
        }

        for (Appliance a : appliances) {
            String type = a.getApplianceType();
            double hours = a.getHoursUsed();
            String lowerName = a.getName().toLowerCase();
            String hoursText = String.format("%.1f", hours);

            if (type.equals("Fan") && hours > FAN_LIMIT) {
                tips.add("\"" + a.getName() + "\" (Fan) runs " + hoursText
                        + " hours a day. Try reducing unnecessary operating time, "
                        + "for example by switching it off when nobody is in the room.");
            } else if (type.equals("Light") && hours > LIGHT_LIMIT) {
                tips.add("\"" + a.getName() + "\" (Light) is on for " + hoursText
                        + " hours a day. Switch lights off when they are not needed.");
            } else if (type.equals("Air Conditioner") && hours > AC_LIMIT) {
                tips.add("\"" + a.getName() + "\" (Air Conditioner) runs " + hoursText
                        + " hours a day. Consider adjusting its operating hours "
                        + "or raising the temperature setting.");
            } else if (isComputer(lowerName) && hours > COMPUTER_LIMIT) {
                tips.add("\"" + a.getName() + "\" is running " + hoursText
                        + " hours a day. Use sleep mode or shut it down when you are away.");
            }
        }

        if (tips.isEmpty()) {
            tips.add("Great job! None of your appliances show unusually long daily usage.");
        }

        Appliance top = UsageCalculator.findHighestConsumer(appliances);
        if (top != null) {
            tips.add("Your highest electricity consumer is \"" + top.getName() + "\" ("
                    + String.format("%.1f", top.calculateMonthlyUsage())
                    + " kWh per month). Reducing its usage will save the most.");
        }

        return tips;
    }

    private static boolean isComputer(String lowerName) {
        return lowerName.contains("computer") || lowerName.contains("pc")
                || lowerName.contains("laptop") || lowerName.contains("desktop");
    }
}