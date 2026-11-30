alter table enemy add column solo boolean not null default false;

update enemy set solo = true where code in ('BUFF_DOGE', 'SNOW_DOGE');
