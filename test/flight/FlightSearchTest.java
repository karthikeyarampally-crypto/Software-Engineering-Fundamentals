package flight;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.api.*;

public class FlightSearchTest {

    private Clock fixedClock;
    private FlightSearch fs;

    @BeforeEach
    void setup() {
        LocalDate fixedDate = LocalDate.of(2025, 10, 19); // "today" for tests
        fixedClock = Clock.fixed(fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        fs = new FlightSearch(fixedClock);
    }

    private void primeWithValidState() {
        boolean ok = fs.runFlightSearch("20/10/2025","mel",false,"25/10/2025","pvg","economy",1,0,0);
        assertTrue(ok, "Priming valid state failed");
    }

    // 0) All-valid variants (4)
    @Test void allValid_economy_noKids_noInfants() {
        assertTrue(fs.runFlightSearch("20/10/2025","mel",false,"25/10/2025","pvg","economy",1,0,0));
    }
    @Test void allValid_economy_childrenWithinRatio() {
        assertTrue(fs.runFlightSearch("20/10/2025","syd",false,"20/11/2025","del","economy",2,4,0));
    }
    @Test void allValid_premiumEconomy() {
        assertTrue(fs.runFlightSearch("31/10/2025","lax",false,"10/11/2025","cdg","premium economy",3,0,0));
    }
    @Test void allValid_first_noKidsInfants() {
        assertTrue(fs.runFlightSearch("19/10/2025","mel",false,"19/10/2025","doh","first",2,0,0));
    }

    // 1) Total passengers boundaries (0,10 invalid)
    @Test void totalPassengers_zero_invalid() {
        primeWithValidState();
        assertFalse(fs.runFlightSearch("21/10/2025","mel",false,"22/10/2025","pvg","economy",0,0,0));
        assertEquals("20/10/2025", fs.getDepartureDate());
    }
    @Test void totalPassengers_ten_invalid() {
        primeWithValidState();
        assertFalse(fs.runFlightSearch("21/10/2025","mel",false,"22/10/2025","pvg","economy",5,5,0));
        assertEquals("20/10/2025", fs.getDepartureDate());
    }

    // 2) Children restrictions
    @Test void children_withEmergencyRow_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","mel",true,"25/10/2025","pvg","economy",1,1,0));
    }
    @Test void children_inFirstClass_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","mel",false,"25/10/2025","pvg","first",1,1,0));
    }

    // 3) Infants restrictions
    @Test void infant_withEmergencyRow_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","mel",true,"25/10/2025","pvg","economy",1,0,1));
    }
    @Test void infant_inBusinessClass_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","mel",false,"25/10/2025","pvg","business",1,0,1));
    }

    // 4) Children ratio
    @Test void children_moreThanTwoPerAdult_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","mel",false,"25/10/2025","pvg","economy",1,3,0));
    }
    @Test void children_twoPerAdult_valid() {
        assertTrue(fs.runFlightSearch("22/10/2025","mel",false,"25/10/2025","pvg","economy",1,2,0));
    }

    // 5) Infant ratio
    @Test void infants_moreThanOnePerAdult_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","mel",false,"25/10/2025","pvg","economy",1,0,2));
    }
    @Test void infants_onePerAdult_valid() {
        assertTrue(fs.runFlightSearch("22/10/2025","mel",false,"25/10/2025","pvg","economy",2,0,2));
    }

    // 6) Past departure
    @Test void departure_inPast_invalid() {
        primeWithValidState();
        assertFalse(fs.runFlightSearch("18/10/2025","mel",false,"25/10/2025","pvg","economy",1,0,0));
        assertEquals("20/10/2025", fs.getDepartureDate());
    }

    // 7) Strict date validity (impossible dates)
    @Test void invalidDate_impossible_invalid() {
        assertFalse(fs.runFlightSearch("31/02/2026","mel",false,"05/03/2026","pvg","economy",1,0,0));
        assertFalse(fs.runFlightSearch("29/02/2026","mel",false,"05/03/2026","pvg","economy",1,0,0));
    }
    @Test void leapYear_29Feb2028_valid() {
        assertTrue(fs.runFlightSearch("29/02/2028","mel",false,"05/03/2028","pvg","economy",1,0,0));
    }

    // 8) Return before departure
    @Test void returnBeforeDeparture_invalid() {
        assertFalse(fs.runFlightSearch("25/10/2025","mel",false,"24/10/2025","pvg","economy",1,0,0));
    }

    // 9) Seating class set
    @Test void invalidSeatingClass_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","mel",false,"25/10/2025","pvg","ultra economy",1,0,0));
    }

    // 10) Emergency row only in economy
    @Test void emergencyRow_inBusiness_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","mel",true,"25/10/2025","pvg","business",1,0,0));
    }

    // 11) Airports list and not same
    @Test void invalidAirports_orSame_invalid() {
        assertFalse(fs.runFlightSearch("22/10/2025","xyz",false,"25/10/2025","pvg","economy",1,0,0));
        assertFalse(fs.runFlightSearch("22/10/2025","mel",false,"25/10/2025","mel","economy",1,0,0));
    }
}