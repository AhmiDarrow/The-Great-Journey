package com.ninjacat.greatjourney.clanlands.life.quests;

import com.ninjacat.greatjourney.clanlands.life.BookClans;
import com.ninjacat.greatjourney.clanlands.life.Dialog;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.snowteb.warriorcats_events.entity.ModEntities;
import net.snowteb.warriorcats_events.entity.custom.wcat.WCatEntity;

/** Play ({@link KitPlay}): who joins a game, that they are kept out of the camp routine, and that every cat is given back. */
@GameTestHolder("clanlands")
@PrefixGameTestTemplate(false)
public final class KitPlayGameTests {
    private KitPlayGameTests() {}

    private static WCatEntity kit(GameTestHelper h, String name, int x, UUID clan) {
        WCatEntity cat = ModEntities.WCAT.get().create(h.getLevel());
        BlockPos at = h.absolutePos(new BlockPos(x, 2, 4));
        cat.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        cat.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
        cat.setCustomName(Component.literal(name));
        cat.setRank(WCatEntity.Rank.KIT);
        h.getLevel().addFreshEntity(cat);
        cat.setClanUUID(clan);
        return cat;
    }

    @GameTest(template = "empty")
    public static void aGameOfTagBorrowsTheKitsAndGivesThemBack(GameTestHelper h) {
        ServerPlayer p = net.neoforged.neoforge.common.util.FakePlayerFactory.get(h.getLevel(),
                new com.mojang.authlib.GameProfile(UUID.nameUUIDFromBytes("play_kit".getBytes()), "play_kit"));
        QuestState.reset(p);
        Dialog.forget(p);
        BlockPos at = h.absolutePos(new BlockPos(2, 2, 2));
        p.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        UUID clan = UUID.randomUUID();
        WCatEntity first = kit(h, "Firstkit", 1, clan), second = kit(h, "Secondkit", 2, clan), busy = kit(h, "Busykit", 3, clan);
        WCatEntity other = kit(h, "Otherkit", 4, UUID.randomUUID());
        try {
            busy.addTag(BookClans.BUSY_TAG);
            h.assertFalse(KitPlay.playing(p), "no game yet");
            KitPlay.begin(p, first, KitPlay.Kind.TAG, Kin.Role.KIT);
            h.assertTrue(KitPlay.playing(p), "the game is on");
            h.assertTrue(first.getTags().contains(KitPlay.TAG) && second.getTags().contains(KitPlay.TAG), "the playmate and the free kit beside it both play");
            h.assertTrue(first.getTags().contains(BookClans.BUSY_TAG), "a cat at play is kept out of its Clan routine");
            h.assertFalse(busy.getTags().contains(KitPlay.TAG) || other.getTags().contains(KitPlay.TAG), "a busy kit and another Clan's kit are left alone");
            KitPlay.begin(p, first, KitPlay.Kind.BALL, Kin.Role.KIT);
            long balls = java.util.stream.StreamSupport.stream(h.getLevel().getEntities().getAll().spliterator(), false)
                    .filter(e -> e.isAlive() && e.getTags().contains(KitPlay.BALL_TAG)).count();
            h.assertTrue(balls == 1, balls + " moss-balls: the game sets out its own, and it is let into the world");
            KitPlay.stop(p);
            h.assertFalse(KitPlay.playing(p), "stopped, the game is over");
            h.assertFalse(first.getTags().contains(BookClans.BUSY_TAG) || second.getTags().contains(BookClans.BUSY_TAG)
                    || first.getTags().contains(KitPlay.TAG), "and its cats are the Clan's again");
            h.assertTrue(busy.getTags().contains(BookClans.BUSY_TAG), "a cat busy elsewhere was never touched");
            h.assertTrue(java.util.stream.StreamSupport.stream(h.getLevel().getEntities().getAll().spliterator(), false)
                    .noneMatch(e -> e.isAlive() && e.getTags().contains(KitPlay.BALL_TAG)), "and the moss-ball is taken in");
        } finally {
            KitPlay.stop(p);
            for (WCatEntity c : new WCatEntity[] {first, second, busy, other}) c.discard();
            QuestState.reset(p);
        }
        h.succeed();
    }
}
