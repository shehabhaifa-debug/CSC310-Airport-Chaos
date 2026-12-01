package airport;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class Flight {

    public static final DateTimeFormatter FORMAT =
        DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
        .withResolverStyle(ResolverStyle.STRICT);

    final String flightId;
    final String airline;
    final String origin;
    final String destination;
    final String runway;

    LocalDateTime startTime;
    LocalDateTime endTime;
    final LocalDateTime originalStartTime;
    final LocalDateTime originalEndTime;

    final int priority;
    String status;

    public Flight(String flightId, String airline,
                  String origin, String destination,
                  String runway, LocalDateTime startTime,
                  LocalDateTime endTime, int priority,
                  String status) {

        if (!flightId.matches("[A-Za-z0-9]+"))
            throw new IllegalArgumentException("Invalid flight ID");

        if (!runway.matches("R[1-5]"))
            throw new IllegalArgumentException("Invalid runway");

        if (!startTime.isBefore(endTime))
            throw new IllegalArgumentException("Invalid time interval");

        if (priority < 1 || priority > 3)
            throw new IllegalArgumentException("Invalid priority");

        if (!status.equals("SCHEDULED") &&
            !status.equals("DELAYED") &&
            !status.equals("CANCELLED"))
            throw new IllegalArgumentException("Invalid status");

        this.flightId = flightId;
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.runway = runway;
        this.startTime = startTime;
        this.endTime = endTime;
        this.originalStartTime = startTime;
        this.originalEndTime = endTime;
        this.priority = priority;
        this.status = status;
    }

    public long getDuration() {
        return Duration.between(
            originalStartTime, originalEndTime
        ).toMinutes();
    }

    public long getDelay() {
        return Duration.between(
            originalStartTime, startTime
        ).toMinutes();
    }

    public boolean isActive() {
        return !status.equals("CANCELLED");
    }

    @Override
    public String toString() {
        return flightId + " | " + airline + " | "
            + origin + " -> " + destination + " | "
            + runway + " | "
            + startTime.format(FORMAT) + " -> "
            + endTime.format(FORMAT) + " | Priority: "
            + priority + " | " + status;
    }
}