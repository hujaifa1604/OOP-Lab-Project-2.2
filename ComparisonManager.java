import java.util.ArrayList;
import java.util.Collections;

public class ComparisonManager {

    private ArrayList<MonthlyReport> reports = new ArrayList<>();


    public ArrayList<MonthlyReport> getReports() {
        return reports;
    }

    public void setReports(ArrayList<MonthlyReport> loaded) {
        reports = loaded;
        Collections.sort(reports);
    }

    public int findReportIndex(int month, int year) {
        for (int i = 0; i < reports.size(); i++) {
            MonthlyReport r = reports.get(i);
            if (r.getMonth() == month && r.getYear() == year) {
                return i;
            }
        }
        return -1;
    }

    public void addReport(MonthlyReport report) {
        reports.add(report);
        Collections.sort(reports); 
    }

    public void replaceReport(int index, MonthlyReport report) {
        reports.set(index, report);
        Collections.sort(reports);
    }

    public MonthlyReport getLatestReport() {
        if (reports.isEmpty()) {
            return null;
        }
        return reports.get(reports.size() - 1);
    }



    public double consumptionDifference(MonthlyReport from, MonthlyReport to) {
        return to.getTotalKwh() - from.getTotalKwh();
    }

    public double billDifference(MonthlyReport from, MonthlyReport to) {
        return to.getEstimatedBill() - from.getEstimatedBill();
    }
/
    public double percentChange(MonthlyReport from, MonthlyReport to) {
        if (from.getTotalKwh() == 0) {
            return 0;
        }
        return (consumptionDifference(from, to) / from.getTotalKwh()) * 100;
    }

    public String getTrend(double difference) {
        if (difference > 0) {
            return "increased";
        } else if (difference < 0) {
            return "decreased";
        }
        return "unchanged";
    }

    public String getSummaryMessage(MonthlyReport from, MonthlyReport to) {
        double diff = consumptionDifference(from, to);
        double percent = Math.abs(percentChange(from, to));

        if (diff < 0) {
            return String.format("Congratulations! Your electricity consumption decreased by %.1f%% compared to %s.",
                    percent, from.getLabel());
        } else if (diff > 0) {
            return String.format("Warning: Your electricity consumption increased by %.1f%% compared to %s. "
                    + "Check the Energy-Saving Tips section.", percent, from.getLabel());
        }
        return "Your electricity consumption did not change compared to " + from.getLabel() + ".";
    }
}
