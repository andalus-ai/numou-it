package tech.kayys.numou.it.itsm.sla;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class BusinessCalendarTest {
 private BusinessCalendar calendar(){var hours=new EnumMap<DayOfWeek,BusinessHours>(DayOfWeek.class);for(var d:List.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY,DayOfWeek.FRIDAY))hours.put(d,new BusinessHours(LocalTime.of(9,0),LocalTime.of(17,0)));return new BusinessCalendar(ZoneId.of("Asia/Jakarta"),hours,Set.of(LocalDate.of(2026,12,28)));}
 @Test void skipsAfterHoursWeekendAndHoliday(){var c=calendar();Instant start=LocalDateTime.of(2026,12,25,16,0).atZone(ZoneId.of("Asia/Jakarta")).toInstant();var due=c.addBusinessMinutes(start,120);assertEquals(LocalDateTime.of(2026,12,29,10,0),due.withZone(ZoneId.of("Asia/Jakarta")).toLocalDateTime());}
 @Test void countsOnlyBusinessMinutes(){var c=calendar();Instant a=LocalDateTime.of(2026,12,25,16,0).atZone(ZoneId.of("Asia/Jakarta")).toInstant();Instant b=LocalDateTime.of(2026,12,29,10,0).atZone(ZoneId.of("Asia/Jakarta")).toInstant();assertEquals(120,c.businessMinutesBetween(a,b));}
}