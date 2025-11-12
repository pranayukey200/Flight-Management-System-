package com.flightapp.models;

public class Booking {
    public long id;
    public long flightId;
    public long userId;
    public String passengerName;
    public int seats;
    public String seatNumbers;
    public String bookedAt;

    public Booking() {
    }
}
