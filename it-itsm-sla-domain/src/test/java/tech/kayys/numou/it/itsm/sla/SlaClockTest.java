package tech.kayys.numou.it.itsm.sla;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class SlaClockTest {
 @Test void snapshotsPolicyAndEvaluatesResponseAndResolution(){UUID tenant=UUID.randomUUID(),service=UUID.randomUUID();Instant start=Instant.parse("2026-12-25T08:00:00Z");var days=EnumSet.range(DayOfWeek.MONDAY,DayOfWeek.FRIDAY);var hours=new EnumMap<DayOfWeek,BusinessHours>(DayOfWeek.class);days.forEach(d->hours.put(d,new BusinessHours(LocalTime.of(9,0),LocalTime.of(17,0))));var cal=new BusinessCalendar(ZoneId.of("Asia/Jakarta"),hours,Set.of());var policy=new SlaPolicy(UUID.randomUUID(),tenant,service,"standard",3,start,null,Map.of("P1",new SlaPolicy.Target(30,240)));var clock=SlaClock.start(UUID.randomUUID(),tenant,service,UUID.randomUUID(),policy,"P1",start,cal);assertEquals(3,clock.policyVersion());clock.recordResponse(clock.responseDueAt());assertTrue(clock.responseMet());assertFalse(clock.responseBreachedAt(clock.responseDueAt()));}
}