package com.flightapp.handlers;

import com.flightapp.dao.FlightDAO;
import com.flightapp.models.Flight;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class FlightHandler implements HttpHandler {
    private final FlightDAO dao = new FlightDAO();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                listFlights(ex);
                return;
            } else if ("POST".equalsIgnoreCase(method)) {
                createFlight(ex);
                return;
            }
            Utils.sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            Utils.sendJson(ex, 500, "{\"error\":\"Server error\"}");
        }
    }

    private void listFlights(HttpExchange ex) throws IOException, SQLException {
        List<Flight> list = dao.listAll();
        // simple JSON building
        StringBuilder sb = new StringBuilder();
        sb.append('{').append("\"flights\":");
        sb.append('[');
        boolean first = true;
        for (Flight f : list) {
            if (!first)
                sb.append(',');
            first = false;
            sb.append('{');
            sb.append("\"id\":").append(f.id).append(',');
            sb.append("\"flightNumber\":\"").append(escape(f.flightNumber)).append("\",");
            sb.append("\"origin\":\"").append(escape(f.origin)).append("\",");
            sb.append("\"destination\":\"").append(escape(f.destination)).append("\",");
            sb.append("\"departureTime\":\"").append(escape(f.departureTime)).append("\",");
            sb.append("\"arrivalTime\":\"").append(escape(f.arrivalTime)).append("\",");
            sb.append("\"seatsTotal\":").append(f.seatsTotal).append(',');
            sb.append("\"seatsAvailable\":").append(f.seatsAvailable).append(',');
            sb.append("\"price\":").append(f.price);
            sb.append('}');
        }
        sb.append(']');
        sb.append('}');
        Utils.sendJson(ex, 200, sb.toString());
    }

    private void createFlight(HttpExchange ex) throws IOException, SQLException {
        try {
            String body = Utils.readBody(ex);
            System.out.println("DEBUG: Received POST body: " + body);
            Map<String, String> form = Utils.parseForm(body);
            System.out.println("DEBUG: Parsed form data: " + form);

            String fn = form.getOrDefault("flightNumber", "");
            String origin = form.getOrDefault("origin", "");
            String dest = form.getOrDefault("destination", "");
            String dep = form.getOrDefault("departureTime", "");
            String arr = form.getOrDefault("arrivalTime", "");
            int seats = Integer.parseInt(form.getOrDefault("seatsTotal", "0"));
            double price = Double.parseDouble(form.getOrDefault("price", "0"));

            System.out.println("DEBUG: Flight data - Number: " + fn + ", Origin: " + origin + ", Dest: " + dest);

            long id = dao.addFlight(fn, origin, dest, dep, arr, seats, price);
            System.out.println("DEBUG: Flight created with ID: " + id);

            if (id > 0) {
                Utils.sendJson(ex, 201, "{\"id\": " + id + "}");
            } else {
                Utils.sendJson(ex, 400, "{\"error\":\"Unable to create flight\"}");
            }
        } catch (Exception e) {
            System.err.println("ERROR in createFlight: " + e.getMessage());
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
