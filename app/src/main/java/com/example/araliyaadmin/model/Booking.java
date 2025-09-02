package com.example.araliyaadmin.model;

public class Booking {

    private String customerId;
    private String username;
    private String hotel;
    private String roomType;
    private String checkIn;
    private String checkOut;
    private String numberOfGuest;
    private String service;
    private String nationality;
    private String journeyPlan;
    private String spotJourney;
    private String includeBreakfast;
    private String breakfastPrice;
    private String totalPrice;

    public Booking() {
        // Empty constructor required for deserialization
    }

    public Booking(String customerId, String username, String hotel, String roomType,
                   String checkIn, String checkOut, String numberOfGuest,
                   String service, String nationality, String journeyPlan, String spotJourney,
                   String includeBreakfast, String breakfastPrice, String totalPrice) {

        this.customerId = customerId;
        this.username = username;
        this.hotel = hotel;
        this.roomType = roomType;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numberOfGuest = numberOfGuest;
        this.service = service;
        this.nationality = nationality;
        this.journeyPlan = journeyPlan;
        this.spotJourney = spotJourney;
        this.includeBreakfast = includeBreakfast;
        this.breakfastPrice = breakfastPrice;
        this.totalPrice = totalPrice;
    }

    public String getCustomerId() { return customerId; }
    public String getUsername() { return username; }
    public String getHotel() { return hotel; }
    public String getRoomType() { return roomType; }
    public String getCheckIn() { return checkIn; }
    public String getCheckOut() { return checkOut; }
    public String getNumberOfGuest() { return numberOfGuest; }
    public String getService() { return service; }
    public String getNationality() { return nationality; }
    public String getJourneyPlan() { return journeyPlan; }
    public String getSpotJourney() { return spotJourney; }
    public String getIncludeBreakfast() { return includeBreakfast; }
    public String getBreakfastPrice() { return breakfastPrice; }
    public String getTotalPrice() { return totalPrice; }

    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setUsername(String username) { this.username = username; }
    public void setHotel(String hotel) { this.hotel = hotel; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public void setCheckIn(String checkIn) { this.checkIn = checkIn; }
    public void setCheckOut(String checkOut) { this.checkOut = checkOut; }
    public void setNumberOfGuest(String numberOfGuest) { this.numberOfGuest = numberOfGuest; }
    public void setService(String service) { this.service = service; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public void setJourneyPlan(String journeyPlan) { this.journeyPlan = journeyPlan; }
    public void setSpotJourney(String spotJourney) { this.spotJourney = spotJourney; }
    public void setIncludeBreakfast(String includeBreakfast) { this.includeBreakfast = includeBreakfast; }
    public void setBreakfastPrice(String breakfastPrice) { this.breakfastPrice = breakfastPrice; }
    public void setTotalPrice(String totalPrice) { this.totalPrice = totalPrice; }
}
