import Link from 'next/link';

export default function NotFound() {
  return (
    <p className="card">
      This movie does not exist. <Link href="/">Back to the list</Link>
    </p>
  );
}
