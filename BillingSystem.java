import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.event.*;
import java.sql.*;

class BillingSystem {
	static final String URL = "jdbc:mysql://localhost:3306/billing_db";
	static final String USER = "root";
	static final String PASSWORD = "root";
	static Connection con;

	static void showBills() {
		JFrame bf;
		JLabel label1, label2;
		DefaultTableModel billModel, itemModel;
		JTable billTable, itemTable;
		JScrollPane scroll1, scroll2;
		Statement st;
		ResultSet rs;
		bf = new JFrame("Past Bills");
		bf.setSize(700, 600);
		bf.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		bf.setLayout(null);
		label1 = new JLabel("All Bills");
		label1.setFont(label1.getFont().deriveFont(16f));
		label1.setBounds(30, 10, 200, 30);
		billModel = new DefaultTableModel(new String[]{"Bill No", "Customer", "Date", "Total"}, 0);
		billTable = new JTable(billModel);
		billTable.setDefaultEditor(Object.class, null);
		scroll1 = new JScrollPane(billTable);
		scroll1.setBounds(30, 45, 620, 220);
		label2 = new JLabel("Items in the selected bill");
		label2.setFont(label2.getFont().deriveFont(16f));
		label2.setBounds(30, 280, 300, 30);
		itemModel = new DefaultTableModel(new String[]{"Item", "Price", "Quantity", "Amount"}, 0);
		itemTable = new JTable(itemModel);
		itemTable.setDefaultEditor(Object.class, null);
		scroll2 = new JScrollPane(itemTable);
		scroll2.setBounds(30, 315, 620, 220);
		bf.add(label1);
		bf.add(scroll1);
		bf.add(label2);
		bf.add(scroll2);
		try {
			st = con.createStatement();
			rs = st.executeQuery("SELECT bill_id, customer_name, DATE_FORMAT(bill_date, '%d-%m-%Y %H:%i'), grand_total FROM bills ORDER BY bill_id DESC");
			while (rs.next()) {
				billModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4)});
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(bf, "Could not load the bills: " + e.getMessage());
		}
		billTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent ob) {
				PreparedStatement ps;
				ResultSet rs2;
				int row;
				row = billTable.getSelectedRow();
				if (!ob.getValueIsAdjusting() && row >= 0) {
					itemModel.setRowCount(0);
					try {
						ps = con.prepareStatement("SELECT item_name, price, quantity, amount FROM bill_items WHERE bill_id = ?");
						ps.setInt(1, (Integer) billModel.getValueAt(row, 0));
						rs2 = ps.executeQuery();
						while (rs2.next()) {
							itemModel.addRow(new Object[]{rs2.getString(1), rs2.getDouble(2), rs2.getInt(3), rs2.getDouble(4)});
						}
					} catch (SQLException e) {
						JOptionPane.showMessageDialog(bf, "Could not load the items: " + e.getMessage());
					}
				}
			}
		});
		bf.setVisible(true);
	}

	public static void main(String[] args) {
		JFrame f;
		JLabel nameLabel, itemLabel, priceLabel, qtyLabel, totalLabel;
		JTextField nameField, itemField, priceField, qtyField;
		JButton addBtn, printBtn, newBtn, viewBtn;
		DefaultTableModel model;
		JTable table;
		JScrollPane scroll;
		Statement st;
		try {
			con = DriverManager.getConnection(URL, USER, PASSWORD);
			st = con.createStatement();
			st.executeUpdate("CREATE TABLE IF NOT EXISTS bills (bill_id INT AUTO_INCREMENT PRIMARY KEY, customer_name VARCHAR(100), bill_date DATETIME DEFAULT CURRENT_TIMESTAMP, grand_total DOUBLE)");
			st.executeUpdate("CREATE TABLE IF NOT EXISTS bill_items (item_id INT AUTO_INCREMENT PRIMARY KEY, bill_id INT, item_name VARCHAR(100), price DOUBLE, quantity INT, amount DOUBLE, FOREIGN KEY (bill_id) REFERENCES bills(bill_id))");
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
		model = new DefaultTableModel(new String[]{"Item", "Price", "Quantity", "Amount"}, 0);
		table = new JTable(model);
		table.setDefaultEditor(Object.class, null);
		scroll = new JScrollPane(table);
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
				double price;
				int qty;
				item = itemField.getText().trim();
				if (item.equals("")) {
					JOptionPane.showMessageDialog(f, "Enter the item name");
				} else {
					try {
						price = Double.parseDouble(priceField.getText().trim());
						qty = Integer.parseInt(qtyField.getText().trim());
						if (price <= 0 || qty <= 0) {
							JOptionPane.showMessageDialog(f, "Price and quantity must be greater than zero");
						} else {
							model.addRow(new Object[]{item, price, qty, price * qty});
							itemField.setText("");
							priceField.setText("");
							qtyField.setText("");
							itemField.requestFocus();
						}
					} catch (NumberFormatException e) {
						JOptionPane.showMessageDialog(f, "Enter a valid price and quantity");
					}
				}
			}
		});
		printBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ob) {
				PreparedStatement ps1, ps2;
				ResultSet rs;
				String cname;
				double total;
				int i, id;
				cname = nameField.getText().trim();
				total = 0;
				if (cname.equals("")) {
					JOptionPane.showMessageDialog(f, "Enter the customer name");
				} else if (model.getRowCount() == 0) {
					JOptionPane.showMessageDialog(f, "Add at least one item to the bill");
				} else {
					for (i = 0; i < model.getRowCount(); i++) {
						total = total + (Double) model.getValueAt(i, 3);
					}
					try {
						con.setAutoCommit(false);
						ps1 = con.prepareStatement("INSERT INTO bills (customer_name, grand_total) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
						ps1.setString(1, cname);
						ps1.setDouble(2, total);
						ps1.executeUpdate();
						rs = ps1.getGeneratedKeys();
						rs.next();
						id = rs.getInt(1);
						ps2 = con.prepareStatement("INSERT INTO bill_items (bill_id, item_name, price, quantity, amount) VALUES (?, ?, ?, ?, ?)");
						for (i = 0; i < model.getRowCount(); i++) {
							ps2.setInt(1, id);
							ps2.setString(2, (String) model.getValueAt(i, 0));
							ps2.setDouble(3, (Double) model.getValueAt(i, 1));
							ps2.setInt(4, (Integer) model.getValueAt(i, 2));
							ps2.setDouble(5, (Double) model.getValueAt(i, 3));
							ps2.executeUpdate();
						}
						con.commit();
						con.setAutoCommit(true);
						totalLabel.setText(String.format("Bill No. %d   Grand Total: Rs. %.2f", id, total));
						addBtn.setEnabled(false);
						printBtn.setEnabled(false);
					} catch (SQLException e) {
						try {
							con.rollback();
							con.setAutoCommit(true);
						} catch (SQLException e2) {
							JOptionPane.showMessageDialog(f, "Could not undo the bill: " + e2.getMessage());
						}
						JOptionPane.showMessageDialog(f, "Could not save the bill: " + e.getMessage());
					}
				}
			}
		});
		newBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ob) {
				model.setRowCount(0);
				nameField.setText("");
				itemField.setText("");
				priceField.setText("");
				qtyField.setText("");
				totalLabel.setText("");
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