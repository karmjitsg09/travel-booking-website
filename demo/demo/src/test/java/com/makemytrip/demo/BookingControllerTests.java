package com.makemytrip.demo;

import com.makemytrip.demo.models.Booking;
import com.makemytrip.demo.models.BookingStatus;
import com.makemytrip.demo.models.Cabin;
import com.makemytrip.demo.models.CabinType;
import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.FlightStatus;
import com.makemytrip.demo.models.Hotel;
import com.makemytrip.demo.models.PaymentMode;
import com.makemytrip.demo.models.PaymentStatus;
import com.makemytrip.demo.models.RoomType;
import com.makemytrip.demo.models.Users;
import com.makemytrip.demo.repositaries.BookingAtomicRepositary;
import com.makemytrip.demo.repositaries.BookingRepositary;
import com.makemytrip.demo.repositaries.FlightInventoryRepositary;
import com.makemytrip.demo.repositaries.FlightRepositary;
import com.makemytrip.demo.repositaries.HotelRepositary;
import com.makemytrip.demo.repositaries.HotelSearchRepositary;
import com.makemytrip.demo.repositaries.RoomInventoryRepositary;
import com.makemytrip.demo.repositaries.UserRepositary;
import com.makemytrip.demo.services.BookingServices;
import com.makemytrip.demo.services.JwtService;
import com.mongodb.client.MongoClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingControllerTests {

    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private BookingServices bookingServices;

    @MockitoBean
    private MongoClient mongoClient;
    @MockitoBean
    private UserRepositary userRepositary;
    @MockitoBean
    private FlightRepositary flightRepositary;
    @MockitoBean
    private FlightInventoryRepositary flightInventory;
    @MockitoBean
    private HotelRepositary hotelRepositary;
    @MockitoBean
    private HotelSearchRepositary hotelSearch;
    @MockitoBean
    private RoomInventoryRepositary roomInventory;
    @MockitoBean
    private BookingRepositary bookingRepositary;
    @MockitoBean
    private BookingAtomicRepositary bookingAtomic;

    private final Map<String, Flight> flights = new ConcurrentHashMap<>();
    private final Map<String, Hotel> hotels = new ConcurrentHashMap<>();
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();
    private final Map<String, Integer> roomNightCounts = new ConcurrentHashMap<>();

    @BeforeEach
    void setUp() {
        flights.clear();
        hotels.clear();
        bookings.clear();
        roomNightCounts.clear();

        Flight flight = new Flight();
        flight.setId("f1");
        flight.setFlightNumber("NLG101");
        flight.setAirline("Nilgagan Air");
        flight.setFromCode("DEL");
        flight.setFromCity("Delhi");
        flight.setToCode("BOM");
        flight.setToCity("Mumbai");
        flight.setDepartureTime(Instant.parse("2099-02-01T06:00:00Z"));
        flight.setArrivalTime(Instant.parse("2099-02-01T08:15:00Z"));
        flight.setBasePrice(new BigDecimal("5000.00"));
        flight.setCabins(new ArrayList<>(List.of(
                new Cabin(CabinType.ECONOMY, new BigDecimal("5000.00"), 10, 10),
                new Cabin(CabinType.BUSINESS, new BigDecimal("12000.00"), 2, 1)
        )));
        flight.setStatus(FlightStatus.SCHEDULED);
        flight.setActive(true);
        flights.put("f1", flight);

        Hotel hotel = new Hotel();
        hotel.setId("h1");
        hotel.setName("Sea Breeze Stay");
        hotel.setCity("Goa");
        hotel.setCityKey("goa");
        hotel.setAddress("10 Beach Road");
        hotel.setStarRating(4);
        hotel.setLowestPrice(new BigDecimal("3000.00"));
        hotel.setRoomTypes(List.of(
                new RoomType("Deluxe", new BigDecimal("3000.00"), 2, 2, List.of()),
                new RoomType("Family Suite", new BigDecimal("6000.00"), 4, 1, List.of())
        ));
        hotel.setActive(true);
        hotels.put("h1", hotel);

        when(flightRepositary.findById(anyString()))
                .thenAnswer(i -> Optional.ofNullable(flights.get(i.<String>getArgument(0))));
        when(hotelRepositary.findById(anyString()))
                .thenAnswer(i -> Optional.ofNullable(hotels.get(i.<String>getArgument(0))));

        // Synchronized mock mimics MongoDB's atomic single-document $inc guard.
        when(flightInventory.tryReserveSeats(anyString(), any(CabinType.class), anyInt())).thenAnswer(i -> {
            synchronized (flights) {
                Flight f = flights.get(i.<String>getArgument(0));
                CabinType type = i.getArgument(1);
                int seats = i.getArgument(2);
                if (f == null || !f.isActive()) {
                    return false;
                }
                for (Cabin c : f.getCabins()) {
                    if (c.getType() == type && c.getAvailableSeats() >= seats) {
                        c.setAvailableSeats(c.getAvailableSeats() - seats);
                        return true;
                    }
                }
                return false;
            }
        });
        doAnswer(i -> {
            synchronized (flights) {
                Flight f = flights.get(i.<String>getArgument(0));
                CabinType type = i.getArgument(1);
                int seats = i.getArgument(2);
                if (f != null) {
                    f.getCabins().stream().filter(c -> c.getType() == type)
                            .forEach(c -> c.setAvailableSeats(c.getAvailableSeats() + seats));
                }
            }
            return null;
        }).when(flightInventory).releaseSeats(anyString(), any(CabinType.class), anyInt());

        when(roomInventory.tryReserveRoomNights(anyString(), anyString(), any(), anyInt(), anyInt())).thenAnswer(i -> {
            synchronized (roomNightCounts) {
                String hotelId = i.getArgument(0);
                String roomKey = i.getArgument(1);
                List<String> nights = i.getArgument(2);
                int count = i.getArgument(3);
                int total = i.getArgument(4);
                List<String> taken = new ArrayList<>();
                for (String night : nights) {
                    String key = hotelId + "|" + roomKey + "|" + night;
                    int current = roomNightCounts.getOrDefault(key, 0);
                    if (current + count > total) {
                        for (String rollback : taken) {
                            roomNightCounts.put(rollback, roomNightCounts.get(rollback) - count);
                        }
                        return false;
                    }
                    roomNightCounts.put(key, current + count);
                    taken.add(key);
                }
                return true;
            }
        });
        doAnswer(i -> {
            synchronized (roomNightCounts) {
                String hotelId = i.getArgument(0);
                String roomKey = i.getArgument(1);
                List<String> nights = i.getArgument(2);
                int count = i.getArgument(3);
                for (String night : nights) {
                    String key = hotelId + "|" + roomKey + "|" + night;
                    roomNightCounts.computeIfPresent(key, (k, v) -> Math.max(0, v - count));
                }
            }
            return null;
        }).when(roomInventory).releaseRoomNights(anyString(), anyString(), any(), anyInt());

        when(bookingRepositary.save(any(Booking.class))).thenAnswer(i -> {
            Booking b = i.getArgument(0);
            if (b.getId() == null) {
                b.setId("b-" + UUID.randomUUID().toString().substring(0, 8));
            }
            bookings.put(b.getId(), b);
            return b;
        });
        when(bookingRepositary.findByIdAndUserId(anyString(), anyString())).thenAnswer(i -> {
            String id = i.getArgument(0);
            String userId = i.getArgument(1);
            Booking b = bookings.get(id);
            return (b != null && userId.equals(b.getUserId())) ? Optional.of(b) : Optional.empty();
        });
        when(bookingRepositary.findByUserIdOrderByCreatedAtDesc(anyString(), any(Pageable.class))).thenAnswer(i -> {
            String userId = i.getArgument(0);
            Pageable pageable = i.getArgument(1);
            List<Booking> list = bookings.values().stream()
                    .filter(b -> userId.equals(b.getUserId()))
                    .sorted(Comparator.comparing(Booking::getCreatedAt).reversed())
                    .toList();
            return new PageImpl<>(list, pageable, list.size());
        });

        when(bookingAtomic.savePaymentOrder(anyString(), anyString(), any(PaymentMode.class), anyString()))
                .thenAnswer(i -> {
                    synchronized (bookings) {
                        Booking b = bookings.get(i.<String>getArgument(0));
                        String userId = i.getArgument(1);
                        if (b == null || !userId.equals(b.getUserId()) || b.getStatus() != BookingStatus.PENDING) {
                            return Optional.empty();
                        }
                        b.setPaymentMode(i.getArgument(2));
                        b.setPaymentOrderId(i.getArgument(3));
                        return Optional.of(b);
                    }
                });
        when(bookingAtomic.confirmBookingAtomically(anyString(), anyString(), any(Instant.class), anyString()))
                .thenAnswer(i -> {
                    synchronized (bookings) {
                        Booking b = bookings.get(i.<String>getArgument(0));
                        String userId = i.getArgument(1);
                        Instant now = i.getArgument(2);
                        if (b == null || !userId.equals(b.getUserId())
                                || b.getStatus() != BookingStatus.PENDING
                                || !b.getHoldExpiresAt().isAfter(now)) {
                            return Optional.empty();
                        }
                        b.setStatus(BookingStatus.CONFIRMED);
                        b.setPaymentStatus(PaymentStatus.PAID);
                        b.setPaymentId(i.getArgument(3));
                        b.setPaidAt(now);
                        return Optional.of(b);
                    }
                });
        when(bookingAtomic.findExpiredPendingIds(any(Instant.class), anyInt())).thenAnswer(i -> {
            Instant now = i.getArgument(0);
            return bookings.values().stream()
                    .filter(b -> b.getStatus() == BookingStatus.PENDING
                            && !b.getHoldExpiresAt().isAfter(now)
                            && !b.isInventoryReleased())
                    .map(Booking::getId)
                    .toList();
        });
        when(bookingAtomic.claimExpiredBooking(anyString(), any(Instant.class))).thenAnswer(i -> {
            synchronized (bookings) {
                Booking b = bookings.get(i.<String>getArgument(0));
                Instant now = i.getArgument(1);
                if (b == null || b.getStatus() != BookingStatus.PENDING
                        || b.getHoldExpiresAt().isAfter(now)
                        || b.isInventoryReleased()) {
                    return Optional.empty();
                }
                b.setStatus(BookingStatus.EXPIRED);
                b.setPaymentStatus(PaymentStatus.FAILED);
                b.setExpiredAt(now);
                b.setInventoryReleased(true);
                return Optional.of(b);
            }
        });
        when(bookingAtomic.findAdmin(any())).thenAnswer(i -> List.copyOf(bookings.values()));
        when(bookingAtomic.countAdmin(any())).thenAnswer(i -> (long) bookings.size());
    }

    @Test
    void flightBookingCalculatesCorrectTotalAndIgnoresBrowserPriceAndUserId() throws Exception {
        // 2 Economy seats @ 5000 = 10000 base + 12% GST (1200) = 11200.00
        String body = """
                {
                  "flightId": "f1",
                  "cabinType": "ECONOMY",
                  "seatCount": 2,
                  "userId": "hacker-id",
                  "totalAmount": 1.00,
                  "priceBreakdown": {"totalAmount": 1.00},
                  "travellers": [
                    {"firstName": "Asha", "lastName": "Patel", "age": 26},
                    {"firstName": "Rohan", "lastName": "Verma", "age": 28}
                  ]
                }
                """;

        mockMvc.perform(post("/bookings/flights")
                        .header("Authorization", token("user-a", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("user-a"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"))
                .andExpect(jsonPath("$.priceBreakdown.baseAmount").value(10000.00))
                .andExpect(jsonPath("$.priceBreakdown.taxesAndFees").value(1200.00))
                .andExpect(jsonPath("$.totalAmount").value(11200.00))
                .andExpect(jsonPath("$.reference").isNotEmpty());

        assertThat(flights.get("f1").getCabins().get(0).getAvailableSeats()).isEqualTo(8);
    }

    @Test
    void flightBookingRejectsMismatchedTravellerCount() throws Exception {
        String body = """
                {
                  "flightId": "f1",
                  "cabinType": "ECONOMY",
                  "seatCount": 2,
                  "travellers": [{"firstName": "Asha", "age": 26}]
                }
                """;

        mockMvc.perform(post("/bookings/flights")
                        .header("Authorization", token("user-a", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Number of travellers must match the number of seats"));
    }

    @Test
    void hotelBookingCalculatesTotalAcrossNightsAndChecksCapacity() throws Exception {
        LocalDate checkIn = LocalDate.now(INDIA).plusDays(5);
        LocalDate checkOut = checkIn.plusDays(3);

        // 1 Deluxe room * 3 nights * 3000 = 9000 + 12% GST (1080) = 10080.00
        String valid = """
                {
                  "hotelId": "h1",
                  "roomTypeName": "deluxe",
                  "checkIn": "%s",
                  "checkOut": "%s",
                  "roomCount": 1,
                  "totalAmount": 5.00,
                  "travellers": [
                    {"firstName": "Asha", "age": 26},
                    {"firstName": "Rohan", "age": 28}
                  ]
                }
                """.formatted(checkIn, checkOut);

        mockMvc.perform(post("/bookings/hotels")
                        .header("Authorization", token("user-a", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valid))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priceBreakdown.nights").value(3))
                .andExpect(jsonPath("$.priceBreakdown.baseAmount").value(9000.00))
                .andExpect(jsonPath("$.priceBreakdown.taxesAndFees").value(1080.00))
                .andExpect(jsonPath("$.totalAmount").value(10080.00));

        // 3 guests cannot fit in 1 Deluxe room (capacity 2)
        String tooManyGuests = valid.replace(
                "{\"firstName\": \"Rohan\", \"age\": 28}",
                "{\"firstName\": \"Rohan\", \"age\": 28}, {\"firstName\": \"Meera\", \"age\": 25}"
        );
        mockMvc.perform(post("/bookings/hotels")
                        .header("Authorization", token("user-a", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooManyGuests))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selected rooms fit at most 2 guests"));
    }

    @Test
    void twoPeopleBookingLastSeatAtOnceOnlyOneSucceeds() throws Exception {
        // Business cabin starts with exactly 1 available seat.
        String body = """
                {
                  "flightId": "f1",
                  "cabinType": "BUSINESS",
                  "seatCount": 1,
                  "travellers": [{"firstName": "Traveller", "age": 30}]
                }
                """;

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger created = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (String userId : List.of("user-1", "user-2")) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    go.await();
                    int code = mockMvc.perform(post("/bookings/flights")
                                    .header("Authorization", token(userId, "USER"))
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(body))
                            .andReturn().getResponse().getStatus();
                    if (code == 201) {
                        created.incrementAndGet();
                    } else if (code == 409) {
                        conflicts.incrementAndGet();
                    }
                    return null;
                }));
            }
            ready.await();
            go.countDown();
            for (Future<?> f : futures) {
                f.get();
            }
        } finally {
            pool.shutdown();
        }

        assertThat(created.get()).isEqualTo(1);
        assertThat(conflicts.get()).isEqualTo(1);
        assertThat(flights.get("f1").getCabins().get(1).getAvailableSeats()).isEqualTo(0);
    }

    @Test
    void hotelFullOnOneMiddleNightFailsAndReleasesAlreadyTakenNights() throws Exception {
        LocalDate checkIn = LocalDate.now(INDIA).plusDays(10);
        LocalDate middleNight = checkIn.plusDays(1);
        LocalDate checkOut = checkIn.plusDays(3);

        // Deluxe has 2 rooms total; mark the middle night as already full.
        roomNightCounts.put("h1|deluxe|" + middleNight, 2);

        String body = """
                {
                  "hotelId": "h1",
                  "roomTypeName": "Deluxe",
                  "checkIn": "%s",
                  "checkOut": "%s",
                  "roomCount": 1,
                  "travellers": [{"firstName": "Asha", "age": 26}]
                }
                """.formatted(checkIn, checkOut);

        mockMvc.perform(post("/bookings/hotels")
                        .header("Authorization", token("user-a", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Not enough rooms available for the selected dates"));

        // First night must have been released back to 0!
        assertThat(roomNightCounts.getOrDefault("h1|deluxe|" + checkIn, 0)).isEqualTo(0);
        // Middle night stays untouched at 2!
        assertThat(roomNightCounts.get("h1|deluxe|" + middleNight)).isEqualTo(2);
    }

    @Test
    void expiredHoldIsReleasedOnlyOnceEvenIfJobRunsTwice() throws Exception {
        String bookingId = createEconomyFlightBooking("user-a");
        assertThat(flights.get("f1").getCabins().get(0).getAvailableSeats()).isEqualTo(9);

        // Fast-forward past expiry time.
        Instant pastExpiry = bookings.get(bookingId).getHoldExpiresAt().plusSeconds(1);

        int firstRun = bookingServices.expireOverdueBookings(pastExpiry);
        int secondRun = bookingServices.expireOverdueBookings(pastExpiry);

        assertThat(firstRun).isEqualTo(1);
        assertThat(secondRun).isEqualTo(0);
        assertThat(bookings.get(bookingId).getStatus()).isEqualTo(BookingStatus.EXPIRED);
        assertThat(bookings.get(bookingId).isInventoryReleased()).isTrue();
        // Seat returned exactly once (back to 10, never 11).
        assertThat(flights.get("f1").getCabins().get(0).getAvailableSeats()).isEqualTo(10);
    }

    @Test
    void emptyTravellerEntryReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/bookings/flights")
                        .header("Authorization", token("user-a", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightId\":\"f1\",\"cabinType\":\"ECONOMY\",\"seatCount\":1,\"travellers\":[null]}"))
                .andExpect(status().isBadRequest());
        assertThat(bookings).isEmpty();
    }

    @Test
    void payClickedTwiceAtOnceKeepsTheFirstOrder() throws Exception {
        String id = createEconomyFlightBooking("user-a");
        // Another click saved its order first, so this one is refused by the database.
        when(bookingAtomic.savePaymentOrder(anyString(), anyString(), any(PaymentMode.class), anyString()))
                .thenAnswer(i -> {
                    bookings.get(id).setPaymentMode(PaymentMode.DEMO);
                    bookings.get(id).setPaymentOrderId("demo_order_first");
                    return Optional.empty();
                });

        mockMvc.perform(post("/bookings/" + id + "/payments/start")
                        .header("Authorization", token("user-a", "USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value("demo_order_first"));
    }

    @Test
    void anotherUsersBookingReturns404() throws Exception {
        String bookingId = createEconomyFlightBooking("user-a");

        mockMvc.perform(get("/bookings/" + bookingId)
                        .header("Authorization", token("user-b", "USER")))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/bookings/" + bookingId + "/payments/start")
                        .header("Authorization", token("user-b", "USER")))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/bookings/" + bookingId + "/payments/confirm")
                        .header("Authorization", token("user-b", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"demoPayment\":true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void demoPaymentConfirmsBookingAndConfirmingTwiceIsIdempotent() throws Exception {
        String bookingId = createEconomyFlightBooking("user-a");

        mockMvc.perform(post("/bookings/" + bookingId + "/payments/start")
                        .header("Authorization", token("user-a", "USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("DEMO"))
                .andExpect(jsonPath("$.label").value("Demo payment"))
                .andExpect(jsonPath("$.orderId").isNotEmpty());

        MvcResult firstConfirm = mockMvc.perform(post("/bookings/" + bookingId + "/payments/confirm")
                        .header("Authorization", token("user-a", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"demoPayment\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentStatus").value("PAID"))
                .andReturn();
        String firstPaymentId = objectMapper.readTree(firstConfirm.getResponse().getContentAsString())
                .get("paymentId").asString();

        MvcResult secondConfirm = mockMvc.perform(post("/bookings/" + bookingId + "/payments/confirm")
                        .header("Authorization", token("user-a", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"demoPayment\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andReturn();
        String secondPaymentId = objectMapper.readTree(secondConfirm.getResponse().getContentAsString())
                .get("paymentId").asString();

        assertThat(secondPaymentId).isEqualTo(firstPaymentId);
        assertThat(bookings).hasSize(1);
    }

    @Test
    void adminBookingsRequiresAdminRole() throws Exception {
        createEconomyFlightBooking("user-a");

        mockMvc.perform(get("/admin/bookings"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/admin/bookings").header("Authorization", token("user-a", "USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/bookings").header("Authorization", token("admin-1", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].userId").value("user-a"))
                .andExpect(jsonPath("$.totalItems").value(1));
    }

    @Test
    void hotelSearchWithDatesHidesFullRooms() throws Exception {
        LocalDate checkIn = LocalDate.now(INDIA).plusDays(7);
        LocalDate checkOut = checkIn.plusDays(2);
        when(hotelSearch.findAllMatching(any())).thenReturn(List.of(hotels.get("h1")));
        // Deluxe (2 total) is full on night 1; Family Suite (1 total) is still open.
        when(roomInventory.findMaxBookedRooms(any(), any())).thenReturn(Map.of("h1|deluxe", 2));

        mockMvc.perform(get("/hotels")
                        .param("city", "Goa")
                        .param("checkIn", checkIn.toString())
                        .param("checkOut", checkOut.toString())
                        .param("guests", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].roomTypes.length()").value(1))
                .andExpect(jsonPath("$.items[0].roomTypes[0].name").value("Family Suite"))
                // Not 3000, because the cheaper room is sold out
                .andExpect(jsonPath("$.items[0].lowestPrice").value(6000.00));
    }

    private String createEconomyFlightBooking(String userId) throws Exception {
        String body = """
                {
                  "flightId": "f1",
                  "cabinType": "ECONOMY",
                  "seatCount": 1,
                  "travellers": [{"firstName": "Asha", "age": 26}]
                }
                """;
        MvcResult result = mockMvc.perform(post("/bookings/flights")
                        .header("Authorization", token(userId, "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asString();
    }

    private String token(String userId, String role) {
        return "Bearer " + jwtService.generateToken(new Users(userId, "Test", "User", "t@example.com", "x", role, null));
    }
}
