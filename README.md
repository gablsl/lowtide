# Lowtide

A personal news page that only shows articles from sites I chose.

Normal news sites show whatever gets clicks, and a lot of it is bad news. Lowtide works the other way: nothing gets in unless I follow the source. Each day has at most 10 articles, and then the page ends on a quiet beach. There are no ads, no endless scrolling and no notifications.

## Features

- **A page for each topic.** Create topics such as Games or Technology, and see all the saved articles of each one.
- **Follow any site with an RSS feed.** Paste the address of the site, and Lowtide finds its feed.
- **One edition for each day.** Once its 10 places are full, it doesn't change until tomorrow.
- **A fair edition.** Topics take turns, and so do the sources inside each topic, so a busy one doesn't hide the others. Articles older than 14 days stay out.
- **No repeated titles.** Some sites give every update the same title, so only the newest one of each source appears.
- **Read articles don't come back.** One you opened is dimmed, and the home page never shows it on another day. The page of its topic keeps it.
- **Favorites stay.** Use the bookmark on a cover to keep an article. It is never deleted while it is a favorite, even if you remove its source.
- **Updates by itself**, when it starts and then every hour.
- **Pause or remove** sources in Settings, and see which ones failed.
- **One broken site never stops the others.**
- **Private.** Without the login, the only page is the one to log in.

## Run it

You need [Docker](https://docs.docker.com/get-docker/).

```bash
docker compose up --build
```

Open http://localhost:3000. The first build takes a few minutes. First, create your account: there is only one, so nobody else can sign up after you. Then a welcome screen asks for your first site and a topic for it. Its articles appear as soon as you add it. When today's edition is already full, a new source waits until tomorrow on the home page, but its articles are already in the page of its topic.

| Command | What it does |
|---|---|
| `docker compose up -d` | Runs in the background |
| `docker compose logs -f api` | Shows what the API is doing |
| `docker compose down` | Stops everything and keeps your data |
| `docker compose down -v` | Stops everything and **deletes your sources and articles** |

**Forgot the password?** Choose a new one with this command. It also logs out every device:

```bash
docker compose exec api java -jar app.jar reset-password
```

**On a phone:** once the site has HTTPS, open it and choose "Add to Home Screen" (iPhone) or "Install app" (Android). It then opens like an app, but it still needs internet.

If a port is already in use, change the middle number in `docker-compose.yml`, for example `127.0.0.1:3001:3000`.

## How it works

```mermaid
flowchart LR
    Browser --> web["web<br/>Next.js"]
    web --> api["api<br/>Spring Boot + Kotlin"]
    api --> db[("db<br/>PostgreSQL")]
    api --> feeds["RSS and Atom feeds"]
```

The browser only talks to Next.js, and Next.js talks to the API. Every hour, the API does this:

1. `IngestionScheduler` starts `IngestionService`, which checks all the active sources at the same time.
2. `FeedReader` downloads each feed with `HttpPageFetcher`, and `FeedParser` turns the XML into articles.
3. For each new article, `PageParser` finds the cover in the article page.
4. `JdbcArticleRepository` saves them. The `url` column is unique, so the same article is never saved twice.

When the page opens, `EditionService` fills the free places of today's edition, and `pickArticles` decides which articles go in.

### The API code

It has four layers, and each one only knows the layers it needs:

| Package | What it has | It can use |
|---|---|---|
| `domain` | Feeds, topics, articles, the account, the expected errors, and interfaces for the outside world | Nothing else |
| `application` | The use cases: follow a source, organize topics, refresh, mark as read or as a favorite, today's edition, sign up and log in | `domain` |
| `infrastructure` | PostgreSQL, HTTP and the hourly schedule | `application`, `domain` |
| `web` | The REST endpoints, and which ones are open | `application`, `domain` |

The services depend on interfaces such as `FeedRepository`, and not on PostgreSQL. That's why their tests run in milliseconds, without a database or internet.

### The page code

```
web/app/         the pages: they only put the pieces together
web/features/    one folder for each subject (edition, topics, sources, account), with its components, types, API calls and tests
web/components/  pieces that more than one feature uses
web/lib/         code without a subject: the API client, dates, the site name, the login check
web/proxy.ts     runs before every page, and sends whoever has no login to /login
```

### REST API

| Endpoint | What it does | Answers |
|---|---|---|
| `GET /api/v1/edition` | Today's articles | 200 |
| `GET /api/v1/feeds` | Lists the sources | 200 |
| `POST /api/v1/feeds` | Follows a source, in a topic that exists: `{"url": "github.blog", "topicId": 1}`, or in a new one: `{"url": "github.blog", "newTopic": "Games"}` | 201, 400, 404, 409, 422 |
| `PATCH /api/v1/feeds/{id}` | Pauses, resumes or changes the topic: `{"enabled": false}`, `{"topicId": 2}` | 200, 400, 404 |
| `DELETE /api/v1/feeds/{id}` | Removes the source and its articles, except the favorites | 204, 404 |
| `POST /api/v1/feeds/refresh` | Checks every active source now | 200 |
| `GET /api/v1/topics` | Lists the topics | 200 |
| `GET /api/v1/topics/{slug}/articles?page=1` | The articles of a topic, 30 at a time | 200, 404 |
| `POST /api/v1/topics` | Creates a topic: `{"name": "Games"}` | 201, 400, 409 |
| `PATCH /api/v1/topics/{id}` | Renames it, and its `slug` changes too | 200, 400, 404, 409 |
| `DELETE /api/v1/topics/{id}` | Deletes it, if it has no sources | 204, 404, 409 |
| `PATCH /api/v1/articles/{id}` | Marks an article as read or as a favorite, or not: `{"read": true}`, `{"favorite": true}` | 204, 400, 404 |
| `GET /api/v1/favorites?page=1` | The favorite articles, 30 at a time | 200 |
| `GET /api/v1/account` | *Open.* Says if there is an account, and if signing up needs a setup code | 200 |
| `POST /api/v1/account` | *Open.* Creates the only account and logs in: `{"email": "...", "password": "...", "setupCode": "..."}` | 201, 400, 403, 409, 429 |
| `POST /api/v1/session` | *Open.* Logs in: `{"email": "...", "password": "..."}` | 201, 401, 429 |
| `GET /api/v1/session` | Says if the login is still good | 204, 401 |
| `DELETE /api/v1/session` | Logs out | 204, 401 |
| `GET /actuator/health` | Says if the API and the database work | 200, 503 |

Errors use the standard [problem detail](https://www.rfc-editor.org/rfc/rfc9457) format, with the explanation in `detail`.

Every endpoint needs a login and answers 401 without one, except the three marked *open* and the health check. The login is a token in the `X-Auth-Token` header.

### The login

1. The browser sends the email and the password to Next.js, and Next.js sends them to the API.
2. `AccountService` checks the password against its Argon2id hash. `LoginAttempts` makes repeated guesses wait.
3. Spring Session saves a new login in PostgreSQL and answers with its token.
4. Next.js puts the token in a cookie that JavaScript can't read, and sends it to the API on every request.

A login ends after 14 days without use. [SECURITY.md](SECURITY.md) explains the reason for each choice.

### Database

Flyway runs the files in `api/src/main/resources/db/migration` in order, each one only once. To change a table, **add a new file** (`V8__...sql`). Never edit one that already ran.

## Develop

You need Java 21 and Node.js 22.

```bash
docker compose up db                    # only the database
cd api && ./gradlew bootRun             # API on http://localhost:8080
cd web && npm install && npm run dev    # page on http://localhost:3000
```

Before you commit (Docker must be running, because some API tests start a real PostgreSQL):

```bash
cd api && ./gradlew build                                              # compiles and tests
cd web && npm run lint && npm run typecheck && npm test && npm run build
```

GitHub Actions runs the same checks on every pull request.

| Variable | Used by | Default |
|---|---|---|
| `DB_URL` | api | `jdbc:postgresql://localhost:5432/lowtide` |
| `DB_USER`, `DB_PASSWORD` | api | `lowtide` |
| `SETUP_CODE` | api | empty, so signing up asks for no code |
| `API_URL` | web | `http://localhost:8080` |

The other API settings, such as the interval and the size of the edition, are in `api/src/main/resources/application.yml`. To change the name, edit `web/lib/site.ts`. The colors, fonts and animations are in `web/app/globals.css`.

## More

- [PLAN.md](PLAN.md): the goal, the decisions and what comes next
- [SECURITY.md](SECURITY.md): what protects the project, and what is missing before it goes to the internet
- [AGENTS.md](AGENTS.md): rules for AI coding agents, also useful for people
