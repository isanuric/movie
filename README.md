# Movie

A movie catalogue: REST API (Spring Boot 4.2, Java 25), PostgreSQL 19 and a web frontend (Next.js 16).

| Folder | Content |
|--------|---------|
| `src/` | backend |
| `fe/` | frontend |
| `seed/` | ten example movies |
| `k8s/` | Kubernetes manifests |

## Requirements
* Docker (with Compose): enough to run everything
* Kubernetes: additionally Minikube and Kubectl
* Backend development: JDK 25 (Gradle comes with the wrapper `./gradlew`)
* Frontend development: Node.js 22.18 or later

## Quick start with Docker
No password is stored in the repository. Put your settings into a `.env` file next to `compose.yaml` (ignored by git):

```
DB_PW=<your password>
# optional, if the default ports are taken
APP_PORT=8080
FE_PORT=3000
```

Then start database, backend and frontend:

```bash
docker compose up --build
```

| What | Address (default ports) |
|------|-------------------------|
| Frontend | http://localhost:3000 |
| API | http://localhost:8080 |
| API documentation | http://localhost:8080/swagger-ui.html |

An empty database is filled with the movies from `seed/movies.mjs`. A database that already has movies is left as it is.

* Stop, keeping the data: `docker compose down`
* Stop and delete the database: `docker compose down -v`

PostgreSQL only applies the password when the database is created. To change it later, run `ALTER USER postgres PASSWORD '...'` in `psql`, or delete the database.

## Kubernetes (Minikube)
```bash
export DB_PW='<your password>'
bash ./start.sh
```

`start.sh` builds both images inside Minikube, creates the secret `movie-secret`, applies the manifests and opens a tunnel (it asks for your system password; keep the terminal open).

* API: `http://localhost`, documentation: `http://localhost/swagger-ui.html`
* The frontend is not exposed through the ingress. In a second terminal run `kubectl port-forward service/movie-fe-service 3000:3000` and open `http://localhost:3000`.
* The example movies are not loaded here. Add one with:

```bash
curl -X POST localhost/movie -H 'Content-Type: application/json' -d '{"name":"Taxi Driver","author":"Paul Schrader","regisseur":"Martin Scorsese","releaseYear":1976,"genre":"Drama","rating":8.2}'
```

`bash ./start.sh minikube-active` redeploys into a running Minikube with an existing secret and tunnel, then adds ten test entries.

## Development
Backend, with PostgreSQL in Docker (`DB_PW` must be exported):

```bash
docker run --name postgres-local -p 5432:5432 -e POSTGRES_PASSWORD="$DB_PW" -d postgres:19
./gradlew bootRun --args='--spring.profiles.active=local'
```

If port 5432 is taken, publish another one (`-p 55432:5432`) and set `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55432/postgres`.

Frontend, with the backend running:

```bash
cd fe
npm ci
npm run dev
```

The Next.js server calls the API (`BACKEND_URL`, default `http://localhost:8080`), so the backend needs no CORS setup.

## Tests
```bash
./gradlew test                                      # backend, in-memory H2
cd fe && npm test && npm run typecheck && npm run build   # frontend
```

## API
| Method | Path | Purpose |
|--------|------|---------|
| GET | `/movie` | all movies |
| POST | `/movie` | create |
| GET | `/id/{id}` | one movie |
| PUT | `/movie/{id}` | replace (omitted optional fields are cleared) |
| DELETE | `/movie/{id}` | delete |
| GET | `/movie/random` | random suggestion |
| GET | `/movie/search` | filters `name`, `author`, `regisseur`, `genre`, `releaseYear`, `minRating`; paging `page`, `size` (max 100), `sort=rating,desc` |

Required fields: `name`, `author`, `regisseur`. Optional: `releaseYear` (1888-2100), `genre`, `rating` (0-10). Text fields: at most 255 characters.
Empty search filters are ignored; movies without a value sort last.

Spring Data REST also serves `/movies`; its list is paged (20 per page by default, `?page=` and `?size=`).

There is no login: everyone who can reach the frontend or the API can change and delete movies.

## Upgrading an existing cluster
The PostgreSQL 19 deployment starts with an empty volume (`/tmp/postgres19`). Old data is not migrated.
A PersistentVolume's path is immutable: delete `postgres-deployment`, `postgres-pv-claim` and `postgres-pv-volume` before applying.
