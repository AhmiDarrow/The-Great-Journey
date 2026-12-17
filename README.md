# The Great Journey

<img src="docs/public/pack-icon-256.png" width="256" alt="The Great Journey pack icon" />

A **Warrior Cats** RPG modpack for **Minecraft 1.21.1 / NeoForge**.

Walk the Clan territories from the books, from Fourtrees and the old forest to the lake, as a kittypet, a Clan apprentice or a loner.

Wake as a cat in the world of the Clans. Every world of The Great Journey is built around the territories from Erin Hunter's Warriors books: the lake territories where you start, the old forest with Fourtrees about ten kilometres away, and the long road of the Great Journey between them. Four living Clans keep their camps, patrol their borders, raise their kits and argue at the edge of their land. Learn the warrior code in a StarClan dream, pick how your story begins, and find your place among them.

![Firestar, Graystripe, Bluestar, Yellowfang, Ravenpaw, Sandstorm, Spottedleaf and Tigerstar, as Warrior Cats Events cats, in the stone hollow](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/book-cats-stone-hollow.jpg)

## Play requirements

- Minecraft **1.21.1**, NeoForge **21.1.249**
- Java **21**
- **6 GiB (6144 MiB)** Java heap recommended. In CurseForge, use the modpack author's memory recommendation or set this amount in the profile.
- Singleplayer or multiplayer

### Low-end settings

In **Options → Video Settings**, start with a **6-chunk render distance**, **5-chunk simulation distance**, **Fast** graphics, **Decreased** particles, **Biome Blend off**, and a **30 FPS** cap. Shorter distances reduce chunk rendering and singleplayer simulation work. The FPS cap targets steady frame pacing on slower GPUs.

If the system runs short of RAM with the recommended heap, try **4096 MiB** in the CurseForge profile with these settings. Allow extra memory for the operating system and Minecraft's graphics and other native allocations. A multiplayer server handles world simulation for its players, so joining one can also reduce the load on a low-end PC.

If clouds and storms still cause frame drops, close the game and edit the instance's `config/simpleclouds-client.toml`. Under `[performance]`, set `levelOfDetail = "LOW"` and `renderStormFog = false`. This reduces visual detail in clouds and storms.

## Start your story

![The title screen: Campaign, Free Mode and Load World](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/title.jpg)

The title screen offers **Campaign**, **Free Mode** and **Load World**. Both modes begin with a short StarClan dream: Bluestar, Lionheart, Spottedleaf and Yellowfang teach you what every Clan cat must know (you can skip it). Then choose how your story begins:

1. **A kittypet at the forest edge**, curious about the wild cats beyond the fence.
2. **Join a Clan now**: ThunderClan, WindClan, RiverClan or ShadowClan. The leader names you an apprentice in front of the whole Clan.
3. **A loner by the lake**, belonging to no one, until a patrol finds you and asks you to join.

![The start choice: kittypet, Clan or loner](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/start-choice.jpg)

**Free Mode** puts you at the lake, where the four Clans already live. **Campaign** tells the story in the books' order, in four acts: it opens with the Gathering at Fourtrees under the full moon, with the four leaders on the Great Rock. Then the old forest falls to the Twolegs' monsters, StarClan sends a sign, a cat hears the badger Midnight, and the Clans set out together on the Great Journey to the lake. The acts belong to the world, so friends who join late begin at the chapter that fits.

## The book worlds

No two worlds match: every shoreline, river bend, border and landmark is drawn from the seed, but the books' arrangement always holds.

- **The lake territories at spawn.** ShadowClan's pines to the north-west, ThunderClan's woods to the north-east, RiverClan's marsh and streams to the south-west and WindClan's moor to the south-east. The Gathering island with its fallen-tree bridge, the horseplace, the half-bridges, the Sky Oak, the abandoned Twoleg nest, and the Moonpool high in the hills at the head of the border stream.
- **The old forest, about ten kilometres to the south-east.** Fourtrees with its four great oaks and the Great Rock, Sunningrocks and the stepping stones, the river plunging thirty blocks into a sheer rock gorge, Snakerocks, Tallpines and the Twolegplace, Carrionplace, Barley's farm, and far to the west Highstones, where Mothermouth leads down to the Moonstone.
- **The Great Journey between them.** The great highway, the Twoleg farms, the mountain pass where eagles hunt, the cave of the Tribe of Rushing Water behind its roaring waterfall, Midnight's sett by the sea where the sun drowns, and the ridge where the Clans first saw the lake. The Tribe, Midnight and Purdy live where the books put them.
- **The tunnels** under the ThunderClan and WindClan border: a cavern with a dark stream and glowing rocks to light the way, and a sharp-tongued medicine cat who keeps it.
- **No giant mountains.** The drama comes from ravines, gorges and waterfalls.

![Fourtrees: four great oaks and the Great Rock](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/fourtrees.jpg)

![The Tribe of Rushing Water's waterfall](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/tribe-waterfall.jpg)

![The Moonpool in the hills above the lake](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/moonpool.jpg)

## Camps from the books

Every camp has one way in, a natural barrier all round, and dens where the books put them, with the Clan's cats settled into their own nests. Predators and monsters are kept out of camp.

- **The stone hollow:** ThunderClan's lake camp in an old quarry, with sheer walls, a thorn tunnel, Highledge and the leader's cave, the medicine cleft with its pool, the elders under honeysuckle and a bramble nursery.
- **The ravine camp:** ThunderClan's old-forest home, a bramble-and-gorse ring at the foot of a rocky ravine, with the gorse tunnel, Highrock and the fern tunnel to the medicine den.
- **WindClan:** a hollow on the open moor ringed by gorse, with Tallrock and dens dug into its sides.
- **RiverClan:** reeds, brambles and willows where the streams meet; in the old forest, an island in the river with a ford of stones.
- **ShadowClan:** a dense bramble wall with one tunnel under dark pines, and the leader's den beneath a great rock.

![The stone hollow from the air](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/stone-hollow.jpg)

![Inside the stone hollow, with ThunderClan's cats about the camp](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/stone-hollow-camp.jpg)

![The ThunderClan ravine camp in the old forest](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/ravine-camp.jpg)

## Clan life

- **Talk to any Clan cat.** A dialogue window with the speaker's portrait, text that writes itself out and choices to answer with.
- **Duties.** Ask a Clanmate if they need help, and each has something for a cat of your rank: the medicine cat sends you for herbs, the deputy for hunting and border patrols, the queens want food for the nursery and the kits a moss-ball. The elders want fresh moss from an apprentice and news of an old haunt from a warrior. Warriors dare you to a hunting race, apprentices ask a warrior to show them the hunter's crouch, and the leader sends a warrior they trust to scout. A deputy leads the patrols.
- **The apprentice path.** Your mentor teaches you the territory, hunting, herbs, a border patrol and the places every apprentice knows, then tests you. Pass, and the leader holds your warrior ceremony and you choose your warrior name. If your mentor dies or retires, the leader names another and you go on from where you were.
- **Rise through the Clan.** A warrior or a full medicine cat is given an apprentice of their own to teach. Train one, earn the Clan's trust, and you can become deputy, then leader, with nine lives from StarClan and a "-star" name.
- **Found a Clan of your own (Free Mode).** Win over wild cats as a loner, lead them to land no Clan has marked, and build your Clan there: a camp, warriors, a deputy, a medicine cat, and nine lives of your own.
- **Orders.** A deputy or leader sends patrols round the territory or out to hunt, shows a warrior where to patrol on the map, or leads a patrol of their own that fights beside them.
- **Cats of no Clan** talk too: kittypets, loners and rogues, and a loner may ask a Clanless cat a favour.
- **The journal** keeps your tasks and their rewards, your duties, your Clanmates and what your standing opens, the places you have found and the cats who walk with StarClan.
- **Your quests on the map.** Every quest has its mark on the Clan map, patrol points numbered. Follow whichever you like: it becomes the gold star. Your quest's cats and your Clan's latest event show on it too, and the big map zooms.
- **Clan events:** badgers, foxes and eagles, border raids, injuries and seasonal sickness, new kits, warrior ceremonies, hunting patrols and a lost kit. Cats die as they do in the books, without gore: a vigil, a place in StarClan's memory, and a leader's nine lives.
- **Weather from the books:** the lake's edge freezing in leaf-bare, RiverClan's marsh flooding after rain, the shallows drying to mud in a drought, lightning setting a tree alight, morning mist that spoils the hunting. The seasons are newleaf, greenleaf, leaf-fall and leaf-bare.

![A joining ceremony: the leader speaks in front of the Clan](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/ceremony.jpg)

![Duties: the medicine cat needs herbs](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/duties.jpg)

![The journal: Clanmates, duties and the places you have found](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/journal.jpg)

## Free Mode

- **Who watches over your Clans?** Pick a storyteller for a new world: **Spottedleaf** (gentle), **Bluestar** (the books as written), **Yellowfang** (hard seasons), **Tigerstar** (war) or **Midnight** (long calms, then everything at once). Dangers are foretold in omens, and you can ask for another storyteller at the Moonpool.
- **StarClan at the Moonpool:** dreams with the cats your world has lost, signs, and prophecies to puzzle out before they come true.
- **From the books:** border skirmishes and stolen prey, hard choices under the warrior code, leaf-bare hunger fed from the real fresh-kill pile, the Dark Forest, a friend across the border, elders' tales, vigils and shared tongues.
- **A Clan of your own** has a life of its own: wanderers asking to join, new kits, sickness, stray dogs and hungry days.

## Monsters on the Thunderpaths

Twoleg monsters, cars and long trucks, growl closer, roar past and are gone. The great highway is busy, the forest Thunderpaths only now and then, and a monster hurts whatever it hits, so a wise cat waits, listens, and crosses only when all is quiet. Clan cats scatter off the road too. Server owners can tune or switch off the traffic.

![A monster on the Great Journey's highway](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/highway-monster.jpg)

![A monster coming down the Thunderpath through ShadowClan's pines](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/thunderpath-monster.jpg)

## A guided tour

New to the books, or just want to see it all? `/greatjourney tour` flies you over the world in the books' order, twenty-two stops from Fourtrees, along the Great Journey, to the lake and the Moonpool, each with a caption, then puts you back where you were.

![The Gathering island and its tree-bridge, from the tour](https://raw.githubusercontent.com/AhmiDarrow/The-Great-Journey/main/docs/public/store/island.jpg)

## Play together

The Great Journey is multiplayer playable. Bring friends to the same Clan or to rival ones; each player walks their own apprentice path, and the Campaign's acts are shared by the whole world.

## Project layout

| Path | Purpose |
|------|---------|
| `pack/` | Pack definition, locked mods, and game overrides |
| `mods/` | The Great Journey Core: Clanlands, Clanwild and Clanlore |
| `docs/` | Public design notes (book geography, lore, changelog, roadmap) |
| `tools/` | Build, export and release scripts |

See the [changelog](docs/changelog.md) for what is new in each release.

## Mods

About 80 mods, chosen to make a cat's world: **Warrior Cats Events** is the heart of the cat gameplay (your cat, Clans, herbs, prey, accessories and the Clan cats themselves), with **Woodwalkers** turning you into your cat, GeckoLib for the models, Alex's Mobs and Naturalist for prey and predators, Serene Seasons, Project Atmosphere, Weather, Storms & Tornadoes and Simple Clouds for the sky, Dynamic Waters, Biomes O' Plenty and Oh The Biomes We've Gone for the land, Shoulder Surfing Reloaded, Fresh Animations, Sound Physics Remastered, Immersive Minimaps, JEI and Jade, and Sodium with a set of performance mods. The pack's own **Great Journey Core** (Clanlands and Clanwild) builds the book worlds and the Clan life.

## Credits

- **Warriors** is created by **Erin Hunter**. The Great Journey is a free, unofficial fan pack, inspired by the books; it is not affiliated with or endorsed by the authors or publishers of Warriors.
- **Warrior Cats Events** by Klyonstar is the heart of the cat gameplay.
- **The Great Journey Core** (Clanlands and Clanwild) and the pack by AhmiDarrow, made by a family of Warriors fans.
- Every other mod is downloaded from CurseForge by the launcher and stays under its own author's license; see the pack's mod list for all of them.

## License

Original pack configuration and custom code/assets: All rights reserved unless a file says otherwise.  
Third-party mods remain under their own licenses.
