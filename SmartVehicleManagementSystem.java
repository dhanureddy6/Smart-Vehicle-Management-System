import java.awt.*;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class SmartVehicleManagementSystem extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color NAVY = new Color(15, 35, 74);
    private static final Color NAVY_DARK = new Color(10, 27, 59);
    private static final Color CANVAS = new Color(244, 247, 253);
    private static final Color TEXT = new Color(30, 42, 70);
    private static final Color MUTED = new Color(125, 137, 164);
    private static final Color WHITE = Color.WHITE;

    private DefaultTableModel model;
    private JTable table;
    private JLabel totalLabel;
    private JLabel activeLabel;
    private JLabel maintenanceLabel;
    private JLabel driversLabel;
    private JPanel cardsPanel;
    private CategoryChart categoryChart;
    private MaintenanceChart maintenanceChart;
    private int driverCount = 3;

    @SuppressWarnings("this-escape")
    public SmartVehicleManagementSystem() {
        super("Fleetrix - Smart Vehicle Management");
        setSize(1380, 820);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainPanel(), BorderLayout.CENTER);

        addSampleData();
        updateDashboard();
        setVisible(true);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new RoundedPanel(0, NAVY);
        sidebar.setPreferredSize(new Dimension(220, 800));
        sidebar.setLayout(new BorderLayout());

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 22));
        brand.setOpaque(false);
        JLabel mark = new JLabel("F");
        mark.setPreferredSize(new Dimension(42, 42));
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setOpaque(true);
        mark.setBackground(new Color(56, 112, 255));
        mark.setForeground(WHITE);
        mark.setFont(new Font("SansSerif", Font.BOLD, 21));
        brand.add(mark);

        JLabel brandText = new JLabel("<html><b>Fleetrix</b><br><font size='2' color='#9FB1D1'>FLEET CONTROL</font></html>");
        brandText.setForeground(WHITE);
        brandText.setFont(new Font("SansSerif", Font.PLAIN, 17));
        brand.add(brandText);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setBorder(new EmptyBorder(24, 12, 12, 12));

        navigation.add(createNavButton("Dashboard", "\u25A0", new Color(88, 145, 255), true));
        navigation.add(createNavButton("Vehicles", "\u25C6", new Color(61, 198, 174), false));
        navigation.add(createNavButton("Add Vehicle", "\u2795", new Color(91, 120, 255), false));
        navigation.add(createNavButton("Add Driver", "\u25CB", new Color(166, 112, 255), false));
        navigation.add(createNavButton("Search", "\u25CE", new Color(255, 188, 76), false));
        navigation.add(createNavButton("Update Status", "\u25B7", new Color(64, 200, 224), false));
        navigation.add(createNavButton("Reports", "\u25A3", new Color(247, 117, 144), false));

        sidebar.add(navigation, BorderLayout.CENTER);

        JButton exit = createNavButton("Exit", "\u25C0", new Color(255, 118, 118), false);
        exit.addActionListener(e -> System.exit(0));
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 12, 20, 12));
        footer.add(exit, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavButton(String text, String icon, Color iconColor, boolean active) {
        JButton button = new RoundedButton(text, icon, iconColor);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        if (active) {
            button.setBackground(new Color(31, 57, 105));
        } else {
            button.setContentAreaFilled(false);
        }
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(active ? WHITE : new Color(191, 205, 229));

        if (text.equals("Dashboard")) {
            button.addActionListener(e -> scrollToDashboard());
        } else if (text.equals("Vehicles")) {
            button.addActionListener(e -> table.clearSelection());
        } else if (text.equals("Add Vehicle")) {
            button.addActionListener(e -> addVehicle());
        } else if (text.equals("Add Driver")) {
            button.addActionListener(e -> addDriver());
        } else if (text.equals("Search")) {
            button.addActionListener(e -> searchVehicle());
        } else if (text.equals("Update Status")) {
            button.addActionListener(e -> updateStatus());
        } else if (text.equals("Reports")) {
            button.addActionListener(e -> showReport());
        }
        return button;
    }

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(CANVAS);
        main.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Fleet Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Monitor your vehicles, maintenance and fleet performance");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(createActionButton("Add Vehicle", new Color(67, 105, 255), e -> addVehicle()));
        actions.add(createActionButton("Add Driver", new Color(143, 96, 245), e -> addDriver()));
        actions.add(createActionButton("View Reports", new Color(36, 173, 133), e -> showReport()));
        header.add(actions, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        cardsPanel = new JPanel(new GridLayout(1, 4, 16, 16));
        cardsPanel.setOpaque(false);
        cardsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));
        cardsPanel.setPreferredSize(new Dimension(900, 145));

        totalLabel = new JLabel("0");
        activeLabel = new JLabel("0");
        maintenanceLabel = new JLabel("0");
        driversLabel = new JLabel(String.valueOf(driverCount));

        cardsPanel.add(createStatCard("Total Vehicles", totalLabel, "\u25A0",
                new Color(55, 111, 240), new Color(98, 161, 255)));
        cardsPanel.add(createStatCard("Active Vehicles", activeLabel, "\u25CF",
                new Color(30, 170, 143), new Color(81, 211, 172)));
        cardsPanel.add(createStatCard("Under Maintenance", maintenanceLabel, "\u25B2",
                new Color(242, 154, 48), new Color(255, 193, 91)));
        cardsPanel.add(createStatCard("Total Drivers", driversLabel, "\u25C9",
                new Color(132, 82, 226), new Color(183, 126, 245)));

        cardsPanel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent event) {
                int width = cardsPanel.getWidth();
                int columns = width >= 1000 ? 4 : width >= 650 ? 2 : 1;
                GridLayout layout = (GridLayout) cardsPanel.getLayout();
                if (layout.getColumns() != columns) {
                    cardsPanel.setLayout(new GridLayout(0, columns, 16, 16));
                    cardsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                            columns == 1 ? 560 : columns == 2 ? 306 : 145));
                    cardsPanel.revalidate();
                }
            }
        });

        content.add(cardsPanel);
        content.add(Box.createVerticalStrut(18));

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 16));
        charts.setOpaque(false);
        charts.setPreferredSize(new Dimension(900, 230));
        charts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        categoryChart = new CategoryChart();
        maintenanceChart = new MaintenanceChart();
        charts.add(createChartPanel("Vehicle Categories", categoryChart));
        charts.add(createChartPanel("Monthly Maintenance", maintenanceChart));
        content.add(charts);
        content.add(Box.createVerticalStrut(18));

        JPanel tablePanel = createRecentVehiclesPanel();
        tablePanel.setMinimumSize(new Dimension(600, 240));
        content.add(tablePanel);

        JScrollPane page = new JScrollPane(content);
        page.setBorder(null);
        page.getVerticalScrollBar().setUnitIncrement(16);
        page.getViewport().setBackground(CANVAS);
        main.add(page, BorderLayout.CENTER);
        return main;
    }

    private JButton createActionButton(String text, Color color, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(WHITE);
        button.setBackground(color);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.addActionListener(action);
        return button;
    }

    private JPanel createStatCard(String title, JLabel value, String icon,
                                  Color start, Color end) {
        JPanel card = new GradientCard(start, end);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(18, 18, 16, 18));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setPreferredSize(new Dimension(46, 46));
        iconLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        iconLabel.setForeground(WHITE);
        iconLabel.setOpaque(true);
        iconLabel.setBackground(new Color(255, 255, 255, 55));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(title);
        name.setForeground(new Color(255, 255, 255, 230));
        name.setFont(new Font("SansSerif", Font.BOLD, 13));
        value.setForeground(WHITE);
        value.setFont(new Font("SansSerif", Font.BOLD, 30));
        text.add(name);
        text.add(Box.createVerticalStrut(7));
        text.add(value);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel createChartPanel(String title, JComponent chart) {
        JPanel panel = new RoundedPanel(16, WHITE);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(13, 16, 12, 16));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 14));
        heading.setForeground(TEXT);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(chart, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRecentVehiclesPanel() {
        JPanel panel = new RoundedPanel(16, WHITE);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(12, 16, 14, 16));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Recent Vehicles");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT);
        heading.add(title, BorderLayout.WEST);

        JButton delete = createSmallAction("Delete Selected", new Color(255, 238, 238),
                new Color(220, 80, 100), e -> deleteVehicle());
        heading.add(delete, BorderLayout.EAST);
        panel.add(heading, BorderLayout.NORTH);

        String[] columns = {"Vehicle ID", "Vehicle", "Registration", "Category", "Status", "Action"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(44);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setForeground(MUTED);
        header.setBackground(new Color(248, 250, 254));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));

        table.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new ActionRenderer());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                int column = table.columnAtPoint(event.getPoint());
                if (row >= 0 && column == 5) {
                    showVehicleDetails(row);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(236, 239, 246)));
        scroll.getViewport().setBackground(WHITE);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JButton createSmallAction(String text, Color background, Color foreground,
                                      ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(7, 11, 7, 11));
        button.addActionListener(action);
        return button;
    }

    private void addSampleData() {
        model.addRow(new Object[]{"V101", "Toyota Innova", "KA 01 AB 1234", "SUV", "Available", "Details"});
        model.addRow(new Object[]{"V102", "Honda City", "KA 02 CD 5678", "Sedan", "In Use", "Details"});
        model.addRow(new Object[]{"V103", "Royal Enfield", "KA 03 EF 9012", "Motorcycle", "Maintenance", "Details"});
        model.addRow(new Object[]{"V104", "Tata Nexon", "KA 04 GH 3456", "SUV", "Available", "Details"});
        model.addRow(new Object[]{"V105", "Ashok Leyland", "KA 05 IJ 7890", "Truck", "Inactive", "Details"});
    }

    private void scrollToDashboard() {
        updateDashboard();
        getContentPane().revalidate();
    }

    void addVehicle() {
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField number = new JTextField();
        JComboBox<String> type = new JComboBox<>(new String[]{"SUV", "Sedan", "Truck", "Motorcycle", "Van"});
        JComboBox<String> status = new JComboBox<>(new String[]{"Available", "In Use", "Inactive", "Maintenance"});

        JPanel panel = new JPanel(new GridLayout(5, 2, 12, 12));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel("Vehicle ID"));
        panel.add(id);
        panel.add(new JLabel("Vehicle Name"));
        panel.add(name);
        panel.add(new JLabel("Registration"));
        panel.add(number);
        panel.add(new JLabel("Category"));
        panel.add(type);
        panel.add(new JLabel("Status"));
        panel.add(status);

        int result = JOptionPane.showConfirmDialog(this, panel, "Register New Vehicle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        if (id.getText().trim().isEmpty() || name.getText().trim().isEmpty()
                || number.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a vehicle ID, name and registration.",
                    "Required Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equalsIgnoreCase(id.getText().trim())
                    || model.getValueAt(i, 2).toString().equalsIgnoreCase(number.getText().trim())) {
                JOptionPane.showMessageDialog(this, "This vehicle ID or registration already exists.",
                        "Duplicate Vehicle", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        model.insertRow(0, new Object[]{id.getText().trim(), name.getText().trim(),
                number.getText().trim(), type.getSelectedItem(), status.getSelectedItem(), "Details"});
        updateDashboard();
        JOptionPane.showMessageDialog(this, "Vehicle added successfully.");
    }

    void addDriver() {
        JTextField name = new JTextField();
        JTextField license = new JTextField();
        JComboBox<String> status = new JComboBox<>(new String[]{"Available", "On Route", "On Leave"});
        JPanel panel = new JPanel(new GridLayout(3, 2, 12, 12));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel("Driver Name"));
        panel.add(name);
        panel.add(new JLabel("License Number"));
        panel.add(license);
        panel.add(new JLabel("Status"));
        panel.add(status);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Driver",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            if (name.getText().trim().isEmpty() || license.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all driver details.",
                        "Required Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            driverCount++;
            updateDashboard();
            JOptionPane.showMessageDialog(this, "Driver " + name.getText().trim()
                    + " added successfully.");
        }
    }

    void searchVehicle() {
        String query = JOptionPane.showInputDialog(this,
                "Search by vehicle ID, name or registration:");
        if (query == null || query.trim().isEmpty()) return;
        boolean found = false;
        for (int i = 0; i < model.getRowCount(); i++) {
            String id = model.getValueAt(i, 0).toString();
            String name = model.getValueAt(i, 1).toString();
            String registration = model.getValueAt(i, 2).toString();
            String needle = query.trim().toLowerCase();
            if (id.toLowerCase().contains(needle)
                    || name.toLowerCase().contains(needle)
                    || registration.toLowerCase().contains(needle)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                found = true;
                break;
            }
        }
        JOptionPane.showMessageDialog(this, found ? "Vehicle found." : "Vehicle not found.");
    }

    void updateStatus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle from the table.");
            return;
        }
        String[] statuses = {"Available", "In Use", "Inactive", "Maintenance"};
        String selected = (String) JOptionPane.showInputDialog(this,
                "Select New Vehicle Status:", "Update Status",
                JOptionPane.QUESTION_MESSAGE, null, statuses,
                model.getValueAt(row, 4));
        if (selected != null) {
            model.setValueAt(selected, row, 4);
            updateDashboard();
            JOptionPane.showMessageDialog(this, "Vehicle status updated.");
        }
    }

    void deleteVehicle() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete the selected vehicle?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            updateDashboard();
            JOptionPane.showMessageDialog(this, "Vehicle deleted successfully.");
        }
    }

    private void showVehicleDetails(int row) {
        String message = "VEHICLE DETAILS\n\n"
                + "Vehicle ID: " + model.getValueAt(row, 0)
                + "\nVehicle: " + model.getValueAt(row, 1)
                + "\nRegistration: " + model.getValueAt(row, 2)
                + "\nCategory: " + model.getValueAt(row, 3)
                + "\nStatus: " + model.getValueAt(row, 4);
        JOptionPane.showMessageDialog(this, message, "Vehicle Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    void updateDashboard() {
        int total = model.getRowCount();
        int active = 0;
        int maintenance = 0;
        Map<String, Integer> categories = new LinkedHashMap<>();

        for (int i = 0; i < total; i++) {
            String status = model.getValueAt(i, 4).toString();
            if ("Active".equals(status) || "Available".equals(status) || "In Use".equals(status)) {
                active++;
            }
            if ("Maintenance".equals(status)) maintenance++;
            String category = model.getValueAt(i, 3).toString();
            categories.put(category, categories.getOrDefault(category, 0) + 1);
        }
        totalLabel.setText(String.valueOf(total));
        activeLabel.setText(String.valueOf(active));
        maintenanceLabel.setText(String.valueOf(maintenance));
        driversLabel.setText(String.valueOf(driverCount));
        categoryChart.setCategories(categories);
        maintenanceChart.repaint();
    }

    void showReport() {
        updateDashboard();
        String message = "FLEET MANAGEMENT REPORT\n\n"
                + "Total Vehicles: " + totalLabel.getText()
                + "\nActive Vehicles: " + activeLabel.getText()
                + "\nUnder Maintenance: " + maintenanceLabel.getText()
                + "\nTotal Drivers: " + driversLabel.getText();
        JOptionPane.showMessageDialog(this, message, "Fleet Report",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int radius;
        private final Color background;

        RoundedPanel(int radius, Color background) {
            this.radius = radius;
            this.background = background;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
        }
    }

    private static class GradientCard extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color start;
        private final Color end;

        GradientCard(Color start, Color end) {
            this.start = start;
            this.end = end;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint paint = new GradientPaint(0, 0, start, getWidth(), getHeight(), end);
            g2.setPaint(paint);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.setColor(new Color(255, 255, 255, 38));
            g2.fillOval(getWidth() - 72, -34, 100, 100);
            g2.dispose();
        }
    }

    private static class RoundedButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final String icon;
        private final Color iconColor;

        RoundedButton(String text, String icon, Color iconColor) {
            super(text);
            this.icon = icon;
            this.iconColor = iconColor;
            setBorder(new EmptyBorder(8, 10, 8, 10));
            setBorderPainted(false);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover()) g2.setColor(new Color(255, 255, 255, 18));
            else g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

            g2.setColor(iconColor);
            g2.fillRoundRect(10, 8, 32, 32, 9, 9);
            g2.setColor(WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(icon, 26 - fm.stringWidth(icon) / 2, 29);
            g2.setFont(getFont());
            g2.setColor(getForeground());
            g2.drawString(getText(), 54, 30);
            g2.dispose();
        }
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JLabel label = new JLabel(String.valueOf(value), SwingConstants.CENTER);
            label.setOpaque(true);
            label.setFont(new Font("SansSerif", Font.BOLD, 11));
            String status = String.valueOf(value);
            if ("Active".equals(status) || "Available".equals(status)
                    || "In Use".equals(status)) {
                label.setBackground(new Color(224, 246, 238));
                label.setForeground(new Color(32, 157, 124));
            } else if ("Maintenance".equals(status)) {
                label.setBackground(new Color(255, 239, 216));
                label.setForeground(new Color(221, 145, 45));
            } else {
                label.setBackground(new Color(237, 240, 247));
                label.setForeground(new Color(120, 132, 158));
            }
            return label;
        }
    }

    private static class ActionRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JLabel label = new JLabel("Details", SwingConstants.CENTER);
            label.setFont(new Font("SansSerif", Font.BOLD, 11));
            label.setForeground(new Color(73, 109, 221));
            return label;
        }
    }

    private static class CategoryChart extends JPanel {
        private static final long serialVersionUID = 1L;
        private LinkedHashMap<String, Integer> categories = new LinkedHashMap<>();

        CategoryChart() {
            setOpaque(false);
            categories.put("SUV", 2);
            categories.put("Sedan", 1);
            categories.put("Truck", 1);
            categories.put("Motorcycle", 1);
        }

        void setCategories(Map<String, Integer> categories) {
            this.categories = new LinkedHashMap<>(categories);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = 92;
            int cy = getHeight() / 2 + 4;
            int diameter = Math.min(118, getHeight() - 32);
            int total = categories.values().stream().mapToInt(Integer::intValue).sum();
            if (total == 0) total = 1;
            Color[] colors = {
                    new Color(72, 125, 242), new Color(52, 190, 160),
                    new Color(247, 171, 75), new Color(157, 112, 239),
                    new Color(239, 111, 143)
            };

            int start = 90;
            int index = 0;
            for (Map.Entry<String, Integer> entry : categories.entrySet()) {
                int arc = (int) Math.round(entry.getValue() * 360.0 / total);
                g2.setColor(colors[index++ % colors.length]);
                g2.fillArc(cx - diameter / 2, cy - diameter / 2, diameter, diameter,
                        start, arc);
                start += arc;
            }
            g2.setColor(WHITE);
            g2.fillOval(cx - diameter / 2 + 28, cy - diameter / 2 + 28,
                    diameter - 56, diameter - 56);
            g2.setColor(TEXT);
            g2.setFont(new Font("SansSerif", Font.BOLD, 17));
            String text = String.valueOf(total);
            g2.drawString(text, cx - g2.getFontMetrics().stringWidth(text) / 2, cy + 5);

            int legendX = cx + diameter / 2 + 24;
            int legendY = cy - 50;
            index = 0;
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            for (Map.Entry<String, Integer> entry : categories.entrySet()) {
                g2.setColor(colors[index % colors.length]);
                g2.fillRoundRect(legendX, legendY + index * 25, 9, 9, 4, 4);
                g2.setColor(TEXT);
                g2.drawString(entry.getKey(), legendX + 17, legendY + 9 + index * 25);
                g2.setColor(MUTED);
                g2.drawString(String.valueOf(entry.getValue()), legendX + 82,
                        legendY + 9 + index * 25);
                index++;
            }
            g2.dispose();
        }
    }

    private static class MaintenanceChart extends JPanel {
        private static final long serialVersionUID = 1L;

        MaintenanceChart() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int[] values = {8, 11, 7, 15, 12, 18, 14};
            String[] labels = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul"};
            int left = 24;
            int bottom = getHeight() - 22;
            int chartHeight = getHeight() - 48;
            int chartWidth = getWidth() - 52;
            int slot = chartWidth / values.length;

            g2.setColor(new Color(238, 241, 247));
            for (int i = 0; i <= 4; i++) {
                int y = bottom - i * chartHeight / 4;
                g2.drawLine(left, y, getWidth() - 20, y);
            }

            for (int i = 0; i < values.length; i++) {
                int barHeight = values[i] * chartHeight / 20;
                int x = left + i * slot + slot / 2 - 12;
                int y = bottom - barHeight;
                GradientPaint paint = new GradientPaint(x, y, new Color(96, 133, 239),
                        x, bottom, new Color(166, 116, 239));
                g2.setPaint(paint);
                g2.fillRoundRect(x, y, 24, barHeight, 8, 8);
                g2.setColor(MUTED);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(labels[i], x + 12 - fm.stringWidth(labels[i]) / 2, bottom + 15);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            SmartVehicleManagementSystem app = new SmartVehicleManagementSystem();
            app.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        });
    }
}
