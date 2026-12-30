"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { BookingSummary, PriceTable } from "../../components/BookingParts";
import { Empty, ErrorBox, FormError, Loading } from "../../components/Messages";
import { api, ApiError, toApiError } from "../../lib/api";
import { rupees, shownStatus } from "../../lib/format";
import { useApi, useNow } from "../../lib/hooks";
import { openRazorpay } from "../../lib/razorpay";
import { SITE_NAME } from "../../lib/site";
import type { Booking, PaymentStart } from "../../lib/types";

export default function PayBooking({ id }: { id: string }) {
  const path = `/bookings/${encodeURIComponent(id)}`;
  const router = useRouter();
  const now = useNow();
  const { data: booking, error: loadError, reload } = useApi<Booking>(path);
  const [payment, setPayment] = useState<PaymentStart | null>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);

  // Step 1: the backend prepares the payment and says which kind it is.
  async function start() {
    setBusy(true);
    setError(null);
    try {
      setPayment(await api<PaymentStart>(`${path}/payments/start`, "POST"));
    } catch (e) {
      setError(toApiError(e));
      reload();
    }
    setBusy(false);
  }

  // Step 2: pay, then the backend confirms the booking.
  async function pay() {
    if (!payment) return;
    setBusy(true);
    setError(null);
    try {
      let proof: object = { demoPayment: true };
      if (payment.mode === "RAZORPAY_TEST") {
        const answer = await openRazorpay(payment, SITE_NAME);
        if (!answer) {
          setBusy(false);
          return;
        }
        proof = {
          razorpayOrderId: answer.razorpay_order_id,
          razorpayPaymentId: answer.razorpay_payment_id,
          razorpaySignature: answer.razorpay_signature,
        };
      }
      await api<Booking>(`${path}/payments/confirm`, "POST", proof);
      router.replace(`/bookings/${id}`);
    } catch (e) {
      setError(toApiError(e));
      setBusy(false);
    }
  }

  if (loadError) return <div className="page"><ErrorBox error={loadError} onRetry={reload} /></div>;
  if (!booking || !now) return <div className="page"><Loading text="Loading your booking…" /></div>;

  const status = shownStatus(booking, now);
  if (status !== "PENDING") {
    const again = booking.type === "FLIGHT" ? "/flights" : "/hotels";
    return (
      <div className="page max-w-2xl">
        {status === "EXPIRED" ? (
          <Empty title="Your 10 minutes ran out">
            <p>We released the {booking.type === "FLIGHT" ? "seats" : "rooms"}. Nothing was charged.</p>
            <Link href={again} className="btn mt-4">Search again</Link>
          </Empty>
        ) : (
          <Empty title="Nothing to pay">
            <Link href={`/bookings/${id}`} className="link">See this booking</Link>
          </Empty>
        )}
      </div>
    );
  }

  const left = Math.max(0, Math.floor(Date.parse(booking.holdExpiresAt) / 1000) - now);
  const clock = `${Math.floor(left / 60)}:${String(left % 60).padStart(2, "0")}`;

  return (
    <div className="page max-w-2xl">
      <h1 className="text-3xl font-bold">Check and pay</h1>
      <p role="timer" className="mt-4 rounded-xl bg-marigold-soft p-4">
        Held for you for <strong className="text-lg tabular-nums">{clock}</strong>
      </p>
      <div className="card mt-5">
        <div className="p-5">
          <BookingSummary booking={booking} />
          <p className="mt-2 text-sm text-muted">Booking reference {booking.reference}</p>
        </div>
        <div className="stub p-5">
          <PriceTable booking={booking} />
        </div>
      </div>

      <div className="mt-5 grid gap-4">
        <FormError error={error} />
        {!payment && (
          <button type="button" className="btn btn-accent" onClick={start} disabled={busy}>
            {busy ? "Preparing payment…" : "Continue to payment"}
          </button>
        )}
        {payment && (
          <section aria-label="Payment" className="card grid gap-3 border-2 border-marigold p-5">
            <h2 className="text-xl font-bold">{payment.label}</h2>
            <p>
              {payment.mode === "DEMO"
                ? "This is a demo. No card is needed and no money is taken."
                : "Test mode. Use a Razorpay test card. No real money is taken."}
            </p>
            <button type="button" className="btn btn-accent" onClick={pay} disabled={busy}>
              {busy ? "Confirming…" : `${payment.mode === "DEMO" ? "Demo pay" : "Test pay"} ${rupees(payment.amount)}`}
            </button>
          </section>
        )}
      </div>
    </div>
  );
}
