import { notFound } from 'next/navigation';
import { findMovie } from '../../../../lib/api.ts';
import { isId } from '../../../../lib/movie.ts';
import { MovieForm } from '../../../movie-form.tsx';

export default async function EditMovie({ params }: PageProps<'/movies/[id]/edit'>) {
  const { id } = await params;
  const movie = isId(id) ? await findMovie(id) : null;
  if (!movie) notFound();

  return (
    <>
      <h1>Edit movie</h1>
      <MovieForm movie={movie} />
    </>
  );
}
