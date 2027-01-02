alter table articles
    add column favorited_at timestamptz, -- null when it is not a favorite
    add column kept_source  text,
    add column kept_topic   text,
    alter column feed_id drop not null;

-- A favorite stays when its source is removed. Without a source, the article keeps the names it had,
-- and only a favorite can be in this state.
alter table articles add constraint articles_without_feed_are_favorites check (
    feed_id is not null
    or (favorited_at is not null and kept_source is not null and kept_topic is not null)
);

create index articles_favorited_idx
    on articles (favorited_at desc, id desc)
    where favorited_at is not null;
