import assert from 'node:assert/strict';
import { afterEach, mock, test } from 'node:test';
import { ApiError, createMovie, findMovie, randomMovie, searchMovies, updateMovie } from '../lib/api.ts';

const movie = { name: 'n', author: 'a', regisseur: 'r', releaseYear: null, genre: null, rating: null };

function backend(status: number, body: unknown = {}) {
  return mock.method(globalThis, 'fetch', async () => new Response(JSON.stringify(body), { status }));
}

afterEach(() => mock.restoreAll());

test('searchMovies turns the 1-based URL page into the 0-based backend page', async () => {
  const fetch = backend(200);
  await searchMovies({ page: '3' });
  assert.match(String(fetch.mock.calls[0].arguments[0]), /\/movie\/search\?.*page=2/);
});

test('updateMovie sends PUT with a JSON body', async () => {
  const fetch = backend(200);
  await updateMovie('7', movie);
  const [url, init] = fetch.mock.calls[0].arguments as [string, RequestInit];
  assert.match(url, /\/movie\/7$/);
  assert.equal(init.method, 'PUT');
  assert.deepEqual(JSON.parse(String(init.body)), movie);
});

test('backend validation errors are passed on', async () => {
  backend(400, { errors: ["Movie's 'rating' must be between 0 and 10"] });
  await assert.rejects(createMovie(movie), (error: ApiError) => {
    assert.equal(error.status, 400);
    assert.deepEqual(error.errors, ["Movie's 'rating' must be between 0 and 10"]);
    return true;
  });
});

test('404 means no movie, other failures are thrown', async () => {
  backend(404);
  assert.equal(await findMovie('1'), null);
  assert.equal(await randomMovie(), null);
  mock.restoreAll();
  backend(500);
  await assert.rejects(findMovie('1'), ApiError);
});
