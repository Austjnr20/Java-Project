package com.kisii.examallocation;

public class AllocatedSeat {

    private final int seatNumber;
    private final String registrationNumber;
    private final String firstName;
    private final String lastName;

    public AllocatedSeat(
            int seatNumber,
            String registrationNumber,
            String firstName,
            String lastName
    ) {
        this.seatNumber = seatNumber;
        this.registrationNumber = registrationNumber;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}