import FlightForm from "../FlightForm";

export default function NewFlightPage() {
  return (
    <div className="max-w-3xl">
      <h1 className="text-3xl font-bold">Add a flight</h1>
      <FlightForm />
    </div>
  );
}
