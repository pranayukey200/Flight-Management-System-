package com.flightapp.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import com.flightapp.Database;
import com.flightapp.models.Booking;

/**
 * BookingDAO with in-memory fallback when DB is unavailable. Keeps simple demo
 * bookings.
 */
public class BookingDAO {
    private static final List<Booking> inMemory = new ArrayList<>();
    private static final AtomicLong nextId = new AtomicLong(2000);

    public List<Booking> listAll() throws SQLException {
        try (Connection c = Database.getConnection()) {
            List<Booking> res = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id, flight_id, user_id, passenger_name, seats, seat_numbers, booked_at FROM bookings ORDER BY booked_at DESC")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Booking b = new Booking();
                        b.id = rs.getLong("id");
                        b.flightId = rs.getLong("flight_id");
                        b.userId = rs.getLong("user_id");
                        b.passengerName = rs.getString("passenger_name");
                        b.seats = rs.getInt("seats");
                        b.seatNumbers = rs.getString("seat_numbers");
                        b.bookedAt = rs.getString("booked_at");
                        res.add(b);
                    }
                }
            }
            return res;
        } catch (SQLException e) {
            System.err.println("BookingDAO: DB unavailable, returning in-memory bookings. Error: " + e.getMessage());
            synchronized (inMemory) {
                return new ArrayList<>(inMemory);
            }
        }
    }

    public boolean cancelBooking(long bookingId) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                // existing DB logic
                long flightId = -1;
                int seats = 0;
                String status = null;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT flight_id, seats, booking_status FROM bookings WHERE id = ? FOR UPDATE")) {
                    ps.setLong(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            flightId = rs.getLong("flight_id");
                            seats = rs.getInt("seats");
                            status = rs.getString("booking_status");
                        } else {
                            c.rollback();
                            return false;
                        }
                    }
                }

                if (!"confirmed".equalsIgnoreCase(status)) {
                    c.rollback();
                    return false;
                }

                try (PreparedStatement ps2 = c.prepareStatement(
                        "UPDATE bookings SET booking_status = 'cancelled' WHERE id = ? AND booking_status = 'confirmed'")) {
                    ps2.setLong(1, bookingId);
                    int updated = ps2.executeUpdate();
                    if (updated == 0) {
                        c.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps3 = c.prepareStatement(
                        "UPDATE flights SET seats_available = seats_available + ? WHERE id = ?")) {
                    ps3.setInt(1, seats);
                    ps3.setLong(2, flightId);
                    ps3.executeUpdate();
                }

                c.commit();
                return true;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            // in-memory fallback
            System.err
                    .println("BookingDAO: DB unavailable for cancelBooking, using in-memory. Error: " + e.getMessage());
            synchronized (inMemory) {
                for (Booking b : inMemory) {
                    if (b.id == bookingId) {
                        // treat any existing booking as confirmed -> cancel
                        inMemory.remove(b);
                        return true;
                    }
                }
            }
            throw e;
        }
    }

    public long addBooking(long flightId, long userId, String passengerName, int seats, String seatNumbers)
            throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                // decrease seats in flights
                try (PreparedStatement ps1 = c.prepareStatement(
                        "UPDATE flights SET seats_available = seats_available - ? WHERE id = ? AND seats_available >= ?")) {
                    ps1.setInt(1, seats);
                    ps1.setLong(2, flightId);
                    ps1.setInt(3, seats);
                    int updated = ps1.executeUpdate();
                    if (updated == 0) {
                        c.rollback();
                        return -1;
                    }
                }

                try (PreparedStatement ps2 = c.prepareStatement(
                        "INSERT INTO bookings (flight_id, user_id, passenger_name, seats, seat_numbers) VALUES (?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps2.setLong(1, flightId);
                    ps2.setLong(2, userId);
                    ps2.setString(3, passengerName);
                    ps2.setInt(4, seats);
                    ps2.setString(5, seatNumbers);
                    ps2.executeUpdate();
                    try (ResultSet keys = ps2.getGeneratedKeys()) {
                        if (keys.next()) {
                            long id = keys.getLong(1);
                            c.commit();
                            return id;
                        }
                    }
                }
                c.rollback();
                return -1;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            // fallback to in-memory booking
            System.err.println(
                    "BookingDAO: DB unavailable for addBooking, using in-memory fallback. Error: " + e.getMessage());
            Booking b = new Booking();
            b.id = nextId.getAndIncrement();
            b.flightId = flightId;
            b.userId = userId;
            b.passengerName = passengerName;
            b.seats = seats;
            b.seatNumbers = seatNumbers;
            b.bookedAt = java.time.Instant.now().toString();
            synchronized (inMemory) {
                inMemory.add(b);
            }
            // try to decrease seats in flight in-memory as well
            FlightDAO fdao = new FlightDAO();
            try {
                fdao.decreaseSeats(flightId, seats);
            } catch (Exception ex) {
                /* ignore */ }
            return b.id;
        }
    }
}
