public class Bus {
    private String busNo;
    private String route;
    private int totalSeats;
    private int availableSeats;

    public Bus(String busNo, String route, int totalSeats, int availableSeats) {
        this.busNo = busNo;
        this.route = route;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
    }

    public String getBusNo() { return busNo; }
    public String getRoute() { return route; }
    public int getTotalSeats() { return totalSeats; }
    public int getAvailableSeats() { return availableSeats; }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    @Override
    public String toString() {
        return busNo + "," + route + "," + totalSeats + "," + availableSeats;
    }
}
