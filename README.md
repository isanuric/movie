# Movie API

## Dependencies and required tools
* Docker (with Compose): enough to run the app
* Kubernetes: additionally Minikube and Kubectl
* Development and tests: Java 25 (JDK); Gradle comes with the wrapper `./gradlew`

Spring Boot 4.2, PostgreSQL 19

## Database password
No password is stored in the repository. Choose one:
`$ export DB_PW='<your password>'`

Set `DB_PW` before you start: `start.sh` creates the Kubernetes secret `movie-secret` from it (not with `minikube-active`, which reuses the existing secret).

PostgreSQL only applies the password when the database is created. To change it later, run `ALTER USER postgres PASSWORD '...'` in `psql`, or delete the database (Docker: `docker compose down -v`, which also needs `DB_PW` set).

## Quick Start with Docker
`$ docker compose up --build`  
The API runs on `localhost:8080` ([REST API Documentation](http://localhost:8080/swagger-ui.html)).
If the port is taken: `APP_PORT=18080 docker compose up --build`.
Stop with `docker compose down` (add `-v` to delete the database).

## Quick Start in Kubernetes
* Run bash script and follow commands  
`$ bash ./start.sh`  
* Test it (create some entities and check REST API Documentation)  
  * `$ curl -X POST localhost/movie -H 'Content-Type: application/json' -d '{"name":"Taxi Driver","author":"Paul Schrader","regisseur":"Martin Scorsese","releaseYear":1976,"genre":"Drama","rating":8.2}'`  
  * [REST API Documentation](http://localhost/swagger-ui.html)


For more details see `/start.sh` 

## Quick Start Local
* Initial postgres docker  
`$ docker pull postgres:19`  
`$ docker run --name postgres-local -p 5432:5432 -e POSTGRES_PASSWORD="$DB_PW" -d postgres:19`  
`$ docker exec -it postgres-local psql -U postgres` (optional: psql into db)  
`$ ./gradlew bootRun --args='--spring.profiles.active=local'`
* Test it (create some entities and check REST API Documentation)
    * `$ curl -X POST localhost:8080/movie -H 'Content-Type: application/json' -d '{"name":"Taxi Driver","author":"Paul Schrader","regisseur":"Martin Scorsese","releaseYear":1976,"genre":"Drama","rating":8.2}'`
    * [REST API Documentation](http://localhost:8080/swagger-ui.html)

## API
| Method | Path | Purpose |
|--------|------|---------|
| GET | `/movie` | all movies |
| POST | `/movie` | create |
| PUT | `/movie/{id}` | replace (omitted optional fields are cleared) |
| DELETE | `/movie/{id}` | delete |
| GET | `/movie/random` | random suggestion |
| GET | `/movie/search` | filters `name`, `author`, `regisseur`, `genre`, `releaseYear`, `minRating`; paging `page`, `size` (max 100), `sort=rating,desc` |

Optional fields: `releaseYear` (1888-2100), `genre`, `rating` (0-10). Text fields: at most 255 characters.
Empty search filters are ignored; movies without a value sort last.

Spring Data REST also serves `/movies`; its list is paged (20 per page by default, `?page=` and `?size=`).

## Tests
`$ ./gradlew test` (uses in-memory H2)

## Upgrading an existing cluster
The PostgreSQL 19 deployment starts with an empty volume (`/tmp/postgres19`). Old data is not migrated.
A PersistentVolume's path is immutable: delete `postgres-deployment`, `postgres-pv-claim` and `postgres-pv-volume` before applying.
The image tag stays the same, so restart the app afterwards (`start.sh` does this): `kubectl rollout restart deployment/movie`.
