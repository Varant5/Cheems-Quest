# Cheems Quest

[![CI](https://github.com/Varant5/Cheems-Quest/actions/workflows/ci.yml/badge.svg)](https://github.com/Varant5/Cheems-Quest/actions/workflows/ci.yml)
![Java 25](https://img.shields.io/badge/Java-25-orange)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-336791)

A turn-based text RPG played entirely over a REST API. You are Cheems, a small dog with a big stick.
Explore the world, bonk Karens, level up, collect loot and finish quests. Much bonk. Very API.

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

- **Turn-based combat** with five skills, physical and magic damage, dodging, critical hits, multi-enemy fights and status effects (poison, stun).
- **Tactical enemy AI**: weighted skill tables per enemy, adjusted to the fight. Enemies do not re-poison a poisoned Cheems and go for a finishing bite when HP runs low. Bosses switch to a new skill set when their HP drops below a threshold.
- **World map** of eight locations in two regions, with random encounters (packs of up to three enemies from level 3, two before that, while bosses always fight alone), exits gated by level, quest or item, fog of war over unexplored places, and a safe home where Cheems naps to full HP.
- **Seeded dungeons**: Bonk Mines are dug anew for every run from a shareable seed (same seed, same tunnels). Pick a path through layers of fights, elite packs, treasure and rest rooms down to a boss, with loot that is only yours if you get out alive.
- **Progression**: experience, levels, five attributes and a branching skill tree. Every level after the first gives
  two attribute points to spend on strength, agility, intelligence, vitality or luck, and a skill point for a new
  active skill or a passive bonus. Both can be reset in the doghouse for gold.
- **Balance tested by simulation**: thousands of simulated fights per level check that every area is winnable but not free.
- **Items and equipment** in four slots, with rarities from COMMON to LEGENDARY.
- **Weighted loot tables** with a drop chance per enemy, plus gold drops.
- **Gold economy**: sell loot, buy Cheemsburgers, Lucky Dice and Doge Coins in the doghouse shop.
- **Crafting** at the doghouse workbench: turn sticks, fur, mine crystals and a boss pendant into better gear, up to a legendary necklace.
- **Quests** to defeat enemies, visit places, find items or clear a dungeon, with EXP or item rewards and follow-up quests that unlock in a chain.
- **Accounts** with JWT authentication. Players can only touch their own characters.
- **Browser client**: a single static page in plain HTML, CSS and JavaScript, served by Spring Boot itself.
  Every location is a pixel-art scene with clickable signposts for exits, and fights play out on the scene itself.
- **OpenAPI docs** with Swagger UI.

## Quick start

Requirements: Docker.

```bash
docker compose up --build
```

Open <http://localhost:8080>, register and play in the browser. Move by clicking the signposts on the scene or with `WASD` / arrow keys,
fight with learned skills on `1`-`5`, use a Cheemsburger or Lucky Dice mid-fight with `6`+, click an enemy to target it.
Open the skill tree with `K`, the attributes with `C` and the world map with `M`. Click the stall or the anvil in the doghouse to shop and craft.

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
  -d '{"name": "Cheems"}'
# {"id":"6b2f1290-...","name":"Cheems","level":1,"hp":60,"maxHp":60,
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
| GET | `/api/characters` | List my characters |
| POST | `/api/characters` | Create a character |
| GET | `/api/characters/{id}` | Stats and current location |
| GET | `/api/characters/{id}/map` | Explored locations on a grid, unexplored neighbours shown as ??? |
| POST | `/api/characters/{id}/move` | Move `NORTH`, `SOUTH`, `EAST` or `WEST`, may start a fight |
| GET | `/api/characters/{id}/encounter` | Current fight |
| POST | `/api/characters/{id}/encounter/action` | Use a learned skill such as `BONK` or `STONKS` (optionally on a `target`), or a consumable `item` |
| GET | `/api/characters/{id}/attributes` | Attributes with and without gear, free points and combat stats |
| POST | `/api/characters/{id}/attributes/allocate` | Spend attribute points, e.g. `{"strength": 1, "vitality": 1}` |
| POST | `/api/characters/{id}/attributes/reset` | Take back all attribute points in the doghouse for 20 gold per point |
| GET | `/api/characters/{id}/skill-tree` | Talents with their state, links and free skill points |
| POST | `/api/characters/{id}/skill-tree/learn` | Spend a skill point on a talent next to a learned one |
| POST | `/api/characters/{id}/skill-tree/reset` | Forget all talents in the doghouse for 25 gold per spent point |
| GET | `/api/characters/{id}/inventory` | Items and stats with equipment |
| POST | `/api/characters/{id}/inventory/{itemId}/equip` | Equip an item |
| POST | `/api/characters/{id}/inventory/{itemId}/unequip` | Unequip an item |
| POST | `/api/characters/{id}/inventory/{itemId}/use` | Use a consumable (Cheemsburger, Doge Coin) |
| POST | `/api/characters/{id}/inventory/sell` | Sell unequipped copies of an item for gold |
| GET | `/api/characters/{id}/shop` | Offers of the shop in the current location |
| POST | `/api/characters/{id}/shop/buy` | Buy items for gold |
| GET | `/api/characters/{id}/workbench` | Recipes with owned ingredients and how many can be crafted |
| POST | `/api/characters/{id}/workbench/craft` | Craft items from unequipped ingredients |
| POST | `/api/characters/{id}/heal` | Pay the healer in the current location for missing HP (partial if gold runs out) |
| GET | `/api/characters/{id}/quests` | Quest log |
| POST | `/api/characters/{id}/quests/{code}/accept` | Accept a quest |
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
- **Skill tree as a graph.** `SkillTree` is an undirected graph rooted at Bonk. A talent can be learned next to
  any learned one, so loops give several paths to the strongest skills, and the builder rejects talents that cannot
  be reached. Only learned talents are stored: free points are derived from the level, and passives feed into stats
  and rewards.
- **Attributes are a pure function away from combat.** A character stores only the points it spent and the Doge Coins
  it ate. `ScalingProfile` turns attributes plus gear and talent bonuses into `CombatStats`, the only numbers the
  battle engine sees, so character classes will just be different profiles. Free points, like skill points,
  are derived from the level.
- **Balance as a test.** `BalanceSimulationTest` loads the real enemies and items from the Flyway seeds, builds a typical
  Cheems for each level and plays 30 000 seeded fights in half a second. Every scenario has a target win-rate band,
  so a seed change that makes Buff Doge trivial or a basement pack deadly fails the build.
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
- **Reusable weighted tables.** One `WeightedTable` drives enemy AI, encounter spawns, loot drops, dungeon rooms and treasure.
- **Data-driven world.** Locations, exits, enemies, items, loot and quests are seeded by Flyway migrations.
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
    Bonk Peak                                     Buff Doge Tower
        |                                                |
    [lvl 5]                                          [lvl 3]
        |                                                |
   Echo Cave --[Headlamp Hat]-- Bonk Pass --[Leg Day]-- Much Swamp ---- Wow Forest
       :                                                                     |
  {Bonk Mines}                                                     Cheems' Doghouse ---- Karen's Basement
```

Gated exits only open when Cheems reaches a level, finishes a quest or carries an item. {Bonk Mines} is the dungeon entered from Echo Cave.
The way back is always open.

| Enemy | HP | Fights with | Found in | Drops |
|---|---|---|---|---|
| Neighbor's Lil Doge | 20 | bites and bonks | Wow Forest, Karen's Basement, Much Swamp | Very Stick, Spiky Collar |
| Wild Karen Doge | 35 | bonks, the occasional bite | Karen's Basement, Wow Forest | Karen's Wig, Spiky Collar |
| Soggy Shibe | 32 | magic Toxic Drool that poisons | Much Swamp, Bonk Pass | Soggy Raincoat, Spiky Collar |
| Buff Doge | 115 | heavy bonks | Buff Doge Tower | Buff Harness, Stonks Helmet, Legendary Bonk |
| Mountain Goat Doge | 60 | stunning headbutts, thick hide | Bonk Pass, Echo Cave, Bonk Mines | Headlamp Hat, Spiky Collar |
| Cave Bat Shibe | 45 | magic drool, dodges 15% of hits | Echo Cave, Bonk Mines | Bat Fang Necklace, Headlamp Hat |
| Abominable Snow Doge (boss) | 150 | magic Frost Breath once below half HP | Bonk Peak | Yeti Fur Coat, Frost Bone |
| Gold Digger Doge (boss) | 170 | bonks and spins | bottom of Bonk Mines | 70 to 110 gold |

| Quest | Objective | Requires | Reward |
|---|---|---|---|
| Karen Problems | Defeat 3 Wild Karen Doges | - | 60 EXP, Stonks Helmet |
| Never Skip Leg Day | Defeat Buff Doge | Karen Problems | 150 EXP, Doge Coin |
| Much Mystery Smell | Visit Much Swamp | - | 25 EXP, Cheemsburger |
| Manager Material | Find 2 Karen's Wigs | - | 80 EXP, Spiky Collar |
| The Abominable Snow Doge | Defeat the boss on Bonk Peak | Never Skip Leg Day | 300 EXP, Snow Crown |
| Much Deep, Very Dig | Clear Bonk Mines | Never Skip Leg Day | 200 EXP, Lucky Dice |

## Dungeons

Under Echo Cave lie the **Bonk Mines** (level 4+). Every run digs them anew from a seed: six layers of two or three
rooms, linked by tunnels that never cross. The first layer is always a fight, the fifth always a rest, the last
is the Gold Digger Doge. In between, rooms are rolled from weighted tables, never two elite packs or two rests in a row.
Only the next layer and the boss are visible. Everything else stays dark until Cheems gets closer.

| Room | What happens |
|---|---|
| ⚔️ Fight | A pack from the mine's spawn table. Enemies get +10% HP and EXP and +5% attack per layer |
| 💀 Elite | Same, plus another +80% HP and EXP and +40% attack |
| 💰 Treasure | Gold and an item, rolled from the room's own seed |
| 🔥 Rest | Heals 30% of max HP. The only place to leave the mines safely |
| 👑 Boss | Gold Digger Doge. Beating him clears the mines: 150 EXP and a Golden Pickaxe |

Gold and items found inside go into a **bag**. EXP counts at once, but the bag pays out only when Cheems beats
the boss or walks out from a rest room. Fainting, or fleeing from anywhere else, leaves the bag in the tunnels.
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
| Such Wow Necklace (LEGENDARY neck) | Red + Blue + Green Crystal + Golden Pendant | +20 HP, +5 ATK, +3 DEF |

Materials cannot be worn or used, only crafted with or sold. Doge Fur drops from Lil Doges and Soggy Shibes.
Crystals come from the Bonk Mines: treasure rooms and a 25% chance after every enemy beaten underground.
The Golden Pendant is in the Gold Digger Doge's hoard (50%). Materials found in the mines go into the bag like
any other loot.

## Attributes

Cheems starts with 5 strength, 3 agility, 1 intelligence, 5 vitality and 2 luck, and gets two free points per level
after the first. Gear and talents can add attributes too. Every combat number comes from them:

| Attribute | Gives |
|---|---|
| Strength (main) | +2 physical attack each, +1 physical defense per 3 |
| Agility | +1% chance to dodge a hit each, up to 30% |
| Intelligence | +2 magic attack each, +1 magic defense per 3 |
| Vitality | +6 max HP each, on top of a base 30 |
| Luck | +1% crit chance each (base 8%, up to 50%), +1% gold and loot chance per 2 |

Physical skills such as Bonk and Bite hit physical attack against physical defense, while magic ones such as
Toxic Drool and Frost Breath use the magic pair, so a thick coat does little against a frosty breath. A Doge Coin
from the shop adds a permanent point to the main attribute. Untraining in the doghouse costs 20 gold per point
and keeps the Doge Coins.

Enemy stats are tuned with the balance simulation. A typical build (strength and vitality in turns, the talents on
the left of the tree, gear found along the way) wins:

| Fight | Level | Win rate |
|---|---|---|
| Wild Karen Doge | 1 | 100% |
| Karen + Lil Doge | 1 | 85% |
| Buff Doge | 3 | 56% |
| 2 Mountain Goat Doges | 4 | 57% |
| Gold Digger Doge | 5 | 75% |
| Abominable Snow Doge | 5 | 51% |

## Skill tree

Cheems starts with Bonk and earns one skill point per level. A talent can be learned when it is linked to one
that is already learned, so the bottom skills can be reached from two sides. A long nap in the doghouse
resets the tree for 25 gold per spent point.

```text
                          [Bonk]
              /             |             \
       [Buff Paws]    [Extra Chonk]    [Such Wealth]
            |               |                |
         [Bite]        [Thicc Fur]       [Stonks]
            |            /     \             |
    [Critical Bork]     /       \       [Big Brain]
             \         /         \        /
          [Bonking Spin]     [Stunning Respect]
```

| Talent | Type | Effect |
|---|---|---|
| Bonk | skill | Reliable hit. Known from the start |
| Bite | skill | 1.6x damage, 30% miss |
| Bonking Spin | skill | 0.6x damage to every enemy |
| Stunning Respect | skill | 0.5x damage, 60% chance to stun for a turn |
| Stonks | skill | 0.8x damage, +10 gold when it lands the finishing blow |
| Buff Paws | passive | +1 strength |
| Thicc Fur | passive | +2 physical defense |
| Extra Chonk | passive | +2 vitality |
| Such Wealth | passive | +10% gold from fights |
| Critical Bork | passive | +5% crit chance |
| Big Brain | passive | +5% EXP |

Every damaging skill can crit, using the crit chance from luck and talents.

## Tech stack

Java 25, Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security with OAuth2 Resource Server),
PostgreSQL 17, Flyway, springdoc-openapi, Lombok,
JUnit 5, AssertJ, MockMvc, Testcontainers, ArchUnit, Docker, GitHub Actions.

## Development

Requirements: JDK 25 and Docker, which runs PostgreSQL for the app and Testcontainers for the tests.

```bash
./mvnw spring-boot:run   # starts only the database container, then the app on :8080
./mvnw verify            # unit, architecture and integration tests + coverage check
```

`verify` writes a JaCoCo report to `target/site/jacoco/index.html` and fails the build when line coverage
drops below 90% overall or below 95% lines / 85% branches in any `engine` package.
CI shows the totals in the run summary and attaches the HTML report.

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
src/main/resources/static         browser client (index.html, assets/app.js, assets/app.css)
```
