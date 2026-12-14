package com.ninjacat.greatjourney.clanlore.nav;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * How every Clan cat finds its way, given to Warrior Cats Events' cats in place of the plain mob navigation (by
 * {@code WCatNavigationMixin}), so WCE's own goals (going home, patrols, hunting, following) walk as well as ours.
 *
 * <p>The plain navigation looks no further than the cat's follow range, sixteen blocks, and gives up after 256 steps
 * of search. Anything further away was walked in blind sixteen-block hops straight at the place, which ran a cat into
 * every lake shore, camp wall and gorge on the way and left it there; a place in land not yet loaded could not be
 * walked to at all (a cat sent home from a long patrol stood where it was). And a path was a staircase of block
 * corners, the cat weaving across open grass. This navigation instead:
 * <ul>
 *   <li><b>Walks far in stretches.</b> A place beyond one search's reach is a <i>walk</i>: the way there is planned on
 *   the world's own map where a pack provides one ({@link #planner}: round the lake, the rivers and the gorges, along
 *   a Thunderpath's verge), and walked a stretch of about {@link #LEG} blocks at a time over the real ground. Without
 *   a plan each stretch heads for the place, and turns aside to find a way on when the straight one is blocked. The
 *   walk carries on by itself until the cat is there: callers see one long path, done when it arrives or gives up.</li>
 *   <li><b>Searches properly.</b> A search reaches {@link #NEAR} blocks and looks at up to {@link #NODES} spots.</li>
 *   <li><b>Walks straight.</b> Where the ground between the cat and a spot further along its path is level and firm,
 *   it heads straight there, so it crosses a clearing in a line, not in steps.</li>
 *   <li><b>Gets unstuck.</b> When the cat stops getting anywhere (a fence, a block put in its way, a crowd) the spot
 *   it was trying to reach is shunned for half a minute and the stretch is worked out again round it. A long walk
 *   that is stuck again and again may move the cat on a few blocks, but only where no player could see it go or
 *   arrive. A place just found to be out of reach is not searched for again at once.</li>
 *   <li><b>Changes pace like a cat.</b> It speeds up from a standstill over a moment instead of all at once, and
 *   slows as it comes up to where it is going.</li>
 * </ul>
 */
public class CatNavigation extends GroundPathNavigation {
    /** The furthest one search reaches; anything further is a walk in stretches. */
    public static final float NEAR = 44;
    /** Spots one search may look at (the plain navigation: 256). */
    public static final int NODES = 1600;
    /** About how far one stretch of a long walk goes. */
    public static final double LEG = 30;
    /** A waypoint of the planned way counts as passed this close. */
    static final double WAYPOINT = 6;
    /** A long walk that has got no nearer for this long (thirty seconds) is given up. */
    static final int GIVE_UP = 20 * 30;
    /** A place found out of reach is not searched for again from about the same spot for this long. */
    static final int RETRY = 40;
    /** How long a spot the cat got stuck on is shunned. */
    static final int SHUN = 20 * 30;
    /** Times stuck on one walk before it is given up (a long walk may be moved on instead). */
    static final int STUCK_LIMIT = 4;
    /** How far ahead along the path the cat looks for a straight line. */
    static final int PULL = 8;
    /** Cats keep clear of being moved in view of anyone this close. */
    static final double SEEN = 96;

    /** Plans the way for a long walk, off the server thread; null where it can't (another dimension, no map). */
    @FunctionalInterface
    public interface Planner {
        @Nullable
        CompletableFuture<List<double[]>> plan(ServerLevel level, double fromX, double fromZ, double toX, double toZ);
    }

    private static volatile Planner planner;

    /** Installs the pack's route planner; its waypoints are {x, z}, the place itself last. */
    public static void planner(@Nullable Planner p) {
        planner = p;
    }

    /** Tells whether a Twoleg monster is coming along the Thunderpath at x, z (or still passing it). */
    @FunctionalInterface
    public interface Traffic {
        boolean coming(ServerLevel level, double x, double z);
    }

    private static volatile Traffic traffic;

    /** Installs the pack's Thunderpath traffic, so cats wait at the verge for a monster to pass before they cross. */
    public static void traffic(@Nullable Traffic t) {
        traffic = t;
    }

    /** Longest a cat waits at the verge (ten seconds): then it crosses anyway. */
    static final int WAIT_LIMIT = 20 * 10;

    // ---- the walk under way, if any ----
    @Nullable
    private BlockPos goal;
    private int goalReach;
    @Nullable
    private Entity goalEntity;
    private boolean longWalk, finalLeg, ownMove, inTick, stuckNow;
    @Nullable
    private List<double[]> way;
    private int wayAt;
    @Nullable
    private CompletableFuture<List<double[]>> planning;
    private double best;
    private long lastProgress, retryLegAt;
    private int stuckTimes, legFails;
    @Nullable
    private Path stuckPath;
    /** Where it waits for a monster to pass before stepping onto the Thunderpath, and since when. */
    @Nullable
    private BlockPos waitingAt;
    private long waitSince, crossFreelyUntil;

    // ---- memory ----
    private final Long2LongOpenHashMap shunned = new Long2LongOpenHashMap();
    @Nullable
    private BlockPos failedTarget;
    @Nullable
    private Vec3 failedFrom;
    private long failedAt = Long.MIN_VALUE / 2;

    // ---- pace ----
    /** The pace asked for; {@code speedModifier} eases toward it. */
    private double want;
    private int lastPulled = -1;
    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();

    public CatNavigation(Mob mob, Level level) {
        super(mob, level);
        if (this.nodeEvaluator instanceof CatNodeEvaluator cats) cats.shun(this::isShunned);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        // called from the constructor, before this class's own fields are set: touch only the inherited ones
        CatNodeEvaluator cats = new CatNodeEvaluator();
        cats.setCanPassDoors(true);
        this.nodeEvaluator = cats;
        return new PathFinder(cats, Math.max(maxVisitedNodes, NODES));
    }

    // ------------------------------------------------------------------------------------------------ searching

    /** One search reaches as far as the place it is for, up to {@link #NEAR} blocks (the plain range is 16). */
    @Override
    @Nullable
    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy, float followRange) {
        float range = followRange;
        if (targets != null && !targets.isEmpty()) {
            double far = 0;
            for (BlockPos t : targets) far = Math.max(far, Math.sqrt(t.distToCenterSqr(mob.getX(), mob.getY(), mob.getZ())));
            range = (float) Math.min(NEAR, Math.max(followRange, far + 6));
        }
        return super.createPath(targets, regionOffset, offsetUpward, accuracy, range);
    }

    // ------------------------------------------------------------------------------------------------ walking

    @Override
    public boolean moveTo(double x, double y, double z, double speed) {
        return moveTo(x, y, z, 1, speed);
    }

    @Override
    public boolean moveTo(double x, double y, double z, int accuracy, double speed) {
        return walkTo(BlockPos.containing(x, y, z), accuracy, speed, null);
    }

    @Override
    public boolean moveTo(Entity entity, double speed) {
        // near: chased as the plain navigation does, a fresh path to wherever it now stands
        if (flatTo(entity.getX(), entity.getZ()) <= NEAR - 8) return super.moveTo(entity, speed);
        return walkTo(entity.blockPosition(), 1, speed, entity);
    }

    /** Someone else's path (Clanlands' guides plan their own): followed as it is, and any walk of ours ends. */
    @Override
    public boolean moveTo(@Nullable Path path, double speed) {
        boolean idle = super.isDone();
        if (!ownMove) clearWalk();
        double pace = idle ? startPace(speed) : (this.speedModifier > 0 ? this.speedModifier : speed);
        boolean ok = super.moveTo(path, pace);
        this.want = speed;
        return ok;
    }

    @Override
    public void setSpeedModifier(double speed) {
        this.want = speed;
        if (super.isDone()) super.setSpeedModifier(speed);
    }

    @Override
    public void stop() {
        if (inTick) {
            // the plain navigation gave up on its path: the cat got nowhere for a while. Kept to work round it
            if (this.path != null && !this.path.isDone()) {
                stuckNow = true;
                stuckPath = this.path;
            }
        } else {
            clearWalk();
        }
        super.stop();
    }

    /** Still on its way while a walk is under way, between its stretches too. */
    @Override
    public boolean isDone() {
        return super.isDone() && (goal == null || inTick);
    }

    /** The place a walk is going to, if one is under way. */
    @Nullable
    public BlockPos walkGoal() {
        return goal;
    }

    private boolean walkTo(BlockPos target, int accuracy, double speed, @Nullable Entity entity) {
        long now = level.getGameTime();
        if (goal != null && goalEntity == entity && goalReach == accuracy && goal.distSqr(target) <= (entity != null ? 25 : 4)) {
            this.want = speed;                                        // the same walk, asked for again: it goes on
            if (entity != null) goal = target.immutable();
            return true;
        }
        if (failedTarget != null && now - failedAt < RETRY && failedTarget.distSqr(target) <= 4 && failedFrom != null
                && failedFrom.distanceToSqr(mob.position()) < 4) return false;   // just found out of reach from here
        boolean idle = super.isDone();
        clearWalk();
        goal = target.immutable();
        goalReach = Math.max(0, accuracy);
        goalEntity = entity;
        want = speed;
        best = flatTo(goal);
        lastProgress = now;
        longWalk = best > NEAR - 4;
        if (longWalk) plan();
        if (idle) this.speedModifier = startPace(speed);
        if (!nextLeg()) {
            failed(target);
            clearWalk();
            return false;
        }
        return true;
    }

    private void clearWalk() {
        goal = null;
        goalEntity = null;
        way = null;
        wayAt = 0;
        planning = null;
        longWalk = false;
        finalLeg = false;
        stuckTimes = 0;
        legFails = 0;
        stuckPath = null;
        waitingAt = null;
    }

    private void failed(BlockPos target) {
        failedTarget = target.immutable();
        failedFrom = mob.position();
        failedAt = level.getGameTime();
    }

    private void plan() {
        Planner p = planner;
        if (p == null || goal == null || !(level instanceof ServerLevel sl)) return;
        try {
            planning = p.plan(sl, mob.getX(), mob.getZ(), goal.getX() + 0.5, goal.getZ() + 0.5);
        } catch (RuntimeException e) {
            planning = null;
        }
    }

    /**
     * Sets the cat off on the next stretch of its walk: the last one straight to the place once it is within one
     * search, else about {@link #LEG} blocks on toward the next waypoint (or the place itself, with no plan). A
     * stretch must take the cat nearer: when the straight one doesn't, it tries turning aside to either hand.
     */
    private boolean nextLeg() {
        if (goal == null) return false;
        double dist = flatTo(goal);
        boolean onWay = way != null && wayAt < way.size() - 1;
        if (dist <= NEAR - 6 && !onWay || dist <= LEG * 0.5) {
            finalLeg = true;
            Path p = createPath(goalEntity == null && goalReach <= 1 ? spread(goal) : goal, goalReach);
            if (p == null) return false;
            Node end = p.getEndNode();
            // as near as it gets: the walk goes there, unless that is no nearer than here (then it is over)
            if (!p.canReach() && (end == null || flat(end.x + 0.5, end.z + 0.5, goal) > dist - 1)) return false;
            return follow(p);
        }
        finalLeg = false;
        double[] aim = aim();
        double ax = aim[0] - mob.getX(), az = aim[1] - mob.getZ();
        double len = Math.max(0.001, Math.hypot(ax, az));
        double reach = Math.min(LEG, len);
        // straight on first, then turning aside further and further to either hand
        for (double turn : new double[] {0, 35, -35, 70, -70, 110, -110}) {
            double a = Math.atan2(az, ax) + Math.toRadians(turn);
            double r = turn == 0 ? reach : Math.min(reach, LEG * 0.7);
            BlockPos at = ground(mob.getX() + Math.cos(a) * r, mob.getZ() + Math.sin(a) * r);
            if (at == null) continue;
            Path p = createPath(at, 2);
            if (p == null || p.getNodeCount() < 2) continue;
            Node end = p.getEndNode();
            if (end == null) continue;
            double endTo = flat(end.x + 0.5, end.z + 0.5, goal), endToAim = Math.hypot(end.x + 0.5 - aim[0], end.z + 0.5 - aim[1]);
            // it gets the cat nearer the place, or nearer the waypoint it is walking to
            if (endTo < dist - 2 || (turn == 0 && onWay && endToAim < len - 2)) return follow(p);
            if (turn != 0 && endTo < dist + 4 && Math.hypot(end.x + 0.5 - mob.getX(), end.z + 0.5 - mob.getZ()) > 6) return follow(p);   // a way round
        }
        // that waypoint can't be got to from here (a fallen tree, a builder's wall): on to the one after it
        if (onWay) {
            wayAt++;
            return nextLegOnce();
        }
        return false;
    }

    private boolean skipping;

    /**
     * Where to stand at {@code at}: the spot itself, or, when another creature already stands there (a patrol
     * arriving together, kits round the elder), the nearest clear spot beside it, so cats gather round a place instead
     * of shoving into one block.
     */
    private BlockPos spread(BlockPos at) {
        if (!level.hasChunk(at.getX() >> 4, at.getZ() >> 4) || !taken(at)) return at;
        BlockPos bestSpot = at;
        double bestD = Double.MAX_VALUE;
        for (int r = 1; r <= 2; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    for (int dy = 0; dy >= -1; dy--) {
                        BlockPos c = at.offset(dx, dy, dz);
                        if (!standable(c.getX(), c.getY(), c.getZ()) || taken(c)) continue;
                        double d = c.distToCenterSqr(mob.getX(), mob.getY(), mob.getZ());
                        if (d < bestD) {
                            bestD = d;
                            bestSpot = c;
                        }
                        break;
                    }
                }
            }
            if (bestD < Double.MAX_VALUE) return bestSpot;
        }
        return at;
    }

    private boolean taken(BlockPos at) {
        return !level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(at).deflate(0.15), e -> e != mob && e.isAlive()).isEmpty();
    }

    private boolean nextLegOnce() {
        if (skipping) return false;
        skipping = true;
        try {
            return nextLeg();
        } finally {
            skipping = false;
        }
    }

    private boolean follow(Path p) {
        ownMove = true;
        try {
            double pace = this.speedModifier > 0 ? this.speedModifier : startPace(want);
            return super.moveTo(p, pace);
        } finally {
            ownMove = false;
        }
    }

    /** Where the stretch heads: the next waypoint not yet passed, or the place itself. */
    private double[] aim() {
        if (way != null && !way.isEmpty()) {
            while (wayAt < way.size() - 1 && Math.hypot(mob.getX() - way.get(wayAt)[0], mob.getZ() - way.get(wayAt)[1]) < WAYPOINT) {
                wayAt++;
                lastProgress = level.getGameTime();
            }
            return way.get(wayAt);
        }
        return new double[] {goal.getX() + 0.5, goal.getZ() + 0.5};
    }

    /** Where a cat stands at x, z: the top of the ground there (out of the treetops), or null where the land isn't loaded. */
    @Nullable
    private BlockPos ground(double x, double z) {
        double dx = x - mob.getX(), dz = z - mob.getZ();
        double len = Math.hypot(dx, dz);
        // land not loaded yet: the stretch is shortened to what is
        for (double f = 1; f > 0.15; f -= 0.2) {
            int bx = Mth.floor(mob.getX() + dx * f), bz = Mth.floor(mob.getZ() + dz * f);
            if (len * f < 4) return null;
            if (!level.hasChunk(bx >> 4, bz >> 4)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            return new BlockPos(bx, y, bz);
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------ ticking

    @Override
    public void tick() {
        if (goal != null) walkTick();
        if (mob.tickCount % 100 == 0) waterSense();
        pace();
        inTick = true;
        try {
            super.tick();
        } finally {
            inTick = false;
        }
        if (stuckNow) {
            stuckNow = false;
            stuck();
        }
        lookAhead();
    }

    /** A walking cat looks where it is going, a few steps along its path, unless something else has its eye. */
    private void lookAhead() {
        if (this.path == null || this.path.isDone() || mob.getLookControl().isLookingAtTarget()) return;
        int i = Math.min(this.path.getNodeCount() - 1, this.path.getNextNodeIndex() + 2);
        Node n = this.path.getNode(i);
        double dx = n.x + 0.5 - mob.getX(), dz = n.z + 0.5 - mob.getZ();
        if (dx * dx + dz * dz < 1) return;
        mob.getLookControl().setLookAt(n.x + 0.5, Math.max(n.y + mob.getEyeHeight() * 0.8, mob.getEyeY() - 0.6), n.z + 0.5, 10.0F, 20.0F);
    }

    private void walkTick() {
        long now = level.getGameTime();
        if (goalEntity != null) {
            if (goalEntity.isRemoved() || goalEntity.level() != level) {
                clearWalk();
                return;
            }
            // following someone far off: the walk is re-aimed at where they are now
            if (mob.tickCount % 10 == 0 && goalEntity.blockPosition().distSqr(goal) > 16) {
                boolean moved = goalEntity.blockPosition().distSqr(goal) > 24 * 24;
                goal = goalEntity.blockPosition();
                best = Math.min(best, flatTo(goal));
                if (moved && flatTo(goal) > NEAR) plan();
                if (finalLeg || flatTo(goal) <= NEAR - 8) super.stop();   // the last stretch was for where they were
            }
        }
        if (planning != null && planning.isDone()) {
            List<double[]> got = planning.isCompletedExceptionally() ? null : planning.getNow(null);
            planning = null;
            if (got != null && got.size() > 1) {
                way = got;
                // start from the waypoint nearest the cat: it has walked on while the way was worked out
                double bestD = Double.MAX_VALUE;
                for (int i = 0; i < way.size(); i++) {
                    double d = Math.hypot(mob.getX() - way.get(i)[0], mob.getZ() - way.get(i)[1]);
                    if (d < bestD) {
                        bestD = d;
                        wayAt = i;
                    }
                }
                if (!finalLeg) super.stop();                          // the stretch it set off on was a guess
            }
        }
        double d = flatTo(goal);
        if (d < best - 1) {
            best = d;
            lastProgress = now;
            legFails = 0;
        } else if (longWalk && now - lastProgress > GIVE_UP) {
            failed(goal);
            clearWalk();
            super.stop();
            return;
        }
        if (waitingAt != null) {
            // at the Thunderpath's verge, watching the monster go by
            mob.getLookControl().setLookAt(waitingAt.getX() + 0.5, waitingAt.getY() + 0.5, waitingAt.getZ() + 0.5);
            lastProgress = now;
            Traffic t = traffic;
            if (now - waitSince < WAIT_LIMIT && t != null && level instanceof ServerLevel sl
                    && (now - waitSince < 10 || now % 5 != 0 || t.coming(sl, waitingAt.getX() + 0.5, waitingAt.getZ() + 0.5))) return;
            waitingAt = null;
            retryLegAt = 0;
            crossFreelyUntil = now + 60;                      // it has looked: now it crosses, and doesn't stop halfway to look again
            if (this.path == null && !nextLeg()) {
                failed(goal);
                clearWalk();
            }
            return;
        }
        if (mob.tickCount % 4 == 0 && crossingAhead()) return;
        if (this.path == null || this.path.isDone()) {
            if (finalLeg && this.path != null) {
                clearWalk();                                          // there (or as near as the ground lets it get)
                return;
            }
            if (now < retryLegAt) return;
            if (!nextLeg()) {
                retryLegAt = now + 10;
                if (++legFails >= 3) {
                    failed(goal);
                    clearWalk();
                }
            }
        }
    }

    /**
     * Whether the cat is about to step onto a Thunderpath with a monster coming: then it stops at the verge and waits
     * for it to pass, as every warrior is taught. A cat already on the hard black stone keeps going; a cat bolting
     * from a monster does not stop to look.
     */
    private boolean crossingAhead() {
        Traffic t = traffic;
        if (t == null || want >= 1.7 || level.getGameTime() < crossFreelyUntil || this.path == null || this.path.isDone() || !mob.onGround() || !(level instanceof ServerLevel sl)) return false;
        if (CatNodeEvaluator.isRoad(level.getBlockState(probe.set(mob.getBlockX(), Mth.floor(mob.getY() - 0.2), mob.getBlockZ())))) return false;
        int from = this.path.getNextNodeIndex(), to = Math.min(this.path.getNodeCount() - 1, from + 4);
        for (int i = from; i <= to; i++) {
            Node n = this.path.getNode(i);
            if (Math.hypot(n.x + 0.5 - mob.getX(), n.z + 0.5 - mob.getZ()) > 3.5) break;
            if (!CatNodeEvaluator.isRoad(level.getBlockState(probe.set(n.x, n.y - 1, n.z)))) continue;
            if (!t.coming(sl, n.x + 0.5, n.z + 0.5)) return false;
            waitingAt = new BlockPos(n.x, n.y, n.z);
            waitSince = level.getGameTime();
            super.stop();                                     // the walk stays: it goes on once the road is clear
            return true;
        }
        return false;
    }

    /** RiverClan cats swim where others go round; every other cat keeps out of the water if it can. */
    private void waterSense() {
        boolean swimmer = mob instanceof net.snowteb.warriorcats_events.entity.custom.wcat.WCatEntity cat
                && cat.getClan().getString().contains("RiverClan");
        mob.setPathfindingMalus(PathType.WATER, swimmer ? 2.0F : 8.0F);
        if (shunned.size() > 48) shunned.long2LongEntrySet().removeIf(e -> e.getLongValue() <= level.getGameTime());
    }

    /** Eases the cat's pace toward the one asked for; on the last stretch it slows as it comes up to the place. */
    private void pace() {
        if (this.path == null || this.path.isDone() || want <= 0) return;
        double target = want;
        if (goal != null && finalLeg) {
            Node end = this.path.getEndNode();
            if (end != null) {
                double left = Math.hypot(end.x + 0.5 - mob.getX(), end.z + 0.5 - mob.getZ());
                if (left < 3) target = Math.min(want, Math.max(0.6, want * (0.6 + 0.13 * left)));
            }
        }
        // a sharp turn just ahead: the cat checks its stride and swings round instead of skidding wide
        int next = this.path.getNextNodeIndex();
        if (next + 1 < this.path.getNodeCount()) {
            Node a = this.path.getNode(next), b = this.path.getNode(next + 1);
            double ax = a.x + 0.5 - mob.getX(), az = a.z + 0.5 - mob.getZ(), bx = b.x - a.x, bz = b.z - a.z;
            double la = Math.hypot(ax, az), lb = Math.hypot(bx, bz);
            if (la > 0.3 && la < 1.8 && lb > 0 && (ax * bx + az * bz) / (la * lb) < 0.35) target = Math.min(target, Math.max(0.6, want * 0.75));
        }
        double cur = this.speedModifier;
        double step = target > cur ? 0.05 : 0.1;
        this.speedModifier = cur + Mth.clamp(target - cur, -step, step);
    }

    /** From a standstill a cat sets off at a walk and lengthens its stride. */
    private static double startPace(double speed) {
        if (speed >= 1.5) return speed;                       // a cat that bolts is at full speed at once
        return Math.min(speed, Math.max(0.6, speed * 0.65));
    }

    /** The path was given up on: the cat got nowhere for a while. */
    private void stuck() {
        Path was = stuckPath;
        stuckPath = null;
        if (was != null && !was.isDone()) {
            long until = level.getGameTime() + SHUN;
            BlockPos next = was.getNextNodePos();
            shunned.put(next.asLong(), until);
            // and where the cat itself stands, if it is wedged in a corner
            shunned.put(mob.blockPosition().asLong(), until);
        }
        if (goal == null) return;
        if (++stuckTimes >= STUCK_LIMIT) {
            if (longWalk && was != null && moveOnUnseen(was)) {
                stuckTimes = STUCK_LIMIT / 2;
                return;
            }
            failed(goal);
            clearWalk();
            return;
        }
        retryLegAt = level.getGameTime() + 5;                         // a moment, then the stretch again, round the spot
    }

    /**
     * Moves the cat on a few spots along the path it was stuck on, onto firm ground, only where no player could see it
     * where it is or where it lands: a cat that vanishes in plain view is no Clan cat. Returns whether it moved.
     */
    private boolean moveOnUnseen(Path was) {
        if (!(level instanceof ServerLevel sl)) return false;
        int i = Math.min(was.getNodeCount() - 1, was.getNextNodeIndex() + 3);
        if (i < 0) return false;
        Node n = was.getNode(i);
        if (!standable(n.x, n.y, n.z)) return false;
        Vec3 to = new Vec3(n.x + 0.5, n.y, n.z + 0.5);
        for (ServerPlayer p : sl.players()) {
            if (p.isSpectator()) continue;
            if (seen(p, mob.position()) || seen(p, to)) return false;
        }
        mob.teleportTo(to.x, to.y, to.z);
        mob.fallDistance = 0;
        return true;
    }

    private static boolean seen(ServerPlayer p, Vec3 at) {
        if (p.distanceToSqr(at) > SEEN * SEEN) return false;
        var hit = p.level().clip(new ClipContext(p.getEyePosition(), at.add(0, 0.4, 0), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
        return hit.getType() == HitResult.Type.MISS;
    }

    private boolean isShunned(long pos) {
        long until = shunned.get(pos);
        return until != 0 && until > level.getGameTime();
    }

    // ------------------------------------------------------------------------------------------------ straight lines

    /**
     * After the plain step along the path: if the ground from the cat to a spot a few steps further on is level, firm
     * and clear, the cat heads straight for it, cutting the corners of the path's staircase.
     */
    @Override
    protected void followThePath() {
        super.followThePath();
        if (this.path == null || this.path.isDone() || !mob.onGround() || mob.isInWater()) return;
        int i = this.path.getNextNodeIndex();
        if (i == lastPulled && mob.tickCount % 5 != 0) return;
        lastPulled = i;
        int y = Mth.floor(mob.getY() + 0.01);
        int last = Math.min(this.path.getNodeCount() - 1, i + PULL);
        int run = i - 1;
        for (int j = i; j <= last; j++) {
            Node n = this.path.getNode(j);
            if (n.y != y || n.costMalus != 0 || (n.type != PathType.WALKABLE && n.type != PathType.OPEN)) break;
            run = j;
        }
        for (int j = run; j > i; j--) {
            if (straight(mob.getX(), mob.getZ(), y, this.path.getNode(j))) {
                this.path.setNextNodeIndex(j);
                lastPulled = j;
                return;
            }
        }
    }

    /** Whether the cat, as wide as it is, can walk straight from x, z to {@code n} on level ground at height y. */
    private boolean straight(double x, double z, int y, Node n) {
        double tx = n.x + 0.5, tz = n.z + 0.5;
        double dx = tx - x, dz = tz - z, len = Math.hypot(dx, dz);
        if (len < 1.5) return false;
        double ux = dx / len, uz = dz / len, half = mob.getBbWidth() * 0.5 + 0.05;
        double px = -uz * half, pz = ux * half;
        long lastCol = Long.MIN_VALUE;
        for (double s = 0.4; s < len; s += 0.4) {
            double cx = x + ux * s, cz = z + uz * s;
            for (int side = -1; side <= 1; side++) {
                int bx = Mth.floor(cx + px * side), bz = Mth.floor(cz + pz * side);
                long col = BlockPos.asLong(bx, y, bz);
                if (col == lastCol) continue;
                lastCol = col;
                if (!standable(bx, y, bz)) return false;
            }
        }
        return true;
    }

    /** Clear to stand in at feet height y, on firm, full ground that does not burn or prick. */
    private boolean standable(int x, int y, int z) {
        BlockState feet = level.getBlockState(probe.set(x, y, z));
        if (!feet.getFluidState().isEmpty() || NodeEvaluator.isBurningBlock(feet) || prickly(feet)) return false;
        VoxelShape fs = feet.getCollisionShape(level, probe);
        if (!fs.isEmpty() && fs.max(Direction.Axis.Y) > 0.13) return false;
        BlockState floor = level.getBlockState(probe.set(x, y - 1, z));
        if (NodeEvaluator.isBurningBlock(floor) || prickly(floor) || floor.is(Blocks.MAGMA_BLOCK)) return false;
        VoxelShape s = floor.getCollisionShape(level, probe);
        return !s.isEmpty() && s.max(Direction.Axis.Y) >= 0.9 && s.max(Direction.Axis.Y) <= 1.01;
    }

    private static boolean prickly(BlockState s) {
        return s.is(Blocks.CACTUS) || s.is(Blocks.SWEET_BERRY_BUSH) || s.is(Blocks.POWDER_SNOW) || s.is(Blocks.WITHER_ROSE)
                || s.is(Blocks.POINTED_DRIPSTONE);
    }

    // ------------------------------------------------------------------------------------------------ helpers

    private double flatTo(BlockPos p) {
        return Math.hypot(p.getX() + 0.5 - mob.getX(), p.getZ() + 0.5 - mob.getZ());
    }

    private double flatTo(double x, double z) {
        return Math.hypot(x - mob.getX(), z - mob.getZ());
    }

    private static double flat(double x, double z, BlockPos p) {
        return Math.hypot(x - (p.getX() + 0.5), z - (p.getZ() + 0.5));
    }
}
