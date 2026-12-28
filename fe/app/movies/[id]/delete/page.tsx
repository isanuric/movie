import Link from 'next/link';
import { notFound } from 'next/navigation';
import { findMovie } from '../../../../lib/api.ts';
import { isId } from '../../../../lib/movie.ts';
import { removeMovie } from '../../../actions.ts';

export default async function DeleteMovie({ params }: PageProps<'/movies/[id]/delete'>) {
  const { id } = await params;
  const movie = isId(id) ? await findMovie(id) : null;
  if (!movie) notFound();

  return (
    <form action={removeMovie.bind(null, id)} className="card">
      <h1>Delete movie</h1>
      <p>
        Delete <strong>{movie.name}</strong> by {movie.regisseur}? This cannot be undone.
      </p>
      <div className="actions">
        <button className="danger">Delete</button>
        <Link href="/">Cancel</Link>
      </div>
    </form>
  );
}
