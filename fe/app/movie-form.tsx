'use client';

import Link from 'next/link';
import { useActionState } from 'react';
import type { Movie } from '../lib/movie.ts';
import { saveMovie } from './actions.ts';

const FIELDS = [
  { name: 'name', label: 'Title', required: true, maxLength: 255 },
  { name: 'author', label: 'Author', required: true, maxLength: 255 },
  { name: 'regisseur', label: 'Director', required: true, maxLength: 255 },
  { name: 'releaseYear', label: 'Release year', type: 'number', min: 1888, max: 2100 },
  { name: 'genre', label: 'Genre', maxLength: 255 },
  { name: 'rating', label: 'Rating (0 to 10)', type: 'number', min: 0, max: 10, step: 'any' },
] as const;

export function MovieForm({ movie }: { movie?: Movie }) {
  const initial = Object.fromEntries(FIELDS.map(({ name }) => [name, String(movie?.[name] ?? '')]));
  const [state, action, pending] = useActionState(saveMovie.bind(null, movie ? String(movie.id) : null), {
    errors: [],
    values: initial,
  });

  return (
    <form action={action} className="card fields">
      {state.errors.length > 0 && (
        <ul className="errors" role="alert">
          {state.errors.map((error) => (
            <li key={error}>{error}</li>
          ))}
        </ul>
      )}
      {FIELDS.map(({ name, label, ...input }) => (
        <label key={name}>
          {label}
          <input name={name} defaultValue={state.values[name]} {...input} />
        </label>
      ))}
      <div className="actions">
        <button disabled={pending}>{pending ? 'Saving...' : 'Save'}</button>
        <Link href="/">Cancel</Link>
      </div>
    </form>
  );
}
