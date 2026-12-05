import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

class BillingSystem {
	static final String URL = "jdbc:mysql://localhost:3306/billing_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
	static final String USER = "root";
	static final String PASSWORD = "root";
	static Connection con;
	static double total = 0;

	static void showBills() {
		JFrame bf;
		JLabel label;
		JTextArea area;
		JScrollPane scroll;
		Statement st;
		ResultSet rs;
		bf = new JFrame("Past Bills");
		bf.setSize(700, 600);
		bf.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		bf.setLayout(null);
		label = new JLabel("All Bills");
		label.setFont(label.getFont().deriveFont(16f));
		label.setBounds(30, 10, 200, 30);
		area = new JTextArea();
		area.setEditable(false);
		scroll = new JScrollPane(area);
		scroll.setBounds(30, 45, 620, 500);
		bf.add(label);
		bf.add(scroll);
		try {
			st = con.createStatement();
			rs = st.executeQuery("SELECT bill_id, customer_name, DATE_FORMAT(bill_date, '%d-%m-%Y %H:%i') AS bill_date, items, grand_total FROM bills ORDER BY bill_id DESC");
			while (rs.next()) {
				area.append("Bill No: " + rs.getInt("bill_id") + "\n");
				area.append("Customer: " + rs.getString("customer_name") + "\n");
				area.append("Date: " + rs.getString("bill_date") + "\n");
				area.append(rs.getString("items"));
				area.append("Grand Total: Rs. " + rs.getString("grand_total") + "\n\n");
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(bf, "Could not load the bills: " + e.getMessage());
		}
		bf.setVisible(true);
	}

	public static void main(String[] args) {
		JFrame f;
		JLabel nameLabel, itemLabel, priceLabel, qtyLabel, totalLabel;
		JTextField nameField, itemField, priceField, qtyField;
		JButton addBtn, printBtn, newBtn, viewBtn;
		JTextArea billArea;
		JScrollPane scroll;
		Statement st;
		try {
			con = DriverManager.getConnection(URL, USER, PASSWORD);
			st = con.createStatement();
			st.executeUpdate("CREATE TABLE IF NOT EXISTS bills (bill_id INT AUTO_INCREMENT PRIMARY KEY, customer_name VARCHAR(100), bill_date DATETIME DEFAULT CURRENT_TIMESTAMP, items TEXT, grand_total DECIMAL(10,2))");
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "Could not connect to the database: " + e.getMessage());
			System.exit(0);
		}
		f = new JFrame("Billing System");
		f.setSize(720, 560);
		f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		f.setLayout(null);
		nameLabel = new JLabel("Customer Name");
		nameLabel.setBounds(30, 20, 110, 30);
		nameField = new JTextField();
		nameField.setBounds(150, 20, 250, 30);
		itemLabel = new JLabel("Item Name");
		itemLabel.setBounds(30, 65, 80, 30);
		itemField = new JTextField();
		itemField.setBounds(110, 65, 170, 30);
		priceLabel = new JLabel("Price");
		priceLabel.setBounds(300, 65, 50, 30);
		priceField = new JTextField();
		priceField.setBounds(345, 65, 80, 30);
		qtyLabel = new JLabel("Quantity");
		qtyLabel.setBounds(445, 65, 60, 30);
		qtyField = new JTextField();
		qtyField.setBounds(505, 65, 60, 30);
		addBtn = new JButton("Add Item");
		addBtn.setBounds(580, 65, 100, 30);
		billArea = new JTextArea();
		billArea.setEditable(false);
		scroll = new JScrollPane(billArea);
		scroll.setBounds(30, 115, 650, 285);
		totalLabel = new JLabel("");
		totalLabel.setFont(totalLabel.getFont().deriveFont(20f));
		totalLabel.setBounds(30, 415, 650, 30);
		printBtn = new JButton("Print Bill");
		printBtn.setBounds(30, 460, 120, 35);
		newBtn = new JButton("New Bill");
		newBtn.setBounds(170, 460, 120, 35);
		viewBtn = new JButton("View Bills");
		viewBtn.setBounds(310, 460, 120, 35);
		f.add(nameLabel);
		f.add(nameField);
		f.add(itemLabel);
		f.add(itemField);
		f.add(priceLabel);
		f.add(priceField);
		f.add(qtyLabel);
		f.add(qtyField);
		f.add(addBtn);
		f.add(scroll);
		f.add(totalLabel);
		f.add(printBtn);
		f.add(newBtn);
		f.add(viewBtn);
		addBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ob) {
				String item;
				double price, amount;
				int qty;
				try {
					item = itemField.getText().trim();
					price = Double.parseDouble(priceField.getText().trim());
					qty = Integer.parseInt(qtyField.getText().trim());
					if (item.equals("") || price <= 0 || qty <= 0) {
						JOptionPane.showMessageDialog(f, "Enter a valid item name, price and quantity");
					} else {
						amount = price * qty;
						total = total + amount;
						billArea.append(item + "  " + price + " x " + qty + " = " + String.format("%.2f", amount) + "\n");
						itemField.setText("");
						priceField.setText("");
						qtyField.setText("");
					}
				} catch (NumberFormatException e) {
					JOptionPane.showMessageDialog(f, "Enter a valid item name, price and quantity");
				}
			}
		});
		printBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ob) {
				PreparedStatement ps;
				String cname;
				cname = nameField.getText().trim();
				if (cname.equals("") || total == 0) {
					JOptionPane.showMessageDialog(f, "Enter the customer name and add at least one item");
				} else {
					try {
						ps = con.prepareStatement("INSERT INTO bills (customer_name, items, grand_total) VALUES (?, ?, ?)");
						ps.setString(1, cname);
						ps.setString(2, billArea.getText());
						ps.setDouble(3, total);
						ps.executeUpdate();
						totalLabel.setText("Grand Total: Rs. " + String.format("%.2f", total));
						addBtn.setEnabled(false);
						printBtn.setEnabled(false);
					} catch (SQLException e) {
						JOptionPane.showMessageDialog(f, "Could not save the bill: " + e.getMessage());
					}
				}
			}
		});
		newBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ob) {
				billArea.setText("");
				nameField.setText("");
				itemField.setText("");
				priceField.setText("");
				qtyField.setText("");
				totalLabel.setText("");
				total = 0;
				addBtn.setEnabled(true);
				printBtn.setEnabled(true);
			}
		});
		viewBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ob) {
				showBills();
			}
		});
		f.setVisible(true);
	}
}