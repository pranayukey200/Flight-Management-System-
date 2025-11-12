package com.flightapp.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import com.flightapp.Database;
import com.flightapp.models.Flight;

/**
 * FlightDAO with a lightweight in-memory fallback when the database driver is
 * not available.
 * This allows the web UI to function for demo purposes without requiring a live
 * DB.
 */
public class FlightDAO {
    private static final List<Flight> inMemory = new ArrayList<>();
    private static final AtomicLong nextId = new AtomicLong(1000);

    static {
        // sample demo flights
        Flight f1 = new Flight();
        f1.id = nextId.getAndIncrement();
        f1.flightNumber = "FA-100";
        f1.origin = "NYC";
        f1.destination = "LAX";
        f1.departureTime = "2025-11-20T09:00";
        f1.arrivalTime = "2025-11-20T12:30";
        f1.seatsTotal = 48;
        f1.seatsAvailable = 48;
        f1.price = 299.99;
        inMemory.add(f1);
        Flight f2 = new Flight();
        f2.id = nextId.getAndIncrement();
        f2.flightNumber = "FA-203";
        f2.origin = "SFO";
        f2.destination = "SEA";
        f2.departureTime = "2025-11-22T14:00";
        f2.arrivalTime = "2025-11-22T15:30";
        f2.seatsTotal = 60;
        f2.seatsAvailable = 60;
        f2.price = 149.50;
        inMemory.add(f2);
    }

    public List<Flight> listAll() throws SQLException {
        try (Connection c = Database.getConnection()) {
            List<Flight> res = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id, flight_number, origin, destination, departure_time, arrival_time, seats_total, seats_available, price FROM flights ORDER BY departure_time")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Flight f = new Flight();
                        f.id = rs.getLong("id");
                        f.flightNumber = rs.getString("flight_number");
                        f.origin = rs.getString("origin");
                        f.destination = rs.getString("destination");
                        f.departureTime = rs.getString("departure_time");
                        f.arrivalTime = rs.getString("arrival_time");
                        f.seatsTotal = rs.getInt("seats_total");
                        f.seatsAvailable = rs.getInt("seats_available");
                        f.price = rs.getDouble("price");
                        res.add(f);
                    }
                }
            }
            return res;
        } catch (SQLException e) {
            // fallback to in-memory demo data
            System.err.println("FlightDAO: DB unavailable, using in-memory demo flights. Error: " + e.getMessage());
            synchronized (inMemory) {
                return new ArrayList<>(inMemory);
            }
        }
    }

    public long addFlight(String flightNumber, String origin, String destination, String departure, String arrival,
            int seatsTotal, double price) throws SQLException {
        try (Connection c = Database.getConnection()) {
            System.out.println("DEBUG: Database connection obtained for flight insert");
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO flights (flight_number, origin, destination, departure_time, arrival_time, seats_total, seats_available, price) VALUES (?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, flightNumber);
                ps.setString(2, origin);
                ps.setString(3, destination);
                ps.setString(4, departure);
                ps.setString(5, arrival);
                ps.setInt(6, seatsTotal);
                ps.setInt(7, seatsTotal);
                ps.setDouble(8, price);
                System.out.println("DEBUG: Executing INSERT flight query");
                ps.executeUpdate();
                System.out.println("DEBUG: INSERT flight successful");
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        long id = keys.getLong(1);
                        System.out.println("DEBUG: Generated flight ID: " + id);
                        return id;
                    }
                }
            } catch (SQLException e) {
                System.err.println("ERROR in addFlight SQL: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
        } catch (SQLException e) {
            // Fallback to in-memory
            System.err.println(
                    "FlightDAO: DB unavailable for addFlight, using in-memory fallback. Error: " + e.getMessage());
            Flight f = new Flight();
            f.id = nextId.getAndIncrement();
            f.flightNumber = flightNumber;
            f.origin = origin;
            f.destination = destination;
            f.departureTime = departure;
            f.arrivalTime = arrival;
            f.seatsTotal = seatsTotal;
            f.seatsAvailable = seatsTotal;
            f.price = price;
            synchronized (inMemory) {
                inMemory.add(f);
            }
            return f.id;
        }
        return -1;
    }

    public boolean decreaseSeats(long flightId, int seats) throws SQLException {
        try (Connection c = Database.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE flights SET seats_available = seats_available - ? WHERE id = ? AND seats_available >= ?")) {
                ps.setInt(1, seats);
                ps.setLong(2, flightId);
                ps.setInt(3, seats);
                int updated = ps.executeUpdate();
                return updated > 0;
            }
        } catch (SQLException e) {
            // in-memory fallback
            synchronized (inMemory) {
                for (Flight f : inMemory) {
                    if (f.id == flightId) {
                        if (f.seatsAvailable >= seats) {
                            f.seatsAvailable -= seats;
                            return true;
                        }
                        return false;
                    }
                }
            }
            throw e;
        }
    }
}
