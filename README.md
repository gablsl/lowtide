# Lowtide

A personal news page that only shows articles from sites I chose.

Normal news sites show whatever gets clicks, and a lot of it is bad news. Lowtide works the other way: nothing gets in unless I follow the source. Each day has at most 10 articles, and then the page ends on a beach that says "You're all caught up". There are no ads, no endless scrolling and no notifications.

## Features

- **A page for each topic.** Create topics such as Games or Technology, and see all the saved articles of each one.
- **Follow any site with an RSS feed.** Paste the address of the site, and Lowtide finds its feed.
- **One edition for each day.** Once its 10 places are full, it doesn't change until tomorrow.
- **A fair edition.** Topics take turns, and so do the sources inside each topic, so a busy one doesn't hide the others. Articles older than 14 days stay out.
- **No repeated titles.** Some sites give every update the same title, so only the newest one of each source appears.
- **Read articles don't come back.** One you opened is dimmed, and the home page never shows it on another day. The page of its topic keeps it.
- **Updates by itself**, when it starts and then every hour.
- **Pause or remove** sources in Settings, and see which ones failed.
- **One broken site never stops the others.**

## Run it

You need [Docker](https://docs.docker.com/get-docker/).

```bash
docker compose up --build
```

Open http://localhost:3000. The first build takes a few minutes. Then a welcome screen helps you create your first topic and add a source to it. Its articles appear as soon as you add it. When today's edition is already full, a new source waits until tomorrow on the home page, but its articles are already in the page of its topic.

| Command | What it does |
|---|---|
| `docker compose up -d` | Runs in the background |
| `docker compose logs -f api` | Shows what the API is doing |
| `docker compose down` | Stops everything and keeps your data |
| `docker compose down -v` | Stops everything and **deletes your sources and articles** |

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
| `domain` | Feeds, topics, articles, the expected errors, and interfaces for the outside world | Nothing else |
| `application` | The use cases: follow a source, organize topics, refresh, mark as read, today's edition | `domain` |
| `infrastructure` | PostgreSQL, HTTP and the hourly schedule | `application`, `domain` |
| `web` | The REST endpoints | `application`, `domain` |

The services depend on interfaces such as `FeedRepository`, and not on PostgreSQL. That's why their tests run in milliseconds, without a database or internet.

### The page code

```
web/app/         the pages: they only put the pieces together
web/features/    one folder for each subject (edition, topics, sources), with its components, types, API calls and tests
web/components/  pieces that more than one feature uses
web/lib/         code without a subject: the API client, dates, the site name
```

### REST API

| Endpoint | What it does | Answers |
|---|---|---|
| `GET /api/v1/edition` | Today's articles | 200 |
| `GET /api/v1/feeds` | Lists the sources | 200 |
| `POST /api/v1/feeds` | Follows a source, in a topic that exists: `{"url": "github.blog", "topicId": 1}` | 201, 400, 404, 409, 422 |
| `PATCH /api/v1/feeds/{id}` | Pauses, resumes or changes the topic: `{"enabled": false}`, `{"topicId": 2}` | 200, 400, 404 |
| `DELETE /api/v1/feeds/{id}` | Removes the source and its articles | 204, 404 |
| `POST /api/v1/feeds/refresh` | Checks every active source now | 200 |
| `GET /api/v1/topics` | Lists the topics | 200 |
| `GET /api/v1/topics/{slug}/articles?page=1` | The articles of a topic, 30 at a time | 200, 404 |
| `POST /api/v1/topics` | Creates a topic: `{"name": "Games"}` | 201, 400, 409 |
| `PATCH /api/v1/topics/{id}` | Renames it, and its `slug` changes too | 200, 400, 404, 409 |
| `DELETE /api/v1/topics/{id}` | Deletes it, if it has no sources | 204, 404, 409 |
| `PATCH /api/v1/articles/{id}` | Marks an article as read or not: `{"read": true}` | 204, 400, 404 |
| `GET /actuator/health` | Says if the API and the database work | 200, 503 |

Errors use the standard [problem detail](https://www.rfc-editor.org/rfc/rfc9457) format, with the explanation in `detail`.

### Database

Flyway runs the files in `api/src/main/resources/db/migration` in order, each one only once. To change a table, **add a new file** (`V6__...sql`). Never edit one that already ran.

## Develop

You need Java 21 and Node.js 22.

```bash
docker compose up db                    # only the database
cd api && ./gradlew bootRun             # API on http://localhost:8080
cd web && npm install && npm run dev    # page on http://localhost:3000
```

Before you commit:

```bash
cd api && ./gradlew build                                              # compiles and tests
cd web && npm run lint && npm run typecheck && npm test && npm run build
```

GitHub Actions runs the same checks on every pull request.

| Variable | Used by | Default |
|---|---|---|
| `DB_URL` | api | `jdbc:postgresql://localhost:5432/lowtide` |
| `DB_USER`, `DB_PASSWORD` | api | `lowtide` |
| `API_URL` | web | `http://localhost:8080` |

The other API settings, such as the interval and the size of the edition, are in `api/src/main/resources/application.yml`. To change the name, edit `web/lib/site.ts`. The colors, fonts and animations are in `web/app/globals.css`.

## More

- [PLAN.md](PLAN.md): the goal, the decisions and what comes next
- [SECURITY.md](SECURITY.md): what protects the project, and why it isn't ready for the internet
- [AGENTS.md](AGENTS.md): rules for AI coding agents, also useful for people
