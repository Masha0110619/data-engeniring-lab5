package edu.pzks.lab4.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DurationAggregate {
    private double sum   = 0.0;
    private long   count = 0L;

    public DurationAggregate add(double duration) {
        this.sum   += duration;
        this.count += 1;
        return this;
    }

    public double getAvg() {
        return count == 0 ? 0.0 : sum / count;
    }

}
