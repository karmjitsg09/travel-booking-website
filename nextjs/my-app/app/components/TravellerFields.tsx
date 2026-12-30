import type { ApiError } from "../lib/api";
import { Field } from "./Field";

// Input names match the backend's error names, so each error shows under the right box.
export default function TravellerFields({ count, error }: { count: number; error: ApiError | null }) {
  return Array.from({ length: count }, (_, i) => (
    <fieldset key={i} className="card grid gap-4 p-5 sm:grid-cols-[1fr_1fr_6rem]">
      <legend className="px-1 font-bold">Traveller {i + 1}</legend>
      <Field label="First name" name={`travellers[${i}].firstName`} maxLength={50} error={error} />
      <Field label="Last name (optional)" name={`travellers[${i}].lastName`} maxLength={50} error={error} />
      <Field label="Age" name={`travellers[${i}].age`} type="number" min={0} max={120} error={error} />
    </fieldset>
  ));
}

export function readTravellers(form: FormData, count: number) {
  return Array.from({ length: count }, (_, i) => {
    const age = form.get(`travellers[${i}].age`);
    return {
      firstName: form.get(`travellers[${i}].firstName`),
      lastName: form.get(`travellers[${i}].lastName`),
      age: age ? Number(age) : null,
    };
  });
}
