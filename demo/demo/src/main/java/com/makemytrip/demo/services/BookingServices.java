package com.makemytrip.demo.services;

import com.makemytrip.demo.dto.AdminBookingSearchRequest;
import com.makemytrip.demo.dto.BookingResponse;
import com.makemytrip.demo.dto.ConfirmPaymentRequest;
import com.makemytrip.demo.dto.FlightBookingRequest;
import com.makemytrip.demo.dto.HotelBookingRequest;
import com.makemytrip.demo.dto.PageResponse;
import com.makemytrip.demo.dto.PaymentStartResponse;
import com.makemytrip.demo.dto.TravellerRequest;
import com.makemytrip.demo.models.Booking;
import com.makemytrip.demo.models.BookingStatus;
import com.makemytrip.demo.models.BookingType;
import com.makemytrip.demo.models.Cabin;
import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.FlightStatus;
import com.makemytrip.demo.models.Hotel;
import com.makemytrip.demo.models.PaymentMode;
import com.makemytrip.demo.models.PaymentStatus;
import com.makemytrip.demo.models.PriceBreakdown;
import com.makemytrip.demo.models.RoomType;
import com.makemytrip.demo.models.Traveller;
import com.makemytrip.demo.repositaries.BookingAtomicRepositary;
import com.makemytrip.demo.repositaries.BookingRepositary;
import com.makemytrip.demo.repositaries.FlightInventoryRepositary;
import com.makemytrip.demo.repositaries.FlightRepositary;
import com.makemytrip.demo.repositaries.FlightSearchRepositary;
import com.makemytrip.demo.repositaries.HotelRepositary;
import com.makemytrip.demo.repositaries.RoomInventoryRepositary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class BookingServices {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.12");
    private static final DateTimeFormatter REF_DATE = DateTimeFormatter.BASIC_ISO_DATE;
    private static final int EXPIRY_BATCH_SIZE = 50;

    private final BookingRepositary bookingRepositary;
    private final BookingAtomicRepositary bookingAtomic;
    private final FlightRepositary flightRepositary;
    private final FlightInventoryRepositary flightInventory;
    private final HotelRepositary hotelRepositary;
    private final RoomInventoryRepositary roomInventory;
    private final PaymentService paymentService;
    private final long holdMinutes;

    public BookingServices(
            BookingRepositary bookingRepositary,
            BookingAtomicRepositary bookingAtomic,
            FlightRepositary flightRepositary,
            FlightInventoryRepositary flightInventory,
            HotelRepositary hotelRepositary,
            RoomInventoryRepositary roomInventory,
            PaymentService paymentService,
            @Value("${app.booking.hold-minutes:10}") long holdMinutes
    ) {
        this.bookingRepositary = bookingRepositary;
        this.bookingAtomic = bookingAtomic;
        this.flightRepositary = flightRepositary;
        this.flightInventory = flightInventory;
        this.hotelRepositary = hotelRepositary;
        this.roomInventory = roomInventory;
        this.paymentService = paymentService;
        this.holdMinutes = holdMinutes;
    }

    public BookingResponse createFlightBooking(String userId, FlightBookingRequest request) {
        if (request.travellers().size() != request.seatCount()) {
            throw badRequest("Number of travellers must match the number of seats");
        }

        Instant now = Instant.now();
        Flight flight = flightRepositary.findById(request.flightId())
                .filter(Flight::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Flight not found"));

        if (flight.getStatus() != FlightStatus.SCHEDULED && flight.getStatus() != FlightStatus.DELAYED) {
            throw conflict("This flight is not open for booking");
        }
        if (!flight.getDepartureTime().isAfter(now)) {
            throw conflict("This flight has already departed");
        }

        Cabin cabin = flight.getCabins().stream()
                .filter(c -> c.getType() == request.cabinType())
                .findFirst()
                .orElseThrow(() -> badRequest("This flight does not offer " + request.cabinType()));

        boolean reserved = flightInventory.tryReserveSeats(flight.getId(), request.cabinType(), request.seatCount());
        if (!reserved) {
            throw conflict("Not enough seats left in " + request.cabinType());
        }

        try {
            PriceBreakdown breakdown = calculatePrice(cabin.getPrice(), request.seatCount(), 1);
            Booking booking = new Booking();
            booking.setReference(newReference(now));
            booking.setUserId(userId);
            booking.setType(BookingType.FLIGHT);
            booking.setFlightId(flight.getId());
            booking.setFlightNumber(flight.getFlightNumber());
            booking.setAirline(flight.getAirline());
            booking.setFromCode(flight.getFromCode());
            booking.setToCode(flight.getToCode());
            booking.setDepartureTime(flight.getDepartureTime());
            booking.setArrivalTime(flight.getArrivalTime());
            booking.setCabinType(request.cabinType());
            booking.setSeatCount(request.seatCount());
            booking.setTravellers(toTravellers(request.travellers()));
            booking.setPriceBreakdown(breakdown);
            booking.setTotalAmount(breakdown.getTotalAmount());
            booking.setStatus(BookingStatus.PENDING);
            booking.setPaymentStatus(PaymentStatus.PENDING);
            booking.setCreatedAt(now);
            booking.setHoldExpiresAt(now.plus(holdMinutes, ChronoUnit.MINUTES));
            booking.setInventoryReleased(false);
            return BookingResponse.from(bookingRepositary.save(booking));
        } catch (RuntimeException ex) {
            flightInventory.releaseSeats(flight.getId(), request.cabinType(), request.seatCount());
            throw ex;
        }
    }

    public BookingResponse createHotelBooking(String userId, HotelBookingRequest request) {
        HotelServices.checkDates(request.checkIn(), request.checkOut());

        Hotel hotel = hotelRepositary.findById(request.hotelId())
                .filter(Hotel::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));

        String requestedRoomKey = HotelServices.roomKey(request.roomTypeName());
        RoomType room = hotel.getRoomTypes().stream()
                .filter(r -> HotelServices.roomKey(r.getName()).equals(requestedRoomKey))
                .findFirst()
                .orElseThrow(() -> badRequest("This hotel does not offer room type " + request.roomTypeName()));

        int maxGuests = request.roomCount() * room.getCapacity();
        if (request.travellers().size() > maxGuests) {
            throw badRequest("Selected rooms fit at most " + maxGuests + " guests");
        }

        List<String> nights = HotelServices.stayNights(request.checkIn(), request.checkOut());
        boolean reserved = roomInventory.tryReserveRoomNights(
                hotel.getId(), requestedRoomKey, nights, request.roomCount(), room.getTotalRooms());
        if (!reserved) {
            throw conflict("Not enough rooms available for the selected dates");
        }

        Instant now = Instant.now();
        try {
            PriceBreakdown breakdown = calculatePrice(room.getPricePerNight(), request.roomCount(), nights.size());
            Booking booking = new Booking();
            booking.setReference(newReference(now));
            booking.setUserId(userId);
            booking.setType(BookingType.HOTEL);
            booking.setHotelId(hotel.getId());
            booking.setHotelName(hotel.getName());
            booking.setCity(hotel.getCity());
            booking.setRoomTypeName(room.getName());
            booking.setRoomKey(requestedRoomKey);
            booking.setRoomCount(request.roomCount());
            booking.setCheckIn(request.checkIn().toString());
            booking.setCheckOut(request.checkOut().toString());
            booking.setGuestCount(request.travellers().size());
            booking.setTravellers(toTravellers(request.travellers()));
            booking.setPriceBreakdown(breakdown);
            booking.setTotalAmount(breakdown.getTotalAmount());
            booking.setStatus(BookingStatus.PENDING);
            booking.setPaymentStatus(PaymentStatus.PENDING);
            booking.setCreatedAt(now);
            booking.setHoldExpiresAt(now.plus(holdMinutes, ChronoUnit.MINUTES));
            booking.setInventoryReleased(false);
            return BookingResponse.from(bookingRepositary.save(booking));
        } catch (RuntimeException ex) {
            roomInventory.releaseRoomNights(hotel.getId(), requestedRoomKey, nights, request.roomCount());
            throw ex;
        }
    }

    public PageResponse<BookingResponse> listMine(String userId, int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw badRequest("Page must be 0 or more and size must be from 1 to 50");
        }
        Page<Booking> result = bookingRepositary.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
        List<BookingResponse> items = result.getContent().stream().map(BookingResponse::from).toList();
        return PageResponse.of(items, page, size, result.getTotalElements());
    }

    public BookingResponse getMine(String userId, String bookingId) {
        return BookingResponse.from(findOwnedBookingOrThrow(userId, bookingId));
    }

    public PaymentStartResponse startPayment(String userId, String bookingId) {
        Booking booking = findOwnedBookingOrThrow(userId, bookingId);
        Instant now = Instant.now();

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw conflict("This booking is already paid and confirmed");
        }
        if (booking.getStatus() != BookingStatus.PENDING || !booking.getHoldExpiresAt().isAfter(now)) {
            expireOne(booking.getId(), now);
            throw conflict("Your booking hold has expired. Please create a new booking.");
        }

        PaymentMode mode = paymentService.getMode();
        String orderId = booking.getPaymentOrderId();
        if (orderId == null || booking.getPaymentMode() != mode) {
            orderId = paymentService.createOrderId(booking);
            orderId = bookingAtomic.savePaymentOrder(booking.getId(), userId, mode, orderId)
                    .map(Booking::getPaymentOrderId)
                    .orElseGet(() -> existingOrderId(userId, bookingId, mode));
        }

        return new PaymentStartResponse(
                booking.getId(),
                booking.getReference(),
                mode,
                paymentService.getLabel(),
                orderId,
                paymentService.getPublicKeyId(),
                paymentService.toPaise(booking.getTotalAmount()),
                booking.getTotalAmount(),
                "INR",
                booking.getHoldExpiresAt()
        );
    }

    // Pay was clicked twice at the same moment: use the order that was saved first.
    private String existingOrderId(String userId, String bookingId, PaymentMode mode) {
        Booking latest = findOwnedBookingOrThrow(userId, bookingId);
        if (latest.getStatus() == BookingStatus.PENDING && latest.getPaymentMode() == mode
                && latest.getPaymentOrderId() != null) {
            return latest.getPaymentOrderId();
        }
        throw conflict("This booking can no longer be paid");
    }

    public BookingResponse confirmPayment(String userId, String bookingId, ConfirmPaymentRequest request) {
        Booking booking = findOwnedBookingOrThrow(userId, bookingId);

        // Confirming twice returns the already confirmed booking without charging again.
        if (booking.getStatus() == BookingStatus.CONFIRMED && booking.getPaymentStatus() == PaymentStatus.PAID) {
            return BookingResponse.from(booking);
        }

        Instant now = Instant.now();
        if (booking.getStatus() != BookingStatus.PENDING || !booking.getHoldExpiresAt().isAfter(now)) {
            expireOne(booking.getId(), now);
            throw conflict("Your booking hold has expired. Please create a new booking.");
        }
        if (booking.getPaymentOrderId() == null || booking.getPaymentMode() == null) {
            throw badRequest("Start payment before confirming");
        }

        String paymentId;
        if (booking.getPaymentMode() == PaymentMode.RAZORPAY_TEST) {
            if (isBlank(request.razorpayOrderId()) || isBlank(request.razorpayPaymentId())
                    || isBlank(request.razorpaySignature())) {
                throw badRequest("Razorpay order id, payment id and signature are required");
            }
            if (!booking.getPaymentOrderId().equals(request.razorpayOrderId().trim())) {
                throw badRequest("Payment order does not match this booking");
            }
            if (!paymentService.verifySignature(
                    request.razorpayOrderId().trim(),
                    request.razorpayPaymentId().trim(),
                    request.razorpaySignature())) {
                throw badRequest("Invalid payment signature");
            }
            paymentId = request.razorpayPaymentId().trim();
        } else {
            if (!Boolean.TRUE.equals(request.demoPayment())) {
                throw badRequest("Set demoPayment to true to confirm a Demo payment");
            }
            paymentId = paymentService.newDemoPaymentId();
        }

        return bookingAtomic.confirmBookingAtomically(booking.getId(), userId, now, paymentId)
                .map(BookingResponse::from)
                .orElseGet(() -> {
                    Booking latest = findOwnedBookingOrThrow(userId, bookingId);
                    if (latest.getStatus() == BookingStatus.CONFIRMED
                            && latest.getPaymentStatus() == PaymentStatus.PAID) {
                        return BookingResponse.from(latest);
                    }
                    throw conflict("Your booking hold expired before payment was confirmed. Please create a new booking.");
                });
    }

    public PageResponse<BookingResponse> listAdmin(AdminBookingSearchRequest request) {
        List<BookingResponse> items = bookingAtomic.findAdmin(request).stream().map(BookingResponse::from).toList();
        return PageResponse.of(items, request.page(), request.size(), bookingAtomic.countAdmin(request));
    }

    public int expireOverdueBookings(Instant now) {
        List<String> ids = bookingAtomic.findExpiredPendingIds(now, EXPIRY_BATCH_SIZE);
        int expired = 0;
        for (String id : ids) {
            if (expireOne(id, now)) {
                expired++;
            }
        }
        return expired;
    }

    // Only the caller that atomically flips PENDING -> EXPIRED (inventoryReleased=true) returns seats/rooms.
    public boolean expireOne(String bookingId, Instant now) {
        return bookingAtomic.claimExpiredBooking(bookingId, now).map(claimed -> {
            if (claimed.getType() == BookingType.FLIGHT) {
                flightInventory.releaseSeats(claimed.getFlightId(), claimed.getCabinType(), claimed.getSeatCount());
            } else {
                List<String> nights = HotelServices.stayNights(
                        LocalDate.parse(claimed.getCheckIn()), LocalDate.parse(claimed.getCheckOut()));
                roomInventory.releaseRoomNights(
                        claimed.getHotelId(), claimed.getRoomKey(), nights, claimed.getRoomCount());
            }
            return true;
        }).orElse(false);
    }

    static PriceBreakdown calculatePrice(BigDecimal rawUnitPrice, int quantity, int nights) {
        BigDecimal unitPrice = rawUnitPrice.setScale(2, RoundingMode.HALF_UP);
        BigDecimal baseAmount = unitPrice
                .multiply(BigDecimal.valueOf(quantity))
                .multiply(BigDecimal.valueOf(nights))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxesAndFees = baseAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = baseAmount.add(taxesAndFees).setScale(2, RoundingMode.HALF_UP);
        return new PriceBreakdown(unitPrice, quantity, nights, baseAmount, taxesAndFees, totalAmount, "INR");
    }

    private List<Traveller> toTravellers(List<TravellerRequest> requests) {
        return requests.stream()
                .map(t -> new Traveller(
                        t.firstName().trim(),
                        t.lastName() != null ? t.lastName().trim() : null,
                        t.age()))
                .toList();
    }

    private String newReference(Instant now) {
        String datePart = REF_DATE.format(now.atZone(FlightSearchRepositary.INDIA).toLocalDate());
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "MMT-" + datePart + "-" + randomPart;
    }

    // Returns 404 for both missing bookings and another user's bookings.
    private Booking findOwnedBookingOrThrow(String userId, String bookingId) {
        return bookingRepositary.findByIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
