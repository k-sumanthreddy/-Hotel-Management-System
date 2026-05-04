import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/*
=====================================================================
  HOTEL MANAGEMENT SYSTEM
  Java Swing + JDBC + MySQL  |  Menu-Driven Desktop Application
=====================================================================

  MYSQL SETUP — Run these in MySQL Workbench / CLI:
  ─────────────────────────────────────────────────
  CREATE DATABASE hoteldb;
  USE hoteldb;

  CREATE TABLE rooms (
      room_no     INT PRIMARY KEY,
      room_type   VARCHAR(50),       -- Single / Double / Suite
      price       DOUBLE,
      status      VARCHAR(20) DEFAULT 'Available'  -- Available / Booked
  );

  CREATE TABLE guests (
      guest_id    INT PRIMARY KEY AUTO_INCREMENT,
      guest_name  VARCHAR(100),
      phone       VARCHAR(15),
      address     VARCHAR(200),
      id_proof    VARCHAR(100)
  );

  CREATE TABLE bookings (
      booking_id      INT PRIMARY KEY AUTO_INCREMENT,
      guest_id        INT,
      room_no         INT,
      check_in        DATE,
      check_out       DATE,
      total_amount    DOUBLE,
      status          VARCHAR(20) DEFAULT 'Active',  -- Active / CheckedOut
      FOREIGN KEY (guest_id) REFERENCES guests(guest_id),
      FOREIGN KEY (room_no)  REFERENCES rooms(room_no)
  );

  CREATE TABLE payments (
      payment_id      INT PRIMARY KEY AUTO_INCREMENT,
      booking_id      INT,
      amount_paid     DOUBLE,
      payment_date    DATE,
      payment_mode    VARCHAR(30),   -- Cash / Card / UPI
      FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
  );

  -- Sample rooms
  INSERT INTO rooms VALUES (101,'Single',1200,'Available');
  INSERT INTO rooms VALUES (102,'Single',1200,'Available');
  INSERT INTO rooms VALUES (201,'Double',2200,'Available');
  INSERT INTO rooms VALUES (202,'Double',2200,'Available');
  INSERT INTO rooms VALUES (301,'Suite', 4500,'Available');

  ─────────────────────────────────────────────────────────────────
  IMPORTANT:
    1. Add mysql-connector-j-X.X.X.jar to project Build Path
    2. Update DB_USER / DB_PASS constants in DBConn class below
  ─────────────────────────────────────────────────────────────────
*/

// ═══════════════════════════════════════════════════════════
//  DATABASE CONNECTION
// ═══════════════════════════════════════════════════════════
class DBConn {
    static final String URL  = "jdbc:mysql://localhost:3306/hoteldb?useSSL=false&serverTimezone=UTC";
    static final String USER = "root";          // ← change
    static final String PASS = "your_password"; // ← change

    public static Connection get() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "DB Error: " + e.getMessage());
            return null;
        }
    }
}

// ═══════════════════════════════════════════════════════════
//  SHARED STYLES / HELPERS
// ═══════════════════════════════════════════════════════════
class UI {
    static final Color NAVY   = new Color(13, 71, 161);
    static final Color GOLD   = new Color(255, 193, 7);
    static final Color WHITE  = Color.WHITE;
    static final Color LIGHT  = new Color(232, 240, 254);
    static final Font  TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    static final Font  LABEL  = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font  BTN    = new Font("Segoe UI", Font.BOLD, 12);

    static JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BTN);
        b.setBackground(bg);
        b.setForeground(bg.equals(GOLD) ? Color.BLACK : WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JTextField field(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(LABEL);
        return f;
    }

    static JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL);
        return l;
    }

    static JPanel header(String text) {
        JPanel p = new JPanel();
        p.setBackground(NAVY);
        p.setPreferredSize(new Dimension(0, 60));
        JLabel l = new JLabel(text);
        l.setFont(TITLE);
        l.setForeground(GOLD);
        p.add(l);
        return p;
    }
}

// ═══════════════════════════════════════════════════════════
//  MAIN MENU
// ═══════════════════════════════════════════════════════════
public class HotelManagementSystem extends JFrame {

    HotelManagementSystem() {
        setTitle("Hotel Management System");
        setSize(500, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UI.WHITE);

        // ── Header ──
        root.add(UI.header("🏨  Grand Vista Hotel"), BorderLayout.NORTH);

        // ── Menu Buttons ──
        String[][] menu = {
            {"🛏  Room Management",     "Manage rooms, view availability"},
            {"👤  Guest Registration",  "Register new / search guests"},
            {"📋  Booking",             "New booking / cancel"},
            {"🔑  Check-In / Check-Out","Process arrivals and departures"},
            {"💰  Payments",            "Record & view payments"},
            {"📊  Reports",             "Occupancy & revenue reports"},
        };

        JPanel grid = new JPanel(new GridLayout(6, 1, 0, 8));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        grid.setBackground(UI.WHITE);

        Color[] colors = { UI.NAVY, new Color(21,101,192), new Color(25,118,210),
                           new Color(30,136,229), new Color(66,165,245), new Color(100,181,246) };
        int i = 0;
        for (String[] m : menu) {
            JButton b = UI.makeBtn(m[0], colors[i++]);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setPreferredSize(new Dimension(0, 55));
            b.setToolTipText(m[1]);
            final String label = m[0];
            b.addActionListener(e -> route(label));
            grid.add(b);
        }
        root.add(grid, BorderLayout.CENTER);

        // ── Footer ──
        JLabel foot = new JLabel("Hotel Management System  |  v1.0", SwingConstants.CENTER);
        foot.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        foot.setForeground(Color.GRAY);
        foot.setBorder(BorderFactory.createEmptyBorder(6, 0, 10, 0));
        root.add(foot, BorderLayout.SOUTH);

        setContentPane(root);
        setVisible(true);
    }

    void route(String label) {
        if (label.contains("Room"))         new RoomManagement();
        else if (label.contains("Guest"))   new GuestRegistration();
        else if (label.contains("Booking")) new BookingFrame();
        else if (label.contains("Check"))   new CheckInOut();
        else if (label.contains("Payment")) new PaymentFrame();
        else if (label.contains("Report"))  new ReportFrame();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HotelManagementSystem::new);
    }
}

// ═══════════════════════════════════════════════════════════
//  1.  ROOM MANAGEMENT
// ═══════════════════════════════════════════════════════════
class RoomManagement extends JFrame {

    JTextField noF, typeF, priceF;
    JTable table;
    DefaultTableModel model;

    RoomManagement() {
        setTitle("Room Management");
        setSize(700, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(UI.header("🛏  Room Management"), BorderLayout.NORTH);

        // ── Form Panel ──
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Add / Update Room"));
        form.setBackground(UI.LIGHT);

        noF    = UI.field(10); typeF  = UI.field(10); priceF = UI.field(10);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Available","Booked"});

        form.add(UI.lbl("Room No:"));   form.add(noF);
        form.add(UI.lbl("Type:"));      form.add(typeF);
        form.add(UI.lbl("Price/Night:"));form.add(priceF);
        form.add(UI.lbl("Status:"));    form.add(statusBox);

        JPanel btnP = new JPanel();
        btnP.setBackground(UI.LIGHT);
        JButton addB = UI.makeBtn("Add Room", UI.NAVY);
        JButton delB = UI.makeBtn("Delete Room", new Color(198,40,40));
        JButton refB = UI.makeBtn("Refresh", new Color(56,142,60));
        btnP.add(addB); btnP.add(delB); btnP.add(refB);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(btnP, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // ── Table ──
        model = new DefaultTableModel(new String[]{"Room No","Type","Price","Status"}, 0);
        table = new JTable(model);
        table.setFont(UI.LABEL);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadRooms();

        // ── Listeners ──
        addB.addActionListener(e -> {
            try {
                Connection con = DBConn.get();
                String sql = "INSERT INTO rooms VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE room_type=?,price=?,status=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(noF.getText().trim()));
                ps.setString(2, typeF.getText().trim());
                ps.setDouble(3, Double.parseDouble(priceF.getText().trim()));
                ps.setString(4, (String) statusBox.getSelectedItem());
                ps.setString(5, typeF.getText().trim());
                ps.setDouble(6, Double.parseDouble(priceF.getText().trim()));
                ps.setString(7, (String) statusBox.getSelectedItem());
                ps.executeUpdate(); con.close();
                JOptionPane.showMessageDialog(this, "Room saved!");
                loadRooms();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        delB.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a room first."); return; }
            int rno = (int) model.getValueAt(row, 0);
            try {
                Connection con = DBConn.get();
                PreparedStatement ps = con.prepareStatement("DELETE FROM rooms WHERE room_no=?");
                ps.setInt(1, rno); ps.executeUpdate(); con.close();
                JOptionPane.showMessageDialog(this, "Room deleted.");
                loadRooms();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        refB.addActionListener(e -> loadRooms());
        setVisible(true);
    }

    void loadRooms() {
        model.setRowCount(0);
        try {
            Connection con = DBConn.get();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM rooms ORDER BY room_no");
            while (rs.next())
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getString(4)});
            con.close();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }
}

// ═══════════════════════════════════════════════════════════
//  2.  GUEST REGISTRATION
// ═══════════════════════════════════════════════════════════
class GuestRegistration extends JFrame {

    JTextField nameF, phoneF, addrF, idF, searchF;
    JTable table;
    DefaultTableModel model;

    GuestRegistration() {
        setTitle("Guest Registration");
        setSize(750, 540);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UI.header("👤  Guest Registration"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Guest Details"));
        form.setBackground(UI.LIGHT);

        nameF  = UI.field(20); phoneF = UI.field(15);
        addrF  = UI.field(20); idF    = UI.field(15);
        searchF = UI.field(15);

        form.add(UI.lbl("Guest Name:"));  form.add(nameF);
        form.add(UI.lbl("Phone:"));       form.add(phoneF);
        form.add(UI.lbl("Address:"));     form.add(addrF);
        form.add(UI.lbl("ID Proof:"));    form.add(idF);
        form.add(UI.lbl("Search (name/phone):"));  form.add(searchF);

        JPanel btnP = new JPanel();
        btnP.setBackground(UI.LIGHT);
        JButton saveB = UI.makeBtn("Register", UI.NAVY);
        JButton srchB = UI.makeBtn("Search", new Color(56,142,60));
        JButton allB  = UI.makeBtn("Show All", new Color(123,31,162));
        btnP.add(saveB); btnP.add(srchB); btnP.add(allB);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(btnP, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID","Name","Phone","Address","ID Proof"}, 0);
        table = new JTable(model);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        saveB.addActionListener(e -> save());
        srchB.addActionListener(e -> search(searchF.getText().trim()));
        allB.addActionListener(e  -> load("SELECT * FROM guests"));

        load("SELECT * FROM guests");
        setVisible(true);
    }

    void save() {
        try {
            Connection con = DBConn.get();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO guests(guest_name,phone,address,id_proof) VALUES(?,?,?,?)");
            ps.setString(1, nameF.getText().trim());
            ps.setString(2, phoneF.getText().trim());
            ps.setString(3, addrF.getText().trim());
            ps.setString(4, idF.getText().trim());
            ps.executeUpdate(); con.close();
            JOptionPane.showMessageDialog(this, "Guest registered!");
            nameF.setText(""); phoneF.setText(""); addrF.setText(""); idF.setText("");
            load("SELECT * FROM guests");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    void search(String q) {
        load("SELECT * FROM guests WHERE guest_name LIKE '%" + q + "%' OR phone LIKE '%" + q + "%'");
    }

    void load(String sql) {
        model.setRowCount(0);
        try {
            Connection con = DBConn.get();
            ResultSet rs = con.createStatement().executeQuery(sql);
            while (rs.next())
                model.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5)});
            con.close();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }
}

// ═══════════════════════════════════════════════════════════
//  3.  BOOKING
// ═══════════════════════════════════════════════════════════
class BookingFrame extends JFrame {

    JTextField gidF, roomF, inF, outF;
    JTable table;
    DefaultTableModel model;

    BookingFrame() {
        setTitle("Booking");
        setSize(780, 540);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UI.header("📋  Booking Management"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("New Booking  (Date format: yyyy-MM-dd)"));
        form.setBackground(UI.LIGHT);

        gidF  = UI.field(10); roomF = UI.field(10);
        inF   = UI.field(12); outF  = UI.field(12);

        form.add(UI.lbl("Guest ID:"));        form.add(gidF);
        form.add(UI.lbl("Room No:"));         form.add(roomF);
        form.add(UI.lbl("Check-In Date:"));   form.add(inF);
        form.add(UI.lbl("Check-Out Date:")); form.add(outF);
        form.add(UI.lbl(""));               form.add(new JLabel("(Total amount auto-calculated)"));

        JPanel btnP = new JPanel();
        btnP.setBackground(UI.LIGHT);
        JButton bookB   = UI.makeBtn("Confirm Booking", UI.NAVY);
        JButton cancelB = UI.makeBtn("Cancel Booking",  new Color(198,40,40));
        JButton refB    = UI.makeBtn("Refresh",         new Color(56,142,60));
        btnP.add(bookB); btnP.add(cancelB); btnP.add(refB);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(btnP, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"BookingID","GuestID","Room","Check-In","Check-Out","Amount","Status"}, 0);
        table = new JTable(model);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        bookB.addActionListener(e   -> book());
        cancelB.addActionListener(e -> cancelSelected());
        refB.addActionListener(e    -> loadBookings());
        loadBookings();
        setVisible(true);
    }

    void book() {
        try {
            int gid   = Integer.parseInt(gidF.getText().trim());
            int room  = Integer.parseInt(roomF.getText().trim());
            String ci = inF.getText().trim();
            String co = outF.getText().trim();

            Connection con = DBConn.get();

            // check room available
            PreparedStatement chk = con.prepareStatement("SELECT status,price FROM rooms WHERE room_no=?");
            chk.setInt(1, room);
            ResultSet rs = chk.executeQuery();
            if (!rs.next()) { JOptionPane.showMessageDialog(this,"Room not found!"); con.close(); return; }
            if (!rs.getString("status").equals("Available")) {
                JOptionPane.showMessageDialog(this,"Room not available!"); con.close(); return;
            }
            double price = rs.getDouble("price");

            // days
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            long diff = sdf.parse(co).getTime() - sdf.parse(ci).getTime();
            long days = diff / (1000 * 60 * 60 * 24);
            if (days <= 0) { JOptionPane.showMessageDialog(this,"Invalid dates!"); con.close(); return; }
            double total = days * price;

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO bookings(guest_id,room_no,check_in,check_out,total_amount,status) VALUES(?,?,?,?,?,?)");
            ps.setInt(1,gid); ps.setInt(2,room);
            ps.setDate(3,java.sql.Date.valueOf(ci));
            ps.setDate(4,java.sql.Date.valueOf(co));
            ps.setDouble(5,total); ps.setString(6,"Active");
            ps.executeUpdate();

            PreparedStatement upd = con.prepareStatement("UPDATE rooms SET status='Booked' WHERE room_no=?");
            upd.setInt(1,room); upd.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(this,"Booking confirmed! Total: ₹" + total + " for " + days + " night(s).");
            gidF.setText(""); roomF.setText(""); inF.setText(""); outF.setText("");
            loadBookings();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this,"Select a booking."); return; }
        int bid  = (int) model.getValueAt(row,0);
        int rno  = (int) model.getValueAt(row,2);
        try {
            Connection con = DBConn.get();
            PreparedStatement p1 = con.prepareStatement("UPDATE bookings SET status='Cancelled' WHERE booking_id=?");
            p1.setInt(1,bid); p1.executeUpdate();
            PreparedStatement p2 = con.prepareStatement("UPDATE rooms SET status='Available' WHERE room_no=?");
            p2.setInt(1,rno); p2.executeUpdate();
            con.close();
            JOptionPane.showMessageDialog(this,"Booking cancelled.");
            loadBookings();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    void loadBookings() {
        model.setRowCount(0);
        try {
            Connection con = DBConn.get();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM bookings ORDER BY booking_id DESC");
            while (rs.next())
                model.addRow(new Object[]{rs.getInt(1),rs.getInt(2),rs.getInt(3),
                    rs.getDate(4),rs.getDate(5),rs.getDouble(6),rs.getString(7)});
            con.close();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }
}

// ═══════════════════════════════════════════════════════════
//  4.  CHECK-IN / CHECK-OUT
// ═══════════════════════════════════════════════════════════
class CheckInOut extends JFrame {

    JTextField bidField;
    JTextArea info;

    CheckInOut() {
        setTitle("Check-In / Check-Out");
        setSize(500, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UI.header("🔑  Check-In / Check-Out"), BorderLayout.NORTH);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        form.setBackground(UI.LIGHT);
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        bidField = UI.field(10);
        form.add(UI.lbl("Booking ID:")); form.add(bidField);

        JButton fetchB  = UI.makeBtn("Fetch Details", UI.NAVY);
        JButton checkIn = UI.makeBtn("Check-In",  new Color(46,125,50));
        JButton checkOut= UI.makeBtn("Check-Out", new Color(183,28,28));
        form.add(fetchB); form.add(checkIn); form.add(checkOut);
        add(form, BorderLayout.NORTH);

        info = new JTextArea();
        info.setFont(UI.LABEL);
        info.setEditable(false);
        info.setBackground(new Color(250,250,255));
        add(new JScrollPane(info), BorderLayout.CENTER);

        fetchB.addActionListener(e   -> fetchDetails());
        checkIn.addActionListener(e  -> updateStatus("Active"));
        checkOut.addActionListener(e -> checkOut());
        setVisible(true);
    }

    void fetchDetails() {
        try {
            int bid = Integer.parseInt(bidField.getText().trim());
            Connection con = DBConn.get();
            PreparedStatement ps = con.prepareStatement(
                "SELECT b.*, g.guest_name, g.phone, r.room_type, r.price " +
                "FROM bookings b JOIN guests g ON b.guest_id=g.guest_id " +
                "JOIN rooms r ON b.room_no=r.room_no WHERE b.booking_id=?");
            ps.setInt(1, bid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                info.setText(
                    "─── Booking Details ───\n" +
                    "Booking ID  : " + rs.getInt("booking_id") + "\n" +
                    "Guest Name  : " + rs.getString("guest_name") + "\n" +
                    "Phone       : " + rs.getString("phone") + "\n" +
                    "Room No     : " + rs.getInt("room_no") + " (" + rs.getString("room_type") + ")\n" +
                    "Price/Night : ₹" + rs.getDouble("price") + "\n" +
                    "Check-In    : " + rs.getDate("check_in") + "\n" +
                    "Check-Out   : " + rs.getDate("check_out") + "\n" +
                    "Total       : ₹" + rs.getDouble("total_amount") + "\n" +
                    "Status      : " + rs.getString("status")
                );
            } else {
                info.setText("No booking found for ID: " + bid);
            }
            con.close();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    void updateStatus(String status) {
        try {
            int bid = Integer.parseInt(bidField.getText().trim());
            Connection con = DBConn.get();
            PreparedStatement ps = con.prepareStatement("UPDATE bookings SET status=? WHERE booking_id=?");
            ps.setString(1, status); ps.setInt(2, bid);
            int r = ps.executeUpdate(); con.close();
            JOptionPane.showMessageDialog(this, r > 0 ? "Status updated to: " + status : "Booking not found.");
            fetchDetails();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    void checkOut() {
        try {
            int bid = Integer.parseInt(bidField.getText().trim());
            Connection con = DBConn.get();
            // get room_no
            PreparedStatement ps = con.prepareStatement("SELECT room_no FROM bookings WHERE booking_id=?");
            ps.setInt(1, bid);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int rno = rs.getInt("room_no");
                PreparedStatement p2 = con.prepareStatement("UPDATE bookings SET status='CheckedOut' WHERE booking_id=?");
                p2.setInt(1, bid); p2.executeUpdate();
                PreparedStatement p3 = con.prepareStatement("UPDATE rooms SET status='Available' WHERE room_no=?");
                p3.setInt(1, rno); p3.executeUpdate();
                JOptionPane.showMessageDialog(this, "Check-Out successful! Room is now available.");
            } else {
                JOptionPane.showMessageDialog(this, "Booking not found.");
            }
            con.close();
            fetchDetails();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}

// ═══════════════════════════════════════════════════════════
//  5.  PAYMENT
// ═══════════════════════════════════════════════════════════
class PaymentFrame extends JFrame {

    JTextField bidF, amtF;
    JComboBox<String> modeBox;
    JTable table;
    DefaultTableModel model;

    PaymentFrame() {
        setTitle("Payments");
        setSize(720, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UI.header("💰  Payment Management"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Record Payment"));
        form.setBackground(UI.LIGHT);

        bidF    = UI.field(10);
        amtF    = UI.field(10);
        modeBox = new JComboBox<>(new String[]{"Cash","Card","UPI","Net Banking"});

        form.add(UI.lbl("Booking ID:"));     form.add(bidF);
        form.add(UI.lbl("Amount Paid (₹):")); form.add(amtF);
        form.add(UI.lbl("Payment Mode:"));   form.add(modeBox);
        form.add(UI.lbl(""));                form.add(new JLabel("Today's date used automatically"));

        JPanel btnP = new JPanel();
        btnP.setBackground(UI.LIGHT);
        JButton payB = UI.makeBtn("Record Payment", UI.NAVY);
        JButton refB = UI.makeBtn("View All",       new Color(56,142,60));
        btnP.add(payB); btnP.add(refB);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(btnP, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Pay ID","Booking ID","Amount","Date","Mode"}, 0);
        table = new JTable(model);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        payB.addActionListener(e -> pay());
        refB.addActionListener(e -> loadPayments());
        loadPayments();
        setVisible(true);
    }

    void pay() {
        try {
            Connection con = DBConn.get();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO payments(booking_id,amount_paid,payment_date,payment_mode) VALUES(?,?,?,?)");
            ps.setInt(1,   Integer.parseInt(bidF.getText().trim()));
            ps.setDouble(2, Double.parseDouble(amtF.getText().trim()));
            ps.setDate(3,  new java.sql.Date(new Date().getTime()));
            ps.setString(4,(String) modeBox.getSelectedItem());
            ps.executeUpdate(); con.close();
            JOptionPane.showMessageDialog(this, "Payment recorded successfully!");
            bidF.setText(""); amtF.setText("");
            loadPayments();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    void loadPayments() {
        model.setRowCount(0);
        try {
            Connection con = DBConn.get();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM payments ORDER BY payment_id DESC");
            while (rs.next())
                model.addRow(new Object[]{rs.getInt(1),rs.getInt(2),rs.getDouble(3),rs.getDate(4),rs.getString(5)});
            con.close();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }
}

// ═══════════════════════════════════════════════════════════
//  6.  REPORTS
// ═══════════════════════════════════════════════════════════
class ReportFrame extends JFrame {

    JTextArea area;

    ReportFrame() {
        setTitle("Reports");
        setSize(620, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UI.header("📊  Reports & Analytics"), BorderLayout.NORTH);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btnP.setBackground(UI.LIGHT);
        String[] labels = {"Occupancy","Revenue","Guest Stats","Available Rooms"};
        Color[]  clrs   = {UI.NAVY, new Color(46,125,50), new Color(123,31,162), new Color(230,81,0)};
        for (int i=0;i<labels.length;i++) {
            JButton b = UI.makeBtn(labels[i], clrs[i]);
            final int idx = i;
            b.addActionListener(e -> runReport(idx));
            btnP.add(b);
        }
        add(btnP, BorderLayout.NORTH);

        area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBackground(new Color(250,252,255));
        area.setBorder(BorderFactory.createEmptyBorder(10,15,10,15));
        add(new JScrollPane(area), BorderLayout.CENTER);

        runReport(0);
        setVisible(true);
    }

    void runReport(int idx) {
        area.setText("");
        try {
            Connection con = DBConn.get();
            Statement st = con.createStatement();
            switch (idx) {
                case 0: // Occupancy
                    ResultSet r0 = st.executeQuery("SELECT status, COUNT(*) as cnt FROM rooms GROUP BY status");
                    area.append("═══ Room Occupancy ═══\n\n");
                    while(r0.next()) area.append(String.format("  %-15s : %d rooms%n", r0.getString(1), r0.getInt(2)));
                    ResultSet r0b = st.executeQuery("SELECT COUNT(*) FROM bookings WHERE status='Active'");
                    if(r0b.next()) area.append("\n  Active Bookings  : " + r0b.getInt(1));
                    break;
                case 1: // Revenue
                    ResultSet r1 = st.executeQuery(
                        "SELECT MONTH(payment_date) as mon, SUM(amount_paid) as total " +
                        "FROM payments GROUP BY mon ORDER BY mon");
                    area.append("═══ Monthly Revenue ═══\n\n");
                    while(r1.next()) area.append(String.format("  Month %2d  :  ₹%.2f%n",r1.getInt(1),r1.getDouble(2)));
                    ResultSet r1b = st.executeQuery("SELECT SUM(amount_paid) FROM payments");
                    if(r1b.next()) area.append(String.format("%n  ───────────────────%n  Total     :  ₹%.2f%n",r1b.getDouble(1)));
                    break;
                case 2: // Guest stats
                    ResultSet r2 = st.executeQuery(
                        "SELECT g.guest_name, COUNT(b.booking_id) as stays, COALESCE(SUM(p.amount_paid),0) as paid " +
                        "FROM guests g LEFT JOIN bookings b ON g.guest_id=b.guest_id " +
                        "LEFT JOIN payments p ON b.booking_id=p.booking_id " +
                        "GROUP BY g.guest_id, g.guest_name ORDER BY stays DESC LIMIT 10");
                    area.append("═══ Top Guest Statistics ═══\n\n");
                    area.append(String.format("  %-25s  %5s  %12s%n","Name","Stays","Total Paid"));
                    area.append("  " + "─".repeat(46) + "\n");
                    while(r2.next())
                        area.append(String.format("  %-25s  %5d  ₹%10.2f%n",
                            r2.getString(1),r2.getInt(2),r2.getDouble(3)));
                    break;
                case 3: // Available rooms
                    ResultSet r3 = st.executeQuery("SELECT * FROM rooms WHERE status='Available' ORDER BY room_no");
                    area.append("═══ Available Rooms ═══\n\n");
                    area.append(String.format("  %-8s  %-12s  %10s%n","Room No","Type","Price/Night"));
                    area.append("  " + "─".repeat(36) + "\n");
                    while(r3.next())
                        area.append(String.format("  %-8d  %-12s  ₹%8.2f%n",
                            r3.getInt(1),r3.getString(2),r3.getDouble(3)));
                    break;
            }
            con.close();
        } catch (Exception e) { area.setText("Error: " + e.getMessage()); }
    }
}
