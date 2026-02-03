import java.io.*;
import java.util.*;

public class FileHandler {
    private static final String BUS_FILE = "buses.txt";
    private static final String BOOKING_FILE = "bookings.txt";

    // Load Buses
    public static List<Bus> loadBuses() {
        List<Bus> buses = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(BUS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 4) {
                    buses.add(new Bus(d[0], d[1], Integer.parseInt(d[2].trim()), Integer.parseInt(d[3].trim())));
                }
            }
        } catch (IOException e) {
            System.out.println("No buses file found, creating default...");
            buses.add(new Bus("101", "CityA - CityB", 40, 40));
            buses.add(new Bus("102", "CityB - CityC", 30, 30));
            buses.add(new Bus("103", "CityC - CityD", 35, 35));
            saveBuses(buses);
        }
        return buses;
    }

    public static void saveBuses(List<Bus> buses) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BUS_FILE))) {
            for (Bus b : buses) pw.println(b.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load Bookings
    public static List<Booking> loadBookings() {
        List<Booking> bookings = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(BOOKING_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 4) {
                    bookings.add(new Booking(d[0], Integer.parseInt(d[1].trim()), d[2], Integer.parseInt(d[3].trim())));
                }
            }
        } catch (IOException ignored) {}
        return bookings;
    }

    public static void saveBookings(List<Booking> bookings) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKING_FILE))) {
            for (Booking b : bookings) pw.println(b.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
