package com.ninjacat.greatjourney.clanlands.life;

import com.ninjacat.greatjourney.clanlands.world.ClanWorld;
import com.ninjacat.greatjourney.clanlore.nav.CatNavigation;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.Level;

/**
 * Plans the way for every cat's long walks on the Clan lands' own map ({@link Route}): round the lake, the rivers
 * and the gorges, along the Thunderpaths' verges, as a cat leading a player already does. Only the overworld has the
 * map; elsewhere a long walk heads straight on and finds its way round as it goes. Also tells the cats where the
 * Thunderpaths' monsters are, so they wait at the verge for one to pass.
 */
final class CatWays {
    private CatWays() {}

    /** How long a planned way is reused for cats setting off from about the same place to about the same place. */
    private static final long KEEP = 20 * 120;

    private record Way(CompletableFuture<List<double[]>> plan, long at) {}

    /** Only ever touched on the server thread: cats ask for their ways as they tick. */
    private static final Map<Long, Way> WAYS = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Way> e) {
            return size() > 256;
        }
    };

    static void init() {
        CatNavigation.planner((level, fx, fz, tx, tz) -> {
            ClanWorld w = ClanWorld.current();
            if (w == null || level.dimension() != Level.OVERWORLD) return null;
            long now = level.getGameTime();
            // a patrol sets off together and every cat of it is going the same way: they share one plan
            long key = ((long) ((int) Math.floor(fx) >> 4) & 0xFFFFL) << 48 | ((long) ((int) Math.floor(fz) >> 4) & 0xFFFFL) << 32
                    | ((long) ((int) Math.floor(tx) >> 3) & 0xFFFFL) << 16 | ((long) ((int) Math.floor(tz) >> 3) & 0xFFFFL);
            Way had = WAYS.get(key);
            if (had != null && now - had.at() < KEEP && !had.plan().isCompletedExceptionally()) return had.plan();
            CompletableFuture<List<double[]>> plan = Route.planAsync(w, fx, fz, tx, tz);
            WAYS.put(key, new Way(plan, now));
            return plan;
        });
        // the monsters drive only in the overworld's Clan lands
        CatNavigation.traffic((level, x, z) -> level.dimension() == Level.OVERWORLD
                && com.ninjacat.greatjourney.clanlands.life.traffic.Traffic.coming(x, z));
    }
}
