package edu.pzks.lab4.strems;

import edu.pzks.lab4.model.DivvyTrip;
import edu.pzks.lab4.model.DurationAggregate;
import edu.pzks.lab4.model.StationCountMap;
import edu.pzks.lab4.serde.JsonSerde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.KeyValueStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class TripStatsTopology {
    private static final Logger log = LoggerFactory.getLogger(TripStatsTopology.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final JsonSerde<DivvyTrip> tripSerde = new JsonSerde<>(DivvyTrip.class);
    private final JsonSerde<DurationAggregate> durationSerde = new JsonSerde<>(DurationAggregate.class);
    private final JsonSerde<StationCountMap> stationMapSerde = new JsonSerde<>(StationCountMap.class);

    @Value("${app.kafka.input-topic}")
    private String inputTopic;
    @Value("${app.kafka.output.avg-duration}")
    private String outAvgDuration;
    @Value("${app.kafka.output.trip-count}")
    private String outTripCount;
    @Value("${app.kafka.output.top-station}")
    private String outTopStation;
    @Value("${app.kafka.output.top3-stations}")
    private String outTop3Stations;

    @Bean
    public KStream<String, String> buildTopology(StreamsBuilder builder) {

        KStream<String, DivvyTrip> trips = builder
                .stream(inputTopic, Consumed.with(Serdes.String(), Serdes.String()))
                .mapValues(this::parseTrip)
                .filter((k, v) -> v != null)
                .selectKey((k, trip) -> extractDate(trip.getStartTime()));


        trips
                .groupByKey(Grouped.with(Serdes.String(), tripSerde))
                .aggregate(
                        DurationAggregate::new,
                        (date, trip, agg) -> agg.add(parseDuration(trip.getTripDuration())),
                        Materialized.<String, DurationAggregate, KeyValueStore<Bytes, byte[]>>
                                        as("avg-duration-store")
                                .withKeySerde(Serdes.String())
                                .withValueSerde(durationSerde)
                )
                .toStream()
                .mapValues((date, agg) -> toJson(Map.of(
                        "date", date,
                        "avgDuration", Math.round(agg.getAvg() * 100.0) / 100.0,
                        "tripCount", agg.getCount()
                )))
                .peek((k, v) -> log.info("[avg-duration] date={} value={}", k, v))
                .to(outAvgDuration, Produced.with(Serdes.String(), Serdes.String()));


        trips
                .groupByKey(Grouped.with(Serdes.String(), tripSerde))
                .count(Materialized.as("trip-count-store"))
                .toStream()
                .mapValues((date, count) -> toJson(Map.of(
                        "date", date,
                        "tripCount", count
                )))
                .peek((k, v) -> log.info("[trip-count] date={} value={}", k, v))
                .to(outTripCount, Produced.with(Serdes.String(), Serdes.String()));

        trips
                .groupByKey(Grouped.with(Serdes.String(), tripSerde))
                .aggregate(
                        StationCountMap::new,
                        (date, trip, map) -> map.increment(trip.getFromStationName()),
                        Materialized.<String, StationCountMap, KeyValueStore<Bytes, byte[]>>
                                        as("top-station-store")
                                .withKeySerde(Serdes.String())
                                .withValueSerde(stationMapSerde)
                )
                .toStream()
                .mapValues((date, map) -> toJson(Map.of(
                        "date", date,
                        "topStation", map.getTopStation(),
                        "count", map.getTopCount()
                )))
                .peek((k, v) -> log.info("[top-station] date={} value={}", k, v))
                .to(outTopStation, Produced.with(Serdes.String(), Serdes.String()));


        trips
                .flatMap((date, trip) -> Arrays.asList(
                        KeyValue.pair(date, trip.getFromStationName()),
                        KeyValue.pair(date, trip.getToStationName())
                ))
                .groupByKey(Grouped.with(Serdes.String(), Serdes.String()))
                .aggregate(
                        StationCountMap::new,
                        (date, station, map) -> map.increment(station),
                        Materialized.<String, StationCountMap, KeyValueStore<Bytes, byte[]>>
                                        as("top3-stations-store")
                                .withKeySerde(Serdes.String())
                                .withValueSerde(stationMapSerde)
                )
                .toStream()
                .mapValues((date, map) -> toJson(Map.of(
                        "date", date,
                        "top3Stations", map.getTop3()
                )))
                .peek((k, v) -> log.info("[top3-stations] date={} value={}", k, v))
                .to(outTop3Stations, Produced.with(Serdes.String(), Serdes.String()));

        return trips.mapValues(trip -> "processed");
    }

    private DivvyTrip parseTrip(String json) {
        try {
            return objectMapper.readValue(json, DivvyTrip.class);
        } catch (Exception e) {
            log.warn("Failed to parse trip JSON: {}", e.getMessage());
            return null;
        }
    }

    private String extractDate(String startTime) {
        if (startTime == null || startTime.isBlank()) return "unknown";
        return startTime.split(" ")[0];  // беремо частину до пробілу
    }

    private double parseDuration(String raw) {
        if (raw == null || raw.isBlank()) return 0.0;
        try {
            return Double.parseDouble(raw.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(new LinkedHashMap<>(data));
        } catch (Exception e) {
            return "{}";
        }
    }
}
