package com.makemytrip.demo;

import com.makemytrip.demo.dto.FlightSearchRequest;
import com.makemytrip.demo.dto.HotelSearchRequest;
import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.Hotel;
import com.makemytrip.demo.models.Users;
import com.makemytrip.demo.repositaries.FlightInventoryRepositary;
import com.makemytrip.demo.repositaries.FlightRepositary;
import com.makemytrip.demo.repositaries.FlightSearchRepositary;
import com.makemytrip.demo.repositaries.HotelRepositary;
import com.makemytrip.demo.repositaries.HotelSearchRepositary;
import com.makemytrip.demo.repositaries.RoomInventoryRepositary;
import com.makemytrip.demo.repositaries.UserRepositary;
import com.makemytrip.demo.services.JwtService;
import com.mongodb.client.MongoClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogControllerTests {

    private static final String FLIGHT = """
            {"flightNumber":"nlg900","airline":"Nilgagan Air","fromCode":"del","fromCity":"Delhi",
             "toCode":"BOM","toCity":"Mumbai","departureTime":"2099-01-15T04:00:00Z",
             "arrivalTime":"2099-01-15T06:10:00Z",
             "cabins":[{"type":"BUSINESS","price":15000.00,"totalSeats":12},
                       {"type":"ECONOMY","price":5000.50,"totalSeats":100}]}
            """;
    private static final String HOTEL = """
            {"name":"Test Stay","city":"Goa","address":"1 Test Road","starRating":4,
             "roomTypes":[{"name":"Deluxe","pricePerNight":4000,"capacity":3,"totalRooms":5},
                          {"name":"Standard","pricePerNight":2500,"capacity":2,"totalRooms":9}]}
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MongoClient mongoClient;
    @MockitoBean
    private UserRepositary userRepositary;
    @MockitoBean
    private FlightRepositary flightRepositary;
    @MockitoBean
    private HotelRepositary hotelRepositary;
    @MockitoBean
    private FlightSearchRepositary flightSearch;
    @MockitoBean
    private HotelSearchRepositary hotelSearch;
    @MockitoBean
    private FlightInventoryRepositary flightInventory;
    @MockitoBean
    private RoomInventoryRepositary roomInventory;

    private final Map<String, Flight> flights = new ConcurrentHashMap<>();
    private final Map<String, Hotel> hotels = new ConcurrentHashMap<>();

    @BeforeEach
    void setUp() {
        flights.clear();
        hotels.clear();
        // A real database returns a fresh copy each time, so the pretend one must too.
        when(flightRepositary.findById(anyString()))
                .thenAnswer(i -> Optional.ofNullable(flights.get(i.<String>getArgument(0))).map(this::copyOf));
        when(flightRepositary.save(any())).thenAnswer(i -> {
            Flight f = i.getArgument(0);
            if (f.getId() == null) {
                f.setId("f" + (flights.size() + 1));
            }
            flights.put(f.getId(), f);
            return f;
        });
        when(hotelRepositary.findById(anyString())).thenAnswer(i -> Optional.ofNullable(hotels.get(i.<String>getArgument(0))));
        when(hotelRepositary.save(any())).thenAnswer(i -> {
            Hotel h = i.getArgument(0);
            if (h.getId() == null) {
                h.setId("h" + (hotels.size() + 1));
            }
            hotels.put(h.getId(), h);
            return h;
        });
        when(flightInventory.setActive(anyString(), any(Boolean.class))).thenAnswer(i -> {
            Flight f = flights.get(i.<String>getArgument(0));
            if (f == null) {
                return Optional.empty();
            }
            f.setActive(i.getArgument(1));
            return Optional.of(f);
        });
        when(flightInventory.updateFlightIfSeatsUnchanged(anyString(), any(Flight.class), any())).thenAnswer(i -> {
            String id = i.getArgument(0);
            Flight edited = i.getArgument(1);
            List<com.makemytrip.demo.models.Cabin> expected = i.getArgument(2);
            Flight current = flights.get(id);
            if (current == null || current.getCabins().size() != expected.size()) {
                return Optional.empty();
            }
            for (com.makemytrip.demo.models.Cabin exp : expected) {
                boolean match = current.getCabins().stream()
                        .anyMatch(c -> c.getType() == exp.getType() && c.getAvailableSeats() == exp.getAvailableSeats());
                if (!match) {
                    return Optional.empty();
                }
            }
            flights.put(id, edited);
            return Optional.of(edited);
        });
        when(roomInventory.findMaxBookedRooms(any(), any())).thenReturn(Map.of());
    }

    @Test
    void anyoneCanSearchAndPagingIsReported() throws Exception {
        createFlight();
        when(flightSearch.find(any())).thenReturn(List.copyOf(flights.values()));
        when(flightSearch.count(any())).thenReturn(21L);

        mockMvc.perform(get("/flights").param("from", "DEL").param("to", "BOM").param("size", "10").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].flightNumber").value("NLG900"))
                .andExpect(jsonPath("$.items[0].durationMinutes").value(130))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalItems").value(21))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void searchDefaultsAreUsedWhenNothingIsSent() throws Exception {
        mockMvc.perform(get("/flights")).andExpect(status().isOk());
        ArgumentCaptor<FlightSearchRequest> flight = ArgumentCaptor.forClass(FlightSearchRequest.class);
        verify(flightSearch).find(flight.capture());
        assertThat(flight.getValue().passengers()).isEqualTo(1);
        assertThat(flight.getValue().size()).isEqualTo(10);

        mockMvc.perform(get("/hotels")).andExpect(status().isOk());
        ArgumentCaptor<HotelSearchRequest> hotel = ArgumentCaptor.forClass(HotelSearchRequest.class);
        verify(hotelSearch).find(hotel.capture());
        assertThat(hotel.getValue().sort()).isEqualTo("price_asc");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/flights?date=2020-01-01", "/flights?date=not-a-date", "/flights?date=2099-02-31",
            "/flights?from=DEL&to=del", "/flights?from=DELHI", "/flights?passengers=0", "/flights?passengers=10",
            "/flights?cabin=ROOF", "/flights?minPrice=9000&maxPrice=100", "/flights?minPrice=-1",
            "/flights?sort=random", "/flights?page=-1", "/flights?size=51", "/flights?size=0",
            "/hotels?checkIn=2020-01-01&checkOut=2020-01-03", "/hotels?checkIn=2099-01-05",
            "/hotels?checkIn=2099-01-05&checkOut=2099-01-05", "/hotels?checkIn=2099-01-05&checkOut=2099-03-01",
            "/hotels?guests=0", "/hotels?stars=6", "/hotels?minPrice=5&maxPrice=1", "/hotels?size=1000"
    })
    void badFiltersReturn400(String url) throws Exception {
        mockMvc.perform(get(url)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        verify(flightSearch, never()).find(any());
        verify(hotelSearch, never()).find(any());
    }

    @Test
    void wrongFilterTypeGivesAClearMessage() throws Exception {
        mockMvc.perform(get("/flights?date=not-a-date"))
                .andExpect(jsonPath("$.fieldErrors.date").value("This value is not valid"));
    }

    @Test
    void validHotelDatesAreAccepted() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        mockMvc.perform(get("/hotels").param("checkIn", today.toString()).param("checkOut", today.plusDays(30).toString()))
                .andExpect(status().isOk());
    }

    @Test
    void unknownFlightAndHotelReturn404() throws Exception {
        mockMvc.perform(get("/flights/missing")).andExpect(status().isNotFound());
        mockMvc.perform(get("/hotels/missing")).andExpect(status().isNotFound());
    }

    @Test
    void onlyAdminsCanChangeFlightsAndHotels() throws Exception {
        for (String path : List.of("/admin/flights", "/admin/hotels")) {
            String body = path.endsWith("flights") ? FLIGHT : HOTEL;
            mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isUnauthorized());
            mockMvc.perform(post(path).header("Authorization", token("USER"))
                    .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
            mockMvc.perform(put(path + "/x").header("Authorization", token("USER"))
                    .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
            mockMvc.perform(patch(path + "/x/deactivate").header("Authorization", token("USER")))
                    .andExpect(status().isForbidden());
        }
        assertThat(flights).isEmpty();
        assertThat(hotels).isEmpty();
    }

    @Test
    void adminCreatesFlightWithServerCalculatedValues() throws Exception {
        String id = createFlight();
        mockMvc.perform(get("/flights/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.flightNumber").value("NLG900"))
                .andExpect(jsonPath("$.fromCode").value("DEL"))
                .andExpect(jsonPath("$.basePrice").value(5000.50))
                .andExpect(jsonPath("$.totalSeats").value(112))
                .andExpect(jsonPath("$.availableSeats").value(112))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    void hiddenFlightAndHotelAreNotPublic() throws Exception {
        String flight = createFlight();
        admin(patch("/admin/flights/" + flight + "/deactivate")).andExpect(status().isOk());
        mockMvc.perform(get("/flights/" + flight)).andExpect(status().isNotFound());
        admin(patch("/admin/flights/" + flight + "/activate")).andExpect(status().isOk());
        mockMvc.perform(get("/flights/" + flight)).andExpect(status().isOk());

        admin(post("/admin/hotels").contentType(MediaType.APPLICATION_JSON).content(HOTEL))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.lowestPrice").value(2500));
        admin(patch("/admin/hotels/h1/deactivate")).andExpect(status().isOk());
        mockMvc.perform(get("/hotels/h1")).andExpect(status().isNotFound());
    }

    @Test
    void editingAFlightKeepsSoldSeatsSold() throws Exception {
        String id = createFlight();
        flights.get(id).getCabins().get(1).setAvailableSeats(90); // 10 economy seats sold

        admin(put("/admin/flights/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(FLIGHT.replace("\"totalSeats\":100", "\"totalSeats\":50")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cabins[1].availableSeats").value(40));
        admin(put("/admin/flights/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(FLIGHT.replace("\"totalSeats\":100", "\"totalSeats\":5")))
                .andExpect(status().isConflict());
        admin(put("/admin/flights/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(FLIGHT.replace("ECONOMY", "PREMIUM_ECONOMY")))
                .andExpect(status().isConflict());
    }

    @Test
    void impossibleFlightsAndHotelsAreRefused() throws Exception {
        for (String body : List.of(
                FLIGHT.replace("2099-01-15T06:10", "2099-01-15T03:00"),
                FLIGHT.replace("2099-01-15", "2020-01-15"),
                FLIGHT.replace("\"BOM\"", "\"DEL\""),
                FLIGHT.replace("5000.50", "-5"),
                FLIGHT.replace("5000.50", "5000.555"),
                FLIGHT.replace("\"BUSINESS\"", "\"ECONOMY\""),
                FLIGHT.replace("\"BUSINESS\"", "\"ROOF\""))) {
            admin(post("/admin/flights").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        for (String body : List.of(
                HOTEL.replace("\"starRating\":4", "\"starRating\":6"),
                HOTEL.replace("Standard", "deluxe"),
                HOTEL.replace("2500", "0"))) {
            admin(post("/admin/hotels").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        assertThat(flights).isEmpty();
        assertThat(hotels).isEmpty();
    }

    @Test
    void duplicatesReturn409() throws Exception {
        doThrow(new DuplicateKeyException("test")).when(flightRepositary).save(any());
        admin(post("/admin/flights").contentType(MediaType.APPLICATION_JSON).content(FLIGHT))
                .andExpect(status().isConflict());
    }

    @Test
    void editingAFlightReturns409IfSeatsChangedAtTheSameMoment() throws Exception {
        String id = createFlight();
        when(flightInventory.updateFlightIfSeatsUnchanged(anyString(), any(Flight.class), any()))
                .thenReturn(Optional.empty());

        admin(put("/admin/flights/" + id).contentType(MediaType.APPLICATION_JSON).content(FLIGHT))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Seats changed while you were editing this flight. Please reload and try again."));
    }

    @Test
    void hidingAFlightUpdatesOnlyActiveFlagWithoutCallingSave() throws Exception {
        String id = createFlight();
        verify(flightRepositary).save(any(Flight.class));

        admin(patch("/admin/flights/" + id + "/deactivate")).andExpect(status().isOk());
        verify(flightInventory).setActive(id, false);
        verify(flightRepositary, org.mockito.Mockito.times(1)).save(any(Flight.class));
    }

    private Flight copyOf(Flight f) {
        return objectMapper.readValue(objectMapper.writeValueAsString(f), Flight.class);
    }

    private String createFlight() throws Exception {
        String json = admin(post("/admin/flights").contentType(MediaType.APPLICATION_JSON).content(FLIGHT))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("id").asString();
    }

    private org.springframework.test.web.servlet.ResultActions admin(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.header("Authorization", token("ADMIN")));
    }

    private String token(String role) {
        return "Bearer " + jwtService.generateToken(new Users("id-1", "Test", "User", "t@example.com", "x", role, null));
    }
}
