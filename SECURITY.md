# Security

Lowtide runs **on your own computer, for one person**. The plan is to host it on a VPS. It has a login, but **don't open it to the internet before the list at the end is done**.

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
| The page appears on Google | Every answer asks search engines not to list it (`X-Robots-Tag`). This is only a request, and doesn't replace a login |
| Errors show internal details | The API explains only the errors it expects |
| Someone without the login opens a page or calls the API | The API refuses every address except the ones listed in `SecurityConfig`. `proxy.ts` and `requireLogin` do the same for the pages |
| A stranger creates the account first | Signing up works once, and on a server it also asks for `SETUP_CODE` |
| Someone guesses the password | At least 15 characters, and after 5 wrong attempts each new one waits longer, up to 15 minutes |
| Someone finds out which email is right | A wrong email and a wrong password get the same answer, in about the same time |
| The database is stolen | The password is only saved as an Argon2id hash, which is very slow to guess |
| A script in the page tries to steal the login | The cookie is `HttpOnly`, so JavaScript can't read it |
| Another site uses the login of the browser (CSRF) | The cookie is `SameSite=Lax`, Next.js refuses actions that come from another site, and the API only reads a header |
| Someone plants a login before you log in (session fixation) | Every login gets a new token |
| A lost or shared device | Logging out ends the login on the server. `reset-password` ends all of them |
| A problem inside a container | The API and the page don't run as root |

## Known limits

These are acceptable on your own computer, but not on a server:

- **One password and no second step.** Use a password manager and a long password.
- **Someone can make you wait.** The limit of attempts is for everyone together, so a stranger who keeps guessing also blocks a new login. Devices that are already logged in keep working.
- **The tokens are readable in the database.** Who can read the database could use a login that is still open.
- **The database has a default password** (`lowtide`), for local use only.
- **DNS can change between the check and the connection.** An attacker who controls a domain could use that to get past `PublicAddressPolicy`. Only you can try, because adding a source needs the login.
- **Images load directly from each site**, so those sites can see your IP address.

## Before putting it online

- [x] Add a login. `/manifest.webmanifest` and the icons stay open, because the phone asks for them without it
- [ ] Copy `.env.example` to `.env`, and choose a strong `DB_PASSWORD` and a `SETUP_CODE` **before the first start**
- [ ] Put Caddy or Nginx in front, with HTTPS, and send it only to the page (port 3000). The login cookie only works with HTTPS, or on `localhost`
- [ ] When HTTPS works, send `Strict-Transport-Security`, so the browser never uses plain HTTP
- [ ] Add a `Content-Security-Policy`, to limit where scripts can come from. Test the covers, because they come from any site
- [ ] Keep the three ports on `127.0.0.1`, and open only 80, 443 and SSH in the firewall
- [ ] Limit how often someone can add a source or press "Check now"
- [ ] Schedule backups with `pg_dump`, keep them outside the server, and restore one to be sure they work

## Dependencies

Run `npm audit` in `web/` from time to time. On GitHub, turn on Dependabot alerts, which cover both `api/` and `web/`.

## Found a problem?

Please don't open a public issue with the details. Contact the owner of the repository in private.
