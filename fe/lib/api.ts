import type { Movie, MovieInput, MoviePage, Query } from './movie.ts';
import { searchString } from './movie.ts';

export class ApiError extends Error {
  status: number;
  errors: string[];

  constructor(status: number, errors: string[]) {
    super(errors.join('; '));
    this.status = status;
    this.errors = errors;
  }
}

/** Server-side only: the browser never talks to the backend directly. */
async function request(path: string, init: RequestInit = {}): Promise<Response> {
  const base = process.env.BACKEND_URL ?? 'http://localhost:8080';
  const response = await fetch(base + path, {
    ...init,
    cache: 'no-store',
    signal: AbortSignal.timeout(10_000),
    headers: init.body ? { 'Content-Type': 'application/json' } : undefined,
  });
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    const errors = Array.isArray(body?.errors) ? body.errors.map(String) : [body?.exception ?? body?.detail ?? `Backend answered ${response.status}`];
    throw new ApiError(response.status, errors);
  }
  return response;
}

async function orNull(pending: Promise<Response>): Promise<Movie | null> {
  try {
    return await (await pending).json();
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) return null;
    throw error;
  }
}

export async function searchMovies(query: Query): Promise<MoviePage> {
  const page = query.page ? String(Number(query.page) - 1) : '0'; // URL is 1-based
  return (await request(`/movie/search?${searchString({ ...query, page })}`)).json();
}

export const findMovie = (id: string) => orNull(request(`/id/${encodeURIComponent(id)}`));

export const randomMovie = () => orNull(request('/movie/random'));

export async function createMovie(movie: MovieInput): Promise<void> {
  await request('/movie', { method: 'POST', body: JSON.stringify(movie) });
}

export async function updateMovie(id: string, movie: MovieInput): Promise<void> {
  await request(`/movie/${encodeURIComponent(id)}`, { method: 'PUT', body: JSON.stringify(movie) });
}

export async function deleteMovie(id: string): Promise<void> {
  await request(`/movie/${encodeURIComponent(id)}`, { method: 'DELETE' });
}
