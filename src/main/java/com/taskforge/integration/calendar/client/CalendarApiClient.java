package com.taskforge.integration.calendar.client;

import com.taskforge.integration.calendar.dto.PublicHolidayResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

/**
 * Client responsible for calling the external Calendar/Holiday API.
 *
 * TaskForge uses this integration to check whether task due dates
 * fall on public holidays.
 */
@Component
public class CalendarApiClient {

    private static final String BASE_URL = "https://date.nager.at/api/v3";

    private final RestClient restClient;

    public CalendarApiClient() {
        this.restClient = RestClient.create(BASE_URL);
    }

    /**
     * Retrieves public holidays for a given year and country.
     *
     * @param year target year
     * @param countryCode ISO country code, for example IT, NL, US
     * @return list of public holidays returned by the external API
     */
    public List<PublicHolidayResponse> getPublicHolidays(int year, String countryCode) {
        PublicHolidayResponse[] holidays = restClient.get()
                .uri("/PublicHolidays/{year}/{countryCode}", year, countryCode)
                .retrieve()
                .body(PublicHolidayResponse[].class);

        if (holidays == null) {
            return List.of();
        }

        return Arrays.asList(holidays);
    }
}