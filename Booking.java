public class Booking {
    private String passengerName;
    private int age;
    private String busNo;
    private int seatNo;

    public Booking(String passengerName, int age, String busNo, int seatNo) {
        this.passengerName = passengerName;
        this.age = age;
        this.busNo = busNo;
        this.seatNo = seatNo;
    }

    public String getPassengerName() { return passengerName; }
    public int getAge() { return age; }
    public String getBusNo() { return busNo; }
    public int getSeatNo() { return seatNo; }

    @Override
    public String toString() {
        return passengerName + "," + age + "," + busNo + "," + seatNo;
    }
}
