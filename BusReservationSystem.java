import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

public class BusReservationSystem extends JFrame {
    private List<Bus> buses;
    private List<Booking> bookings;

    public BusReservationSystem() {
        buses = FileHandler.loadBuses();
        bookings = FileHandler.loadBookings();

        setTitle("Bus Reservation System");
        setSize(900, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Menu");

        JMenuItem viewBuses = new JMenuItem("View Buses");
        JMenuItem bookTicket = new JMenuItem("Book Ticket");
        JMenuItem cancelTicket = new JMenuItem("Cancel Ticket");
        JMenuItem passengerDetails = new JMenuItem("Passenger Details");
        JMenuItem exit = new JMenuItem("Exit");

        menu.add(viewBuses);
        menu.add(bookTicket);
        menu.add(cancelTicket);
        menu.add(passengerDetails);
        menu.addSeparator();
        menu.add(exit);

        menuBar.add(menu);
        setJMenuBar(menuBar);

        // Listeners
        viewBuses.addActionListener(e -> showBuses());
        bookTicket.addActionListener(e -> openBookTicketPanel());
        cancelTicket.addActionListener(e -> cancelTicket());
        passengerDetails.addActionListener(e -> showBookings());
        exit.addActionListener(e -> System.exit(0));

        // initial content
        getContentPane().setLayout(new BorderLayout());
        JLabel welcome = new JLabel("Welcome to Bus Reservation System", SwingConstants.CENTER);
        welcome.setFont(new Font("SansSerif", Font.BOLD, 20));
        getContentPane().add(welcome, BorderLayout.CENTER);

        setVisible(true);
    }

    private void showBuses() {
        String[] cols = {"Bus No", "Route", "Total Seats", "Available Seats"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Bus b : buses)
            model.addRow(new Object[]{b.getBusNo(), b.getRoute(), b.getTotalSeats(), b.getAvailableSeats()});
        JTable table = new JTable(model);
        table.setEnabled(false);
        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(800, 300));
        JOptionPane.showMessageDialog(this, sp, "Buses", JOptionPane.PLAIN_MESSAGE);
    }

    private void openBookTicketPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Passenger Name:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(20);
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1;
        JTextField ageField = new JTextField(5);
        panel.add(ageField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Select Bus (No - Route):"), gbc);
        gbc.gridx = 1;
        JComboBox<String> busBox = new JComboBox<>();
        for (Bus b : buses) busBox.addItem(b.getBusNo() + " - " + b.getRoute());
        panel.add(busBox, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Seat No:"), gbc);
        gbc.gridx = 1;
        JTextField seatField = new JTextField(5);
        panel.add(seatField, gbc);

        int res = JOptionPane.showConfirmDialog(this, panel, "Book Ticket", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                String busSelection = (String) busBox.getSelectedItem();
                String busNo = busSelection.split(" - ")[0].trim();
                int seatNo = Integer.parseInt(seatField.getText().trim());

                Bus bus = buses.stream().filter(b -> b.getBusNo().equals(busNo)).findFirst().orElse(null);
                if (bus == null) {
                    JOptionPane.showMessageDialog(this, "Selected bus not found."); return;
                }
                if (seatNo < 1 || seatNo > bus.getTotalSeats()) {
                    JOptionPane.showMessageDialog(this, "Invalid seat number for this bus."); return;
                }
                boolean already = bookings.stream().anyMatch(b -> b.getBusNo().equals(busNo) && b.getSeatNo() == seatNo);
                if (already) {
                    JOptionPane.showMessageDialog(this, "Seat already booked."); return;
                }
                bookings.add(new Booking(name, age, busNo, seatNo));
                bus.setAvailableSeats(bus.getAvailableSeats() - 1);
                FileHandler.saveBookings(bookings);
                FileHandler.saveBuses(buses);
                JOptionPane.showMessageDialog(this, "Ticket booked successfully!"); 
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values for age and seat."); 
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void cancelTicket() {
        JPanel panel = new JPanel(new GridLayout(0,1));
        JTextField busNoField = new JTextField();
        JTextField seatField = new JTextField();
        panel.add(new JLabel("Bus No:"));
        panel.add(busNoField);
        panel.add(new JLabel("Seat No:"));
        panel.add(seatField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Cancel Ticket", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String busNo = busNoField.getText().trim();
                int seatNo = Integer.parseInt(seatField.getText().trim());

                Optional<Booking> booking = bookings.stream()
                        .filter(b -> b.getBusNo().equals(busNo) && b.getSeatNo() == seatNo)
                        .findFirst();

                if (booking.isPresent()) {
                    bookings.remove(booking.get());
                    buses.stream().filter(b -> b.getBusNo().equals(busNo)).findFirst()
                            .ifPresent(b -> b.setAvailableSeats(b.getAvailableSeats() + 1));
                    FileHandler.saveBookings(bookings);
                    FileHandler.saveBuses(buses);
                    JOptionPane.showMessageDialog(this, "Ticket cancelled!"); 
                } else {
                    JOptionPane.showMessageDialog(this, "Booking not found!"); 
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter a valid seat number."); 
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void showBookings() {
        String[] cols = {"Name", "Age", "Bus No", "Seat No"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Booking b : bookings)
            model.addRow(new Object[]{b.getPassengerName(), b.getAge(), b.getBusNo(), b.getSeatNo()});
        JTable table = new JTable(model);
        table.setEnabled(false);
        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(800, 300));
        JOptionPane.showMessageDialog(this, sp, "Passenger Details", JOptionPane.PLAIN_MESSAGE);
    }
}
