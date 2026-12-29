# Security

Lowtide runs **on your own computer, for one person**. The plan is to host it on a VPS, but it has **no login yet, so don't open it to the internet**.

## What protects it today

| Risk | Protection |
|---|---|
| Other people on the network open it | The three ports only listen on `127.0.0.1` (this computer) |
| A feed sends dangerous HTML | Excerpts are saved as plain text, and React escapes everything it shows |
| A feed sends a dangerous link | Only `http://` and `https://` links are accepted, for articles and for images |
| A feed sends XML that tries to read local files (XXE) | The XML is read with jsoup, which doesn't load external entities |
| SQL injection | Values always go to the database as parameters, never glued into the SQL |
| Someone uses the API to reach private machines (SSRF) | `PublicAddressPolicy` only allows public addresses, and it also checks every redirect |
| A very big or very slow page | Downloads stop at 5 MB or when they take too long to answer |
| Another site shows this page inside its own (clickjacking) | The page sends `X-Frame-Options: DENY` |
| Errors show internal details | The API explains only the errors it expects |
| A problem inside a container | The API and the page don't run as root |

## Known limits

These are acceptable on your own computer, but not on a server:

- **No login.** Anyone who can open the page can change the sources.
- **The database has a default password** (`lowtide`), for local use only.
- **DNS can change between the check and the connection.** An attacker who controls a domain could use that to get past `PublicAddressPolicy`. With a login, only you could try.
- **Images load directly from each site**, so those sites can see your IP address.

## Before putting it online

- [ ] Add a login (Spring Security)
- [ ] Copy `.env.example` to `.env` and choose a strong `DB_PASSWORD`
- [ ] Put Caddy or Nginx in front, with HTTPS, and send it only to the page (port 3000)
- [ ] Keep the three ports on `127.0.0.1`, and open only 80, 443 and SSH in the firewall
- [ ] Limit how often someone can add a source or press "Check now"
- [ ] Schedule backups with `pg_dump`

## Dependencies

Run `npm audit` in `web/` from time to time. On GitHub, turn on Dependabot alerts, which cover both `api/` and `web/`.

## Found a problem?

Please don't open a public issue with the details. Contact the owner of the repository in private.
