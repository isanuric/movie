import assert from 'node:assert/strict';
import { test } from 'node:test';
import { cleanQuery, isId, parseMovie, searchString } from '../lib/movie.ts';

const form = (values: Record<string, string>) => {
  const data = new FormData();
  for (const [key, value] of Object.entries(values)) data.set(key, value);
  return data;
};
const valid = { name: ' Heat ', author: 'Michael Mann', regisseur: 'Michael Mann' };

test('parseMovie sends every field so PUT keeps nothing by accident', () => {
  assert.deepEqual(parseMovie(form(valid)), {
    movie: { name: 'Heat', author: 'Michael Mann', regisseur: 'Michael Mann', releaseYear: null, genre: null, rating: null },
  });
});

test('parseMovie converts numbers, including zero', () => {
  const result = parseMovie(form({ ...valid, releaseYear: '1995', rating: '0', genre: 'Crime' }));
  assert.ok('movie' in result);
  assert.equal(result.movie.releaseYear, 1995);
  assert.equal(result.movie.rating, 0);
});

test('parseMovie reports missing and non-numeric values', () => {
  const result = parseMovie(form({ name: '  ', releaseYear: '19.5', rating: 'ten' }));
  assert.ok('errors' in result);
  assert.deepEqual(result.errors, [
    'Title is required',
    'Author is required',
    'Director is required',
    'Rating must be a number',
    'Release year must be a whole number',
  ]);
});

test('cleanQuery drops unknown, empty and malformed parameters', () => {
  assert.deepEqual(
    cleanQuery({ name: ' taxi ', genre: '', releaseYear: 'abc', minRating: 'x', sort: 'toString', page: '0', size: '999', author: ['a', 'b'] }),
    { name: 'taxi' },
  );
  assert.deepEqual(cleanQuery({ sort: 'rating,desc', page: '3', minRating: '7.5' }), { sort: 'rating,desc', page: '3', minRating: '7.5' });
});

test('searchString escapes values and fixes the page size', () => {
  const params = new URLSearchParams(searchString({ name: 'a&size=500' }));
  assert.equal(params.get('name'), 'a&size=500');
  assert.equal(params.get('size'), '10');
  assert.equal(params.get('sort'), 'name,asc');
});

test('isId rejects anything that could change the backend path', () => {
  assert.ok(isId('42'));
  for (const bad of ['', '0', '-1', '1/..', '../movies', '1?x=1']) assert.ok(!isId(bad), bad);
});
