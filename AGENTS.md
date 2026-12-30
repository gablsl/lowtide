# AGENTS.md

Rules for AI agents that work in this repository. For what the project is and how it works, read [README.md](README.md). For the decisions and what comes next, read [PLAN.md](PLAN.md).

## Before you start

- The owner is learning backend development with this project. **Explain the reason for each choice**, and work in small steps that are easy to review.
- For anything bigger than a small fix, show a short plan and wait for approval.
- Do only what was asked. Suggest other improvements, but don't make them.

## Commands

| Task | Command |
|---|---|
| Run everything | `docker compose up --build` |
| Build and test the API (Docker must be running) | `cd api && ./gradlew build` |
| Check the page | `cd web && npm run lint && npm run typecheck && npm test && npm run build` |

Before you say that something is done, run the commands for the part you changed. If you couldn't run them, say so.

**Never run `docker compose down -v`** without asking. It deletes the owner's sources and articles.

## Where things go

**`api/`** (Kotlin, package `com.lowtide`). Dependencies only point down this list to `domain`, never back:

- `web`: HTTP only. Controllers, request and response classes, and the status of each error. No logic.
- `infrastructure`: PostgreSQL, HTTP downloads and the schedule. The only place with SQL or network code.
- `application`: the use cases. It uses the interfaces in `domain/Ports.kt`, never a class from `infrastructure`.
- `domain`: plain Kotlin, without Spring.

**`web/`** (Next.js App Router, TypeScript, Tailwind 4)

- `app/`: pages only put the pieces together.
- `features/<subject>/`: components, types, API calls, server actions and tests of one subject. A feature never imports from another feature.
- `components/` and `lib/`: only what more than one feature uses.
- Only the server calls the API, through `lib/api-client.ts`. Use `"use client"` only when a component needs state or events.

## Code rules

- Write simple code that a junior developer can read. Add a class or an abstraction only when something needs it now.
- Write code and interface text in English.
- Don't add comments, unless they are about something sensitive or important.
- Ask before you add a dependency, and say what it replaces.
- Spring Boot chooses the versions in `build.gradle.kts`. Only add a version when Spring Boot doesn't manage the library.
- SQL values always go in with `.param()`. Never build SQL by joining strings.
- An error in one feed must never stop the others.
- When a feed is read wrongly, first add a test to `FeedParserTest` with a small piece of the real XML, then fix it.
- To change a table, add a new migration (`V7__...sql`). **Never edit a migration that already ran.**
- REST: nouns in the plural, the right status code, and errors as `ProblemDetail`. A new expected error goes in `domain/Exceptions.kt` and gets its status in `ApiExceptionHandler`.
- Every rule needs a unit test. In the API, use the classes in `Fakes.kt` instead of a mock library. SQL and access rules are tested in `ApiWithDatabaseTest`, with a real PostgreSQL.
- Everything is private. Every new page starts with `await requireLogin()`. Only open an address in `SecurityConfig` or `proxy.ts` when the owner asks.

## Design rules

- The page must stay calm: no counters, badges, urgent words, autoplay or endless lists.
- Use the color names from `globals.css` (`sea`, `shallow`, `ripple`, `foam`, `mist`, `sand`, `coral`). There is only a dark theme.
- Covers are always wide (`aspect-video`), never square, because square frames cut them.
- Newsreader (`font-serif`) is for titles. Schibsted Grotesk (`font-sans`) is for the rest.
- Animations are slow and small, and they stop when the system asks for reduced motion.
- Everything must work with a keyboard and on a 390px wide screen.

## Security

Read [SECURITY.md](SECURITY.md) before you change `HttpPageFetcher`, `PublicAddressPolicy`, the ports in `docker-compose.yml`, or anything about login. Never commit passwords or `.env` files.

## Commits

Use [Conventional Commits](https://www.conventionalcommits.org), one change per commit, and commit only when the owner asks:

```
feat(web): add hover effect to the remove button
fix(api): read the date of Atom feeds
docs: explain how to add a source
```

When a change makes a document wrong, update the document in the same commit.
