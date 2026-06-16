package edu.pzks.lab4.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class DivvyTrip {
    @JsonProperty("trip_id")
    private String tripId;

    @JsonProperty("start_time")
    private String startTime;

    @JsonProperty("end_time")
    private String endTime;

    @JsonProperty("bikeid")
    private String bikeId;

    @JsonProperty("tripduration")
    private String tripDuration;

    @JsonProperty("from_station_id")
    private String fromStationId;

    @JsonProperty("from_station_name")
    private String fromStationName;

    @JsonProperty("to_station_id")
    private String toStationId;

    @JsonProperty("to_station_name")
    private String toStationName;

    @JsonProperty("usertype")
    private String userType;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("birthyear")
    private String birthYear;


    public static DivvyTrip fromCsvLine(String[] fields) {
        DivvyTrip trip = new DivvyTrip();
        trip.tripId = getField(fields, 0);
        trip.startTime = getField(fields, 1);
        trip.endTime = getField(fields, 2);
        trip.bikeId = getField(fields, 3);
        trip.tripDuration = getField(fields, 4);
        trip.fromStationId = getField(fields, 5);
        trip.fromStationName = getField(fields, 6);
        trip.toStationId = getField(fields, 7);
        trip.toStationName = getField(fields, 8);
        trip.userType = getField(fields, 9);
        trip.gender = getField(fields, 10);
        trip.birthYear = getField(fields, 11);
        return trip;
    }

    private static String getField(String[] fields, int idx) {
        return (fields != null && idx < fields.length) ? fields[idx].trim() : "";
    }


    @Override
    public String toString() {
        return "DivvyTrip{tripId='" + tripId + "', from='" + fromStationName +
                "', to='" + toStationName + "', userType='" + userType + "'}";
    }
}
