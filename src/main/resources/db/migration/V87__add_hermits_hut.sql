insert into location (code, name, description, encounter_chance, safehouse) values
    ('HERMITS_HUT', 'Hermit''s Hut',
     'A crooked hut wedged between the rocks below the pass. A fire crackles, a kettle sings and the wind cannot get in. Nothing climbs this far down to bonk you.',
     0, true);

insert into location_exit (location_code, direction, target_code) values
    ('BONK_PASS',   'SOUTH', 'HERMITS_HUT'),
    ('HERMITS_HUT', 'NORTH', 'BONK_PASS');

insert into exit_hotspot (location_code, direction, x, y) values
    ('BONK_PASS',   'SOUTH', 47, 88),
    ('HERMITS_HUT', 'NORTH', 50, 14);

update npc
set location_code = 'HERMITS_HUT', x = 58, y = 62
where code = 'HERMIT_DOGE';

update dialogue_line
set text = 'Not many doges climb down to my hut. Sit by the fire, the wind cannot follow you here. Such warm.'
where node_code = 'HERMIT_GREETING';

update quest
set offer_text = 'Something huge lives on the peak above. White fur, bad mood. It gets angrier when hurt, so hit it hard and do not stop. Bonk the Snow Doge and I can finally sleep.',
    in_progress_text = 'Still roaring up there. I can hear it down here by the fire. Very loud, much no sleep.'
where code = 'YETI_HUNT';
