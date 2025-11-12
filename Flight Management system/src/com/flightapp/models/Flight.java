package com.flightapp.models;

public class Flight {
    public long id;
    public String flightNumber;
    public String origin;
    public String destination;
    public String departureTime; // ISO string for simplicity
    public String arrivalTime;
    public int seatsTotal;
    public int seatsAvailable;
    public double price;

    public Flight() {
    }
}
