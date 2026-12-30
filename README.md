# Cheems Quest

[![CI](https://github.com/Varant5/Cheems-Quest/actions/workflows/ci.yml/badge.svg)](https://github.com/Varant5/Cheems-Quest/actions/workflows/ci.yml)
![Java 25](https://img.shields.io/badge/Java-25-orange)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-336791)

A turn-based RPG played over a REST API, with a pixel-art browser client served by the same app. You are Cheems,
a small dog with a big stick. Explore the world, bonk Karens, level up, collect loot and finish quests. Much bonk.
Very API.

![A wizard Cheems fighting two mountain goats on Bonk Pass](docs/screenshots/fight.gif)

| Exploring | Fighting |
|---|---|
| ![The market square with an NPC, exits, the HUD and the minimap](docs/screenshots/explore.webp) | ![Flame Circle burning two goats, with the skill bar below the scene](docs/screenshots/fight.webp) |
| **World map** | **Skill tree** |
| ![The world map with floors, markers and locked exits](docs/screenshots/map.webp) | ![The wizard skill tree with fire, water, earth and lightning branches](docs/screenshots/skill-tree.webp) |

<p align="center"><img src="docs/screenshots/mobile.webp" alt="The stacked phone layout" width="260"></p>

```text
POST /api/characters/{id}/encounter/action  {"skill": "BONK"}

"Cheems uses Bonk!",
"Neighbor's Lil Doge loses 5 HP.",
"Neighbor's Lil Doge is down!",
"VICTORY! Cheems earns much respect.",
"Cheems gains 8 EXP.",
"Loot! Neighbor's Lil Doge drops Very Stick (COMMON)."
```

## Features

- **Three classes**: Bonk Knight (strength), Such Wizard (intelligence) and Sneaky Doge (agility), each with its own scaling, skill tree and class-locked gear.
- **Turn-based combat** with thirty-three class skills, physical and magic damage, four elements with resistances and reactions (shock, steam, mud, magma and more), charged skills, skill ranks, dodging, critical hits, area attacks, multi-enemy fights and over twenty status effects. Enemy skills can have cooldowns, grant an extra move or summon a new enemy mid-fight.
- **Tactical enemy AI**: weighted skill tables per enemy, adjusted to the fight. Enemies do not re-poison a poisoned Cheems and go for a finishing bite when HP runs low. Bosses switch to a new skill set when their HP drops below a threshold. Every enemy picks its next move a turn ahead and shows it above its head (an attack, a status it will inflict, a power-up or a call for help), and it keeps its word unless it is stunned, enrages into a new phase or the move is no longer possible, so stunning a foe that is about to cast is a real choice.
- **World map** of twenty-five locations in four regions, with random encounters (packs of up to three enemies from level 3, two before that, while bosses always fight alone), exits gated by level, quest or key item, fog of war over unexplored places, a safe home where Cheems naps to full HP, safehouses linked by waypoints where Cheems wakes up after fainting, and a monk who heals for gold.
- **Seeded dungeons**: Bonk Mines, the Forbidden Archive and the Bork Bank Vault are generated anew for every run from a shareable seed (same seed, same tunnels). Pick a path through layers of fights, elite packs, treasure and rest rooms down to a boss, with loot that is only yours if you get out alive.
- **Progression**: experience, levels, five attributes and a branching skill tree. Every level after the first gives
  two attribute points to spend on strength, agility, intelligence, vitality or luck, and a skill point for a new
  active skill or a passive bonus. Both can be reset in any safehouse for gold.
- **Balance tested by simulation**: thousands of simulated fights per class and level check that every area is winnable but not free.
- **Items and equipment** in eight slots (head, neck, body, weapon, off-hand, gloves, boots, ring), one- and two-handed weapons and rarities from COMMON to LEGENDARY, where legendaries bend the rules (a stun chance on Bonk, cheaper spells, a frost aura).
- **Weighted loot tables** with a drop chance per enemy, plus gold drops.
- **Gold economy**: sell loot, buy food that heals, mana and stamina potions for long fights, Lucky Dice, Doge Coins and elemental off-hands for wizards in the shops of the doghouse, the market square and the Monk's Nook.
- **Crafting** at the doghouse workbench: turn sticks, fur, crystals, ancient pages and boss trophies into better gear, up to a legendary necklace, a legendary grimoire and a legendary stiletto.
- **Quests** to defeat enemies, visit places, find items or clear a dungeon, taken from and reported back to NPCs, with EXP or item rewards and follow-up quests that unlock in a chain.
- **Accounts** with JWT authentication. Players can only touch their own characters.
- **Browser client**: a single static page in plain HTML, CSS and JavaScript, served by Spring Boot itself.
  Every location is a pixel-art scene with clickable signposts for exits, and fights play out on the scene itself.
  Cheems stands in the scene and walks wherever you click, smaller the further back he goes. Every location has a
  small graph of its roads, stairs and bridges in `assets/scene-paths.js`, and he takes the shortest way along it
  (Dijkstra), so clicking the far exit of the swamp sends him down the steps and over the boardwalk. Clicking an exit,
  an NPC or a shop sends him there first, and he steps into the next place on the road by the exit that leads back.
  Leaving, he walks off the edge of the scene, fades into the distance or melts away on the stairs.
  Opening the game with `?debug=scene` draws the graph over the scene.
  `ScenePathsTest` keeps the graphs honest: every location has one, every link and named spot points at a real
  node, each graph is connected, and no exit, NPC or shop marker from the database sits more than a third of the
  scene away from a road.
  Each skill is animated from a small table of moves (wind-up, dash, projectile, chain, blink behind the target,
  strike from the sky, screen tint) plus an impact picked by its element, so a new skill needs a table row and
  a few sprites rather than new animation code. Enemies idle in their own way (bats flutter, the lich hovers, bosses
  sway, small doges hop, the soggy shibe shivers, the gargoyle stays stone still), heavy bosses barely budge when
  hit, and bosses swap to pose sprites for their signature attacks and phase change.
- **OpenAPI docs** with Swagger UI.

## Quick start

Requirements: Docker.

```bash
docker compose up --build
```

Open <http://localhost:8080>, register and play in the browser. Move by clicking the signposts on the scene or with `WASD` / arrow keys,
fight with learned skills on `1`-`5`, use food, a potion or Lucky Dice mid-fight with `6`+, click an enemy to target it.
The scene fills the screen with the character, the place and the adventure log laid over it and a menu bar below.
Open the inventory with `I`, the quests with `J`, the skill tree with `K`, the attributes with `C`, the world map with `M`
and the whole log with `L`; `Esc` or a click beside it closes the side panel, which also shows the combat stats of the worn gear. Click the stall or the anvil in the doghouse to shop and craft, and the passage in Echo Cave to enter Bonk Mines.

Prefer raw HTTP? Swagger UI lives at <http://localhost:8080/swagger-ui.html>: register, click **Authorize**,
paste the token and call the endpoints directly.

Port 8080 taken? Run `APP_PORT=8081 docker compose up --build` instead.

## Example session

```bash
# 1. Register and keep the token
curl -s -X POST localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username": "bonk_master", "password": "much-secret-very-safe"}'
# {"accessToken":"eyJraWQiOi...","tokenType":"Bearer","expiresIn":3600,"username":"bonk_master"}

TOKEN=eyJraWQiOi...

# 2. Create a character
curl -s -X POST localhost:8080/api/characters \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"name": "Cheems", "characterClass": "WARRIOR"}'
# {"id":"6b2f1290-...","name":"Cheems","characterClass":"WARRIOR","level":1,"hp":60,"maxHp":60,
#  "stats":{"physicalAttack":12,"magicAttack":2,"physicalDefense":1,"magicDefense":0,"dodgePercent":3,"critPercent":10,
#   "attributes":{"strength":5,"agility":3,"intelligence":1,"vitality":5,"luck":2},
#   "mainAttribute":"STRENGTH","attributePoints":0},
#  "location":{"code":"CHEEMS_DOGHOUSE","exits":[{"direction":"NORTH","target":null,"name":"???",
#   "discovered":false,"requirements":[]}, ...], ...}}

# 3. Walk into danger
curl -s -X POST localhost:8080/api/characters/$ID/move \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"direction": "EAST"}'
# {"message":"You enter Karen's Basement. Neighbor's Lil Doge blocks the path!",
#  "encounter":{"status":"PLAYER_TURN","enemies":[{"position":0,"name":"Neighbor's Lil Doge","hp":20,"maxHp":20}]}, ...}

# 4. Fight
curl -s -X POST localhost:8080/api/characters/$ID/encounter/action \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"skill": "BONK"}'
# {"events":[{"type":"SKILL","skill":"BONK","actor":-1,"target":null,"amount":0,"text":"Cheems uses Bonk!", ...},
#            {"type":"HIT","actor":-1,"target":0,"amount":12,"text":"Neighbor's Lil Doge loses 12 HP.", ...}, ...],
#  "log":["Cheems uses Bonk!","Neighbor's Lil Doge loses 12 HP.",
#         "Neighbor's Lil Doge uses Bite!","Cheems loses 9 HP."],
#  "status":"PLAYER_TURN","hp":51, ...}
```

## API

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create an account, returns a JWT |
| POST | `/api/auth/login` | Exchange credentials for a JWT |
| GET | `/api/classes` | Classes with their main attribute, starting attributes and stats |
| GET | `/api/characters` | List my characters |
| POST | `/api/characters` | Create a character of a class (`WARRIOR`, `MAGE` or `ROGUE`, warrior by default) |
| GET | `/api/characters/{id}` | Stats and current location |
| GET | `/api/characters/{id}/map` | Explored locations on a grid with markers for quests, shops, healers and workbenches, unexplored neighbours shown as ??? |
| POST | `/api/characters/{id}/move` | Move `NORTH`, `SOUTH`, `EAST` or `WEST`, may start a fight |
| POST | `/api/characters/{id}/travel` | Take the waypoint from a safehouse to another visited safehouse, no fights on the way |
| GET | `/api/characters/{id}/encounter` | Current fight |
| POST | `/api/characters/{id}/encounter/action` | Use a learned skill such as `BONK` or `STONKS` (optionally on a `target`), or a consumable `item` |
| GET | `/api/characters/{id}/attributes` | Attributes with and without gear, free points and combat stats |
| POST | `/api/characters/{id}/attributes/allocate` | Spend attribute points, e.g. `{"strength": 1, "vitality": 1}` |
| POST | `/api/characters/{id}/attributes/reset` | Take back all attribute points in a safehouse for 20 gold per point |
| GET | `/api/characters/{id}/skill-tree` | Talents with their state, links and free skill points |
| POST | `/api/characters/{id}/skill-tree/learn` | Spend a skill point on a talent next to a learned one |
| POST | `/api/characters/{id}/skill-tree/reset` | Forget all talents in a safehouse for 25 gold per spent point |
| GET | `/api/characters/{id}/inventory` | Items and stats with equipment |
| POST | `/api/characters/{id}/inventory/{itemId}/equip` | Equip an item |
| POST | `/api/characters/{id}/inventory/{itemId}/unequip` | Unequip an item |
| POST | `/api/characters/{id}/inventory/{itemId}/use` | Use a consumable (Cheemsburger, Doge Coin) |
| POST | `/api/characters/{id}/inventory/sell` | Sell unequipped copies of an item for gold (key items cannot be sold) |
| GET | `/api/characters/{id}/shop` | Offers of the shop in the current location |
| POST | `/api/characters/{id}/shop/buy` | Buy items for gold |
| GET | `/api/characters/{id}/workbench` | Recipes with owned ingredients and how many can be crafted |
| POST | `/api/characters/{id}/workbench/craft` | Craft items from unequipped ingredients |
| POST | `/api/characters/{id}/heal` | Pay the healer in the current location for missing HP (partial if gold runs out) |
| GET | `/api/characters/{id}/quests` | Quest log: taken quests plus those of givers in visited places |
| POST | `/api/characters/{id}/npcs/{npc}/talk` | Start talking to an NPC in the current location |
| POST | `/api/characters/{id}/npcs/{npc}/answer` | Pick an answer; some accept or turn in a quest |
| GET | `/api/dungeons` | Dungeons with their entrance and required level |
| POST | `/api/characters/{id}/dungeon` | Enter a dungeon at its entrance, with an optional `seed` (0 to 999 999 999) |
| GET | `/api/characters/{id}/dungeon` | Active run: rooms per layer (hidden ones beyond the next layer), bag and seed |
| POST | `/api/characters/{id}/dungeon/rooms/{roomId}` | Enter an available room: fight, treasure or rest |
| POST | `/api/characters/{id}/dungeon/abandon` | Leave the dungeon, keeping the bag only from a rest room |

Errors use [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457):
`400` validation, `401` missing or invalid token, `403` someone else's character,
`404` unknown resource, `409` game rule violations such as walking into a wall or leaving a fight.

## Architecture

```mermaid
flowchart LR
    client([Browser client / Swagger UI / curl]) --> security

    subgraph app [Spring Boot application]
        security[Spring Security<br/>JWT resource server] --> api
        api[api<br/>controllers, DTOs,<br/>error handling] --> domain
        domain[domain<br/>services, event listeners] --> persistence
        domain --> engine
        persistence[persistence<br/>JPA entities, repositories]
        engine[engine<br/>pure Java: combat, attributes,<br/>skills, skill tree, AI, loot, progression]
        console[console<br/>terminal client] --> engine
    end

    persistence --> db[(PostgreSQL<br/>Flyway migrations)]
```

The layers are enforced by [ArchUnit tests](src/test/java/com/cheemsquest/ArchitectureTest.java):
`engine` depends on nothing but the JDK, `persistence` is reachable only from `domain`, and nothing depends on `api`.

### Design highlights

- **Framework-free engine.** Combat, skills, AI, loot and leveling are plain Java, unit-tested with an injected
  `RandomGenerator` so every roll is deterministic in tests. The same engine powers a
  [terminal client](src/main/java/com/cheemsquest/console/ConsoleGame.java).
- **Strategy pattern for skills.** Player and enemy skills implement one `Skill` interface, from a reliable
  `Bonk` to `StunningRespect`, which trades damage for a stun, and `Stonks`, which pays gold for the finishing blow.
  Magic enemies reuse the wizard's spells. Area skills go through `DamageFormula.sweep`, which scales the target's
  defense by the same multiplier as the attack, so a 0.6x spin deals 60% of a normal hit instead of being eaten by flat
  armor. A skill can name a status that blocks it, which is how Mana Nap refuses to run twice in a row.
- **Skill tree as a graph.** `SkillTree` is an undirected graph rooted at Bonk. A talent can be learned next to
  any learned one, so loops give several paths to the strongest skills, and the builder rejects talents that cannot
  be reached. Only learned talents are stored: free points are derived from the level, and passives feed into stats
  and rewards.
- **Attributes are a pure function away from combat.** A character stores only the points it spent and the Doge Coins
  it ate. `ScalingProfile` turns attributes plus gear and talent bonuses into `CombatStats`, the only numbers the
  battle engine sees, and each class is just a different profile. Free points, like skill points,
  are derived from the level.
- **Balance as a test.** `BalanceSimulationTest` loads the real enemies and items from the Flyway seeds, builds a typical
  character of every class for each level (attribute pattern, talent path, gear per stage, tactics) and plays about
  200 000 seeded fights in a few seconds. Every scenario has a target win-rate band per class, so a seed change that
  makes Buff Doge trivial or a library pack deadly fails the build. The simulation found real design bugs: area skills
  that lost to single-target ones because flat defense ate their low multipliers, a heal that let the wizard loop
  forever against bosses, a rogue with no answer to a pack of three spellcasters, and a Shank whose stacking bleed
  melted bosses until it was cut from a quarter to a fifth of attack.
- **State pattern for battles.** A sealed `BattleState` hierarchy (`PlayerTurn`, `EnemyTurn`, `Victory`, `Defeat`)
  rejects illegal moves such as acting after the fight is over.
- **Stateless encounters.** The battle is rebuilt from the database on every request and saved with optimistic
  locking, so two parallel actions cannot both hit the same enemy.
- **Spring events for rewards and quests.** Winning a fight publishes one `EnemyDefeatedEvent`. Separate ordered listeners
  grant EXP, roll loot and count quest kills, so adding a new reward type does not touch combat code.
  Moving and receiving items publish `LocationEnteredEvent` and `ItemAcquiredEvent`, and one quest listener
  turns all three into progress for typed objectives.
- **Dungeons are derived, not stored.** A run saves only its seed, the generator version and the rooms cleared so far.
  `DungeonGenerator` rebuilds the layout from the seed on every request. Its output is pinned by a golden test and checked
  against the dungeon rules for 1000 seeds, and bumping `DungeonGenerator.VERSION` makes older runs refuse to load
  instead of silently turning into different tunnels. Seeds pass through a SplitMix64 mixer first, because
  `java.util.Random` gives nearly the same first roll for neighbouring seeds.
- **Gear that changes the rules, as data.** Item bonuses live in `item_passive` rows of the same `PassiveEffect` enum
  that talents use. Most of them are numbers that feed into stats, but some map to an engine `Perk`: a stun chance on
  Bonk, cheaper spells, a frost aura that slows attackers, stronger elemental reactions or a fight that starts in the
  shadows. A wizard's weapon and off-hand also decide which elements the `Loadout` can channel, and a spell whose element
  is missing is refused by the server and grayed out in the skill bar, so new legendaries and element locks need a
  migration, not new code paths.
- **Reusable weighted tables.** One `WeightedTable` drives enemy AI, encounter spawns, loot drops, dungeon rooms and treasure.
- **Data-driven world.** Locations, exits, enemies, items, loot and quests are seeded by Flyway migrations.
  `ArtCoverageTest` checks the seeds and enums against the image folders, so a new item, enemy, talent, status or
  NPC without a picture fails the build instead of showing a placeholder in the game. Pixel art is drawn sharp only
  where the browser enlarges it (the scene and fighters on big screens), and smoothed wherever it is shrunk, like
  inventory icons or phone fights.
  The map has no stored coordinates: `WorldLayout` walks the exits from home and places every location on a grid,
  rejecting worlds whose exits overlap or do not fit.
- **Ownership checks.** `@PreAuthorize` on every character endpoint asks the domain whether the character belongs
  to the player from the token.

```mermaid
sequenceDiagram
    participant C as Client
    participant E as EncounterService
    participant B as Battle (engine)
    participant L as Listeners
    C->>E: POST /encounter/action {"skill": "BITE"}
    E->>B: rebuild from DB, play round
    B-->>E: VICTORY + combat log
    E->>L: publish EnemyDefeatedEvent
    L-->>E: EXP, level up, loot, quest progress
    E-->>C: log + new state
```

## The world

```text
    Bonk Peak                                                       Buff Doge Tower
        |                                                                 |
    [lvl 5]                                                           [lvl 3]
        |                                                                 |
   Echo Cave --[Headlamp Hat]-- Bonk Pass --[Leg Day]-- Much Swamp ---- Soggy Grove ---- Wow Forest
       :                                                                                      |
  {Bonk Mines}                                                                       Cheems' Doghouse ---- Karen's Basement
```

North of Buff Doge Tower, through the magic mirror, lies the library region:

```text
  Village Gate --[lvl 8]-- Shady Path                                                                   Forbidden Section  ..  {Forbidden Archive}
                                |                                                                               |
                                |                                                                        [Very Overdue]
                                |                                                                               |
                           Mossy Glade --[Library Card]-- Wowbrary Hall ---- Endless Stacks --[lvl 7]-- Much Reading Room
                                |                                                                               |
                        [lvl 6, Leg Day]                                                                   Monk's Nook
                                |
                         Buff Doge Tower
```

West of Shady Path, behind a level 8 gate, lies the village, home of the sneaky doges:

```text
 Very Back Alley ---- Much Market Square
                              |
                        Village Gate ---- Shady Path
```

On the Market Square nobody fights, and Fence Doge sells goods that fell off a cart, among them the Bandit Mask
for rogues. Every shop can have its own shopkeeper with a name, a portrait and a greeting. In the Back Alley
pickpockets and the town watch roam, and a Hooded Doge drops hints about doges who work in the shadows.

The Hooded Doge recruits for the thieves' guild from level 8: three Stolen Purses taken off the pickpockets buy a
Guild Token, which opens the cellar hatch in the alley. Below lies the Much Sneaky Den (-1), where the Guild Master
hands out the next jobs: keeping the town watch busy and, from level 9, the heist on the Bork Bank.

Buff Doge Tower is the first location with floors. Its reception stands on the world map, the rest is
reached by stairs (R / F):

```text
 +2   Weight Room
 +1   Fitness Floor
  0   Buff Doge Tower (reception) ---- Tower Office
 -1   Tower Basement
```

The map shows the floor Cheems stands on as tiles with a picture of each place, and a ⇅ marks a location with stairs.
Icons on the tiles show where someone has a quest (❗) or waits for a report (❓) and where to find a shop, the
healer or a workbench. Floors above and below show through as faded tiles, and the floor chips or a stair arrow switch
the map to another floor. A minimap in the corner of the scene shows the places around Cheems and opens the full map.

Every quest comes from an NPC, and the quest log only lists quests already taken and those of givers in places
Cheems has visited, sorted into Active, Available, Completed and All. Neighbor Doge lives in the doghouse next door
and hands out the first two. A ! over an NPC means a quest to take, a ? means one
to report back. Simple quest givers need no dialogue tree: a quest row holds
what Cheems asks and what the giver says when offering it, while it is in progress, when Cheems is too weak and on
turn-in, and the giver's greeting lists those answers on its own. Owner Doge in the Tower Office has a hand-written
tree: he hands out Never Skip Leg Day once Cheems is strong enough, takes the report back and pays out, and greets
regulars with a random line. The basement opens once the quest is accepted, the gym floors need the Gym Card he gives
as a reward. Dialogues live in the database (`dialogue_node`, `dialogue_line`, `dialogue_choice`), so new NPCs need
no code. Only the doghouse is a nap spot that restores HP.

Five safe places are **safehouses**: Cheems' Doghouse, the Buff Doge Tower reception, the Monk's Nook, the Much
Market Square and the Hermit's Hut below Bonk Pass. A ⛺ marks them on the map. From any safehouse Cheems can take the waypoint to another one he has
already found, with no fights on the way. The last safehouse he entered is where he wakes up after fainting, and
attributes and talents can be reset in any of them.

Shops sell food in three sizes (Cheemsburger 30 HP, Double Cheemsburger 80 HP, Much Feast Platter 160 HP) and
potions for the class resource: Blue Bork Soda and Galaxy Brain Juice for wizards' mana, Energy Bone and Zoomies Drink
for stamina. Mana and stamina refill between fights, so potions only work mid-fight, cost the turn and are refused
when the pool is already full or the drink is for the other resource. The doghouse sells the small ones, the market
square the big food and stamina, and Monk Doge in the Monk's Nook keeps a stall for wizards next to his tea.

Gated exits only open when Cheems reaches a level, finishes a quest or carries an item. {Bonk Mines} and
{Forbidden Archive} are dungeons entered from Echo Cave and the Forbidden Section. The way back is always open.

The Library Card is a **key item**: it cannot be sold, so a gate opened by a one-time quest reward stays open.
In **Monk's Nook** nobody fights, but unlike the doghouse it does not heal for free: the monk pours tea for
2 gold per missing HP and heals only as much as Cheems can pay for.

| Enemy | HP | Fights with | Found in | Drops |
|---|---|---|---|---|
| Neighbor's Lil Doge | 20 | bites and bonks | Wow Forest, Karen's Basement, Soggy Grove, Much Swamp | Very Stick, Comfy Hoodie, Spiky Collar, Gardening Gloves, Plastic Ring |
| Wild Karen Doge | 35 | bonks, the occasional bite | Karen's Basement, Wow Forest | Karen's Wig, Tinfoil Hat, Sneaky Dagger, Spiky Collar, Fluffy Slippers |
| Soggy Shibe | 32 | magic Toxic Drool that poisons | Soggy Grove, Much Swamp, Bonk Pass | Soggy Raincoat, Star Wand, Doge Fur, Rubber Boots |
| Buff Doge (boss) | 155 | Flex (the next hit deals 60% more) and Protein Shake (heals 20%, rests 4 turns), then Leg Day Stomp (1.4x, 40% stun) below half HP | Tower Basement | Buff Harness, Stonks Helmet |
| Mountain Goat Doge | 60 | stunning headbutts, thick hide | Bonk Pass, Echo Cave, Bonk Mines | Headlamp Hat, Comfy Wizard Robe, Spiky Collar, Climbing Boots |
| Fitness Doge | 70 | Quick Steps: an extra move right away, then 3 turns of rest; dodges 15% | Fitness Floor | Cheemsburger, Doge Fur, Green Crystal, Boxing Gloves, Running Shoes |
| Influencer Doge | 45 | Flashing Light blinds (the next attack misses, items still work; after that Cheems wears shades for 2 turns), Fame calls a fan once per fight | Fitness Floor, Weight Room | Lucky Dice, Blue Crystal, Spiky Collar, Ring Light |
| New Year New Me Doge | 40 | Carnet Toss: bleeding that stacks up to 3 times | only answers an influencer's Fame, starstruck for a turn | Cheemsburger, Doge Fur |
| Upperpart Doge | 160 | Hammerfist: big hit, 50% stun, but stuns itself and is left wide open (next hit crits) | Weight Room | Red Crystal, Spiky Collar, Buff Harness, Gym Membership Ring |
| Cave Bat Shibe | 45 | magic drool, dodges 15% of hits | Echo Cave, Bonk Mines | Bat Fang Necklace, Shadow Cloak, Headlamp Hat, Bat Wing Gloves, Static Scarf |
| Abominable Snow Doge (boss) | 180 | magic Frost Breath once below half HP | Bonk Peak | Yeti Fur Coat, Galaxy Staff, Frost Bone, Snow Stalker Boots |
| Gold Digger Doge (boss) | 195 | bonks and spins | bottom of Bonk Mines | Venom Fang, Golden Pendant, Prospector Gauntlets, Gold Nugget Ring, 70 to 110 gold |
| Mushroom Shibe | 80 | poisonous spores, bonks | Mossy Glade | crystals, Doge Fur |
| Pixie Doge | 55 | Bork Bolt, Brain Freeze, dodges 20% | Mossy Glade | crystals, Doge Fur, Raincloud Boots |
| Haunted Book Doge | 70 | Bork Bolt, bites | library, Forbidden Archive | Ancient Page, Bookmark Shiv, Reading Glasses |
| Shushing Librarian | 95 | bonks, freezing "shhh" | library, Forbidden Archive | Ancient Page, Reading Glasses, Starry Robe, Slippers of Silence |
| Apprentice Corgi Mage | 65 | Bork Bolt, Such Fireball | library, Forbidden Archive | Ancient Page, Wizard Hat, Owl Feather Quill, Ember Ring |
| Arcane Gargoyle | 140 | heavy bonks, stone skin but weak to magic | Much Reading Room, Forbidden Section | Encyclopedia Bonk, Mana Crystal Amulet, Pebble Gauntlets |
| Head Librarian (boss) | 355 | bonks, then bites, headbutts and spells once below half HP | Much Reading Room | class weapons, Starry Robe, Home Run Ball |
| Skeleton Doge | 75 | Bone Bonk, Wrist Toss (may stun) | Forbidden Archive, raised by the Lich | Ancient Page, Blue Crystal |
| Lich Doge (boss) | 350 | bonks and drool, then bites, fireballs and raises a Skeleton Doge below 40% HP | bottom of Forbidden Archive | Lich Phylactery (50%) |
| Pickpocket Shibe | 60 | sneaky and double nibbles, dodges 20% | Back Alley | Stolen Purse, Lucky Dice, Doge Fur, Bandit Mask, Pickpocket Gloves |
| Town Watch Doge | 120 | bonks, stunning respect, thick armor | Back Alley | Cheemsburger, Red Crystal, Spiky Collar, Guard Boots |
| Much Rich Banker Doge (boss) | 335 | bonks and paper cuts that bleed, then bites and stunning respect below half HP | bottom of Bork Bank Vault | Golden Vault Key (50%), 150 to 230 gold |

| Quest | Given by | Objective | Requires | Reward |
|---|---|---|---|---|
| Karen Problems | Neighbor Doge, Doghouse | Defeat 3 Wild Karen Doges | - | 60 EXP, Stonks Helmet |
| Much Mystery Smell | Neighbor Doge, Doghouse | Visit Much Swamp | - | 25 EXP, Cheemsburger |
| Manager Material | Trench Coat Doge, Wow Forest | Find 2 Karen's Wigs | - | 80 EXP, Spiky Collar |
| Never Skip Leg Day | Owner Doge, Tower Office | Defeat Buff Doge | Karen Problems, level 3 | 150 EXP, 150 gold, Gym Card |
| The Abominable Snow Doge | Hermit Doge, Hermit's Hut | Defeat the boss on Bonk Peak | Never Skip Leg Day | 300 EXP, Snow Crown |
| Much Deep, Very Dig | Miner Doge, Echo Cave | Clear Bonk Mines | Never Skip Leg Day | 200 EXP, Lucky Dice |
| Much Paperwork | Doorkeeper Doge, Mossy Glade | Defeat 4 Pixie Doges | Never Skip Leg Day | 120 EXP, Library Card |
| Much Lost Pages | Librarian Doge, Wowbrary Hall | Find 5 Ancient Pages | Much Paperwork | 200 EXP, Reading Glasses |
| Very Overdue | Librarian Doge, Wowbrary Hall | Defeat the Head Librarian | Much Lost Pages | 400 EXP, Mana Crystal Amulet |
| Much Forbidden, Very Knowledge | Librarian Doge, Wowbrary Hall | Clear the Forbidden Archive | Very Overdue | 400 EXP, Doge Coin |
| Much Sneaky, Very Recruit | Hooded Doge, Very Back Alley | Find 3 Stolen Purses | level 8 | 250 EXP, 100 gold, Guild Token |
| Watch Out | Guild Master Doge, Much Sneaky Den | Defeat 4 Town Watch Doges | Much Sneaky, Very Recruit | 300 EXP, 150 gold, Lucky Dice |
| Such Heist, Very Vault | Guild Master Doge, Much Sneaky Den | Clear the Bork Bank Vault | Watch Out, level 9 | 450 EXP, 300 gold |

Every quest is taken from and reported back to the NPC who gives it.

## Dungeons

Under Echo Cave lie the **Bonk Mines** (level 4+). Every run digs them anew from a seed: six layers of two or three
rooms, linked by tunnels that never cross. The first layer is always a fight, the fifth always a rest, the last
is the Gold Digger Doge. In between, rooms are rolled from weighted tables, never two elite packs or two rests in a row.
Only the next layer and the boss are visible. Everything else stays dark until Cheems gets closer.

| Room | What happens |
|---|---|
| ⚔️ Fight | A pack from the mine's spawn table. Enemies get +10% HP and EXP and +5% attack per layer |
| 💀 Elite | Same, plus another +80% HP and EXP and +40% attack |
| 💰 Treasure | Gold and an item, rolled from the room's own seed (in the mines, rarely a Goat Horn Amulet) |
| 🔥 Rest | Heals 30% of max HP. The only place to leave the mines safely |
| 👑 Boss | Gold Digger Doge. Beating him clears the mines: 150 EXP and a Golden Pickaxe |

Below the Forbidden Section, the **Forbidden Archive** (level 8+) follows the same rules with seven layers of haunted
books, librarians, corgi mages and the odd skeleton. Its treasure rooms hold Ancient Pages and wizard gear, and the Lich Doge at the
bottom guards the oldest book of all. Clearing it pays 300 EXP and a Mana Crystal Amulet.

From the den of the thieves' guild a tunnel leads into the **Bork Bank Vault** (level 9+), a heist built from three
room types of its own. Each one tests agility: the chance is 25% plus 4% per point of agility (20% to 95%), and the
roll comes from the room's seed, so the same seed with the same agility always ends the same way.

| Room | Success | Failure |
|---|---|---|
| 🔒 Locked chest | The lock gives up: treasure with double gold | The lockpick snaps and the guards attack |
| 🪤 Trap | The tripwire is spotted, nothing happens | A sack of coins hits for 20% of max HP, never below 1 HP |
| 💂 Guard post | Cheems slips by unseen, no fight | A floorboard creaks and the guards attack |

A sneaky doge with plenty of agility skips most guards and empties most chests, while a heavy knight fights his way
through. The Much Rich Banker Doge waits at the bottom and turns nastier below half HP. Clearing the vault pays 350 EXP.

Gold and items found inside go into a **bag**. EXP counts at once, but the bag pays out only when Cheems beats
the boss or walks out from a rest room. Fainting, or fleeing from anywhere else, leaves the bag in the tunnels.
Walking back out before the first room is always safe. When a run ends, a summary lists the loot, the EXP and the
seed, and during a run the corner of the scene names the layer and the kind of room Cheems stands in.
Give a friend your seed and they get the very same mines.

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: enter at Echo Cave (seed)
    ACTIVE --> ACTIVE: clear a room, pick the next tunnel
    ACTIVE --> CLEARED: beat the boss (bag + clear reward)
    ACTIVE --> ABANDONED: leave from a rest room (bag kept)
    ACTIVE --> ABANDONED: flee from any other room (bag lost)
    ACTIVE --> FAILED: faint (bag lost)
    CLEARED --> [*]
    ABANDONED --> [*]
    FAILED --> [*]
```

## Crafting

The workbench in Cheems' Doghouse turns loot into better loot. Recipes take only **unequipped** copies, so the stick
in Cheems' paw is safe. Crafted items count for item quests just like found ones.

| Result | Ingredients | Bonus |
|---|---|---|
| Spiky Stick (RARE weapon) | Very Stick + Spiky Collar | +4 ATK, +1 DEF |
| Fluffy Stick (RARE weapon) | 3× Doge Fur + Very Stick | +10 HP, +3 ATK |
| Such Wow Necklace (LEGENDARY neck) | Red + Blue + Green Crystal + Golden Pendant | +20 HP, +5 ATK, +3 DEF, +10% EXP and gold |
| Mana Crystal Amulet (EPIC neck) | 3× Ancient Page + Blue + Red Crystal | +5 HP, +2 MATK, +3 MDEF |
| Much Wow Grimoire (LEGENDARY wizard weapon) | Galaxy Staff + Lich Phylactery + 5× Ancient Page | +10 MATK, +2 MDEF, +3 INT, all four elements, spells cost 20% less |
| Much Sneak Stiletto (LEGENDARY rogue weapon) | Venom Fang + Golden Vault Key + 5× Stolen Purse | +10 ATK, +1 DEF, +3 AGI, +1 LUCK, starts every fight hidden |
| Legendary Bonk (LEGENDARY two-handed warrior weapon) | Golden Pickaxe + Home Run Ball + 3× Red Crystal | +8 ATK, Bonk stuns 20% of the time |
| Ring of Four Elements (LEGENDARY wizard ring) | Ember Ring + Raincloud Boots + Pebble Gauntlets + Static Scarf | +2 MATK, +1 INT, +30% reaction damage |

Materials cannot be worn or used, only crafted with or sold. Doge Fur drops from Lil Doges and Soggy Shibes.
Crystals come from the Bonk Mines (treasure rooms and a 25% chance after every enemy beaten underground) and from
the creatures of Mossy Glade. Ancient Pages are torn out of the library's enemies and the Forbidden Archive.
The Golden Pendant is in the Gold Digger Doge's hoard (50%) and the Lich Phylactery in the Lich Doge's (50%).
Materials found in a dungeon go into the bag like any other loot. The Grimoire's path runs through the whole game:
a Galaxy Staff from Bonk Peak, pages from the library and the Lich at the bottom of the archive. The Stiletto is the
rogue's answer: the Venom Fang from the bottom of the Bonk Mines, purses lifted in the village alley and the Golden
Vault Key from the Banker Doge (50%). The warrior forges the Legendary Bonk from the Golden Pickaxe and the Home Run
Ball the Head Librarian keeps as a paperweight. Every legendary has an effect of its own, and the Snow Crown from
Bonk Peak chills whoever claws its wearer: 20% chance to slow them for 2 turns. Legendary weapons change the hero's
portrait.

## Classes

The class is picked when creating a character and stays for good. Weapons, off-hands, wizard robes and some gloves,
boots and rings are class-locked, the rest fits everyone, and a legendary weapon shows up on the avatar.
Every wizard weapon and off-hand carries an element and adds 5 to 10% damage to spells of it (the Much Wow
Grimoire carries all four). A spell can only be cast when the weapon or the off-hand carries its element, so a
lightning staff with a water orb means water and lightning spells only. The doghouse shop sells a cheap off-hand for
each element (Matchbox Tome, Water Balloon Orb, Pet Rock, Battery Orb), and four epic pieces (Ember Ring, Raincloud
Boots, Pebble Gauntlets, Static Scarf) add another 10% to one element.
In a fight every enemy card shows its elemental weaknesses and resistances, like a soggy shibe that shrugs off
water but fears lightning, and the skill bar marks which spells the chosen target is weak to or resists.

| Class | Main attribute | Starts with (STR/AGI/INT/VIT/LUCK) | Plays like | Starter weapon |
|---|---|---|---|---|
| Bonk Knight | Strength | 5 / 3 / 1 / 5 / 2 | Most HP and armor. Thicc Fur also shields against spells, Bonking Spin clears packs | Very Stick |
| Such Wizard | Intelligence | 1 / 2 / 5 / 5 / 3 | Magic that ignores armor and strong magic defense, fragile against claws. Mana Nap heals a quarter of max HP, then leaves the wizard drowsy for a turn | Apprentice Wand |
| Sneaky Doge | Agility | 2 / 4 / 1 / 5 / 4 | Agility adds attack and dodges. Crits, poison, bleed and Backstab combos, Smoke Bork stuns a crowd, Yoink picks pockets | Rusty Dagger |

## Attributes

Every character gets two free points per level after the first. Gear and talents can add attributes too.
Every combat number comes from them:

| Attribute | Gives |
|---|---|
| Strength | +2 physical attack each (+1 for the Sneaky Doge), +1 physical defense per 3 |
| Agility | +1% chance to dodge a hit each, up to 30%. The Sneaky Doge also gets +2 physical attack each |
| Intelligence | +2 magic attack each, +1 magic defense per 3 |
| Vitality | +6 max HP each, on top of a base 30 (Such Wizard 32, Sneaky Doge 28) |
| Luck | +1% crit chance each (base 8%, up to 50%), +1% gold and loot chance per 2 |

Physical skills such as Bonk and Bite hit physical attack against physical defense, while magic ones such as
Bork Bolt and Frost Breath use the magic pair, so a thick coat does little against a frosty breath. Defense is
subtracted from every hit, and area skills scale it down with their multiplier. A Doge Coin from the shop adds a
permanent point to the main attribute. Untraining in the doghouse costs 20 gold per point and keeps the Doge Coins.

Enemy stats are tuned with the balance simulation. A typical build of each class (main attribute and vitality in
turns, a fixed talent path, gear found along the way) wins:

| Fight | Level | Bonk Knight | Such Wizard | Sneaky Doge |
|---|---|---|---|---|
| Karen + Lil Doge | 1 | 83% | 76% | 82% |
| Buff Doge | 4 | 63% | 69% | 67% |
| 2 Mountain Goat Doges | 4 | 83% | 80% | 65% |
| Gold Digger Doge | 5 | 83% | 54% | 56% |
| Abominable Snow Doge | 5 | 59% | 52% | 49% |
| Head Librarian | 8 | 74% | 54% | 59% |
| 3 Haunted Books, archive layer 1 | 8 | 88% | 99% | 83% |
| Lich Doge (raises a Skeleton Doge) | 9 | 65% | 63% | 73% |
| 3 Pickpocket Shibes | 9 | 100% | 64% | 95% |
| Much Rich Banker Doge | 9 | 82% | 58% | 67% |
| Lich Doge with every legendary | 10 | 96% | 98% | 100% |
| 3 Haunted Books +40% with every legendary | 10 | 72% | 100% | 98% |

The last two rows are the endgame check: with a legendary weapon, the Snow Crown and the best gloves, boots and rings,
today's bosses are a formality for every class, which leaves room for harder content above them.

The Sneaky Doge is simulated twice: the poison build above and a bleeding build that takes Shank before Critical
Bork and skips Such Wealth. Both have to land in the same bands everywhere. Bleeding is a little stronger against
bosses (Lich Doge 78%) and a little weaker against packs (3 Haunted Books 41%), so neither path is the obvious one.

## Skill trees

Each class starts with its root skill and earns one skill point per level. A talent can be learned when it is linked
to one that is already learned, so the bottom skills can be reached from two sides. A long nap in any safehouse resets
the tree for 25 gold per spent point. All three trees share one shape:

```text
                          [Root]
              /             |                      [Left 1]     [Extra Chonk]    [Such Wealth]
            |               |                |
         [Left 2]       [Middle 2]       [Right 2]
            |            /                  |
    [Critical Bork]     /              [Big Brain]
                      /                 /
           [Bottom left]       [Bottom right]
```

| Spot | Bonk Knight | Such Wizard | Sneaky Doge |
|---|---|---|---|
| Root | Bonk: 1.0x | Bork Bolt: 1.0x magic | Sneaky Nibble: 1.0x, +15% crit |
| Left 1 | Buff Paws: +1 STR | Galaxy Brain: +1 INT | Quick Paws: +1 AGI |
| Left 2 | Bite: 1.6x, 30% miss | Such Fireball: 1.5x magic, 25% miss | Double Nibble: two 0.65x bites |
| Middle 2 | Thicc Fur: +2 DEF, +2 MDEF | Comfy Robe: +2 MDEF | Poison Paw: 0.5x, poison for 3 turns |
| Right 2 | Stonks: 0.8x, +10 gold on a kill | Mana Nap: heals 25% of max HP, drowsy next turn | Lucky Tail: +3 LUCK |
| Bottom left | Bonking Spin: 0.6x to every enemy | Much Zap Storm: 0.6x magic to every enemy | Smoke Bork: 0.5x to every enemy, 30% stun each |
| Right 3 | Big Brain: +5% EXP | Big Brain: +5% EXP | Yoink: 0.8x, steals gold and maybe an item, once per enemy |
| Bottom right | Stunning Respect: 0.5x, 60% stun | Brain Freeze: 0.6x magic, 50% stun | Backstab: 1.0x, 1.7x on a stunned, poisoned or bleeding enemy |

Shared passives: Extra Chonk +2 VIT, Such Wealth +10% gold from fights, Critical Bork +5% crit chance,
Big Brain +5% EXP. Every damaging skill can crit, using the crit chance from luck and talents.

The Sneaky Doge has a twelfth talent: Shank (0.7x, bleeding for 3 turns that stacks up to 3 times) hangs below
Poison Paw, so poison, bleed and Backstab form one combo branch. Yoink takes the place of Big Brain: the stolen gold
is half of what the enemy would drop, and the item is rolled from its own loot table, on top of the normal loot.

## Tech stack

Java 25, Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security with OAuth2 Resource Server),
PostgreSQL 17, Flyway, springdoc-openapi, Lombok,
JUnit 5, AssertJ, MockMvc, Testcontainers, ArchUnit, Docker, GitHub Actions.

## Development

Requirements: JDK 25 and Docker, which runs PostgreSQL for the app and Testcontainers for the tests.

```bash
./mvnw spring-boot:run   # starts only the database container, then the app on :8080
./mvnw verify            # unit, architecture, integration and browser tests + coverage check
```

`verify` writes a JaCoCo report to `target/site/jacoco/index.html` and fails the build when line coverage
drops below 90% overall or below 95% lines / 85% branches in any `engine` package.
CI shows the totals in the run summary and attaches the HTML report.

`verify` also runs `BrowserJourneyIT`, which starts the app on a random port and plays it in headless Chromium with
Playwright: registering, walking, the drawers and dialogs, a shop and an NPC, a fight won on the way north and the
first room of the Bonk Mines. Randomness is pinned with the test `SettableRandom`, so the fight starts and ends the same
way every time. Playwright downloads Chromium on the first run; pass `-De2e.channel=msedge` (or `chrome`) to use an
installed browser instead. A failing journey leaves a screenshot and a trace in `target/e2e`, which CI uploads and
`npx playwright show-trace` replays step by step.

The terminal client needs no database:

```bash
./mvnw compile
java -cp target/classes com.cheemsquest.console.ConsoleGame
```

### Configuration

| Variable | Default | Description |
|---|---|---|
| `JWT_SECRET` | development key | Base64 HMAC key, at least 32 bytes. **Set your own outside local play.** |
| `JWT_TTL` | `1h` | Token lifetime |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | `localhost`, `5432`, `cheemsquest`, `cheems`, `cheems` | Database connection |
| `APP_PORT` | `8080` | Host port used by `docker compose` |

Generate a secret with `openssl rand -base64 48`.

## Project structure

```text
src/main/java/com/cheemsquest
├── api          REST controllers, request DTOs, security and OpenAPI config
├── domain       services, Spring event listeners, views
├── persistence  JPA entities and repositories
├── engine       pure Java game logic (attribute, combat, dungeon, skill, loot, progression, ...)
└── console      terminal client built on the engine
src/main/resources/db/migration   Flyway schema and world data
src/main/resources/static         browser client (index.html, assets/app.css)
└── assets
    ├── app.js          entry module: keyboard shortcuts and start-up
    ├── scene-paths.js  road graphs of every scene
    └── js              native ES modules, no bundler
        ├── core.js     state, DOM and API helpers, the log
        ├── config.js   constants and tables
        ├── auth.js, game.js, world.js        login, characters, loading and moving
        ├── scene.js, walker.js, map.js       scene, walking hero, world map
        ├── combat.js, fx.js, fighters.js     fights, skill effects, fighter animations
        ├── skills.js, tree.js, attributes.js skill bar, skill tree, attributes
        ├── inventory.js, shops.js, quests.js drawer panels
        └── dialogue.js, drawer.js, dungeon.js NPC talk, drawer and dialogs, dungeon runs
```
