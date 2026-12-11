alter table location add column rest_spot boolean not null default false;

update location set rest_spot = true where code = 'CHEEMS_DOGHOUSE';
