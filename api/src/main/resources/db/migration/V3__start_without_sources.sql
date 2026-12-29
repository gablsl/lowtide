-- V1 adds five example sources. The reader now chooses the first ones on the welcome screen.
-- In a new database nothing was checked yet, so all five go. In a database already in use
-- they were checked at least once, so they stay: they may be sources the reader wants.
delete from feeds
where last_checked_at is null
  and url in (
    'https://engineering.atspotify.com/feed',
    'https://netflixtechblog.com/feed',
    'https://blog.jetbrains.com/kotlin/feed/',
    'https://spring.io/blog.atom',
    'https://www.atlasobscura.com/feeds/latest'
  );
