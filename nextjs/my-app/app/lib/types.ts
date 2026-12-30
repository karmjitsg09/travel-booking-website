// These match the JSON sent by the Spring Boot backend (its dto folder).
export type CabinType = "ECONOMY" | "PREMIUM_ECONOMY" | "BUSINESS";
export type FlightStatus = "SCHEDULED" | "DELAYED" | "BOARDING" | "DEPARTED" | "LANDED" | "CANCELLED";
export type BookingStatus = "PENDING" | "CONFIRMED" | "CANCELLED" | "EXPIRED" | "COMPLETED";
export type PaymentMode = "RAZORPAY_TEST" | "DEMO";

export type Page<T> = { items: T[]; page: number; size: number; totalItems: number; totalPages: number };

export type User = {
  id: string;
  firstname: string;
  lastname: string | null;
  email: string;
  role: string;
  phoneNumber: string | null;
};

export type LoginResult = { token: string; expiresInSeconds: number; user: User };

export type Cabin = { type: CabinType; price: number; totalSeats: number; availableSeats: number };

export type Flight = {
  id: string;
  flightNumber: string;
  airline: string;
  fromCode: string;
  fromCity: string;
  toCode: string;
  toCity: string;
  departureTime: string;
  arrivalTime: string;
  durationMinutes: number;
  basePrice: number;
  totalSeats: number;
  availableSeats: number;
  cabins: Cabin[];
  status: FlightStatus;
  active: boolean;
};

export type RoomType = {
  name: string;
  pricePerNight: number;
  capacity: number;
  totalRooms: number;
  images: string[] | null;
};

export type Hotel = {
  id: string;
  name: string;
  city: string;
  address: string;
  description: string | null;
  starRating: number;
  amenities: string[];
  images: string[];
  lowestPrice: number;
  roomTypes: RoomType[];
  active: boolean;
};

export type Traveller = { firstName: string; lastName: string | null; age: number };

export type PriceBreakdown = {
  unitPrice: number;
  quantity: number;
  nights: number;
  baseAmount: number;
  taxesAndFees: number;
  totalAmount: number;
  currency: string;
};

export type Booking = {
  id: string;
  reference: string;
  userId: string;
  type: "FLIGHT" | "HOTEL";
  flightNumber: string | null;
  airline: string | null;
  fromCode: string | null;
  toCode: string | null;
  departureTime: string | null;
  arrivalTime: string | null;
  cabinType: CabinType | null;
  seatCount: number;
  hotelId: string | null;
  hotelName: string | null;
  city: string | null;
  roomTypeName: string | null;
  roomCount: number;
  checkIn: string | null;
  checkOut: string | null;
  guestCount: number;
  travellers: Traveller[];
  priceBreakdown: PriceBreakdown;
  totalAmount: number;
  status: BookingStatus;
  paymentStatus: "PENDING" | "PAID" | "FAILED" | "REFUNDED";
  paymentMode: PaymentMode | null;
  paymentId: string | null;
  paidAt: string | null;
  createdAt: string;
  holdExpiresAt: string;
};

export type PaymentStart = {
  mode: PaymentMode;
  label: string;
  orderId: string;
  keyId: string | null;
  amountInPaise: number;
  amount: number;
  currency: string;
};
