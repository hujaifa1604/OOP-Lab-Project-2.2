import java.util.Locale;

public class BillCalculator {


    public static final String CURRENCY = "\u09F3";

    public static double calculateBill(double monthlyKwh, double pricePerUnit) {
        return monthlyKwh * pricePerUnit;
    }

    public static String formatTaka(double amount) {
        return String.format(Locale.US, "%s%,.2f", CURRENCY, amount);
    }
}