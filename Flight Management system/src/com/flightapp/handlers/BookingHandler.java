package com.flightapp.handlers;

import com.flightapp.dao.BookingDAO;
import com.flightapp.models.Booking;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class BookingHandler implements HttpHandler {
    private final BookingDAO dao = new BookingDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                listBookings(ex);
                return;
            } else if ("POST".equalsIgnoreCase(method)) {
                createBooking(ex);
                return;
            }
            Utils.sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            Utils.sendJson(ex, 500, "{\"error\":\"Server error\"}");
        }
    }

    private void listBookings(HttpExchange ex) throws IOException, SQLException {
        List<Booking> list = dao.listAll();
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        boolean first = true;
        for (Booking b : list) {
            if (!first)
                sb.append(',');
            first = false;
            sb.append('{');
            sb.append("\"id\":").append(b.id).append(',');
            sb.append("\"flightId\":").append(b.flightId).append(',');
            sb.append("\"userId\":").append(b.userId).append(',');
            sb.append("\"passengerName\":\"").append(escape(b.passengerName)).append("\",");
            sb.append("\"seats\":").append(b.seats).append(',');
            sb.append("\"seatNumbers\":\"").append(escape(b.seatNumbers)).append("\",");
            sb.append("\"bookingDate\":\"").append(escape(b.bookedAt)).append("\"");
            sb.append('}');
        }
        sb.append(']');
        Utils.sendJson(ex, 200, sb.toString());
    }

    private void createBooking(HttpExchange ex) throws IOException, SQLException {
        try {
            String body = Utils.readBody(ex);
            System.out.println("DEBUG: Received POST body: " + body);
            Map<String, String> form = Utils.parseForm(body);
            System.out.println("DEBUG: Parsed form data: " + form);

            String action = form.getOrDefault("action", "");
            if ("cancel".equalsIgnoreCase(action)) {
                long bookingId = Long.parseLong(form.getOrDefault("bookingId", "0"));
                System.out.println("DEBUG: Cancel request for booking: " + bookingId);
                boolean ok = dao.cancelBooking(bookingId);
                if (ok) {
                    Utils.sendJson(ex, 200, "{\"success\":true}");
                } else {
                    Utils.sendJson(ex, 400, "{\"error\":\"Unable to cancel booking\"}");
                }
                return;
            }

            long flightId = Long.parseLong(form.getOrDefault("flightId", "0"));
            long userId = Long.parseLong(form.getOrDefault("userId", "0"));
            String name = form.getOrDefault("passengerName", "");
            int seats = Integer.parseInt(form.getOrDefault("seats", "1"));
            String seatNumbers = form.getOrDefault("seatNumbers", null);

            System.out.println("DEBUG: Booking data - FlightID: " + flightId + ", UserID: " + userId + ", Name: " + name
                    + ", Seats: " + seats + ", SeatsList: " + seatNumbers);

            long id = dao.addBooking(flightId, userId, name, seats, seatNumbers);
            System.out.println("DEBUG: Booking created with ID: " + id);

            if (id > 0) {
                Utils.sendJson(ex, 201, "{\"id\": " + id + "}");
            } else {
                Utils.sendJson(ex, 400, "{\"error\":\"Unable to create booking (maybe not enough seats)\"}");
            }
        } catch (Exception e) {
            System.err.println("ERROR in createBooking: " + e.getMessage());
            e.printStackTrace();
            Utils.sendJson(ex, 500, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private String escape(String s) {
        if (s == null)
            return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
