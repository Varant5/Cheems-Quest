alter table item alter column effect type varchar(32);

update item
set effect      = 'PERMANENT_MAIN_ATTRIBUTE',
    description = 'To the moon! Eat it for a permanent +1 to your main attribute. Such investment.'
where effect = 'PERMANENT_ATTACK';
