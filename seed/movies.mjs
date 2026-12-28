// Adds ten movies through the API, only if the catalogue is empty.
// shortcut: a run that fails halfway is not completed later; delete the movies to seed again.
const api = process.env.BACKEND_URL ?? 'http://localhost:8080';

const movies = [
  // title, author, director, year, genre, rating
  ['Taxi Driver', 'Paul Schrader', 'Martin Scorsese', 1976, 'Drama', 8.2],
  ['Heat', 'Michael Mann', 'Michael Mann', 1995, 'Crime', 8.3],
  ['The Godfather', 'Mario Puzo', 'Francis Ford Coppola', 1972, 'Crime', 9.2],
  ['Seven Samurai', 'Shinobu Hashimoto', 'Akira Kurosawa', 1954, 'Action', 8.6],
  ['A Separation', 'Asghar Farhadi', 'Asghar Farhadi', 2011, 'Drama', 8.3],
  ['Spirited Away', 'Hayao Miyazaki', 'Hayao Miyazaki', 2001, 'Animation', 8.6],
  ['Parasite', 'Han Jin-won', 'Bong Joon-ho', 2019, 'Thriller', 8.5],
  ['Alien', "Dan O'Bannon", 'Ridley Scott', 1979, 'Horror', 8.5],
  ['Pulp Fiction', 'Quentin Tarantino', 'Quentin Tarantino', 1994, 'Crime', 8.9],
  ['Metropolis', 'Thea von Harbou', 'Fritz Lang', 1927, 'Science Fiction', 8.3],
];

async function call(path, init) {
  const response = await fetch(api + path, init);
  if (!response.ok) throw new Error(`${path}: ${response.status} ${await response.text()}`);
  return response.json();
}

const existing = await call('/movie');
if (existing.length > 0) {
  console.log(`Catalogue already has ${existing.length} movies, nothing to add.`);
} else {
  for (const [name, author, regisseur, releaseYear, genre, rating] of movies) {
    await call('/movie', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, author, regisseur, releaseYear, genre, rating }),
    });
  }
  console.log(`Added ${movies.length} movies.`);
}
