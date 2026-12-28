import Form from 'next/form';
import Link from 'next/link';
import { searchMovies } from '../lib/api.ts';
import { cleanQuery, SORTS } from '../lib/movie.ts';

const FILTER_FIELDS = [
  ['name', 'Title'],
  ['author', 'Author'],
  ['regisseur', 'Director'],
  ['genre', 'Genre'],
  ['releaseYear', 'Year'],
  ['minRating', 'Min. rating'],
] as const;

export default async function Home({ searchParams }: PageProps<'/'>) {
  const query = cleanQuery(await searchParams);
  const { content, page } = await searchMovies(query);
  const current = page.number + 1;
  const pageLink = (number: number) => ({ pathname: '/', query: { ...query, page: String(number) } });

  return (
    <>
      {/* keyed so the inputs follow the URL after Reset or Back */}
      <Form action="/" className="card filters" key={JSON.stringify(query)}>
        {FILTER_FIELDS.map(([name, label]) => (
          <label key={name}>
            {label}
            <input
              name={name}
              defaultValue={query[name]}
              // number inputs keep "8,5"-style input from being dropped silently
              type={name === 'releaseYear' || name === 'minRating' ? 'number' : 'text'}
              step={name === 'minRating' ? 'any' : undefined}
            />
          </label>
        ))}
        <label>
          Sort by
          <select name="sort" defaultValue={query.sort ?? 'name,asc'}>
            {Object.entries(SORTS).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </label>
        <div className="actions">
          <button>Search</button>
          <Link href="/">Reset</Link>
        </div>
      </Form>

      <p className="count">
        {page.totalElements} {page.totalElements === 1 ? 'movie' : 'movies'}
      </p>

      {content.length === 0 ? (
        <p className="card">No movies found.</p>
      ) : (
        <div className="scroll card">
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Director</th>
                <th>Author</th>
                <th>Year</th>
                <th>Genre</th>
                <th>Rating</th>
                <th aria-label="Actions" />
              </tr>
            </thead>
            <tbody>
              {content.map((movie) => (
                <tr key={movie.id}>
                  <td className="title">{movie.name}</td>
                  <td>{movie.regisseur}</td>
                  <td>{movie.author}</td>
                  <td>{movie.releaseYear ?? '-'}</td>
                  <td>{movie.genre ?? '-'}</td>
                  <td>{movie.rating ?? '-'}</td>
                  <td className="actions">
                    <Link href={`/movies/${movie.id}/edit`} aria-label={`Edit ${movie.name}`}>
                      Edit
                    </Link>
                    <Link href={`/movies/${movie.id}/delete`} className="danger" aria-label={`Delete ${movie.name}`}>
                      Delete
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {(page.totalPages > 1 || current > 1) && (
        <nav className="pages" aria-label="Pages">
          {current > 1 && <Link href={pageLink(Math.min(current - 1, Math.max(page.totalPages, 1)))}>Previous</Link>}
          <span>
            Page {current} of {page.totalPages}
          </span>
          {current < page.totalPages && <Link href={pageLink(current + 1)}>Next</Link>}
        </nav>
      )}
    </>
  );
}
