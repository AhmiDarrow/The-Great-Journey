# Changelog

## 0.1.16

- **Joining a Clan no longer closes the game on a Mac.** After the StarClan dream you choose a Clan and are taken to its camp (ThunderClan's stone hollow). On macOS the joining ceremony then drew each speaker as a live Warrior Cats Events cat in the dialogue window. That GUI pass is fragile on Apple's OpenGL 4.1 driver and could close the game with no crash report. On a Mac the ceremony now shows the Clan-coloured medallion by default. Live portraits can be turned back on in `config/clanlands-client.toml` (`liveDialoguePortraits = "on"`). The live bust is drawn without flipping Fabulous graphics to Fancy for the pass. A failure while drawing the dialogue window is written to the log and the window stays up.
- **Safer arrival in camp.** A missing camp, a failed teleport, filling the camp as its chunks load, the camp's day, and the apprentice path no longer crash the world: the error is written to the log. Seeking a Clan's camp with a missing landmark no longer crashes either.

## 0.1.15

- **Macs can play.** Simple Clouds needs OpenGL 4.3, and macOS stops at OpenGL 4.1, so on a Mac the game stopped at Simple Clouds' error screen before the title screen. Simple Clouds is no longer in the pack, and neither is Project Atmosphere, which requires it. The sky is still shaped by Weather, Storms & Tornadoes and Serene Seasons.
- **Safer joining a Clan.** If something unexpected goes wrong while you join a Clan, the game no longer crashes: the error is written to the log and you are told in chat. A missing camp in the world's layout no longer crashes the world either.
- **Safer ceremony portraits.** If a speaker's portrait in the dialogue window cannot be drawn, the Clan-coloured medallion is shown in its place instead of the game closing.
- **The V-key fix is checked.** The fix for the game closing when holding V now fails loudly at startup, and says so in the log, if a Woodwalkers update moves the menu it changes.

## 0.1.14

- **Cats find their way.** Every Clan cat now walks like it knows the land. A cat going somewhere far (home from a patrol, out to the border, after its Clanmates) plans its way round the lake, the rivers and the gorges and follows it, where it used to head straight for the place and get stuck at the first shore or wall. Far places in land that hasn't loaded yet are walked to as well, so a cat sent home from a long patrol now goes home.
- **Straight across the clearing.** Cats walk in straight lines over open ground instead of zig-zagging from block to block, take sharp turns a little slower, set off at a walk and lengthen their stride, slow as they arrive, and look where they are going.
- **No more standing stuck.** A cat that gets caught on a fence, a block or a crowd works its way round it instead of standing there. Cats arriving together gather round the spot instead of shoving into one block.
- **Thunderpath sense.** Cats keep to the verge rather than the hard black stone, and stop at the edge to wait for a monster to pass before they cross. RiverClan cats swim where others go round.
- **Fixed: cats left behind.** When the forest Clans set out on the Great Journey, or settled at the lake, some cats could be missed and left standing in the old camps or on the shore.
- **Fixed: a won-over rogue vanishing.** A rogue you had tamed during a raid or a thief's visit was removed when the event ran out of time.
- **Fixed: a spared raider staying for good.** A raider who was badly hurt but spared (with cat deaths turned off, or under Spottedleaf) never went home when the raid ended.
- **Fixed: a friend's cat stuck at the border.** Logging out in the Nether or the End left the friend waiting at the border standing there for good.

## 0.1.13

- **Warriors do the hunting.** When the fresh-kill pile runs low, the hunting patrol the deputy calls is now made up of warriors, with an apprentice or two behind them when warriors are short. The leader, the deputy, the medicine cat, the elders and the nursing queens stay in camp (the same first three cats were sent every time, and they were often the leader and an elder). A different few warriors go each time, and a cat who is hurt, lame, busy or a player's own is left out.
- **No hunting patrol in the dark or the rain.** The Clan's own hunting patrols wait for daylight and dry weather, as a deputy's orders already did. A hungry Clan still sends its hunters at once.
- **Hurt cats stay home.** A deputy or leader ordering a patrol out, or gathering one to walk with, no longer takes a wounded cat or one with a broken paw or sore pads.
- **Fixed: elders and queens on patrol.** An elder or a nursing queen could be the cat "hurt on patrol", be sent to meet a kittypet at the border, or be called into a border skirmish. Those are warriors' work now.

## 0.1.12

- **Kits can play.** A kit can now ask any Clanmate to play, and any cat can play with the Clan's kits: talk to them and pick **Play with me!** Every cat has something to offer. **Moss-ball:** a ball is set down and the kits chase it; bat it as often as you can in a minute. **Tag:** catch the cat, then run while it chases you. **Hide and seek:** shut your eyes while the cat hides nearby, and listen for a mew. **A race** to a sparkling place a short run off. **The pounce:** creep up on a cat and freeze whenever it looks round. The medicine cat will test you on the herbs, and an elder will tell you a story. Other kits join in moss-ball and tag, the queens and elders watch, and a win leaves you quick on your paws for a while.
- **The nursery comes to you.** While you are a kit, the Clan's kits come trotting over now and then to ask you to play. A kit is no longer offered duties (the deputy could send one on a border patrol). Your apprentice ceremony waits for a game to end, and the leader remembers there what kind of kit you were.
- **Fixed: cats paddling the air.** The cats of a scene who stand still (the leaders on the Great Rock, the cats at a Gathering or a meeting, StarClan's cats in the dream) were drawn falling, floating and shaking where they stood. They now stand, sit or lie as they should, in old worlds too.
- **Fixed: grass hanging on camp walls.** Building a camp left grass on bare stone and toadstools over the air. New camps are built clean, and a camp in a world you already play is tidied the next time you visit it.
- **Games you can finish.** No other conversation opens over a game: a mentor or a messenger waits until it ends. A race finds room even in a walled camp.
- **Fixed: the game closing on the V key.** Holding V (the shape variants menu) closed the game for any player who is a cat. The menu is no longer drawn.
- **Fixed: an apprentice's hunt could stop the Clan's day.** Handing in the hunting step while already carrying the herbs for the next one, with the mentor beside you, raised an error every second.
- **Fixed: a lost kit, hunting patrols and a deputy's patrols** could be sent to land that was not loaded, deep under the ground. They now go only where the land is loaded.
- **Fixed: raiders left behind.** A raider who was out of sight when the raid was called off stayed in your land for good.
- **Fixed: map clicks that did nothing.** A click on a region or a quest mark just after the map refreshed was dropped. Leaving a world no longer shows its map for a moment in the next one, and coming back to a world tells you again whose land you stand in.
- **Fixed: the tour's monster with traffic turned off.** The monster on the tour, and one an operator sends, vanished at once when road traffic was disabled.
- **Fixed: weather that never came back.** After a freeze, ice left on a shore nobody returned to kept every later flood, drought, fire, fog and freeze from starting. The old ice still melts when you go back, and the next weather no longer waits for it.
- **Fixed: empty camps and extra names.** A world closed in the half minute a Clan's camp was first loading kept that camp empty for good; it is now filled the next time. A cat with no Clan who wandered for a long time left one more guide's name on a Clan's list every few minutes. A duty to cure a cat who died is no longer paid as a cure.
- **Smoother.** The first cat to open a map no longer makes everyone wait: the maps are drawn in the background when the world starts. An open map is sent only what moves (about 51 KB a second less for each open map). The lake's freeze spreads a little every second where it used to stall the game every thirty. A forest fire is checked five times less often and never while its land is unloaded. Leaf-bare snow and the Twolegs' tree felling no longer load land to work on it. The journal, dialogue and subtitles lay their text out once, not every frame. A warrior waiting for an apprentice looks for one every ten seconds, not every second.
- **Fair play on shared servers.** Typed by hand, the game's own commands no longer answer a friend who has already left the border, ask for the deputy's or leader's place from far away, sit a vigil or puzzle out a prophecy with a cat of another Clan, or give a kit duties. A friend waiting at the border leaves when their cat logs out.
- **Safer updates.** If a later version of Warrior Cats Events or Walkers changes what the pack patches, the game still starts.

## 0.1.11

- **The old leader comes to you.** Earn your place and you no longer have to know to ask for it. When a warrior of a lake or forest Clan has trained an apprentice and reached standing 120, the leader offers them the deputy's place when they are in camp (if no other player holds it). A deputy who has served three days and reached standing 200 is asked to lead: the old leader retires to the elders' den, and you travel to the Moonpool (Mothermouth in the old forest) for your nine lives. Say "Not yet" and you are asked again a day later, or ask yourself whenever you like.
- **Fixed: claiming land from among plants.** A claim was refused wherever you stood in ferns or most other plants. The plant underfoot is now cleared and the claim goes ahead. Water, built blocks and bare air above nothing are still refused.
- **Your first camp.** Claiming a camp costs 450 experience, more than a new founder usually has. A founder with no camp is now given it once, including founders from before this update who are still without one.
- **Fixed: "unmarked" land that was taken.** A Clan's claims can reach a little past its border on the map, so the founding steps and the map mark could send you to ground where the claim was refused. They now check the real claims. If you give up all your land, your journal no longer says you have a camp.
- **Fixed: duties to tend the sick.** Saying "I'll do it" to a duty that meant curing a sick cat did nothing. These duties can now be taken on.

## 0.1.10

- **Fixed: seasons racing by.** While the Gathering or a half-moon meeting waited for you, the seasons ran ahead by almost a day every second, so one walk to the island could take a world through several seasons. Waiting no longer moves them. A season still lasts 72 days. A world keeps the season it has reached.
- **Quiet paws.** Don't want to be called away? Turn on **Quiet paws** with the bookmark under your journal (or pick "Don't call me again" when you are invited). You are not called to the Gathering or the half moon, the night is never held for you, and Moonpool dreams, code moments, Dark Forest visits, friends across the border and border patrols leave you be. In the Campaign, StarClan's sign is told where you stand. News from camp reaches you as a passing message, never a window. Your story, your quests and anything you start yourself work as before. Turn it off again whenever you like.
- **Medicine cats can treat any cat.** Herbs in your paw now treat the trespassers on a border patrol, your friend across the border and the wanderer at your camp (the click used to count as talking to them). Use a herb on another player to cure them; before, they had to eat it themselves. A duty to see to a sick cat can be taken at night and in the rain.
- **Gentler sickness.** A Clan's medicine cat now cures one whitecough every ten minutes, one cat falls sick at a time, leaf-bare brings less sickness and more kits, and hunger starts a new cough only when no elder, queen or kit already has one. Greencough is still yours to cure.
- **Fairer standing.** Small hand-ins (prey for an elder, a queen or a tired Clanmate, a moss-ball or a mouse for a kit) are worth 1 standing, and a medicine cat's quickest jobs 2, with the same experience, so patrols count for more. Under Tigerstar, border patrols come about half as often, still more than under any other. A training step pays only the first time, even if you change your path.
- **Fixed: stuck duties.** When your paws are full, any Clanmate you ask for work lets you set a duty aside, such as one whose cat is gone. A finished duty can be handed in even if an older one for that cat is not done. The medicine cat's errand about the sick on the journey ends when you reach the lake.
- **Fixed: your own cats stay yours** when the Clans leave the old forest, and cats the story removes no longer linger on their Clan's list.
- **Fixed: nothing left behind.** Raiders and badgers from before a restart go instead of staying for good. A lost kit can be led home by whoever finds it if the first cat leaves. A fire whose land you walked away from is still put out. A cat who reaches a Gathering too late is still walked home. A prophecy still comes if the clock is set far back.
- **Fixed: stuck windows and starts.** Dying while a conversation was open no longer silences cats for five minutes. The dream's hunting and herb lessons have an "I'll try!" button. If you leave while your story's starting place is loading, you are asked again.
- **Fair play on shared servers.** Typing the game's own commands no longer gets a duty or a heal from another Clan's cats, flips the world's storyteller back and forth, takes another founder's wanderer, or earns standing for stepping down and up as deputy. The tour cannot be started in danger, or used as a shield or to roam, and seeking a Clan cannot be used to escape a fight. Keepsakes cannot be copied with an item frame or armor stand.
- **Fixed on small screens:** the big map's key no longer runs over its hints (scroll over it), and long messages above the hotbar are no longer cut short.

## 0.1.9

- **Every quest is on your Clan map.** The camp you are looking for, each point of a border patrol (numbered), the cat to take a finished task back to, the walk to the Moonpool for nine lives, land where you could found a Clan, and tonight's Gathering or half-moon meeting all have their mark. The quest you are following is the gold star; the others are pale blue. Your story's step is followed until you choose another: press **Show on map** on a task's journal page, or click a mark on the big map.
- **See your quest's cats on the map.** While it is going on, the map shows your apprentice, your mentor while they train you, the cats walking on your patrol, trespassers you have come upon at the border and a friend you have spoken with across it, as long as they are near enough to be loaded. An orange "!" marks where your Clan's latest event happened, for a few minutes.
- **A better big map.** Zoom with the mouse wheel and drag to move about. You can open it straight from the world: give **Open the Clan Map** a key in Options, Controls (it has none until you do).
- **Your journal says what a task is worth.** Each task shows its reward, and once there is nothing left to do it says so and tells you whom to take it back to. The Clan page shows what your standing opens: at 40 trespassing patrols heed your warning, at 60 StarClan calls you trusted, at 120 you may be named deputy, and at 200 you may lead.
- **Prey you hand in feeds your Clan.** Prey you bring for a task now goes onto the fresh-kill pile, where your Clanmates eat it, and in leaf-bare it keeps the elders, queens and kits well. If the pile is full, what will not fit stays with you. A founded Clan's hungry day now asks you to bring two pieces home.
- **Storytellers keep their own pace.** Every storyteller used to settle to about one event every ten minutes for a Clan. Now Spottedleaf spaces them out, Tigerstar presses harder, and Midnight keeps a long calm and then sends them one on another's heels, with one warning for the whole storm.
- **Fixed: the friend across the border and the wanderer at your camp can be talked to.** Greeting them with an empty paw got you the answer meant for a cat of another Clan, so a friendship could not go on and a wanderer whose question you closed left unanswered.
- **Fixed: a founded Clan's leader can send patrols out.** "Take a patrol round our territory" and "Take a hunting patrol out" did nothing in a Clan you founded.
- **Fixed: a loner's favour can always be handed in,** even after you have joined or founded a Clan. It used to stay in your journal for good.
- **Fixed: StarClan asks about the Dark Forest once.** A cat who chose to keep training was asked, and charged, at every dream, and could not ask for another storyteller. Later dreams now offer the way back among the other choices.
- **Fixed: no cat dies in a border fight.** Your own Clanmates could be killed by trespassers. Only grown warriors join in now, and clawing the trespassers starts the fight even if you never chose it.
- **Fixed: warnings and prophecies are not lost.** One that came due as you reached camp could vanish before its cats had appeared. A foretold fire comes even if the storm has passed. A prophecy's "two or three days" now counts the nights you sleep through.
- **Fixed: Midnight's storm.** What she warns of now comes first, before the rest of her storm.
- **Fixed: Spottedleaf protects a Clan you founded.** And prey that trespassers carry off is now missing from your pile even when you were far from camp.

## 0.1.7

- **Who watches over your Clans?** A new Free Mode world asks you which cat will watch over it, and they shape what happens there. **Spottedleaf** is gentle: few attacks, more kits and ceremonies, and no cat dies of anything but old age. **Bluestar** is the books as written. **Yellowfang** brings hard seasons, with sickness, injuries and a leaf-bare that bites. **Tigerstar** brings war, and sends more of it the stronger you grow. **Midnight** keeps you waiting, then sends everything at once. Existing worlds are watched by Bluestar. Dedicated servers choose with `newWorldStoryteller` in `clanlands-common.toml`.
- **Omens.** Before a dangerous event, your Clan's medicine cat has a sign (if you are the medicine cat, it comes to you). You have a little time to get ready, less under Tigerstar. Spottedleaf says plainly what is coming; Midnight never does.
- **The world gives you room to breathe.** After a cat is lost, trouble stays away for a while, except under Tigerstar. After a long quiet, something comes.
- **Your storyteller visits your dreams** at the Moonpool and speaks of how you have lived. There you can ask for another to watch over the Clans; everyone playing in the world is told. Operators can use `/greatjourney quest storyteller <name>`.
- **Free Mode: StarClan speaks at the Moonpool.** Come to the Moonpool by night, as any cat, and you dream. A cat who has fallen in your world comes to you, one of your own Clan if any has. StarClan gives you a sign: the way to a place of the books you have not found yet. You wake healed, with a little experience. StarClan speaks to each cat once a moon (eight nights).
- **Prophecies.** At the Moonpool, StarClan may give your Clan a riddle that comes true two or three days later. Puzzle it out with your medicine cat (one guess a day). If you are right in time, your Clan is ready: a foreseen sickness passes you by, and warriors who were warned fight harder. The riddle is in your journal.
- **Border skirmishes.** Out in your territory you may come on another Clan's patrol, hunting on your side. Warn them off (they listen to a deputy, a leader, a cat leading a patrol, a trusted warrior, or one with Clanmates at their side), drive them off with claws, or let them take what they caught. No cat dies in these fights: a beaten cat runs. Your patrol fights beside you. Prey carried off is missing from your Clan's fresh-kill pile, and both Clans have the news at the next Gathering.
- **The warrior code.** Out in your Clan's land you will now and then meet a hard choice, as the books' cats do: a starving loner with your Clan's mouse, a lost kit from across the border, a rival drowning in the stream, a blame that should be yours. Neither answer is easy. What your Clan thinks of you and what StarClan thinks of your honour do not always move the same way. Your storyteller remembers.
- **Leaf-bare hunger.** In leaf-bare, your Clan lives on what is really in its fresh-kill pile. Every day the elders, queens and kits eat from it first. If it runs short, one of them falls sick and hunters go out, so keep it full. Your journal shows what the pile holds and what it needs. Yellowfang's winters are hungrier; under Spottedleaf only a bare pile makes a cat ill.
- **The Dark Forest.** Under Tigerstar, or if you break the code often, a shadowy tabby may visit your sleep and offer to train you. The training is real: experience, and a day of stronger claws. So is the price. After a few nights StarClan asks you about it at the Moonpool: turn away from him, or keep training and walk without StarClan's signs. You can still turn back later.
- **A friend across the border.** Near a border you may meet a cat of another Clan. Stay and talk and you may meet again. A Clanmate may notice, and you will have to tell the truth or lie. A friend you have met often will one day ask you for something that puts friendship against your Clan.
- **A deputy commands patrols, not single cats.** A deputy or a leader can now talk to a warrior and say "I have orders for you". Send a patrol of up to three cats round the territory or out to hunt, and they go and come home by themselves, on Warrior Cats' own patrols. Show one cat exactly where to patrol on Warrior Cats' patrol map. Or bring a patrol of up to four and lead it yourself: they walk two by two around you, fight what you fight, and all wait, follow or go home when you tell any one of them. Sending the patrols out earns the Clan's trust, once a day.
- **Your apprentice keeps up.** An apprentice at your side who falls behind now runs to you, and one left far behind is brought to you, even across land that has unloaded. Asked along once, they fall in beside you again by themselves after you die, sleep or come back to the game. The warriors on a patrol with you keep up the same way.
- **Kittypets, loners and rogues talk.** Greet a cat of no Clan with an empty paw, the same way as a Clanmate. Kittypets and loners tell you about their lives, what they know of the Clans, and the latest news from the Clan whose land you are standing on. Each has their own way of talking, and answers a Clan cat differently from a kittypet or a loner. Rogues only threaten.
- **A life for cats of no Clan.** A kittypet or loner with no Clan had nothing to do but look for one. Now a loner you talk to may ask a favour, once a day each: catch prey for them, or look over a stretch of land. It goes in your journal like a Clan duty, and you hand it in by talking to them again. It earns experience and standing that you keep when you join a Clan, or found one. The journal tells a Clanless cat about both.
- **A Clan of your own, alive.** While you are among your own cats: a wanderer asks to join, a kit is born, a cat falls sick, a stray dog comes sniffing round, or your Clan goes hungry and asks you to hunt. Your storyteller weighs these too. A founded Clan grows by these to 16 cats.
- **Quiet things in camp.** "Sit with me a while" on a Clanmate: share tongues (it heals a little, and your Clan notices once a day), ask an elder for a tale (the elders tell what has really happened in your world, and name your fallen), or sit vigil for a Clanmate you lost, on that night or the day after.
- **StarClan's Guidance** has new pages: Giving Orders and Cats of No Clan in "Life in a Clan", and Dreams in "The Island and the Moonpool".
- **Smaller fixes.** A conversation with many choices now fits on the screen.

## 0.1.6

- **A named cat is treated as one.** Once you have your warrior name, your Clanmates greet you as a warrior, a deputy, a leader, a medicine cat or an elder, and ask a warrior's work of you. No elder calls a deputy "young one" or sends them for moss, and no warrior sets them to practise the hunter's crouch.
- **A deputy leads the patrols.** A deputy had no deputy to ask, and so had no patrols at all. Now your leader gives you the border patrol and the hunting patrol to lead, and the warriors nearby fall in behind you. A leader hears from their own deputy where the Clan needs them.
- **More to do.** Every Clanmate now has something to ask, once a day each. The leader sends a warrior they trust to scout a place in the territory. The deputy and the medicine cat may want a place looked over. An elder asks how a place they remember looks these days. Warriors offer a hunting race or a climbing dare, or ask for a share of your prey after a long patrol. Apprentices ask a warrior to show them how to stalk and where the prey runs, and race another apprentice. Kits want a moss-ball, or to see a real mouse up close.
- **Your apprentice always gets their name.** Your apprentice now stays at your side until you tell them to wait in camp (they used to leave after twenty minutes without a word, and the lessons stopped counting). One left behind in the territory, because you died, left the game or went on without them, comes home to camp by itself. The naming is held as soon as you are both in camp. The journal says when to ask them along, and why you have no apprentice yet.
- **The Clan no longer takes your apprentice for its medicine cat.** A Clan with no medicine cat took its first apprentice, even one you were training, and left them a "-paw" for good. It also did this whenever its own medicine cat was only out gathering herbs. Now it names a new one only when it truly has none, never your apprentice, and the apprentice it chooses takes a full name. Medicine cats left as "-paw" in existing worlds are given their full names.
- **A cat born in the nursery is named once.** An apprentice who grew up in the nursery was given a warrior name at their ceremony and then a different one when they finished growing. They now finish growing at the ceremony and keep one name.
- **A named cat keeps their rank.** A cat who had earned their name and joined a Clan again was made an apprentice, with a mentor and no way on. They now join as a warrior or a medicine cat, and a world where this had already happened is put right. A named cat is always drawn full-grown.
- **Smaller fixes.** A mentor out with their apprentice is still called to the Gathering. In the Campaign, StarClan speaks to you by name.

## 0.1.5

- **A lost mentor is always replaced.** If your mentor dies, leaves the Clan or retires, you are told at once wherever you are, and the leader names a new mentor as soon as you are back in camp. What you had already done of the step carries over. In the Campaign, your mentor is still your mentor after the Clans settle at the lake.
- **An apprentice of your own.** A warrior or a full medicine cat is given one of the Clan's apprentices. Ask them along, teach them four lessons, and the leader gives them their warrior name. A medicine cat names their own apprentice.
- **Deputy and leader.** Train an apprentice and earn the Clan's trust, and your leader can make you deputy. A deputy leads the Clan when the leader's last life is gone, or when the old leader steps down for them. A new leader walks to the Moonpool for nine lives and a "-star" name, and chooses a deputy by talking to a warrior. The journal says what the next step needs.
- **Found a Clan of your own (Free Mode).** A loner can win over wild cats, lead three of them to land no Clan has marked, and found a Clan there. The journal shows what the new Clan still needs: a camp, six cats, a deputy and a medicine cat. Then its founder receives nine lives at the Moonpool, and the four Clans hear of it at their next Gathering.
- **Your warrior name is yours to choose.** At your naming ceremony you can keep the name you chose when you made your cat, take one of four your Clan offers, or ask for other names as often as you like.
- **Existing worlds load as they are.** Checked against worlds saved by 0.1.4: every cat keeps their mentor, their step and their standing.

## 0.1.4

- **Many more warrior names.** Warrior names now end in one of 231 endings in the books' style (-pelt, -stripe, -frost, -flight, -whisker, -fang, -song, -blossom, -pool and many more), so the Clans can have tens of thousands of different warriors. Your own warrior ceremony offers four new endings in every world, and no name uses the same word twice (no "Firefire").

## 0.1.3

- **Worlds keep opening.** Three worldgen mods together made the world's saved terrain settings grow every time the world was opened: one part tripled, until after about a dozen opens the world refused to load ("Tried to read NBT tag that was too big"); another added a layer each time, slowing new terrain a little more on every open. Both now stay the same size, and a world already hit by this opens again and shrinks back on its next save.

## 0.1.2

- **Slower seasons.** Each season now lasts 72 days instead of 24, and the leaves change colour every 24 days instead of every 8.

## 0.1.1: the first release

Fixes from the family playtest, on top of everything below:

- **Act 2 reaches the sea.** Walking anywhere onto the beach where the sun drowns (or to Midnight's sett) now counts, the journal and a reminder tell you how far and which way the sea is, and StarClan's sign comes after a few days even if you were away from the forest.
- **Mentors are shared out.** A new apprentice, or one whose mentor has gone to StarClan, gets a warrior who has no apprentice yet whenever the Clan has one.
- **Livelier camps.** Each cat does a few different things through the day, and the morning hunting patrol no longer gets skipped on busy days.

## 0.1.0

The Great Journey: live as a Warrior Cat among the four Clans, from the old forest to the lake.

- **Two ways to play.** Campaign follows the books: life in the old forest, the Twolegs tearing it down, StarClan's sign, Midnight by the sea where the sun drowns, the Great Journey over the mountains, and the new home by the lake. Free Mode drops you into Clan life by the lake.
- **The Clan lands.** Every world builds the books' places from its seed: Fourtrees, the four camps, Sunningrocks, Highstones, Twolegplace, the Thunderpath, the island, the Moonpool, the Tribe's cave behind the waterfall, and more.
- **The Clan map.** Open your Clan Journal (J) and turn to the Map bookmark. It shows the lake, the old forest or the whole Great Journey, with every camp and place named, a key, where you are, and a gold star on where your story is sending you. Click the map to see it big.
- **Clan life.** Apprentice and warrior duties, medicine cat work, patrols, Gatherings, ceremonies, scars, seasons and Clan news.
- **A dedicated server pack** is attached to this file: unzip it, run install, then start.
