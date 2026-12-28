'use server';

import { revalidatePath } from 'next/cache';
import { redirect } from 'next/navigation';
import { ApiError, createMovie, deleteMovie, updateMovie } from '../lib/api.ts';
import { isId, parseMovie } from '../lib/movie.ts';

export type FormState = { errors: string[]; values: Record<string, string> };

/** `id` is null when creating. */
export async function saveMovie(id: string | null, _previous: FormState, form: FormData): Promise<FormState> {
  // React resets the form after an action, so hand the typed values back
  const values = Object.fromEntries([...form].map(([key, value]) => [key, String(value)]));
  if (id !== null && !isId(id)) return { errors: ['Unknown movie'], values };

  const parsed = parseMovie(form);
  if ('errors' in parsed) return { errors: parsed.errors, values };

  try {
    await (id === null ? createMovie(parsed.movie) : updateMovie(id, parsed.movie));
  } catch (error) {
    if (error instanceof ApiError) return { errors: error.errors, values };
    return { errors: ['The movie service is not reachable.'], values };
  }
  revalidatePath('/');
  redirect('/');
}

export async function removeMovie(id: string): Promise<void> {
  if (!isId(id)) redirect('/');
  try {
    await deleteMovie(id);
  } catch (error) {
    // already gone is what the user wanted
    if (!(error instanceof ApiError && error.status === 404)) throw error;
  }
  revalidatePath('/');
  redirect('/');
}
