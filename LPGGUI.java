import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;

public class LPGGUI {

    
    private static final double BASE_PRICE = 2000.0;
    
    private JFrame frame;
    private JTextField nameField;
    private JTextField phoneField;
    private JComboBox<String> typeBox;
    private JTextField citizenshipField;
    private JTextField subsidyField;
    private JTextField licenseField;
    private JSpinner qtySpinner;
    
    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JEditorPane receiptPane;
    

    private KpiCard customersCard;
    private KpiCard revenueCard;
    private RatioBar ratioBar;
    
    private List<CustomerBooking> cylindersList = new ArrayList<>();
    private int nextBookingId = 1001;
    private int nextCylinderId = 2001;
    private boolean isDarkMode = false;


    public static class CustomerBooking {
        private String customerName;
        private String customerPhone;
        private LPGCylinder cylinder;

        public CustomerBooking(String customerName, String customerPhone, LPGCylinder cylinder) {
            this.customerName = customerName;
            this.customerPhone = customerPhone;
            this.cylinder = cylinder;
        }

        public String getCustomerName() { return customerName; }
        public String getCustomerPhone() { return customerPhone; }
        public LPGCylinder getCylinder() { return cylinder; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
            
                FlatLightLaf.setup();
            } catch (Exception e) {
                System.err.println("FlatLaf failed to initialize. Falling back to default L&F.");
            }
            new LPGGUI().buildUI();
        });
    }

    private void buildUI() {
        frame = new JFrame("LPG Management System Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1020, 720);
        frame.setMinimumSize(new Dimension(980, 660));
        frame.setLocationRelativeTo(null);

        
        JPanel rootPanel = new JPanel(new BorderLayout(0, 0));
        rootPanel.add(buildSidebarPanel(), BorderLayout.WEST);
        rootPanel.add(buildRightPanel(), BorderLayout.CENTER);

        frame.add(rootPanel);

    
        loadSampleData();

        frame.setVisible(true);
    }

    
    private JScrollPane buildSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(310, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, UIManager.getColor("Component.borderColor")),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

    
        JLabel title = new JLabel("LPG System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UIManager.getColor("Component.focusColor"));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Cylinder Booking Registrar");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(UIManager.getColor("Label.disabledForeground"));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(24));

        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(0, 0, 12, 0);

        
        formPanel.add(makeLabel("Customer Name"), gbc);
        nameField = new JTextField();
        nameField.putClientProperty("JTextField.placeholderText", "Enter full name");
        nameField.putClientProperty("JComponent.roundRect", true);
        nameField.setPreferredSize(new Dimension(0, 36));
        addValidationClearer(nameField);
        formPanel.add(nameField, gbc);

        
        formPanel.add(makeLabel("Phone Number"), gbc);
        phoneField = new JTextField();
        phoneField.putClientProperty("JTextField.placeholderText", "Enter 10-digit number");
        phoneField.putClientProperty("JComponent.roundRect", true);
        phoneField.setPreferredSize(new Dimension(0, 36));
        addValidationClearer(phoneField);
        formPanel.add(phoneField, gbc);

        
        formPanel.add(makeLabel("Cylinder Type"), gbc);
        typeBox = new JComboBox<>(new String[]{"Domestic", "Commercial"});
        typeBox.putClientProperty("JComponent.roundRect", true);
        typeBox.setPreferredSize(new Dimension(0, 36));
        formPanel.add(typeBox, gbc);

        
        CardLayout formCardLayout = new CardLayout();
        JPanel typeSpecificPanel = new JPanel(formCardLayout);
        typeSpecificPanel.setOpaque(false);

        
        JPanel domesticCard = new JPanel(new GridBagLayout());
        domesticCard.setOpaque(false);
        GridBagConstraints gbcDom = new GridBagConstraints();
        gbcDom.fill = GridBagConstraints.HORIZONTAL;
        gbcDom.weightx = 1.0;
        gbcDom.gridwidth = GridBagConstraints.REMAINDER;
        gbcDom.insets = new Insets(0, 0, 10, 0);

        citizenshipField = new JTextField();
        citizenshipField.putClientProperty("JTextField.placeholderText", "Enter 12-digit citizenship no.");
        citizenshipField.putClientProperty("JComponent.roundRect", true);
        citizenshipField.setPreferredSize(new Dimension(0, 36));
        addValidationClearer(citizenshipField);

        subsidyField = new JTextField("300.0");
        subsidyField.putClientProperty("JTextField.placeholderText", "Subsidy amount (e.g. 300)");
        subsidyField.putClientProperty("JComponent.roundRect", true);
        subsidyField.setPreferredSize(new Dimension(0, 36));
        addValidationClearer(subsidyField);

        domesticCard.add(makeLabel("Citizenship Number"), gbcDom);
        domesticCard.add(citizenshipField, gbcDom);
        domesticCard.add(makeLabel("Subsidy Amount (Rs.)"), gbcDom);
        domesticCard.add(subsidyField, gbcDom);

    
        JPanel commercialCard = new JPanel(new GridBagLayout());
        commercialCard.setOpaque(false);
        GridBagConstraints gbcComm = new GridBagConstraints();
        gbcComm.fill = GridBagConstraints.HORIZONTAL;
        gbcComm.weightx = 1.0;
        gbcComm.gridwidth = GridBagConstraints.REMAINDER;
        gbcComm.insets = new Insets(0, 0, 10, 0);

        licenseField = new JTextField();
        licenseField.putClientProperty("JTextField.placeholderText", "Enter business license number");
        licenseField.putClientProperty("JComponent.roundRect", true);
        licenseField.setPreferredSize(new Dimension(0, 36));
        addValidationClearer(licenseField);

        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1, 1, 1000, 1);
        qtySpinner = new JSpinner(spinnerModel);
        qtySpinner.putClientProperty("JComponent.roundRect", true);
        qtySpinner.setPreferredSize(new Dimension(0, 36));
        ((JSpinner.DefaultEditor) qtySpinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);

        commercialCard.add(makeLabel("Business License"), gbcComm);
        commercialCard.add(licenseField, gbcComm);
        commercialCard.add(makeLabel("Quantity (Cylinders)"), gbcComm);
        commercialCard.add(qtySpinner, gbcComm);

        typeSpecificPanel.add(domesticCard, "Domestic");
        typeSpecificPanel.add(commercialCard, "Commercial");

        typeBox.addActionListener(e -> {
            String selected = (String) typeBox.getSelectedItem();
            formCardLayout.show(typeSpecificPanel, selected);
            clearValidationOutlines();
        });

        formPanel.add(typeSpecificPanel, gbc);
        sidebar.add(formPanel);
        sidebar.add(Box.createVerticalGlue());

        
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JButton addBtn = new JButton("Save Registration");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addBtn.putClientProperty("JButton.buttonType", "roundRect");
        addBtn.setBackground(UIManager.getColor("Component.focusColor"));
        addBtn.setForeground(Color.WHITE);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.addActionListener(e -> handleAdd());

        JButton resetBtn = new JButton("Reset Form");
        resetBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resetBtn.putClientProperty("JButton.buttonType", "roundRect");
        resetBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        resetBtn.addActionListener(e -> handleReset());

        JButton deleteBtn = new JButton("Delete Selection");
        deleteBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        deleteBtn.putClientProperty("JButton.buttonType", "roundRect");
        deleteBtn.putClientProperty("FlatLaf.style", "hoverBackground: #f8d7da; hoverForeground: #842029");
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.addActionListener(e -> handleDelete());

        buttonPanel.add(addBtn);
        buttonPanel.add(resetBtn);
        buttonPanel.add(deleteBtn);

        sidebar.add(buttonPanel);
        
        JScrollPane sidebarScroll = new JScrollPane(sidebar,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebarScroll.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, 
            UIManager.getColor("Component.borderColor")));
        sidebarScroll.getVerticalScrollBar().setUnitIncrement(10);
        return sidebarScroll;
    }

    
    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new BorderLayout(0, 0));
        right.setBackground(UIManager.getColor("Panel.background"));
        right.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        
        JPanel topBar = new JPanel(new BorderLayout(15, 0));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel rightTitle = new JLabel("LPG Booking Dashboard");
        rightTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        rightTitle.setForeground(UIManager.getColor("Label.foreground"));
        topBar.add(rightTitle, BorderLayout.WEST);

        
        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsBar.setOpaque(false);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(220, 36));
        searchField.putClientProperty("JTextField.placeholderText", "Search bookings...");
        searchField.putClientProperty("JComponent.roundRect", true);
        searchField.putClientProperty("JTextField.showClearButton", true);
        actionsBar.add(searchField);

        JButton importBtn = new JButton("Import CSV");
        importBtn.putClientProperty("JButton.buttonType", "roundRect");
        importBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        importBtn.addActionListener(e -> handleImportCSV());
        actionsBar.add(importBtn);

        JButton exportBtn = new JButton("Export CSV");
        exportBtn.putClientProperty("JButton.buttonType", "roundRect");
        exportBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        exportBtn.addActionListener(e -> handleExportCSV());
        actionsBar.add(exportBtn);

        JButton themeToggle = new JButton("🌓 Theme");
        themeToggle.putClientProperty("JButton.buttonType", "roundRect");
        themeToggle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        themeToggle.addActionListener(e -> toggleTheme());
        actionsBar.add(themeToggle);

        topBar.add(actionsBar, BorderLayout.EAST);
        right.add(topBar, BorderLayout.NORTH);

        
        JPanel mainContent = new JPanel(new BorderLayout(0, 15));
        mainContent.setOpaque(false);

        
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 15, 0));
        statsRow.setOpaque(false);
        statsRow.setPreferredSize(new Dimension(0, 75));

        customersCard = new KpiCard("Total Bookings", "0", new Color(41, 128, 185));
        revenueCard = new KpiCard("Total Revenue", "Rs. 0.00", new Color(39, 174, 96));

        
        JPanel ratioCard = new JPanel(new BorderLayout());
        ratioCard.setBackground(UIManager.getColor("Panel.background"));
        ratioCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel ratioTitle = new JLabel("CYLINDER CATEGORY RATIO");
        ratioTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        ratioTitle.setForeground(UIManager.getColor("Label.disabledForeground"));
        ratioBar = new RatioBar();
        ratioCard.add(ratioTitle, BorderLayout.NORTH);
        ratioCard.add(ratioBar, BorderLayout.CENTER);

        statsRow.add(customersCard);
        statsRow.add(revenueCard);
        statsRow.add(ratioCard);
        mainContent.add(statsRow, BorderLayout.NORTH);

        
        JSplitPane contentSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        contentSplit.setDividerLocation(260);
        contentSplit.setResizeWeight(0.5);
        contentSplit.setOpaque(false);
        contentSplit.setBorder(null);

        
        String[] cols = {"#", "Cylinder ID", "Customer Name", "Phone", "Type", "Qty", "Final Price", "Booking ID"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        
        int[] widths = {35, 95, 150, 95, 90, 45, 90, 85};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

         
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (val != null) {
                    String str = val.toString();
                    if (!sel) {
                        if ("Domestic".equals(str)) {
                            comp.setBackground(isDarkMode ? new Color(27, 79, 114) : new Color(235, 245, 251));
                            comp.setForeground(isDarkMode ? new Color(133, 193, 233) : new Color(41, 128, 185));
                        } else if ("Commercial".equals(str)) {
                            comp.setBackground(isDarkMode ? new Color(20, 90, 50) : new Color(235, 251, 239));
                            comp.setForeground(isDarkMode ? new Color(130, 224, 170) : new Color(39, 174, 96));
                        }
                    } else {
                        comp.setForeground(t.getSelectionForeground());
                        comp.setBackground(t.getSelectionBackground());
                    }
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return comp;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateReceiptCard();
            }
        });

        setupTableSearch();

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true));
        contentSplit.setTopComponent(tableScroll);

        
        JPanel receiptCardContainer = new JPanel(new BorderLayout());
        receiptCardContainer.setOpaque(false);
        receiptCardContainer.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        receiptPane = new JEditorPane();
        receiptPane.setContentType("text/html");
        receiptPane.setEditable(false);
        receiptPane.setOpaque(false);
        
        JScrollPane receiptScroll = new JScrollPane(receiptPane);
        receiptScroll.setBorder(BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true));
        receiptScroll.getVerticalScrollBar().setUnitIncrement(12);
        
        receiptCardContainer.add(receiptScroll, BorderLayout.CENTER);
        contentSplit.setBottomComponent(receiptCardContainer);

        mainContent.add(contentSplit, BorderLayout.CENTER);
        right.add(mainContent, BorderLayout.CENTER);

    
        receiptPane.setText("<html><body style='text-align: center; margin-top: 30px; font-family: Segoe UI, sans-serif; color: #888888;'>" +
                            "<h3>No Cylinder Selected</h3><p>Select a customer booking to view receipt details.</p></body></html>");

        return right;
    }

    
    private void setupTableSearch() {
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }

            private void filter() {
                String text = searchField.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });
    }


    private void handleAdd() {
        if (!validateInputs()) return;

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String type = (String) typeBox.getSelectedItem();

    
        for (CustomerBooking cb : cylindersList) {
            if (cb.getCustomerName().equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(frame,
                    "Customer \"" + name + "\" is already registered.",
                    "Duplicate Entry", JOptionPane.WARNING_MESSAGE);
                nameField.putClientProperty("JComponent.outline", "error");
                return;
            }
        }

        LPGCylinder cylinder;
        String bId = "BKN-" + nextBookingId++;
        
        if ("Domestic".equals(type)) {
            String cId = "DOM-" + nextCylinderId++;
            double subsidy = Double.parseDouble(subsidyField.getText().trim());
            String citizenship = citizenshipField.getText().trim();
            cylinder = new DomesticCylinder(cId, "Domestic", BASE_PRICE, 14.2, bId, subsidy, citizenship);
        } else {
            String cId = "COM-" + nextCylinderId++;
            String license = licenseField.getText().trim();
            int qty = (int) qtySpinner.getValue();
            cylinder = new CommercialCylinder(cId, "Commercial", BASE_PRICE, 19.0, bId, license, qty);
        }

        cylindersList.add(new CustomerBooking(name, phone, cylinder));
        
        updateTable();
        handleReset();
        
    
        int rowCount = table.getRowCount();
        if (rowCount > 0) {
            table.setRowSelectionInterval(rowCount - 1, rowCount - 1);
        }

        JOptionPane.showMessageDialog(frame, "Cylinder booking saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a row to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete the selected booking?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int modelRow = table.convertRowIndexToModel(row);
            cylindersList.remove(modelRow);
            updateTable();
            
            
            receiptPane.setText("<html><body style='text-align: center; margin-top: 30px; font-family: Segoe UI, sans-serif; color: #888888;'>" +
                                "<h3>No Cylinder Selected</h3><p>Select a customer booking to view receipt details.</p></body></html>");
        }
    }

    private void handleReset() {
        nameField.setText("");
        phoneField.setText("");
        citizenshipField.setText("");
        subsidyField.setText("300.0");
        licenseField.setText("");
        qtySpinner.setValue(1);
        clearValidationOutlines();
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        int idx = 1;
        for (CustomerBooking booking : cylindersList) {
            LPGCylinder cyl = booking.getCylinder();
            int qty = 1;
            if (cyl instanceof CommercialCylinder) {
                qty = ((CommercialCylinder) cyl).getQuantity();
            }
            
            tableModel.addRow(new Object[]{
                idx++,
                cyl.getCylinderId(),
                booking.getCustomerName(),
                booking.getCustomerPhone(),
                cyl.getCylinderType(),
                qty,
                String.format("Rs. %.2f", cyl.calculateFinalPrice() * qty),
                cyl.getBookingId()
            });
        }
        updateStats();
    }

    private void updateStats() {
        int totalCount = cylindersList.size();
        double totalRevenue = 0.0;
        int domesticCount = 0;
        int commercialCount = 0;
        
        for (CustomerBooking booking : cylindersList) {
            LPGCylinder cyl = booking.getCylinder();
            int qty = 1;
            if (cyl instanceof CommercialCylinder) {
                qty = ((CommercialCylinder) cyl).getQuantity();
                commercialCount++;
            } else {
                domesticCount++;
            }
            totalRevenue += cyl.calculateFinalPrice() * qty;
        }
        
        customersCard.setValue(String.valueOf(totalCount));
        revenueCard.setValue(String.format("Rs. %.2f", totalRevenue));
        ratioBar.setRatios(domesticCount, commercialCount);
    }


    private void updateReceiptCard() {
        int row = table.getSelectedRow();
        if (row == -1) {
            receiptPane.setText("<html><body style='text-align: center; margin-top: 30px; font-family: Segoe UI, sans-serif; color: #888888;'>" +
                                "<h3>No Cylinder Selected</h3><p>Select a customer booking to view receipt details.</p></body></html>");
            return;
        }
        
        int modelRow = table.convertRowIndexToModel(row);
        CustomerBooking booking = cylindersList.get(modelRow);
        LPGCylinder cylinder = booking.getCylinder();
        
        Color fgColor = UIManager.getColor("Label.foreground");
        Color bgColor = UIManager.getColor("Panel.background");
        Color borderColor = UIManager.getColor("Component.borderColor");
        
        String fgHex = toHtmlHex(fgColor != null ? fgColor : Color.BLACK);
        String bgHex = toHtmlHex(bgColor != null ? bgColor : Color.WHITE);
        String borderHex = toHtmlHex(borderColor != null ? borderColor : Color.GRAY);
        
        boolean isDom = cylinder instanceof DomesticCylinder;
        double unitPrice = cylinder.getBasePrice();
        double subsidyDiscount = isDom ? ((DomesticCylinder)cylinder).getSubsidyAmount() : 0.0;
        
        double commDiscount = 0.0;
        int qty = 1;
        String extraLabel = "";
        String extraValue = "";
        
        if (cylinder instanceof DomesticCylinder) {
            DomesticCylinder dc = (DomesticCylinder) cylinder;
            extraLabel = "Citizenship No";
            extraValue = dc.getCitizenshipNumber();
            qty = 1;
        } else if (cylinder instanceof CommercialCylinder) {
            CommercialCylinder cc = (CommercialCylinder) cylinder;
            extraLabel = "Business License";
            extraValue = cc.getBusinessLicense();
            qty = cc.getQuantity();
            unitPrice = cc.calculateFinalPrice();
            commDiscount = cc.getBasePrice() - unitPrice;
        }
        
        double finalUnitPrice = cylinder.calculateFinalPrice();
        double total = finalUnitPrice * qty;
        
        String badgeColor = isDom ? "#3498db" : "#2ecc71";
        String typeLabel = cylinder.getCylinderType().toUpperCase();
        
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><style>");
        sb.append("body { font-family: 'Segoe UI', Arial, sans-serif; font-size: 13px; color: ").append(fgHex).append("; margin: 10px; background-color: transparent; }");
        sb.append(".card { border: 1px solid ").append(borderHex).append("; padding: 15px; border-radius: 8px; background-color: ").append(bgHex).append("; }");
        sb.append(".title { font-size: 15px; font-weight: bold; color: ").append(isDom ? "#2980b9" : "#27ae60").append("; border-bottom: 2px solid ").append(borderHex).append("; padding-bottom: 5px; margin-bottom: 10px; }");
        sb.append("table { width: 100%; border-collapse: collapse; }");
        sb.append("td { padding: 4px 0; }");
        sb.append(".value { text-align: right; font-weight: bold; }");
        sb.append(".total-row { border-top: 1px dashed ").append(borderHex).append("; padding-top: 8px; margin-top: 8px; }");
        sb.append(".total-label { font-size: 14px; font-weight: bold; }");
        sb.append(".total-val { font-size: 16px; font-weight: bold; color: ").append(isDom ? "#2980b9" : "#27ae60").append("; text-align: right; }");
        sb.append(".badge { display: inline-block; padding: 2px 6px; font-size: 10px; font-weight: bold; border-radius: 4px; color: white; background-color: ").append(badgeColor).append("; }");
        sb.append("</style></head><body>");
        
        sb.append("<div class='card'>");
        sb.append("<div class='title'>Booking Receipt Summary</div>");
        sb.append("<table>");
        sb.append("<tr><td>Booking ID:</td><td class='value'>").append(cylinder.getBookingId()).append("</td></tr>");
        sb.append("<tr><td>Cylinder ID:</td><td class='value'>").append(cylinder.getCylinderId()).append("</td></tr>");
        sb.append("<tr><td>Customer Name:</td><td class='value'>").append(booking.getCustomerName()).append("</td></tr>");
        sb.append("<tr><td>Phone Number:</td><td class='value'>").append(booking.getCustomerPhone()).append("</td></tr>");
        sb.append("<tr><td>Cylinder Type:</td><td class='value'><span class='badge'>").append(typeLabel).append("</span></td></tr>");
        sb.append("<tr><td>Weight Profile:</td><td class='value'>").append(cylinder.getWeight()).append(" kg</td></tr>");
        
        sb.append("<tr><td colspan='2' style='height: 8px;'></td></tr>");
        sb.append("<tr><td>Standard Price:</td><td class='value'>Rs. ").append(String.format("%.2f", cylinder.getBasePrice())).append("</td></tr>");
        
        if (isDom) {
            sb.append("<tr><td>Subsidy Amount:</td><td class='value' style='color: #e74c3c;'>- Rs. ").append(String.format("%.2f", subsidyDiscount)).append("</td></tr>");
        } else {
            sb.append("<tr><td>Quantity Discount:</td><td class='value' style='color: #e74c3c;'>- Rs. ").append(String.format("%.2f", commDiscount)).append("</td></tr>");
        }
        
        sb.append("<tr><td>Final Unit Price:</td><td class='value'>Rs. ").append(String.format("%.2f", finalUnitPrice)).append("</td></tr>");
        sb.append("<tr><td>Quantity:</td><td class='value'>").append(qty).append("</td></tr>");
        sb.append("<tr><td>").append(extraLabel).append(":</td><td class='value'>").append(extraValue).append("</td></tr>");
        
        sb.append("<tr class='total-row'><td class='total-label'>TOTAL COST:</td><td class='total-val'>Rs. ").append(String.format("%.2f", total)).append("</td></tr>");
        
        sb.append("</table>");
        sb.append("</div>");
        sb.append("</body></html>");
        
        receiptPane.setText(sb.toString());
    }

    private String toHtmlHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    // Real-time error highlight cleaner
    private void addValidationClearer(JTextField field) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.putClientProperty("JComponent.outline", null);
            }
        });
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                field.putClientProperty("JComponent.outline", null);
            }
        });
    }

    private void clearValidationOutlines() {
        nameField.putClientProperty("JComponent.outline", null);
        phoneField.putClientProperty("JComponent.outline", null);
        citizenshipField.putClientProperty("JComponent.outline", null);
        subsidyField.putClientProperty("JComponent.outline", null);
        licenseField.putClientProperty("JComponent.outline", null);
    }

    private boolean validateInputs() {
        clearValidationOutlines();
        boolean valid = true;
        
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            nameField.putClientProperty("JComponent.outline", "error");
            valid = false;
        }
        
        String phone = phoneField.getText().trim();
        if (!phone.matches("\\d{10}")) {
            phoneField.putClientProperty("JComponent.outline", "error");
            valid = false;
        }
        
        String selectedType = (String) typeBox.getSelectedItem();
        if ("Domestic".equals(selectedType)) {
            String citizen = citizenshipField.getText().trim();
            if (!citizen.matches("\\d{12}")) {
                citizenshipField.putClientProperty("JComponent.outline", "error");
                valid = false;
            }
            
            try {
                double subsidy = Double.parseDouble(subsidyField.getText().trim());
                if (subsidy < 0) {
                    subsidyField.putClientProperty("JComponent.outline", "error");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                subsidyField.putClientProperty("JComponent.outline", "error");
                valid = false;
            }
        } else if ("Commercial".equals(selectedType)) {
            String license = licenseField.getText().trim();
            if (license.isEmpty()) {
                licenseField.putClientProperty("JComponent.outline", "error");
                valid = false;
            }
        }
        
        if (!valid) {
            JOptionPane.showMessageDialog(frame, "Please correct the highlighted fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
        return valid;
    }

    
    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        try {
            if (isDarkMode) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
            }
            FlatLaf.updateUI();
            updateReceiptCard();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    
    private void handleExportCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export to CSV");
        chooser.setSelectedFile(new File("cylinders_export.csv"));
        int option = chooser.showSaveDialog(frame);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                pw.println("CustomerName,CustomerPhone,CylinderId,CylinderType,BasePrice,Weight,BookingId,SubsidyOrLicense,CitizenshipOrQuantity");
                for (CustomerBooking booking : cylindersList) {
                    LPGCylinder cyl = booking.getCylinder();
                    String name = booking.getCustomerName();
                    String phone = booking.getCustomerPhone();
                    String id = cyl.getCylinderId();
                    String type = cyl.getCylinderType();
                    double bp = cyl.getBasePrice();
                    double w = cyl.getWeight();
                    String bid = cyl.getBookingId();
                    
                    String col7 = "";
                    String col8 = "";
                    if (cyl instanceof DomesticCylinder) {
                        DomesticCylinder dc = (DomesticCylinder) cyl;
                        col7 = String.valueOf(dc.getSubsidyAmount());
                        col8 = dc.getCitizenshipNumber();
                    } else if (cyl instanceof CommercialCylinder) {
                        CommercialCylinder cc = (CommercialCylinder) cyl;
                        col7 = cc.getBusinessLicense();
                        col8 = String.valueOf(cc.getQuantity());
                    }
                    
                    if (name.contains(",")) name = "\"" + name + "\"";
                    if (col7.contains(",")) col7 = "\"" + col7 + "\"";
                    
                    pw.printf("%s,%s,%s,%s,%.2f,%.2f,%s,%s,%s\n", name, phone, id, type, bp, w, bid, col7, col8);
                }
                JOptionPane.showMessageDialog(frame, "Data exported successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error saving CSV file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleImportCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import from CSV");
        int option = chooser.showOpenDialog(frame);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String header = br.readLine();
                String line;
                List<CustomerBooking> imported = new ArrayList<>();
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    if (parts.length < 9) continue;
                    
                    String name = parts[0].replace("\"", "").trim();
                    String phone = parts[1].trim();
                    String id = parts[2].trim();
                    String type = parts[3].trim();
                    double bp = Double.parseDouble(parts[4]);
                    double w = Double.parseDouble(parts[5]);
                    String bid = parts[6].trim();
                    
                    LPGCylinder cyl;
                    if ("Domestic".equalsIgnoreCase(type)) {
                        double subsidy = Double.parseDouble(parts[7]);
                        String citizenship = parts[8].trim();
                        cyl = new DomesticCylinder(id, "Domestic", bp, w, bid, subsidy, citizenship);
                    } else {
                        String license = parts[7].replace("\"", "").trim();
                        int qty = Integer.parseInt(parts[8].trim());
                        cyl = new CommercialCylinder(id, "Commercial", bp, w, bid, license, qty);
                    }
                    
                    imported.add(new CustomerBooking(name, phone, cyl));
                    
                    try {
                        if (id.contains("-")) {
                            int num = Integer.parseInt(id.substring(id.indexOf("-") + 1));
                            if (num >= nextCylinderId) nextCylinderId = num + 1;
                        }
                    } catch (Exception ignored) {}
                    try {
                        if (bid.contains("-")) {
                            int num = Integer.parseInt(bid.substring(bid.indexOf("-") + 1));
                            if (num >= nextBookingId) nextBookingId = num + 1;
                        }
                    } catch (Exception ignored) {}
                }
                
                int choice = JOptionPane.showOptionDialog(frame,
                    "Do you want to append the imported bookings to the current list or replace the current list?",
                    "Import Options",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{"Append", "Replace", "Cancel"},
                    "Append");
                
                if (choice == JOptionPane.YES_OPTION) {
                    cylindersList.addAll(imported);
                } else if (choice == JOptionPane.NO_OPTION) {
                    cylindersList = imported;
                } else {
                    return;
                }
                
                updateTable();
                updateStats();
                JOptionPane.showMessageDialog(frame, "Imported " + imported.size() + " records successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error loading CSV file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadSampleData() {
    
        LPGCylinder d1 = new DomesticCylinder("DOM-2001", "Domestic", BASE_PRICE, 14.2, "BKN-1001", 300.0, "123456789012");
        cylindersList.add(new CustomerBooking("Suresh Sharma", "9841234567", d1));

        LPGCylinder c1 = new CommercialCylinder("COM-2002", "Commercial", BASE_PRICE, 19.0, "BKN-1002", "LIC-99882", 8);
        cylindersList.add(new CustomerBooking("Royal Bakery", "9801122334", c1));

        LPGCylinder d2 = new DomesticCylinder("DOM-2003", "Domestic", BASE_PRICE, 14.2, "BKN-1003", 250.0, "987654321098");
        cylindersList.add(new CustomerBooking("Deepak Adhikari", "9851098765", d2));

        nextBookingId = 1004;
        nextCylinderId = 2004;

        updateTable();
    }


    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(UIManager.getColor("Label.foreground"));
        return lbl;
    }


    private static class KpiCard extends JPanel {
        private final JLabel valLabel;
        public KpiCard(String title, String val, Color accentColor) {
            setLayout(new BorderLayout(5, 2));
            setBackground(UIManager.getColor("Panel.background"));
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
            ));
            
            JLabel titleLabel = new JLabel(title.toUpperCase());
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
            titleLabel.setForeground(UIManager.getColor("Label.disabledForeground"));
            
            valLabel = new JLabel(val);
            valLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            valLabel.setForeground(accentColor);
            
            add(titleLabel, BorderLayout.NORTH);
            add(valLabel, BorderLayout.CENTER);
        }
        
        public void setValue(String val) {
            valLabel.setText(val);
        }
    }


    private static class RatioBar extends JComponent {
        private double domesticPercent = 0.5;
        private double commercialPercent = 0.5;

        public void setRatios(int domestic, int commercial) {
            int total = domestic + commercial;
            if (total == 0) {
                domesticPercent = 0.5;
                commercialPercent = 0.5;
            } else {
                domesticPercent = (double) domestic / total;
                commercialPercent = (double) commercial / total;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = Math.min(getHeight(), 20);
            int y = (getHeight() - h) / 2;
            int arc = 8;

            
            g2.setColor(UIManager.getColor("Component.borderColor"));
            g2.fillRoundRect(0, y, w, h, arc, arc);

            int split = (int) (w * domesticPercent);

            Shape clip = new RoundRectangle2D.Float(0, y, w, h, arc, arc);
            g2.setClip(clip);

            
            g2.setColor(new Color(52, 152, 219));
            g2.fillRect(0, y, split, h);

        
            g2.setColor(new Color(46, 204, 113));
            g2.fillRect(split, y, w - split, h);

            g2.setClip(null);

        
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();

            if (domesticPercent > 0.15) {
                String label = String.format("Dom: %.0f%%", domesticPercent * 100);
                int tx = 8;
                int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(label, tx, ty);
            }
            if (commercialPercent > 0.15) {
                String label = String.format("Com: %.0f%%", commercialPercent * 100);
                int tx = w - fm.stringWidth(label) - 8;
                int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(label, tx, ty);
            }
            g2.dispose();
        }
    }
}