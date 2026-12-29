-- Covers now always come from the article page, so this choice is not needed any more.
alter table feeds drop column cover_from_page;

-- The saved articles may have an old, wrong cover. The API brings the newest ones back when it starts.
delete from articles;
