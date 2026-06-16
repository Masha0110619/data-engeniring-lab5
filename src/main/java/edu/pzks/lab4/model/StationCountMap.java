package edu.pzks.lab4.model;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Setter
@Getter
public class StationCountMap {
    private Map<String, Long> counts = new HashMap<>();

    public StationCountMap increment(String station) {
        if (station != null && !station.isBlank()) {
            counts.merge(station, 1L, Long::sum);
        }
        return this;
    }

    public String getTopStation() {
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    public long getTopCount() {
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getValue)
                .orElse(0L);
    }

    public List<String> getTop3() {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .map(e -> e.getKey() + " (" + e.getValue() + " trips)")
                .collect(Collectors.toList());
    }

}
