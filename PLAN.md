# Plan

## Goal

Stay informed about subjects I like without being pulled into bad news.

When deciding about a feature, ask: **does this make the page calmer, or more useful, without making it louder?** If not, leave it out.

## Version 0.1: the MVP (done)

- [x] Read RSS and Atom feeds and save the articles without duplicates
- [x] Show a daily edition that ends
- [x] Add, pause and remove sources in Settings
- [x] Find the feed from a normal site address
- [x] Check for news every hour
- [x] Dark sea theme, for desktop and mobile

## Decisions

| Decision | Why |
|---|---|
| A separate Spring Boot + Kotlin API, not only Next.js | Next.js alone would be simpler. The API is here to practice backend work. |
| At most 10 articles, with an end | Endless pages are made to keep people scrolling. |
| Articles open on the original site | The authors keep their readers, and we only store a title, a short excerpt and an image link. |
| Topics take turns in the edition, and then the sources inside each topic | Ordering only by date would hide sites that post rarely, and a topic with many sources would hide the others. |
| The edition is saved for the day, with articles from the last 14 days | The page only has a real end if it doesn't refill. |
| Topics are created on their own, and each source belongs to one | They are different things. A typing mistake while adding a source would create a new topic. |
| Each topic has a page with all its articles | The daily edition stays short, and nothing important is hidden. |
| When a source repeats a title, only the newest article appears | Steam calls almost every article "Team Fortress 2 Update Released", and a page of equal cards is no use. The others stay in the database. |
| A read article stays in today's edition, dimmed | If another one took its place, the page would never end. |
| A favorite stays in the `articles` table, and keeps the names of its source and topic when the source is removed | A separate table would repeat every column and give the same article two ids. |
| A favorite without a source is deleted when it stops being a favorite | Nothing else shows it, so it would stay in the database forever. |
| A topic with sources can't be deleted | Removing a source deletes its articles, except the favorites, so deleting a topic could lose a lot by accident. |
| Sources are in the database, not in a config file | They can be changed in Settings without a restart. |
| No default sources, and a welcome screen instead | The page should only show what I chose, from the first day. |
| Four layers with interfaces for the outside world | The project will grow and go to a server. The rules can be tested without a database, and a piece can change without touching the others. |
| One API, not microservices | One person and one database. Microservices would only add work. |
| Covers come from the article page | The images inside feeds are often missing, small, or a chart. |
| Plain SQL with `JdbcClient`, not JPA | There are two tables. The SQL is short, and it's good to see it. |
| No Redis and no Kafka | One user and a few feeds don't need them. |
| Private, so no sitemap and no SEO | Only I read it, behind a login. Search engines are asked not to list it. |
| One account, and signing up works once | Only I read it. With more people, every source and topic would need an owner. |
| The login is saved in PostgreSQL, not in a JWT | A saved login can be ended at once, by logging out or with a new password. A JWT works until it expires. |
| A forgotten password is changed with a command on the server | No email service to pay for and protect. Who can use the server is the owner. |
| Only runs on my computer for now | It needs HTTPS and backups before it goes to the VPS. See [SECURITY.md](SECURITY.md). |

## Next

Use version 0.1 for a week first. Then choose **one** item, starting with what bothered you most.

### 0.2: calmer

- [ ] **Calm filter:** words to hide, edited in Settings. Keep a list of what was hidden, because "kill a process" is not bad news.
- [x] One edition for each day, shared between topics
- [x] Topics with their own pages, managed in Settings
- [x] Read articles don't come back

### 0.3: ready for the VPS

- [x] Database migrations (Flyway)
- [x] Protection against private addresses and very big downloads
- [x] Health checks, and automatic tests on GitHub
- [x] Not listed by search engines, and pages for errors
- [x] Can be installed on a phone (it needs HTTPS)
- [x] Login with Spring Security, for one account
- [ ] **More SQL tests:** `ApiWithDatabaseTest` uses a real PostgreSQL, but only covers the login and the repeated titles.
- [ ] **Favorites:** articles that are never deleted. The API keeps them, and the page still needs a button.
- [ ] **HTTPS** with Caddy or Nginx in front of the page
- [ ] **Backups** of the database

### Later, maybe

- [ ] A morning email with the edition
- [ ] Newsletters that don't have a feed

### Not planned

Comments, likes, notifications, breaking news, recommendations by algorithm.
