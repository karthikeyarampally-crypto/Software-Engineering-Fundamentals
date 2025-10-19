package flight;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Objects;

/**
 * Flight search validator for WorldWanderer (console-only).
 * Checks 11 rules and returns true if valid (also stores the fields), otherwise false.
 */
public class FlightSearch {
   private String  departureDate;
   private String  departureAirportCode;
   private boolean emergencyRowSeating;
   private String  returnDate;
   private String  destinationAirportCode; 
   private String  seatingClass;
   private int     adultPassengerCount;
   private int     childPassengerCount;
   private int     infantPassengerCount;

   // For deterministic tests; defaults to system clock.
   private Clock clock = Clock.systemDefaultZone();
   public FlightSearch() {}
   public FlightSearch(Clock clock) { if (clock != null) this.clock = clock; }

   // Getters (used by tests)
   public String getDepartureDate() { return departureDate; }
   public String getDepartureAirportCode() { return departureAirportCode; }
   public boolean isEmergencyRowSeating() { return emergencyRowSeating; }
   public String getReturnDate() { return returnDate; }
   public String getDestinationAirportCode() { return destinationAirportCode; }
   public String getSeatingClass() { return seatingClass; }
   public int getAdultPassengerCount() { return adultPassengerCount; }
   public int getChildPassengerCount() { return childPassengerCount; }
   public int getInfantPassengerCount() { return infantPassengerCount; }

   private static final String[] CLASSES = {"economy","premium economy","business","first"};
   private static final String[] AIRPORTS = {"syd","mel","lax","cdg","del","pvg","doh"};

   private boolean in(String v, String[] arr) { for (String a : arr) if (a.equals(v)) return true; return false; }

   private LocalDate parseStrictDate(String ddmmyyyy) {
      if (ddmmyyyy == null) return null;
      DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                                             .withResolverStyle(ResolverStyle.STRICT);
      try { return LocalDate.parse(ddmmyyyy, f); } catch (Exception e) { return null; }
   }

   public boolean runFlightSearch(String departureDate,    String departureAirportCode,   boolean emergencyRowSeating, 
                                  String returnDate,       String destinationAirportCode, String seatingClass, 
                                  int adultPassengerCount, int childPassengerCount,       int infantPassengerCount) {
      // enforce lowercase per brief
      if (departureAirportCode == null || destinationAirportCode == null || seatingClass == null) return false;
      if (!departureAirportCode.equals(departureAirportCode.toLowerCase())) return false;
      if (!destinationAirportCode.equals(destinationAirportCode.toLowerCase())) return false;
      if (!seatingClass.equals(seatingClass.toLowerCase())) return false;

      // strict dates (format + real calendar days)
      LocalDate dep = parseStrictDate(departureDate);
      LocalDate ret = parseStrictDate(returnDate);
      if (dep == null || ret == null) return false;

      // departure not in the past; return on/after dep
      LocalDate today = LocalDate.now(clock);
      if (dep.isBefore(today)) return false;
      if (ret.isBefore(dep)) return false;

      // airports valid and different
      if (!in(departureAirportCode, AIRPORTS) || !in(destinationAirportCode, AIRPORTS)) return false;
      if (Objects.equals(departureAirportCode, destinationAirportCode)) return false;

      // seating class valid
      if (!in(seatingClass, CLASSES)) return false;

      // total passengers: 1..9
      int total = adultPassengerCount + childPassengerCount + infantPassengerCount;
      if (total < 1 || total > 9) return false;

      // children: need >0 adults, <=2 per adult
      if (childPassengerCount > 0) {
         if (adultPassengerCount < 1) return false;
         if (childPassengerCount > 2 * adultPassengerCount) return false;
      }

      // infants: need >0 adults, <=1 per adult
      if (infantPassengerCount > 0) {
         if (adultPassengerCount < 1) return false;
         if (infantPassengerCount > adultPassengerCount) return false;
      }

      // emergency row only in economy
      if (emergencyRowSeating && !"economy".equals(seatingClass)) return false;

      // children: not emergency rows, not first class
      if (childPassengerCount > 0) {
         if (emergencyRowSeating) return false;
         if ("first".equals(seatingClass)) return false;
      }

      // infants: not emergency rows, not business class
      if (infantPassengerCount > 0) {
         if (emergencyRowSeating) return false;
         if ("business".equals(seatingClass)) return false;
      }

      // OK → store
      this.departureDate = departureDate;
      this.departureAirportCode = departureAirportCode;
      this.emergencyRowSeating = emergencyRowSeating;
      this.returnDate = returnDate;
      this.destinationAirportCode = destinationAirportCode;
      this.seatingClass = seatingClass;
      this.adultPassengerCount = adultPassengerCount;
      this.childPassengerCount = childPassengerCount;
      this.infantPassengerCount = infantPassengerCount;

      return true;
   }
}