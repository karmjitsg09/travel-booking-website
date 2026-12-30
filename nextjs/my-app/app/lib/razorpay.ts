import type { PaymentStart } from "./types";

// Only used when the backend has Razorpay TEST keys. The backend checks the signature.
export type RazorpayAnswer = {
  razorpay_order_id: string;
  razorpay_payment_id: string;
  razorpay_signature: string;
};

type Checkout = new (options: object) => { open: () => void };

function loadScript(): Promise<void> {
  return new Promise((resolve, reject) => {
    if ("Razorpay" in window) return resolve();
    const script = document.createElement("script");
    script.src = "https://checkout.razorpay.com/v1/checkout.js";
    script.onload = () => resolve();
    script.onerror = () => reject(new Error("Razorpay did not load"));
    document.body.append(script);
  });
}

// Gives back null when the user closes the payment window without paying.
export async function openRazorpay(payment: PaymentStart, name: string): Promise<RazorpayAnswer | null> {
  await loadScript();
  const Razorpay = (window as unknown as { Razorpay: Checkout }).Razorpay;
  return new Promise((resolve) => {
    new Razorpay({
      key: payment.keyId,
      order_id: payment.orderId,
      amount: payment.amountInPaise,
      currency: payment.currency,
      name,
      handler: resolve,
      modal: { ondismiss: () => resolve(null) },
    }).open();
  });
}
