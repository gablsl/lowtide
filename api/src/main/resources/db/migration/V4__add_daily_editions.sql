alter table articles add column read_at timestamptz; -- null when it was not read

-- The articles chosen for each day, so the page stays the same until tomorrow.
create table edition_articles (
    edition_date date   not null,
    position     int    not null, -- 1 is the main story
    article_id   bigint not null references articles (id) on delete cascade,

    -- Two requests can fill the edition at the same time. These two rules refuse a repeated place
    -- or a repeated article, so the edition never gets bigger than its size.
    primary key (edition_date, position),
    unique (article_id, edition_date)
);
