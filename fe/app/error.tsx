'use client';

export default function ErrorPage() {
  return (
    <div className="card" role="alert">
      <h1>Something went wrong</h1>
      <p>The movie service did not answer. Check that the backend is running.</p>
      <button onClick={() => location.reload()}>Try again</button>
    </div>
  );
}
