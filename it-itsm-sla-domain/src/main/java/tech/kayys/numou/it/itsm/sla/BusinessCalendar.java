package tech.kayys.numou.it.itsm.sla;
import java.time.*;
import java.util.*;
/** Immutable calendar. All intervals are interpreted in its IANA time zone; holidays are local dates. */
public final class BusinessCalendar {
 private final ZoneId zone; private final Map<DayOfWeek,BusinessHours> hours; private final Set<LocalDate> holidays;
 public BusinessCalendar(ZoneId zone,Map<DayOfWeek,BusinessHours> hours,Set<LocalDate> holidays){
  this.zone=Objects.requireNonNull(zone);this.hours=Map.copyOf(hours);this.holidays=Set.copyOf(holidays);
 }
 public ZonedDateTime addBusinessMinutes(Instant start,long minutes){
  if(minutes<0)throw new IllegalArgumentException("minutes cannot be negative");
  ZonedDateTime cursor=start.atZone(zone);long remaining=minutes;
  if(remaining==0)return cursor;
  for(int guard=0;guard<36600;guard++){
   BusinessHours h=hours.get(cursor.getDayOfWeek());
   if(h!=null&&!holidays.contains(cursor.toLocalDate())){
    ZonedDateTime open=cursor.toLocalDate().atTime(h.opensAt()).atZone(zone);
    ZonedDateTime close=cursor.toLocalDate().atTime(h.closesAt()).atZone(zone);
    if(cursor.isBefore(open))cursor=open;
    if(cursor.isBefore(close)){
     long available=Duration.between(cursor,close).toMinutes();
     if(remaining<=available)return cursor.plusMinutes(remaining);
     remaining-=available;
    }
   }
   cursor=cursor.toLocalDate().plusDays(1).atTime(LocalTime.MIDNIGHT).atZone(zone);
  }
  throw new IllegalStateException("Business calendar horizon exceeded");
 }
 public long businessMinutesBetween(Instant start,Instant end){
  if(end.isBefore(start))throw new IllegalArgumentException("end precedes start");
  ZonedDateTime day=start.atZone(zone).toLocalDate().atStartOfDay(zone);long total=0;
  while(day.toInstant().isBefore(end)){
   BusinessHours h=hours.get(day.getDayOfWeek());
   if(h!=null&&!holidays.contains(day.toLocalDate())){
    ZonedDateTime open=day.toLocalDate().atTime(h.opensAt()).atZone(zone),close=day.toLocalDate().atTime(h.closesAt()).atZone(zone);
    Instant from=start.isAfter(open.toInstant())?start:open.toInstant(),to=end.isBefore(close.toInstant())?end:close.toInstant();
    if(to.isAfter(from))total+=Duration.between(from,to).toMinutes();
   }
   day=day.plusDays(1);
  }
  return total;
 }
 public ZoneId zone(){return zone;} public Map<DayOfWeek,BusinessHours> hours(){return hours;} public Set<LocalDate> holidays(){return holidays;}
}