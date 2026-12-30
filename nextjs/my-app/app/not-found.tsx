import Link from "next/link";
import { Empty } from "./components/Messages";

export default function NotFound() {
  return (
    <div className="page">
      <Empty title="We can’t find that page">
        <Link href="/" className="link">Go to the home page</Link>
      </Empty>
    </div>
  );
}
