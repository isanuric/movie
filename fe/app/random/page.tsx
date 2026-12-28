import Link from 'next/link';
import { connection } from 'next/server';
import { randomMovie } from '../../lib/api.ts';

export default async function Random() {
  await connection(); // a new pick on every request
  const movie = await randomMovie();
  if (!movie) {
    return (
      <p className="card">
        The catalogue is empty. <Link href="/movies/new">Add the first movie</Link>.
      </p>
    );
  }

  return (
    <article className="card">
      <h1>{movie.name}</h1>
      <p>
        Directed by {movie.regisseur}, written by {movie.author}
      </p>
      <p className="count">
        {[movie.releaseYear, movie.genre, movie.rating !== null && `Rating ${movie.rating}`].filter(Boolean).join(' / ')}
      </p>
      {/* plain link: a full request guarantees a new pick */}
      <a href="/random" className="button">
        Another one
      </a>
    </article>
  );
}
