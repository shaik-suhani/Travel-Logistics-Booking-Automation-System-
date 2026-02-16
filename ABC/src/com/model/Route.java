package com.model;

import java.time.LocalDate;

public class Route {
    private Integer routeId;
    private String source;
    private String destination;
    private LocalDate journeyDate;
    private double ticketPricePerPassenger;
    private Integer noOfSeatsAvailable;

    public Route(Integer routeId, String source, String destination, LocalDate journeyDate, double ticketPrice, Integer noOfSeatsAvailable) {
        this.routeId = routeId;
        this.source = source;
        this.destination = destination;
        this.journeyDate = journeyDate;
        this.ticketPricePerPassenger = ticketPrice;
        this.noOfSeatsAvailable = noOfSeatsAvailable;
    }

    public Integer getRouteId() { return routeId; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public double getTicketPricePerPassenger() { return ticketPricePerPassenger; }
    public Integer getNoOfSeatsAvailable() { return noOfSeatsAvailable; }
}
