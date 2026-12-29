-- The first sources. They are added only while the table is empty,
-- so a source you remove in Settings does not come back.
insert into feeds (name, topic, url, cover_from_page)
select name, topic, url, cover_from_page
from (values
    ('Spotify Engineering', 'Engineering', 'https://engineering.atspotify.com/feed', true),
    ('Netflix Tech Blog', 'Engineering', 'https://netflixtechblog.com/feed', false),
    ('Kotlin Blog', 'Kotlin & Spring', 'https://blog.jetbrains.com/kotlin/feed/', false),
    ('Spring Blog', 'Kotlin & Spring', 'https://spring.io/blog.atom', false),
    ('Atlas Obscura', 'Travel', 'https://www.atlasobscura.com/feeds/latest', true)
) as first_feeds (name, topic, url, cover_from_page)
where not exists (select 1 from feeds);
