import type { Metadata } from 'next';
import Link from 'next/link';
import type { ReactNode } from 'react';
import './globals.css';

export const metadata: Metadata = { title: 'Movies', description: 'Movie catalogue' };

export default function Layout({ children }: { children: ReactNode }) {
  return (
    <html lang="en">
      <body>
        <header>
          <Link href="/" className="brand">
            Movies
          </Link>
          <nav>
            <Link href="/random">Surprise me</Link>
            <Link href="/movies/new" className="button">
              Add movie
            </Link>
          </nav>
        </header>
        <main>{children}</main>
      </body>
    </html>
  );
}
