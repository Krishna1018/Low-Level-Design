package com.scaler.LLD.Module_3.Class_5.util;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** A clock the demos can move forward, so a 3-hour stay takes no time to run. Services read time from a Clock. */
public class SimulatedClock extends Clock {
    private Instant now;

    public SimulatedClock(LocalDateTime start) {
        this.now = start.toInstant(ZoneOffset.UTC);
    }

    public void advance(Duration duration) {
        now = now.plus(duration);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        throw new UnsupportedOperationException("the simulated clock always runs in UTC");
    }

    @Override
    public Instant instant() {
        return now;
    }
}
