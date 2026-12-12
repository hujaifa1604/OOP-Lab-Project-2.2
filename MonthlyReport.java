public class MonthlyReport implements Comparable<MonthlyReport> {

    private static final String[] MONTH_NAMES = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private int month;          
    private int year;
    private int applianceCount;
    private double totalKwh;    
    private double estimatedBill; 

    public MonthlyReport(int month, int year, int applianceCount, double totalKwh, double estimatedBill) {
        this.month = month;
        this.year = year;
        this.applianceCount = applianceCount;
        this.totalKwh = totalKwh;
        this.estimatedBill = estimatedBill;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    public int getApplianceCount() {
        return applianceCount;
    }

    public double getTotalKwh() {
        return totalKwh;
    }

    public double getEstimatedBill() {
        return estimatedBill;
    }

    public String getMonthName() {
        return MONTH_NAMES[month - 1];
    }

    public String getLabel() {
        return getMonthName() + " " + year;
    }

    public static String[] getMonthNames() {
        return MONTH_NAMES.clone();
    }

    @Override
    public int compareTo(MonthlyReport other) {
        if (this.year != other.year) {
            return Integer.compare(this.year, other.year);
        }
        return Integer.compare(this.month, other.month);
    }
}
