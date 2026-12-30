import { Field } from "./Field";

type Props = { min: string; max: string; onApply: (changes: Record<string, string>) => void };

export default function PriceFilter({ min, max, onApply }: Props) {
  function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    onApply({ minPrice: String(form.get("minPrice")), maxPrice: String(form.get("maxPrice")) });
  }

  return (
    <form key={`${min}-${max}`} onSubmit={submit} className="grid grid-cols-2 gap-3">
      <Field label="Min price (₹)" name="minPrice" type="number" min={0} defaultValue={min} />
      <Field label="Max price (₹)" name="maxPrice" type="number" min={0} defaultValue={max} />
      <button className="btn btn-plain col-span-2">Apply price</button>
    </form>
  );
}
