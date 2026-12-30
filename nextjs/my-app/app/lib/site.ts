// Change the site name here and it changes on every page.
export const SITE_NAME = "Karmjit Travels";

// The backend address. Set NEXT_PUBLIC_API_URL when the site goes online.
export const API_URL = (process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080").replace(/\/+$/, "");

// Choices in the search forms. Add a line here when an admin adds flights from a new airport.
export const AIRPORTS = [
  { code: "BLR", city: "Bengaluru" },
  { code: "MAA", city: "Chennai" },
  { code: "DEL", city: "Delhi" },
  { code: "GOI", city: "Goa" },
  { code: "HYD", city: "Hyderabad" },
  { code: "CCU", city: "Kolkata" },
  { code: "BOM", city: "Mumbai" },
];

export const HOTEL_CITIES = ["Bengaluru", "Chennai", "Delhi", "Goa", "Hyderabad", "Kolkata", "Manali", "Mumbai"];
