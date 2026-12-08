package com.ninjacat.greatjourney.clanlands.life.quests;

import com.ninjacat.greatjourney.clanlands.life.BookClans;
import com.ninjacat.greatjourney.clanlands.life.Dialog;
import com.ninjacat.greatjourney.clanlands.life.Dialog.Choice;
import com.ninjacat.greatjourney.clanlands.life.Dialog.Line;
import com.ninjacat.greatjourney.clanlands.life.Joining;
import com.ninjacat.greatjourney.clanlands.life.Lead;
import com.ninjacat.greatjourney.clanlands.life.LifeData;
import com.ninjacat.greatjourney.clanlands.life.quests.Kin.Role;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.snowteb.warriorcats_events.entity.ModEntities;
import net.snowteb.warriorcats_events.entity.custom.MossBallEntity;
import net.snowteb.warriorcats_events.entity.custom.wcat.WCatEntity;

/**
 * Play: a kit can ask any Clanmate to play, and any cat can play with the Clan's kits. Asked for after play
 * (2026-12-07): kits called "Come and play moss-ball!" and then had nothing to play, and most cats only offered chores.
 * Every Clanmate now has games to offer, each one really played in the camp:
 * <ul>
 * <li><b>moss-ball</b>: a ball is set down, the kits chase and bat it, and the player's own bats are counted;</li>
 * <li><b>tag</b>: the cat runs and must be caught, then turns and chases the player;</li>
 * <li><b>hide and seek</b>: the player's eyes are shut while the cat hides nearby, and mews now and then;</li>
 * <li><b>a race</b> to a sparkling place a short run off;</li>
 * <li><b>the pounce</b>: creep up on a cat that looks round now and then, and freeze whenever it does;</li>
 * <li>a medicine cat's <b>herb quiz</b>, and an elder's tale.</li>
 * </ul>
 * A cat at play wears {@link BookClans#BUSY_TAG} (and {@link #TAG}) so the camp routine leaves it be; both come off
 * when the game ends, the player leaves, or the server stops. What a kit played is remembered for their apprentice
 * ceremony ({@link #remembered}).
 */
public final class KitPlay {
    private KitPlay() {}

    static final String TAG = "greatjourney_play", BALL_TAG = "greatjourney_play_ball";
    private static final String MEMORY = "kitPlay", DAY = "playDay", ASKED = "playAsk";
    /** Further than this from where the game began, the player has walked off and the game is over. */
    private static final double LEASH = 44;

    enum Kind {
        BALL("Moss-ball!"), TAG("Play tag"), HIDE("Hide and seek"), RACE("Race you!"), POUNCE("Sneak up and pounce");

        final String label;

        Kind(String label) {
            this.label = label;
        }

        String word() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** One player's game: the playmate (the first cat), any kits who joined in, and how far it has got. */
    private static final class Game {
        final UUID player;
        final ServerLevel level;
        final Kind kind;
        final List<UUID> cats = new ArrayList<>();
        final Vec3 anchor;
        final Role role;
        int age, phase, phaseAge, score, strikes;
        /** The moss ball, the place raced to, or where the hider sits. */
        UUID ball;
        Vec3 goal;
        /** The pounce: when the cat next looks round, whether it is looking, and where the player stood last tick. */
        int lookAt;
        boolean watching;
        Vec3 last;

        Game(ServerPlayer p, Kind kind, Role role) {
            this.player = p.getUUID();
            this.level = p.serverLevel();
            this.kind = kind;
            this.role = role;
            this.anchor = p.position();
        }

        void phase(int to) {
            phase = to;
            phaseAge = 0;
        }
    }

    private static final Map<UUID, Game> BY_PLAYER = new HashMap<>();
    private static final Map<UUID, Game> BY_CAT = new HashMap<>();
    /** A herb quiz in the asking: the right answer, how many asked, how many right. */
    private static final Map<UUID, int[]> QUIZ = new HashMap<>();

    static void init() {
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            if (!BY_PLAYER.isEmpty()) tick(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            end(BY_PLAYER.get(e.getEntity().getUUID()));
            QUIZ.remove(e.getEntity().getUUID());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> List.copyOf(BY_PLAYER.values()).forEach(KitPlay::end));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            BY_PLAYER.clear();
            BY_CAT.clear();
            QUIZ.clear();
        });
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent e) -> {
            if (e.getLevel().isClientSide()) return;
            // left at play by a crash: the cat is free again, and the ball is nobody's
            if (e.getEntity() instanceof WCatEntity cat && cat.getTags().contains(TAG) && !BY_CAT.containsKey(cat.getUUID())) release(cat);
            else if (e.getEntity().getTags().contains(BALL_TAG) && BY_PLAYER.values().stream().noneMatch(g -> e.getEntity().getUUID().equals(g.ball))) e.setCanceled(true);
        });
        // the game's ball is for batting: picked up, it was a free moss-ball to hand in for a duty
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (e.getTarget().getTags().contains(BALL_TAG)) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((AttackEntityEvent e) -> {
            Game g = BY_PLAYER.get(e.getEntity().getUUID());
            if (g != null && g.kind == Kind.BALL && e.getTarget().getUUID().equals(g.ball)) g.score++;
        });
    }

    /** Whether the player is in the middle of a game (a kit's apprentice ceremony waits for it to end). */
    public static boolean playing(ServerPlayer p) {
        return BY_PLAYER.containsKey(p.getUUID());
    }

    /** Whether there is play to be had between this player and a Clanmate of this role: a kit plays with anyone, anyone with a kit. */
    static boolean plays(ServerPlayer p, Role role) {
        return role == Role.KIT || Kin.role(p) == Role.KIT;
    }

    // --- asking

    /**
     * Once a second for a kit: now and then one of the Clan's own kits comes trotting over to ask them to play, so a
     * new kit is never left wondering what there is to do in the nursery.
     */
    public static void invite(ServerPlayer p) {
        if (playing(p) || Dialog.busy(p)) return;
        CompoundTag root = QuestState.root(p);
        long now = p.level().getGameTime();
        if (now - root.getLong(ASKED) < 20 * 75) return;
        root.putLong(ASKED, now);
        for (WCatEntity k : p.serverLevel().getEntitiesOfClass(WCatEntity.class, p.getBoundingBox().inflate(12),
                k -> k.getRank() == WCatEntity.Rank.KIT && Talk.clanmate(p, k) && free(k))) {
            String you = Joining.catName(p);
            k.getNavigation().moveTo(p, 1.2);
            say(p, k, switch (p.getRandom().nextInt(4)) {
                case 0 -> you + "! " + you + "! Come and play! You can be the fox!";
                case 1 -> "Bet you can't catch me, " + you + "! Bet you can't!";
                case 2 -> you + ", I found the BEST hiding place. Come and play hide and seek!";
                default -> "I've got the moss-ball! Come on, " + you + ", before the queens want us to nap!";
            });
            return;
        }
    }

    /** Ends the player's game, if they are in one (they left, or a test is done). */
    static void stop(ServerPlayer p) {
        end(BY_PLAYER.get(p.getUUID()));
    }

    private static List<Kind> games(Role role) {
        return switch (role) {
            case KIT -> List.of(Kind.BALL, Kind.TAG, Kind.HIDE, Kind.RACE, Kind.POUNCE);
            case APPRENTICE -> List.of(Kind.TAG, Kind.RACE, Kind.POUNCE, Kind.BALL);
            case WARRIOR, DEPUTY -> List.of(Kind.POUNCE, Kind.TAG, Kind.RACE);
            case QUEEN -> List.of(Kind.BALL, Kind.HIDE, Kind.POUNCE);
            case LEADER -> List.of(Kind.POUNCE, Kind.RACE);
            case ELDER, MEDICINE -> List.of(Kind.POUNCE);
        };
    }

    /** "Play with me!": what this Clanmate will play. */
    static void menu(ServerPlayer p, WCatEntity cat) {
        Role role = Kin.role(cat, LifeData.get(p.getServer().overworld()));
        if (!Talk.clanmate(p, cat) || !plays(p, role)) return;
        String name = Kin.name(cat), you = Joining.catName(p);
        int id = cat.getId();
        if (!free(cat)) {
            Dialog.play(p, Line.say(name, Kin.colour(p), role == Role.KIT ? "I can't! I have to go. Later, promise!"
                    : "Not just now, little one. Find me when I'm back in camp with nothing to do.").speakerEntity(cat));
            return;
        }
        List<Choice> choices = new ArrayList<>();
        for (Kind k : games(role)) choices.add(Choice.of(k.label, "greatjourney quest game " + k.word() + " " + id));
        if (role == Role.MEDICINE) choices.add(Choice.of("Test me on the herbs", "greatjourney quest quiz " + id));
        if (role == Role.ELDER) choices.add(Choice.of("Tell me a story!", "greatjourney quest tale " + id));
        choices.add(new Choice("Maybe later", "greatjourney quest bye", 0xAAAAAA));
        boolean kit = Kin.role(p) == Role.KIT;
        Dialog.play(p, Line.say(name, Kin.colour(p), switch (role) {
            case KIT -> kit ? "Yes! Yes! What shall we play, " + you + "?" : "You'll play with me? Really? A real " + Kin.roleTitle(Kin.role(p)) + "!";
            case APPRENTICE -> "I'm supposed to be cleaning out the elders' den... oh, go on then. Quick, before my mentor sees!";
            case WARRIOR -> "A warrior always has time to teach a kit. What will it be, " + you + "?";
            case DEPUTY -> "Hm. The patrols are out, so... just for a moment. Don't tell the warriors.";
            case QUEEN -> "Come here, little one. What would you like to play?";
            case ELDER -> "Play? At my age? ...Well. My tail has not been pounced on in moons.";
            case MEDICINE -> "Not near the herbs! ...Oh, all right. Let's see how sharp you are.";
            case LEADER -> "Even a leader was a kit once. Very well, " + you + ". Show me what you can do.";
        }).speakerEntity(cat).withChoices(choices.toArray(Choice[]::new)));
    }

    /** A cat nothing else has out, busy or asleep on its feet. */
    private static boolean free(WCatEntity c) {
        Set<String> tags = c.getTags();
        return c.isAlive() && !c.isNoAi() && !c.isPassenger() && !c.isBeingCarried && !tags.contains(BookClans.BUSY_TAG)
                && !tags.contains("greatjourney_lost_kit") && !tags.contains("greatjourney_gathering")
                && !Lead.leading(c) && !Lead.fighting(c) && !Pupils.isPupil(c)
                && !c.onBorderPatrolFlag && !c.onHuntingPatrolFlag && !c.returnHomeFlag && !c.returningFromPatrol;
    }

    static void start(ServerPlayer p, WCatEntity cat, Kind kind) {
        Role role = Kin.role(cat, LifeData.get(p.getServer().overworld()));
        if (!Talk.clanmate(p, cat) || !plays(p, role) || !games(role).contains(kind)) return;
        end(BY_PLAYER.get(p.getUUID()));                       // before the cat is asked: it may be in that game
        Dialog.clear(p);
        if (!free(cat)) {
            say(p, cat, "I can't just now!");
            return;
        }
        begin(p, cat, kind, role);
    }

    /** The game itself, once it is settled that these two may play it. */
    static void begin(ServerPlayer p, WCatEntity cat, Kind kind, Role role) {
        end(BY_PLAYER.get(p.getUUID()));
        Game g = new Game(p, kind, role);
        take(g, cat);
        if (kind == Kind.BALL || kind == Kind.TAG) {            // the other kits are never left out of these
            for (WCatEntity k : p.serverLevel().getEntitiesOfClass(WCatEntity.class, cat.getBoundingBox().inflate(16),
                    k -> k != cat && k.getRank() == WCatEntity.Rank.KIT && java.util.Objects.equals(k.getClanUUID(), cat.getClanUUID()) && free(k))) {
                if (g.cats.size() < 3) take(g, k);
            }
        }
        BY_PLAYER.put(g.player, g);
        String you = Joining.catName(p);
        switch (kind) {
            case BALL -> {
                MossBallEntity b = ModEntities.MOSS_BALL.get().create(g.level);
                if (b == null) {
                    end(g);
                    return;
                }
                Item moss = BuiltInRegistries.ITEM.get(ResourceLocation.parse(Tasks.MOSS_BALL));
                if (moss != Items.AIR) b.setStack(new ItemStack(moss));
                b.moveTo((p.getX() + cat.getX()) / 2, Math.max(p.getY(), cat.getY()) + 0.6, (p.getZ() + cat.getZ()) / 2);
                b.addTag(BALL_TAG);
                g.ball = b.getUUID();                             // before it joins the world: an unowned ball is turned away
                g.level.addFreshEntity(b);
                say(p, cat, "Moss-ball! Bat it, " + you + "! Bat it before I get it!");
            }
            case TAG -> say(p, cat, role == Role.KIT || role == Role.APPRENTICE ? "Can't catch me! Can't catch me!"
                    : "Catch me if you can, little one. I won't make it easy.");
            case HIDE -> {
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 90, 0, false, false));
                Ui.subtitle(p, List.of(Line.say(Kin.name(cat), Kin.colour(p), "Shut your eyes! No peeking!").speakerEntity(cat),
                        Line.narrate("You shut your eyes and count: one mouse... two mice... three mice...")));
            }
            case RACE -> {
                g.goal = raceGoal(p);
                if (g.goal == null) {
                    say(p, cat, "There's no room to race here. Somewhere more open!");
                    end(g);
                    return;
                }
                say(p, cat, "Race you to the sparkling place, to the " + Kin.direction(p.getX(), p.getZ(), g.goal.x, g.goal.z) + "! Ready...");
            }
            case POUNCE -> {
                say(p, cat, role == Role.ELDER ? "Creep up on my tail, then. But freeze when I look round: these old eyes miss nothing."
                        : "Creep up on me, and freeze whenever I look round. If I see you move, you're a mouse that got away.");
                Vec3 to = DefaultRandomPos.getPosAway(cat, 10, 3, p.position());
                if (to != null) cat.getNavigation().moveTo(to.x, to.y, to.z, 1.2);
            }
        }
    }

    // --- playing

    private static void tick(MinecraftServer server) {
        for (Game g : List.copyOf(BY_PLAYER.values())) {
            ServerPlayer p = server.getPlayerList().getPlayer(g.player);
            WCatEntity cat = g.level.getEntity(g.cats.get(0)) instanceof WCatEntity c && c.isAlive() ? c : null;
            if (p == null || !p.isAlive() || p.serverLevel() != g.level || cat == null || Lead.fighting(cat)) {
                end(g);                                           // trouble in camp: no game outlasts it
                continue;
            }
            if (p.position().distanceTo(g.anchor) > LEASH || ++g.age > 20 * 150) {
                over(g, p, cat, false, "Where are you going? ...I'll play with you later, then!");
                continue;
            }
            g.phaseAge++;
            Dialog.hold(p, 20);                                   // nobody's window opens over a game (the mentor's did): it waits
            switch (g.kind) {
                case BALL -> ball(g, p, cat);
                case TAG -> tag(g, p, cat);
                case HIDE -> hide(g, p, cat);
                case RACE -> race(g, p, cat);
                case POUNCE -> pounce(g, p, cat);
            }
        }
    }

    private static void ball(Game g, ServerPlayer p, WCatEntity cat) {
        Entity ball = g.level.getEntity(g.ball);
        if (ball == null || !ball.isAlive()) {                    // picked up, or batted to bits
            over(g, p, cat, g.score >= 3, g.score >= 3 ? "It's all in bits! That was the best game EVER." : "Hey, where did the moss-ball go?");
            return;
        }
        for (int i = 0; i < g.cats.size(); i++) {
            if (!(g.level.getEntity(g.cats.get(i)) instanceof WCatEntity c)) continue;
            if ((g.age + i * 3) % 6 == 0) c.getNavigation().moveTo(ball, i == 0 ? speed(g.role) : 1.15);
            if (c.distanceToSqr(ball) < 2.6 && (g.age + i * 11) % 30 == 0 && ball instanceof MossBallEntity m) m.kickBall(c);
        }
        if (g.age % 20 == 0) bar(p, "Moss-ball: " + g.score + (g.score == 1 ? " bat" : " bats") + "   " + clock(60 * 20 - g.age));
        if (g.age < 60 * 20) return;
        over(g, p, cat, g.score >= 5, g.score >= 12 ? "Did you SEE that? " + g.score + " bats! You're the best moss-ball player in all the Clans!"
                : g.score >= 5 ? g.score + " bats! You're nearly as good as me. Nearly."
                : g.score > 0 ? "Only " + g.score + "? I got it loads more than that. Again tomorrow!" : "You have to BAT it, " + Joining.catName(p) + "! Like this! Next time.");
    }

    private static void tag(Game g, ServerPlayer p, WCatEntity cat) {
        double d = cat.distanceTo(p);
        if (g.phase == 0) {                                       // the cat runs
            if (g.phaseAge % 8 == 1) {
                Vec3 to = cat.position().distanceTo(g.anchor) > 16 ? DefaultRandomPos.getPosTowards(cat, 8, 3, g.anchor, Math.PI / 2)
                        : DefaultRandomPos.getPosAway(cat, 8, 3, p.position());
                if (to != null) cat.getNavigation().moveTo(to.x, to.y, to.z, speed(g.role));
            }
            along(g, cat);
            if (g.phaseAge % 20 == 0) bar(p, "Catch " + Kin.name(cat) + "!   " + clock(45 * 20 - g.phaseAge));
            if (d < 1.8) {
                g.score++;
                g.phase(1);
                cat.getNavigation().stop();
                sound(cat, SoundEvents.CAT_PURREOW, 1.4f);
                say(p, cat, "You got me! Now I'M the fox. Run, " + Joining.catName(p) + ", run!");
            } else if (g.phaseAge > 45 * 20) {
                over(g, p, cat, false, "Too slow, too slow! You'll have to be quicker than that to catch " + (g.role == Role.KIT ? "me!" : "a mouse."));
            }
            return;
        }
        if (g.phaseAge < 50) {                                    // a head start
            cat.getLookControl().setLookAt(p, 30, 30);
            return;
        }
        if (g.phaseAge % 5 == 0) cat.getNavigation().moveTo(p, speed(g.role) + 0.1);
        along(g, cat);
        if (g.phaseAge % 20 == 0) bar(p, "Run!   " + clock(50 + 25 * 20 - g.phaseAge));
        if (d < 1.5) {
            sound(cat, SoundEvents.CAT_PURREOW, 1.4f);
            over(g, p, cat, true, "Got you! That's one each. You're fast, though. Really fast.");
        } else if (g.phaseAge > 50 + 25 * 20) {
            g.score++;
            over(g, p, cat, true, "I... can't... catch you! *pant* When you're a warrior, nothing will get away from you.");
        }
    }

    /** The kits who joined in scamper after the playmate. */
    private static void along(Game g, WCatEntity cat) {
        if (g.age % 10 != 0) return;
        for (int i = 1; i < g.cats.size(); i++) {
            if (g.level.getEntity(g.cats.get(i)) instanceof WCatEntity k && k.distanceToSqr(cat) > 9) k.getNavigation().moveTo(cat, 1.2);
        }
    }

    private static void hide(Game g, ServerPlayer p, WCatEntity cat) {
        if (g.phase == 0) {
            if (g.phaseAge == 50) {                               // while the player's eyes are shut
                Vec3 spot = hidingPlace(p, cat);
                cat.getNavigation().stop();
                cat.teleportTo(spot.x, spot.y, spot.z);
                cat.fallDistance = 0;
                cat.setInSittingPose(true);
                g.goal = spot;
            }
            if (g.phaseAge >= 90) {
                g.phase(1);
                Ui.subtitle(p, List.of(Line.narrate("...ten mice! Ready or not, here you come. " + Kin.name(cat) + " is hiding somewhere close by.")));
            }
            return;
        }
        if (!cat.getNavigation().isDone()) cat.getNavigation().stop();
        if (g.phaseAge % 240 == 120) {                            // a giggle gives the hider away, a little
            sound(cat, SoundEvents.CAT_AMBIENT, 1.6f);
            bar(p, "A muffled mew, somewhere to the " + Kin.direction(p.getX(), p.getZ(), cat.getX(), cat.getZ()) + "...");
        } else if (g.phaseAge % 20 == 0 && g.phaseAge % 240 > 160) {
            bar(p, "Find " + Kin.name(cat) + "!   " + clock(80 * 20 - g.phaseAge));
        }
        double d = cat.distanceTo(p);
        if (d < 2.5 || d < 5 && Lead.inSight(p, cat.position())) {
            g.score++;
            over(g, p, cat, true, g.phaseAge < 30 * 20 ? "Already? How did you find me so FAST? You must have peeked!"
                    : "You found me! I thought I had the best hiding place in the whole camp.");
        } else if (g.phaseAge > 80 * 20) {
            over(g, p, cat, false, "I win! You walked right past me! I'm the best hider in all the Clans.");
        }
    }

    /** Somewhere near the player that they cannot see from where they stand; failing that, simply somewhere near. */
    private static Vec3 hidingPlace(ServerPlayer p, WCatEntity cat) {
        RandomSource r = cat.getRandom();
        Vec3 any = cat.position();
        for (int i = 0; i < 24; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 9 + r.nextDouble() * 11;
            int x = (int) Math.floor(p.getX() + Math.cos(a) * d), z = (int) Math.floor(p.getZ() + Math.sin(a) * d);
            if (!p.serverLevel().hasChunk(x >> 4, z >> 4)) continue;
            BlockPos at = BookClans.safeSpot(p.serverLevel(), x, z, 2);
            if (at == null || Math.abs(at.getY() - p.getY()) > 6) continue;
            Vec3 v = new Vec3(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            if (!Lead.inSight(p, v)) return v;
            any = v;
        }
        return any;
    }

    /** A place to race to: open ground 20 to 28 blocks off (nearer in a tight camp), about level with the player. Null where there is none. */
    private static Vec3 raceGoal(ServerPlayer p) {
        RandomSource r = p.getRandom();
        for (int i = 0; i < 48; i++) {                            // nearer and nearer: a walled camp has little room
            double a = r.nextDouble() * Math.PI * 2, d = (i < 16 ? 20 : i < 32 ? 14 : 9) + r.nextDouble() * 8;
            int x = (int) Math.floor(p.getX() + Math.cos(a) * d), z = (int) Math.floor(p.getZ() + Math.sin(a) * d);
            if (!p.serverLevel().hasChunk(x >> 4, z >> 4)) continue;
            BlockPos at = BookClans.safeSpot(p.serverLevel(), x, z, 2);
            if (at != null && Math.abs(at.getY() - p.getY()) <= 5) return new Vec3(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        }
        return null;
    }

    private static void race(Game g, ServerPlayer p, WCatEntity cat) {
        if (g.age % 5 == 0) {
            g.level.sendParticles(p, ParticleTypes.END_ROD, true, g.goal.x, g.goal.y + 1.2, g.goal.z, 4, 0.2, 0.8, 0.2, 0.01);
            g.level.sendParticles(p, ParticleTypes.HAPPY_VILLAGER, true, g.goal.x, g.goal.y + 0.4, g.goal.z, 3, 0.6, 0.2, 0.6, 0);
        }
        if (g.phase == 0) {
            cat.getNavigation().stop();
            cat.getLookControl().setLookAt(g.goal.x, g.goal.y + 0.5, g.goal.z);
            if (g.phaseAge == 30) bar(p, "Steady...");
            if (g.phaseAge >= 60) {
                g.phase(1);
                bar(p, "GO!");
                sound(cat, SoundEvents.CAT_PURREOW, 1.5f);
            }
            return;
        }
        if (g.phaseAge % 10 == 1) cat.getNavigation().moveTo(g.goal.x, g.goal.y, g.goal.z, speed(g.role) + 0.1);
        double mine = Math.hypot(p.getX() - g.goal.x, p.getZ() - g.goal.z), theirs = Math.hypot(cat.getX() - g.goal.x, cat.getZ() - g.goal.z);
        if (mine < 2.5) {
            g.score++;
            over(g, p, cat, true, g.role == Role.KIT || g.role == Role.APPRENTICE ? "No fair! You've got longer legs! ...All right, you won. This time."
                    : "Well run, " + Joining.catName(p) + "! WindClan had better watch out when you're grown.");
        } else if (theirs < 2) {
            over(g, p, cat, false, g.role == Role.KIT || g.role == Role.APPRENTICE ? "I win! I win! I'm the fastest cat in the forest!"
                    : "Not bad at all. Keep running like that, and one day you'll leave me behind.");
        } else if (g.phaseAge > 45 * 20) {
            over(g, p, cat, false, "Did you get lost? The sparkling place was right there!");
        }
    }

    private static void pounce(Game g, ServerPlayer p, WCatEntity cat) {
        if (g.phase == 0) {                                       // the cat takes its place, a little way off
            if (g.phaseAge < 40 || g.phaseAge < 80 && !cat.getNavigation().isDone()) return;   // (time to read the rules, at least)
            cat.getNavigation().stop();
            cat.setInSittingPose(true);
            float yaw = (float) Math.toDegrees(Math.atan2(cat.getZ() - p.getZ(), cat.getX() - p.getX())) - 90;
            cat.setYRot(yaw);
            cat.yBodyRot = yaw;
            cat.yHeadRot = yaw;
            g.phase(1);
            g.lookAt = 50 + cat.getRandom().nextInt(50);
            g.last = p.position();
            return;
        }
        double moved = Math.hypot(p.getX() - g.last.x, p.getZ() - g.last.z);
        g.last = p.position();
        if (g.phaseAge == g.lookAt - 14) {                        // fair warning: the ears go first
            sound(cat, SoundEvents.CAT_AMBIENT, 1.9f);
            bar(p, Kin.name(cat) + "'s ears twitch...");
        }
        if (g.phaseAge == g.lookAt) {
            g.watching = true;
            bar(p, "Freeze!");
        }
        if (g.watching) {
            cat.getLookControl().setLookAt(p, 60, 60);
            if (g.phaseAge > g.lookAt + 4 && moved > 0.06) {
                g.watching = false;
                g.lookAt = g.phaseAge + 50 + cat.getRandom().nextInt(50);
                if (++g.strikes >= 3) {
                    over(g, p, cat, false, "Saw you again! That mouse is long gone. Keep still as a stone when the prey looks up: remember that.");
                    return;
                }
                say(p, cat, g.strikes == 1 ? "I saw that! Keep still when I look." : "Saw you! One more and the mouse gets away.");
            } else if (g.phaseAge > g.lookAt + 34) {
                g.watching = false;
                g.lookAt = g.phaseAge + 40 + cat.getRandom().nextInt(60);
            }
        } else {
            cat.getLookControl().setLookAt(cat.getX() * 2 - p.getX(), cat.getEyeY(), cat.getZ() * 2 - p.getZ());
            if (cat.distanceTo(p) < 1.9) {
                g.score++;
                sound(cat, SoundEvents.CAT_HISS, 1.5f);
                over(g, p, cat, true, switch (g.role) {
                    case ELDER -> "Mrrow! My tail! ...Hah. Not a sound. You'll feed this Clan well one day, young one.";
                    case LEADER -> "Oof! Pounced on by a kit, in front of the whole Clan. Well stalked, " + Joining.catName(p) + ". Very well stalked.";
                    case KIT, APPRENTICE -> "Eek! I didn't hear you at ALL! Show me how you did that!";
                    default -> "Mrrow! Got me. I never heard a paw-step. That's a hunter's crouch already, " + Joining.catName(p) + ".";
                });
                return;
            }
        }
        if (g.phaseAge % 20 == 0 && !g.watching && g.phaseAge < g.lookAt - 14) bar(p, "Creep up on " + Kin.name(cat) + "   " + clock(90 * 20 - g.phaseAge));
        if (g.phaseAge > 90 * 20) over(g, p, cat, false, "Are you still back there? My legs have gone to sleep. Another time!");
    }

    /** How fast a playmate runs: the young ones flat out, the grown ones holding back. */
    private static double speed(Role role) {
        return role == Role.KIT ? 1.2 : role == Role.APPRENTICE ? 1.3 : 1.15;
    }

    // --- ending

    /** The game is done: the playmate's last word, what the Clan made of it, and the cats go back to their day. */
    private static void over(Game g, ServerPlayer p, WCatEntity cat, boolean won, String words) {
        end(g);
        say(p, cat, words);
        CompoundTag root = QuestState.root(p);
        root.putLong(ASKED, p.level().getGameTime());              // a breather before the next kit comes asking
        if (won) {
            bump(root, g.kind.word());
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 30, 0, false, false));
            g.level.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.8, cat.getZ(), 4, 0.3, 0.3, 0.3, 0);
        }
        // whoever is minding the nursery saw all of it
        LifeData life = LifeData.get(p.getServer().overworld());
        for (WCatEntity w : g.level.getEntitiesOfClass(WCatEntity.class, cat.getBoundingBox().inflate(20), w -> w != cat && Talk.clanmate(p, w) && w.isAlive())) {
            Role r = Kin.role(w, life);
            if (r != Role.QUEEN && r != Role.ELDER) continue;
            Ui.subtitle(p, List.of(Line.say(Kin.name(w), Kin.colour(p), r == Role.QUEEN
                    ? (won ? "Well played, you two! Mind the fresh-kill pile." : "Never mind, little one. Nobody wins every game.")
                    : (won ? "Hah! I was just the same at that age. Faster, mind." : "In my day we played till moonhigh. Go again!")).speakerEntity(w)));
            break;
        }
        long day = p.level().getDayTime() / 24000L + 1;            // a lively nursery is a healthy Clan: noticed once a day
        if (root.getLong(DAY) != day) {
            root.putLong(DAY, day);
            Deeds.weigh(p, 1, 0);
        }
    }

    private static void bump(CompoundTag root, String key) {
        CompoundTag m = root.getCompound(MEMORY);
        m.putInt(key, m.getInt(key) + 1);
        root.put(MEMORY, m);
    }

    /** What the Clan will say of this kit's play at their apprentice ceremony, or null for one who never won a game. */
    public static String remembered(ServerPlayer p) {
        CompoundTag m = QuestState.root(p).getCompound(MEMORY);
        String best = null;
        for (String k : m.getAllKeys()) if (best == null || m.getInt(k) > m.getInt(best)) best = k;
        if (best == null) return null;
        return switch (best) {
            case "ball" -> "never has the nursery's moss-ball been batted so hard";
            case "tag" -> "no kit was ever harder to catch";
            case "hide" -> "no hiding place in this camp is safe from them";
            case "race" -> "already they outrun cats twice their size";
            case "pounce" -> "not even my own tail has been safe";
            default -> "they know their herbs better than some warriors";
        };
    }

    private static void end(Game g) {
        if (g == null) return;
        BY_PLAYER.remove(g.player, g);
        for (UUID id : g.cats) {
            BY_CAT.remove(id, g);
            if (g.level.getEntity(id) instanceof WCatEntity c) release(c);
        }
        if (g.ball != null && g.level.getEntity(g.ball) instanceof Entity ball) ball.discard();
    }

    private static void take(Game g, WCatEntity cat) {
        cat.addTag(BookClans.BUSY_TAG);
        cat.addTag(TAG);
        cat.mode = WCatEntity.CatMode.WANDER;
        cat.setOrderedToSit(false);
        cat.setInSittingPose(false);
        if (cat.isResting()) cat.setResting(false, 0);
        if (cat.isChilling()) cat.setChilling(false, 0);
        cat.getNavigation().stop();
        cat.goalSelector.removeAllGoals(x -> x instanceof Hold);
        cat.goalSelector.addGoal(-1, new Hold(cat));
        g.cats.add(cat.getUUID());
        BY_CAT.put(cat.getUUID(), g);
    }

    private static void release(WCatEntity cat) {
        cat.removeTag(TAG);
        cat.removeTag(BookClans.BUSY_TAG);
        cat.goalSelector.removeAllGoals(x -> x instanceof Hold);
        cat.setInSittingPose(false);
        cat.getNavigation().stop();
    }

    /** Keeps the cat's own goals off its legs and eyes while it plays: the game steers it. */
    private static final class Hold extends Goal {
        private final WCatEntity cat;

        Hold(WCatEntity cat) {
            this.cat = cat;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return BY_CAT.containsKey(cat.getUUID()) && !Lead.fighting(cat);
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }
    }

    // --- the medicine cat's herb quiz

    static void quiz(ServerPlayer p, WCatEntity cat) {
        if (!Talk.clanmate(p, cat) || Kin.role(cat, LifeData.get(p.getServer().overworld())) != Role.MEDICINE) return;
        QUIZ.put(p.getUUID(), new int[] {0, 0, 0});
        ask(p, cat, "Every kit should know a herb or two. Three questions!");
    }

    private static void ask(ServerPlayer p, WCatEntity cat, String before) {
        int[] q = QUIZ.get(p.getUUID());
        RandomSource r = p.getRandom();
        List<Integer> herbs = new ArrayList<>();
        while (herbs.size() < 3) {
            int h = r.nextInt(Tasks.HERBS.length);
            if (!herbs.contains(h)) herbs.add(h);
        }
        q[0] = herbs.get(r.nextInt(3));
        String use = Tasks.HERBS[q[0]][2];
        List<Choice> choices = new ArrayList<>();
        for (int h : herbs) choices.add(Choice.of(cap(Tasks.HERBS[h][1]), "greatjourney quest answer " + cat.getId() + " " + h));
        Dialog.play(p, Line.say(Kin.name(cat), Kin.colour(p), before + " " + (use.startsWith("the ") ? "Which herb is " : "Which herb do we use ") + use + "?")
                .speakerEntity(cat).withChoices(choices.toArray(Choice[]::new)));
    }

    static void answer(ServerPlayer p, WCatEntity cat, int herb) {
        int[] q = QUIZ.get(p.getUUID());
        if (q == null) return;
        boolean right = herb == q[0];
        String name = Tasks.HERBS[q[0]][1];
        q[1]++;
        if (right) q[2]++;
        String said = right ? "Yes! " + cap(name) + "." : "No. It's " + name + ": remember it.";
        if (q[1] < 3) {
            ask(p, cat, said + " Next.");
            return;
        }
        QUIZ.remove(p.getUUID());
        if (q[2] >= 2) bump(QuestState.root(p), "quiz");
        Dialog.play(p, Line.say(Kin.name(cat), Kin.colour(p), said + " " + (q[2] == 3 ? "Three out of three! StarClan help me, I may have an apprentice in you yet."
                : q[2] == 2 ? "Two out of three. Not bad for a cat who was meant to be playing."
                : "Hm. " + q[2] + " out of three. Come and sniff the herb store with me some time: your nose will learn them.")).speakerEntity(cat));
    }

    // --- small things

    private static String cap(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String clock(int ticks) {
        int s = Math.max(0, ticks) / 20;
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    private static void say(ServerPlayer p, WCatEntity cat, String text) {
        Ui.subtitle(p, List.of(Line.say(Kin.name(cat), Kin.colour(p), text).speakerEntity(cat)));
    }

    private static void bar(ServerPlayer p, String text) {
        p.displayClientMessage(Component.literal(text), true);
    }

    private static void sound(WCatEntity cat, SoundEvent s, float pitch) {
        cat.level().playSound(null, cat.blockPosition(), s, SoundSource.NEUTRAL, 1.2f, pitch);
    }
}
