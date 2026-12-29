create table topics (
    id   bigint generated always as identity primary key,
    name text not null,
    slug text not null unique -- the address of its page, and what makes "Games" and "games" the same topic
);

-- The same rule as slugOf in the API: no accents, lowercase, and "-" in place of anything else.
alter table feeds add column topic_slug text;
update feeds
set topic_slug = trim(both '-' from regexp_replace(
    lower(regexp_replace(normalize(topic, nfd), '[\u0300-\u036f]', '', 'g')),
    '[^a-z0-9]+', '-', 'g'
));

-- A name without any letter from a to z or number still needs an address.
update feeds
set topic_slug = 'topic-' || (select min(same.id) from feeds same where same.topic = feeds.topic)
where topic_slug = '';

-- When a topic was written in different ways, the oldest source decides its name.
insert into topics (name, slug)
select distinct on (topic_slug) trim(topic), topic_slug
from feeds
order by topic_slug, id;

-- No "on delete cascade": a topic with sources can't be deleted, so no source is lost by accident.
alter table feeds add column topic_id bigint references topics (id);
update feeds set topic_id = topics.id from topics where topics.slug = feeds.topic_slug;
alter table feeds alter column topic_id set not null;
create index feeds_topic_idx on feeds (topic_id);

alter table feeds drop column topic_slug, drop column topic;
