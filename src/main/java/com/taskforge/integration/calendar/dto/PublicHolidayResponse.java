package com.taskforge.integration.calendar.dto;

import java.time.LocalDate;

/**
 * DTO representing a public holiday returned by the external Calendar/Holiday API.
 *
 * This class maps only the fields needed by TaskForge business logic.
 */
public class PublicHolidayResponse {

    private LocalDate date;
    private String localName;
    private String name;
    private String countryCode;
    private boolean fixed;
    private boolean global;

    public LocalDate getDate() {
        return date;
    }

    public String getLocalName() {
        return localName;
    }

    public String getName() {
        return name;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public boolean isFixed() {
        return fixed;
    }

    public boolean isGlobal() {
        return global;
    }
}