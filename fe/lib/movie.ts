export type Movie = {
  id: number;
  name: string;
  author: string;
  regisseur: string;
  releaseYear: number | null;
  genre: string | null;
  rating: number | null;
};

export type MovieInput = Omit<Movie, 'id'>;

export type MoviePage = {
  content: Movie[];
  page: { number: number; size: number; totalElements: number; totalPages: number };
};

export const SORTS = {
  'name,asc': 'Title',
  'rating,desc': 'Best rated',
  'releaseYear,desc': 'Newest',
  'releaseYear,asc': 'Oldest',
} as const;

export const FILTERS = ['name', 'author', 'regisseur', 'genre', 'releaseYear', 'minRating'] as const;

export type Query = Partial<Record<(typeof FILTERS)[number] | 'sort' | 'page', string>>;

export const PAGE_SIZE = 10;

/** Keeps only known, well-formed URL parameters; the address bar is user input. */
export function cleanQuery(raw: Record<string, string | string[] | undefined>): Query {
  const query: Query = {};
  for (const key of FILTERS) {
    const value = raw[key];
    if (typeof value === 'string' && value.trim() !== '') query[key] = value.trim();
  }
  if (query.releaseYear && !/^\d{1,4}$/.test(query.releaseYear)) delete query.releaseYear;
  if (query.minRating && !Number.isFinite(Number(query.minRating))) delete query.minRating;
  if (typeof raw.sort === 'string' && Object.hasOwn(SORTS, raw.sort)) query.sort = raw.sort;
  if (typeof raw.page === 'string' && /^[1-9]\d{0,6}$/.test(raw.page)) query.page = raw.page;
  return query;
}

/** `page` is zero-based, as the backend expects it. */
export function searchString(query: Query): string {
  return new URLSearchParams({ sort: 'name,asc', ...query, size: String(PAGE_SIZE) }).toString();
}

export function isId(value: string): boolean {
  return /^[1-9]\d{0,15}$/.test(value);
}

/** Reads the movie form. Every field is returned because PUT clears what is missing. */
export function parseMovie(form: FormData): { movie: MovieInput } | { errors: string[] } {
  const errors: string[] = [];
  const text = (key: string) => String(form.get(key) ?? '').trim();
  const required = (key: string, label: string) => {
    const value = text(key);
    if (!value) errors.push(`${label} is required`);
    return value;
  };
  const optionalNumber = (key: string, label: string) => {
    const value = text(key);
    if (!value) return null;
    const number = Number(value);
    if (!Number.isFinite(number)) errors.push(`${label} must be a number`);
    return number;
  };

  const movie: MovieInput = {
    name: required('name', 'Title'),
    author: required('author', 'Author'),
    regisseur: required('regisseur', 'Director'),
    releaseYear: optionalNumber('releaseYear', 'Release year'),
    genre: text('genre') || null,
    rating: optionalNumber('rating', 'Rating'),
  };
  if (movie.releaseYear !== null && !Number.isInteger(movie.releaseYear)) {
    errors.push('Release year must be a whole number');
  }
  return errors.length ? { errors } : { movie };
}
