create table doodles(slot text primary key check (length(slot) >= 18), img text not null check (length(img) < 2000000));
alter table doodles enable row level security;
create function send_doodle(s text, i text) returns void language sql security definer set search_path = public as
$$ insert into doodles values (s, i) on conflict (slot) do update set img = excluded.img $$;
create function get_doodle(s text) returns text language sql security definer set search_path = public as
$$ select img from doodles where slot = s $$;
