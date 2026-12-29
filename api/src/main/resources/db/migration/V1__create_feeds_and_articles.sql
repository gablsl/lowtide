create table feeds (
    id              bigint generated always as identity primary key,
    name            text        not null,
    topic           text        not null,
    url             text        not null unique,
    cover_from_page boolean     not null, -- the feed has no good images, so read them from the article page
    enabled         boolean     not null default true,
    last_checked_at timestamptz,
    last_error      text                  -- null when the last check worked
);

create table articles (
    id           bigint generated always as identity primary key,
    feed_id      bigint      not null references feeds (id) on delete cascade,
    title        text        not null,
    url          text        not null unique, -- this is what prevents duplicates
    excerpt      text        not null,
    image_url    text,
    published_at timestamptz not null
);

create index articles_feed_published_idx
    on articles (feed_id, published_at desc);

insert into feeds (name, topic, url, cover_from_page) values
    ('Spotify Engineering', 'Engineering', 'https://engineering.atspotify.com/feed', true),
    ('Netflix Tech Blog', 'Engineering', 'https://netflixtechblog.com/feed', false),
    ('Kotlin Blog', 'Kotlin & Spring', 'https://blog.jetbrains.com/kotlin/feed/', false),
    ('Spring Blog', 'Kotlin & Spring', 'https://spring.io/blog.atom', false),
    ('Atlas Obscura', 'Travel', 'https://www.atlasobscura.com/feeds/latest', true);
