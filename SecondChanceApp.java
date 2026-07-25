import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Calendar;

public class SecondChanceApp extends JFrame {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/SecondChanceDB";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Malhar@123";

    private JComboBox<String> categoryBox;
    private JComboBox<String> specBox;
    private JLabel specLabel;
    private JTextField yearField;
    private JLabel resultLabel;

    public SecondChanceApp() {
        setTitle("SecondChance: Marketplace for Broken Things");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.BLUE); 
        
        JLabel headerLabel = new JLabel("SecondChance Valuation");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        
        add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(5, 2, 10, 10));
        formPanel.setBackground(Color.LIGHT_GRAY);

        formPanel.add(new JLabel(" Select Part Category:"));
        String[] categories = {"Processor", "Graphics Card", "RAM", "ROM", "Printer", "Monitor"};
        categoryBox = new JComboBox<>(categories);
        formPanel.add(categoryBox);

        specLabel = new JLabel(" Select Specification:");
        formPanel.add(specLabel);
        specBox = new JComboBox<>();
        updateSpecBox();
        formPanel.add(specBox);

        formPanel.add(new JLabel(" Manufacture Year (e.g., 2019):"));
        yearField = new JTextField();
        formPanel.add(yearField);

        formPanel.add(new JLabel("")); 
        
        resultLabel = new JLabel(" Estimated Price: ₹0.00");
        resultLabel.setFont(new Font("Arial", Font.BOLD, 14));
        resultLabel.setForeground(Color.RED);
        formPanel.add(resultLabel);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton calculateButton = new JButton("Estimate & Save to DB");
        calculateButton.setBackground(Color.GREEN);
        buttonPanel.add(calculateButton);
        
        add(buttonPanel, BorderLayout.SOUTH);

        categoryBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSpecBox();
            }
        });

        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                processInput();
            }
        });
    }

    private void updateSpecBox() {
        String selectedCategory = (String) categoryBox.getSelectedItem();
        specBox.removeAllItems();

        switch (selectedCategory) {
            case "Processor":
                specLabel.setText(" Select Generation:");
                specBox.addItem("Pre-8th Gen / Old");
                specBox.addItem("8th/9th Gen");
                specBox.addItem("10th/11th Gen");
                specBox.addItem("12th Gen+");
                break;
            case "Graphics Card":
                specLabel.setText(" Select Series:");
                specBox.addItem("GTX 10-Series");
                specBox.addItem("GTX 16-Series");
                specBox.addItem("RTX 20-Series");
                specBox.addItem("RTX 30-Series");
                specBox.addItem("RTX 40-Series");
                break;
            case "RAM":
                specLabel.setText(" Select Type:");
                specBox.addItem("DDR3");
                specBox.addItem("DDR4");
                specBox.addItem("DDR5");
                break;
            case "ROM":
                specLabel.setText(" Select Storage Type:");
                specBox.addItem("HDD");
                specBox.addItem("SATA SSD");
                specBox.addItem("NVMe PCIe 3.0");
                specBox.addItem("NVMe PCIe 4.0+");
                break;
            case "Printer":
            case "Monitor":
                specLabel.setText(" Select Tier:");
                specBox.addItem("Standard / Office");
                specBox.addItem("High-End / Gaming");
                break;
        }
    }

    private void processInput() {
        try {
            String category = (String) categoryBox.getSelectedItem();
            String spec = (String) specBox.getSelectedItem();
            int year = Integer.parseInt(yearField.getText().trim());

            int currentYear = Calendar.getInstance().get(Calendar.YEAR);
            if (year > currentYear || year < 1990) {
                JOptionPane.showMessageDialog(this, "Please enter a valid manufacture year.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int yearsOld = currentYear - year;
            double estimatedPrice = calculatePrice(category, spec, yearsOld);

            resultLabel.setText(" Estimated Price: ₹" + String.format("%.2f", estimatedPrice));

            saveToDatabase(category, spec, year, yearsOld, estimatedPrice);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Year must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double calculatePrice(String category, String spec, int yearsOld) {
        double basePrice = 0.0;
        double specMultiplier = 1.0;

        switch (category) {
            case "Processor":
                basePrice = 15000;
                if (spec.equals("Pre-8th Gen / Old")) specMultiplier = 0.4;
                else if (spec.equals("8th/9th Gen")) specMultiplier = 0.6;
                else if (spec.equals("10th/11th Gen")) specMultiplier = 0.8;
                else if (spec.equals("12th Gen+")) specMultiplier = 0.95;
                break;
            case "Graphics Card":
                basePrice = 35000;
                if (spec.equals("GTX 10-Series")) specMultiplier = 0.3;
                else if (spec.equals("GTX 16-Series")) specMultiplier = 0.5;
                else if (spec.equals("RTX 20-Series")) specMultiplier = 0.7;
                else if (spec.equals("RTX 30-Series")) specMultiplier = 0.85;
                else if (spec.equals("RTX 40-Series")) specMultiplier = 0.95;
                break;
            case "RAM":
                basePrice = 30000; 
                if (spec.equals("DDR3")) specMultiplier = 0.4;
                else if (spec.equals("DDR4")) specMultiplier = 0.7;
                else if (spec.equals("DDR5")) specMultiplier = 0.9;
                break;
            case "ROM":
                basePrice = 11000;
                if (spec.equals("HDD")) specMultiplier = 0.3;
                else if (spec.equals("SATA SSD")) specMultiplier = 0.6;
                else if (spec.equals("NVMe PCIe 3.0")) specMultiplier = 0.8;
                else if (spec.equals("NVMe PCIe 4.0+")) specMultiplier = 0.95;
                break;
            case "Monitor":
            case "Printer":
                basePrice = 38000;
                if (spec.equals("Standard / Office")) specMultiplier = 0.6;
                else if (spec.equals("High-End / Gaming")) specMultiplier = 0.9;
                break;
        }

        double depreciationRate = 0.15;
        double finalPrice = (basePrice * specMultiplier) * Math.pow((1 - depreciationRate), yearsOld);

        return Math.max(finalPrice, 500.0);
    }

    private void saveToDatabase(String category, String spec, int year, int yearsOld, double price) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {

            String sql = "INSERT INTO ElectronicParts (part_category, part_specification, manufacture_year, years_old, estimated_price) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, category);
            pstmt.setString(2, spec);
            pstmt.setInt(3, year);
            pstmt.setInt(4, yearsOld);
            pstmt.setDouble(5, price);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                showBillScreen(category, spec, year, yearsOld, price);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showBillScreen(String category, String spec, int year, int yearsOld, double price) {
        JDialog billDialog = new JDialog(this, "Bill Receipt", true);
        billDialog.setSize(300, 350);
        billDialog.setLayout(new BorderLayout());
        billDialog.setLocationRelativeTo(this);

        JTextArea receiptText = new JTextArea();
        receiptText.setEditable(false);
        
        String billContent = 
                "==============================\n" +
                "       SECOND CHANCE BILL     \n" +
                "==============================\n\n" +
                " Category : " + category + "\n" +
                " Spec     : " + spec + "\n" +
                " Mfg Year : " + year + "\n" +
                " Item Age : " + yearsOld + " years\n\n" +
                "------------------------------\n" +
                " FINAL PRICE : ₹" + String.format("%.2f", price) + "\n" +
                "------------------------------\n\n" +
                "   Data Saved to Database!    \n";
                
        receiptText.setText(billContent);
        billDialog.add(receiptText, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close Bill");
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                billDialog.dispose();
            }
        });
        
        billDialog.add(closeButton, BorderLayout.SOUTH);
        billDialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SecondChanceApp().setVisible(true);
            }
        });
    }
}

}

});

}

}