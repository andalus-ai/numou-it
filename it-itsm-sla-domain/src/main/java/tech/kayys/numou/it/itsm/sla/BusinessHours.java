package tech.kayys.numou.it.itsm.sla;
import java.time.LocalTime;
import java.util.Objects;
public record BusinessHours(LocalTime opensAt,LocalTime closesAt) {
 public BusinessHours { Objects.requireNonNull(opensAt);Objects.requireNonNull(closesAt);if(!opensAt.isBefore(closesAt))throw new IllegalArgumentException("Business hours must end after they start"); }
}