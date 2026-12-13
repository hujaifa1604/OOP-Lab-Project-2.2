import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;


public class FileManager {

    private static final String APPLIANCE_FILE = "appliances.txt";
    private static final String REPORT_FILE = "reports.txt";

    public static boolean saveAppliances(ArrayList<Appliance> appliances) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(APPLIANCE_FILE), StandardCharsets.UTF_8)) {
            for (Appliance a : appliances) {
             
                String safeName = a.getName().replace("|", "/");
                writer.write(a.getApplianceType() + "|" + safeName + "|" + a.getWattage()
                        + "|" + a.getQuantity() + "|" + a.getHoursUsed());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }


    public static ArrayList<Appliance> loadAppliances() {
        ArrayList<Appliance> appliances = new ArrayList<>();
        Path path = Paths.get(APPLIANCE_FILE);
        if (!Files.exists(path)) {
            return appliances;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length != 5) {
                    continue; 
                }
                try {
                    double wattage = Double.parseDouble(parts[2]);
                    int quantity = Integer.parseInt(parts[3]);
                    double hours = Double.parseDouble(parts[4]);
                    appliances.add(createAppliance(parts[0], parts[1], wattage, quantity, hours));
                } catch (NumberFormatException e) {
                    
                }
            }
        } catch (IOException e) {
          
        }
        return appliances;
    }

    
    public static Appliance createAppliance(String type, String name, double wattage, int quantity, double hours) {
        if (type.equals("Fan")) {
            return new Fan(name, wattage, quantity, hours);
        } else if (type.equals("Light")) {
            return new Light(name, wattage, quantity, hours);
        } else if (type.equals("Air Conditioner")) {
            return new AirConditioner(name, wattage, quantity, hours);
        }
        return new Appliance(name, wattage, quantity, hours);
    }



    public static boolean saveReports(ArrayList<MonthlyReport> reports) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(REPORT_FILE), StandardCharsets.UTF_8)) {
            for (MonthlyReport r : reports) {
                writer.write(r.getMonth() + "|" + r.getYear() + "|" + r.getApplianceCount()
                        + "|" + r.getTotalKwh() + "|" + r.getEstimatedBill());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static ArrayList<MonthlyReport> loadReports() {
        ArrayList<MonthlyReport> reports = new ArrayList<>();
        Path path = Paths.get(REPORT_FILE);
        if (!Files.exists(path)) {
            return reports;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length != 5) {
                    continue;
                }
                try {
                    int month = Integer.parseInt(parts[0]);
                    int year = Integer.parseInt(parts[1]);
                    int count = Integer.parseInt(parts[2]);
                    double kwh = Double.parseDouble(parts[3]);
                    double bill = Double.parseDouble(parts[4]);
                    if (month >= 1 && month <= 12) {
                        reports.add(new MonthlyReport(month, year, count, kwh, bill));
                    }
                } catch (NumberFormatException e) {
              
                }
            }
        } catch (IOException e) {
    
        }
        return reports;
    }
}