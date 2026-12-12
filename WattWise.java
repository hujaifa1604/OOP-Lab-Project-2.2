import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * WattWise - the main window: the Swing GUI. (Run Main.java to start it.)
 *
 * The GUI only collects input and shows results. All calculations are done by
 * UsageCalculator, BillCalculator, EnergyAdvisor and ComparisonManager,
 * and all saving/loading is done by FileManager.
 */
public class WattWise extends JFrame {

    // ---------- Colours and fonts ----------
    private static final String FONT = "SansSerif";
    private static final Color NAVY = new Color(15, 23, 42);
    private static final Color SIDEBAR = new Color(10, 16, 30);
    private static final Color CARD = new Color(30, 41, 59);
    private static final Color GREEN = new Color(34, 197, 94);
    private static final Color RED = new Color(239, 68, 68);
    private static final Color BLUE = new Color(96, 165, 250);
    private static final Color TEXT = new Color(241, 245, 249);
    private static final Color MUTED = new Color(148, 163, 184);

    // ---------- Data ----------
    // One list holds Fan, Light, AirConditioner and plain Appliance objects together
    private final ArrayList<Appliance> appliances;
    private final ComparisonManager comparisonManager = new ComparisonManager();
    private double pricePerUnit = 8.0;  // Taka per kWh (user can change it)
    private int editingIndex = -1;      // -1 = adding, otherwise the row being edited

    // ---------- Navigation ----------
    private static final String[] PAGES = {
            "Dashboard", "Add Appliance", "My Appliances",
            "Bill Calculator", "Energy-Saving Tips", "Monthly Comparison"
    };
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final ArrayList<JButton> navButtons = new ArrayList<>();

    // ---------- Dashboard components ----------
    private JLabel lblCount, lblDaily, lblMonthly, lblBill, lblHighest, lblLatest;

    // ---------- Add / edit form components ----------
    private JComboBox<String> typeBox;
    private JTextField nameField, wattField, qtyField, hoursField;
    private JButton saveButton;

    // ---------- Appliance table ----------
    private DefaultTableModel tableModel;
    private JTable table;

    // ---------- Bill calculator components ----------
    private JTextField priceField;
    private JLabel lblBillKwh, lblBillRate, lblBillTotal;

    // ---------- Tips ----------
    private JTextArea tipsArea;

    // ---------- Monthly comparison components ----------
    private JComboBox<String> monthBox, reportBoxA, reportBoxB;
    private JTextField yearField;
    private JLabel resultLabel;
    private ChartPanel chartPanel;

    // =====================================================================
    //  Constructor: load saved data, build the window
    // =====================================================================
    public WattWise() {
        super("WattWise - Smart Electricity Usage & Bill Estimator");

        // Saved data is loaded automatically when the application starts
        appliances = FileManager.loadAppliances();
        comparisonManager.setReports(FileManager.loadReports());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        contentPanel.setBackground(NAVY);
        contentPanel.add(buildDashboardPage(), "Dashboard");
        contentPanel.add(buildAddPage(), "Add Appliance");
        contentPanel.add(buildAppliancesPage(), "My Appliances");
        contentPanel.add(buildBillPage(), "Bill Calculator");
        contentPanel.add(buildTipsPage(), "Energy-Saving Tips");
        contentPanel.add(buildComparisonPage(), "Monthly Comparison");

        add(buildSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        refreshReportBoxes();
        showPage("Dashboard");
    }

    // =====================================================================
    //  Navigation
    // =====================================================================
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(SIDEBAR);
        side.setPreferredSize(new Dimension(240, 0));
        side.setBorder(BorderFactory.createEmptyBorder(28, 15, 15, 15));

        JLabel logo = makeLabel("WattWise", new Font(FONT, Font.BOLD, 28), GREEN);
        JLabel subtitle = makeLabel("Smart Electricity Estimator", new Font(FONT, Font.PLAIN, 12), MUTED);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(logo);
        side.add(subtitle);
        side.add(Box.createVerticalStrut(30));

        for (String page : PAGES) {
            JButton button = new JButton(page);
            button.setFont(new Font(FONT, Font.PLAIN, 15));
            button.setForeground(TEXT);
            button.setBackground(SIDEBAR);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addActionListener(e -> showPage(page));
            navButtons.add(button);
            side.add(button);
            side.add(Box.createVerticalStrut(6));
        }
        return side;
    }

    /** Refreshes the data of a page, shows it and highlights its sidebar button. */
    private void showPage(String name) {
        switch (name) {
            case "Dashboard":
                refreshDashboard();
                break;
            case "My Appliances":
                refreshTable();
                break;
            case "Bill Calculator":
                refreshBillResults();
                break;
            case "Energy-Saving Tips":
                refreshTips();
                break;
            default:
                break;
        }
        cardLayout.show(contentPanel, name);

        for (JButton button : navButtons) {
            boolean active = button.getText().equals(name);
            button.setBackground(active ? CARD : SIDEBAR);
            button.setForeground(active ? GREEN : TEXT);
        }
    }

    // =====================================================================
    //  Page 1: Dashboard
    // =====================================================================
    private JPanel buildDashboardPage() {
        JPanel page = newPage("Dashboard");

        lblCount = new JLabel();
        lblDaily = new JLabel();
        lblMonthly = new JLabel();
        lblBill = new JLabel();
        lblHighest = new JLabel();
        lblLatest = new JLabel();

        JPanel grid = new JPanel(new GridLayout(2, 3, 18, 18));
        grid.setOpaque(false);
        grid.add(makeCard("Total Appliances", lblCount));
        grid.add(makeCard("Daily Consumption", lblDaily));
        grid.add(makeCard("Monthly Consumption", lblMonthly));
        grid.add(makeCard("Estimated Monthly Bill", lblBill));
        grid.add(makeCard("Highest Consumer", lblHighest));
        grid.add(makeCard("Latest Monthly Report", lblLatest));

        page.add(grid, BorderLayout.CENTER);
        return page;
    }

    private void refreshDashboard() {
        double daily = UsageCalculator.calculateTotalDaily(appliances);
        double monthly = UsageCalculator.calculateTotalMonthly(appliances);
        double bill = BillCalculator.calculateBill(monthly, pricePerUnit);
        Appliance top = UsageCalculator.findHighestConsumer(appliances);
        MonthlyReport latest = comparisonManager.getLatestReport();

        lblCount.setText(String.valueOf(appliances.size()));
        lblDaily.setText(String.format("%.2f kWh", daily));
        lblMonthly.setText(String.format("%.2f kWh", monthly));
        lblBill.setText("<html>" + BillCalculator.formatTaka(bill)
                + "<br><span style='font-size:11px'>at " + BillCalculator.formatTaka(pricePerUnit)
                + " per kWh</span></html>");

        if (top == null) {
            lblHighest.setText("None yet");
        } else {
            lblHighest.setText("<html>" + escapeHtml(top.getName())
                    + "<br><span style='font-size:11px'>" + String.format("%.1f", top.calculateMonthlyUsage())
                    + " kWh per month</span></html>");
        }

        if (latest == null) {
            lblLatest.setText("No report saved");
        } else {
            lblLatest.setText("<html>" + latest.getLabel()
                    + "<br><span style='font-size:11px'>" + String.format("%.1f", latest.getTotalKwh())
                    + " kWh, " + BillCalculator.formatTaka(latest.getEstimatedBill()) + "</span></html>");
        }
    }

    // =====================================================================
    //  Page 2: Add / edit appliance
    // =====================================================================
    private JPanel buildAddPage() {
        JPanel page = newPage("Add Appliance");

        typeBox = new JComboBox<>(new String[]{"Fan", "Light", "Air Conditioner", "Other"});
        nameField = new JTextField(20);
        wattField = new JTextField(20);
        qtyField = new JTextField(20);
        hoursField = new JTextField(20);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        addRow(form, 0, "Appliance Type", typeBox);
        addRow(form, 1, "Appliance Name", nameField);
        addRow(form, 2, "Wattage (W)", wattField);
        addRow(form, 3, "Quantity", qtyField);
        addRow(form, 4, "Daily Usage (hours, 0-24)", hoursField);

        saveButton = makeButton("Add Appliance", GREEN);
        saveButton.addActionListener(e -> saveAppliance());
        JButton clearButton = makeButton("Clear / Cancel", MUTED);
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(saveButton);
        buttons.add(clearButton);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = 5;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(18, 8, 0, 8);
        form.add(buttons, g);

        JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        holder.setOpaque(false);
        holder.add(form);
        page.add(holder, BorderLayout.CENTER);
        return page;
    }

    /** Validates the form, then adds a new appliance or updates the one being edited. */
    private void saveAppliance() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Appliance name cannot be empty.");
            return;
        }

        Double wattage = parseNumber(wattField.getText());
        if (wattage == null || wattage <= 0) {
            showError("Wattage must be a number greater than zero.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Quantity must be a whole number (for example 1, 2, 3).");
            return;
        }
        if (quantity <= 0) {
            showError("Quantity must be a positive integer.");
            return;
        }

        Double hours = parseNumber(hoursField.getText());
        if (hours == null || hours < 0 || hours > 24) {
            showError("Daily usage hours must be a number between 0 and 24.");
            return;
        }

        String type = (String) typeBox.getSelectedItem();
        Appliance appliance = FileManager.createAppliance(type, name, wattage, quantity, hours);

        boolean wasEditing = editingIndex >= 0;
        if (wasEditing) {
            appliances.set(editingIndex, appliance);
        } else {
            appliances.add(appliance);
        }

        if (!FileManager.saveAppliances(appliances)) {
            showError("The appliance was added, but it could not be saved to the file.");
        }
        clearForm();

        if (wasEditing) {
            showPage("My Appliances");
        } else {
            JOptionPane.showMessageDialog(this, "\"" + name + "\" was added successfully.",
                    "Appliance Added", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearForm() {
        typeBox.setSelectedIndex(0);
        nameField.setText("");
        wattField.setText("");
        qtyField.setText("");
        hoursField.setText("");
        editingIndex = -1;
        saveButton.setText("Add Appliance");
    }

    // =====================================================================
    //  Page 3: My appliances (JTable)
    // =====================================================================
    private JPanel buildAppliancesPage() {
        JPanel page = newPage("My Appliances");

        String[] columns = {"#", "Type", "Name", "Watts", "Qty", "Hours/Day", "Daily kWh", "Monthly kWh"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // editing is done through the form, not inside the table
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setFont(new Font(FONT, Font.PLAIN, 14));
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setGridColor(NAVY);
        table.setSelectionBackground(new Color(22, 101, 52));
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font(FONT, Font.BOLD, 14));
        table.getTableHeader().setBackground(SIDEBAR);
        table.getTableHeader().setForeground(GREEN);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JButton editButton = makeButton("Edit Selected", GREEN);
        editButton.addActionListener(e -> editSelected());
        JButton deleteButton = makeButton("Delete Selected", RED);
        deleteButton.addActionListener(e -> deleteSelected());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(editButton);
        buttons.add(deleteButton);

        page.add(scroll, BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);
        return page;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (int i = 0; i < appliances.size(); i++) {
            Appliance a = appliances.get(i);
            tableModel.addRow(new Object[]{
                    i + 1,
                    a.getApplianceType(),  // polymorphism: the right type name for each object
                    a.getName(),
                    formatNumber(a.getWattage()),
                    a.getQuantity(),
                    formatNumber(a.getHoursUsed()),
                    String.format("%.2f", a.calculateDailyUsage()),
                    String.format("%.2f", a.calculateMonthlyUsage())
            });
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select an appliance from the table first.");
            return;
        }
        Appliance a = appliances.get(row);
        typeBox.setSelectedItem(a.getApplianceType());
        nameField.setText(a.getName());
        wattField.setText(formatNumber(a.getWattage()));
        qtyField.setText(String.valueOf(a.getQuantity()));
        hoursField.setText(formatNumber(a.getHoursUsed()));
        editingIndex = row;
        saveButton.setText("Update Appliance");
        showPage("Add Appliance");
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select an appliance from the table first.");
            return;
        }
        Appliance a = appliances.get(row);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + a.getName() + "\"?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            appliances.remove(row);
            clearForm();
            if (!FileManager.saveAppliances(appliances)) {
                showError("The change could not be saved to the file.");
            }
            refreshTable();
        }
    }

    // =====================================================================
    //  Page 4: Bill calculator
    // =====================================================================
    private JPanel buildBillPage() {
        JPanel page = newPage("Bill Calculator");

        priceField = new JTextField(formatNumber(pricePerUnit), 12);
        lblBillKwh = makeLabel("", new Font(FONT, Font.BOLD, 16), TEXT);
        lblBillRate = makeLabel("", new Font(FONT, Font.BOLD, 16), TEXT);
        lblBillTotal = makeLabel("", new Font(FONT, Font.BOLD, 30), GREEN);

        JButton calcButton = makeButton("Calculate Bill", GREEN);
        calcButton.addActionListener(e -> calculateBill());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        addRow(form, 0, "Price per unit (" + BillCalculator.CURRENCY + " per kWh)", priceField);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = 1;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(12, 8, 20, 8);
        form.add(calcButton, g);

        addRow(form, 2, "Total Monthly Consumption", lblBillKwh);
        addRow(form, 3, "Rate Used", lblBillRate);
        addRow(form, 4, "Estimated Monthly Bill", lblBillTotal);

        JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        holder.setOpaque(false);
        holder.add(form);
        page.add(holder, BorderLayout.CENTER);
        return page;
    }

    private void calculateBill() {
        Double price = parseNumber(priceField.getText());
        if (price == null || price <= 0) {
            showError("Electricity price must be a valid positive number.");
            return;
        }
        pricePerUnit = price;
        refreshBillResults();
    }

    private void refreshBillResults() {
        double kwh = UsageCalculator.calculateTotalMonthly(appliances);
        double bill = BillCalculator.calculateBill(kwh, pricePerUnit);
        lblBillKwh.setText(String.format("%.2f kWh", kwh));
        lblBillRate.setText(BillCalculator.formatTaka(pricePerUnit) + " per kWh");
        lblBillTotal.setText(BillCalculator.formatTaka(bill));
    }

    // =====================================================================
    //  Page 5: Energy-saving tips
    // =====================================================================
    private JPanel buildTipsPage() {
        JPanel page = newPage("Energy-Saving Tips");

        tipsArea = new JTextArea();
        tipsArea.setEditable(false);
        tipsArea.setLineWrap(true);
        tipsArea.setWrapStyleWord(true);
        tipsArea.setFont(new Font(FONT, Font.PLAIN, 16));
        tipsArea.setBackground(CARD);
        tipsArea.setForeground(TEXT);
        tipsArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JScrollPane scroll = new JScrollPane(tipsArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private void refreshTips() {
        StringBuilder sb = new StringBuilder();
        for (String tip : EnergyAdvisor.generateTips(appliances)) {
            sb.append("\u2022 ").append(tip).append("\n\n");
        }
        tipsArea.setText(sb.toString());
        tipsArea.setCaretPosition(0);
    }

    // =====================================================================
    //  Page 6: Monthly comparison
    // =====================================================================
    private JPanel buildComparisonPage() {
        JPanel page = newPage("Monthly Comparison");

        // ----- Row 1: save the current totals as a monthly report -----
        monthBox = new JComboBox<>(MonthlyReport.getMonthNames());
        monthBox.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        yearField = new JTextField(String.valueOf(LocalDate.now().getYear()), 6);
        JButton saveReportButton = makeButton("Save Monthly Report", GREEN);
        saveReportButton.addActionListener(e -> saveMonthlyReport());

        JPanel saveRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        saveRow.setBackground(CARD);
        saveRow.add(makeLabel("Save current totals as:", new Font(FONT, Font.BOLD, 14), TEXT));
        saveRow.add(monthBox);
        saveRow.add(yearField);
        saveRow.add(saveReportButton);

        // ----- Row 2: choose two reports to compare -----
        reportBoxA = new JComboBox<>();
        reportBoxB = new JComboBox<>();
        JButton compareButton = makeButton("Compare", GREEN);
        compareButton.addActionListener(e -> compareReports());

        JPanel compareRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        compareRow.setBackground(CARD);
        compareRow.add(makeLabel("Compare:", new Font(FONT, Font.BOLD, 14), TEXT));
        compareRow.add(reportBoxA);
        compareRow.add(makeLabel("with", new Font(FONT, Font.PLAIN, 14), TEXT));
        compareRow.add(reportBoxB);
        compareRow.add(compareButton);

        JPanel controls = new JPanel(new GridLayout(2, 1, 0, 12));
        controls.setOpaque(false);
        controls.add(saveRow);
        controls.add(compareRow);

        // ----- Result text and bar chart -----
        resultLabel = makeLabel("<html>Save at least two monthly reports, select two of them and click Compare.</html>",
                new Font(FONT, Font.PLAIN, 15), MUTED);
        resultLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        chartPanel = new ChartPanel();

        JPanel lower = new JPanel(new BorderLayout(0, 12));
        lower.setOpaque(false);
        lower.add(resultLabel, BorderLayout.NORTH);
        lower.add(chartPanel, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 15));
        body.setOpaque(false);
        body.add(controls, BorderLayout.NORTH);
        body.add(lower, BorderLayout.CENTER);

        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private void saveMonthlyReport() {
        if (appliances.isEmpty()) {
            showError("Add at least one appliance before saving a monthly report.");
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Please enter a valid year, for example 2026.");
            return;
        }
        if (year < 2000 || year > 2100) {
            showError("Year must be between 2000 and 2100.");
            return;
        }
        int month = monthBox.getSelectedIndex() + 1;

        double kwh = UsageCalculator.calculateTotalMonthly(appliances);
        double bill = BillCalculator.calculateBill(kwh, pricePerUnit);
        MonthlyReport report = new MonthlyReport(month, year, appliances.size(), kwh, bill);

        int existing = comparisonManager.findReportIndex(month, year);
        if (existing >= 0) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "A report for " + report.getLabel() + " already exists.\nDo you want to replace it?",
                    "Duplicate Report", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            comparisonManager.replaceReport(existing, report);
        } else {
            comparisonManager.addReport(report);
        }

        if (!FileManager.saveReports(comparisonManager.getReports())) {
            showError("The report was created, but it could not be saved to the file.");
        }
        refreshReportBoxes();
        JOptionPane.showMessageDialog(this,
                "Report saved for " + report.getLabel() + ":\n"
                        + String.format("%.2f kWh", kwh) + "  |  " + BillCalculator.formatTaka(bill)
                        + "  (rate " + BillCalculator.formatTaka(pricePerUnit) + " per kWh)",
                "Report Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Refills both drop-downs from the saved reports (selects the two latest months). */
    private void refreshReportBoxes() {
        reportBoxA.removeAllItems();
        reportBoxB.removeAllItems();
        ArrayList<MonthlyReport> reports = comparisonManager.getReports();
        for (MonthlyReport r : reports) {
            reportBoxA.addItem(r.getLabel());
            reportBoxB.addItem(r.getLabel());
        }
        if (reports.size() >= 2) {
            reportBoxA.setSelectedIndex(reports.size() - 2);
            reportBoxB.setSelectedIndex(reports.size() - 1);
        }
    }

    private void compareReports() {
        ArrayList<MonthlyReport> reports = comparisonManager.getReports();
        if (reports.size() < 2) {
            showError("You need at least two saved monthly reports to compare.");
            return;
        }
        int i = reportBoxA.getSelectedIndex();
        int j = reportBoxB.getSelectedIndex();
        if (i < 0 || j < 0) {
            return;
        }
        if (i == j) {
            showError("Please select two different months.");
            return;
        }

        MonthlyReport from = reports.get(i);
        MonthlyReport to = reports.get(j);
        double kwhDiff = comparisonManager.consumptionDifference(from, to);
        double billDiff = comparisonManager.billDifference(from, to);
        double percent = Math.abs(comparisonManager.percentChange(from, to));

        StringBuilder sb = new StringBuilder("<html>");
        sb.append("<b>").append(from.getLabel()).append("  vs  ").append(to.getLabel()).append("</b><br>");
        sb.append("Consumption ").append(comparisonManager.getTrend(kwhDiff))
                .append(" by ").append(String.format("%.2f kWh (%.1f%%)", Math.abs(kwhDiff), percent)).append("<br>");
        sb.append("Estimated bill ").append(comparisonManager.getTrend(billDiff))
                .append(" by ").append(BillCalculator.formatTaka(Math.abs(billDiff))).append("<br><br>");
        sb.append(comparisonManager.getSummaryMessage(from, to));
        sb.append("</html>");

        resultLabel.setText(sb.toString());
        resultLabel.setForeground(kwhDiff < 0 ? GREEN : (kwhDiff > 0 ? RED : TEXT));
        chartPanel.setReports(from, to);
    }

    // =====================================================================
    //  Bar chart drawn with Swing's own painting (no chart library)
    // =====================================================================
    private static class ChartPanel extends JPanel {

        private MonthlyReport first;
        private MonthlyReport second;

        ChartPanel() {
            setBackground(CARD);
            setPreferredSize(new Dimension(400, 260));
        }

        void setReports(MonthlyReport first, MonthlyReport second) {
            this.first = first;
            this.second = second;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (first == null || second == null) {
                g2.setColor(MUTED);
                g2.setFont(new Font(FONT, Font.PLAIN, 14));
                drawCentered(g2, "The comparison chart will appear here.", getWidth() / 2, getHeight() / 2);
                return;
            }

            int half = getWidth() / 2;
            drawGroup(g2, 0, half, "Consumption (kWh)",
                    first.getTotalKwh(), second.getTotalKwh(),
                    String.format("%.1f", first.getTotalKwh()), String.format("%.1f", second.getTotalKwh()));
            drawGroup(g2, half, half, "Estimated Bill (" + BillCalculator.CURRENCY + ")",
                    first.getEstimatedBill(), second.getEstimatedBill(),
                    BillCalculator.formatTaka(first.getEstimatedBill()),
                    BillCalculator.formatTaka(second.getEstimatedBill()));
        }

        /** Draws two bars (one per month) for one measurement. */
        private void drawGroup(Graphics2D g2, int x, int groupWidth, String title,
                               double value1, double value2, String text1, String text2) {
            int top = 60;
            int baseline = getHeight() - 50;
            int maxBarHeight = baseline - top;
            double max = Math.max(value1, value2);
            if (max <= 0) {
                max = 1;
            }

            int barWidth = Math.min(90, groupWidth / 4);
            int centerX = x + groupWidth / 2;
            int x1 = centerX - barWidth - 15;
            int x2 = centerX + 15;
            int height1 = (int) (value1 / max * maxBarHeight);
            int height2 = (int) (value2 / max * maxBarHeight);

            g2.setFont(new Font(FONT, Font.BOLD, 15));
            g2.setColor(TEXT);
            drawCentered(g2, title, centerX, 28);

            g2.setColor(BLUE);
            g2.fillRoundRect(x1, baseline - height1, barWidth, height1, 8, 8);
            g2.setColor(GREEN);
            g2.fillRoundRect(x2, baseline - height2, barWidth, height2, 8, 8);

            g2.setColor(MUTED);
            g2.drawLine(x + 30, baseline, x + groupWidth - 30, baseline);

            g2.setFont(new Font(FONT, Font.BOLD, 13));
            g2.setColor(TEXT);
            drawCentered(g2, text1, x1 + barWidth / 2, baseline - height1 - 8);
            drawCentered(g2, text2, x2 + barWidth / 2, baseline - height2 - 8);

            g2.setFont(new Font(FONT, Font.PLAIN, 13));
            g2.setColor(MUTED);
            drawCentered(g2, first.getLabel(), x1 + barWidth / 2, baseline + 22);
            drawCentered(g2, second.getLabel(), x2 + barWidth / 2, baseline + 22);
        }

        private void drawCentered(Graphics2D g2, String text, int centerX, int y) {
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, centerX - fm.stringWidth(text) / 2, y);
        }
    }


    private JPanel newPage(String title) {
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(NAVY);
        page.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        page.add(makeLabel(title, new Font(FONT, Font.BOLD, 28), TEXT), BorderLayout.NORTH);
        return page;
    }

    private JPanel makeCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, GREEN),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        card.add(makeLabel(title, new Font(FONT, Font.PLAIN, 14), MUTED), BorderLayout.NORTH);
        valueLabel.setFont(new Font(FONT, Font.BOLD, 22));
        valueLabel.setForeground(GREEN);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JLabel makeLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JButton makeButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(new Font(FONT, Font.BOLD, 14));
        button.setBackground(background);
        button.setForeground(NAVY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void addRow(JPanel form, int row, String labelText, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row;
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        form.add(makeLabel(labelText, new Font(FONT, Font.PLAIN, 14), TEXT), g);

        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        form.add(field, g);
    }

    private Double parseNumber(String text) {
        try {
            double value = Double.parseDouble(text.trim());
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String formatNumber(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}
