package com.ninjacat.greatjourney.clanlore.nav;

import java.util.function.LongPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/**
 * How a Clan cat judges the ground under its paws, on top of the plain walking rules (a block up at a time, short
 * drops, no fire, cactus or berry bushes, water only when it must).
 * <ul>
 *   <li>A Thunderpath's hard black bed costs more than the grass beside it. A cat crosses it where it has to, the short
 *   way, and does not trot along it where the monsters drive.</li>
 *   <li>A spot the cat has just got stuck on ({@link CatNavigation}) is shunned for a while, so the next way it tries
 *   goes round it instead of into the same corner again.</li>
 * </ul>
 */
public class CatNodeEvaluator extends WalkNodeEvaluator {
    /** Added to a step onto a Thunderpath's bed. */
    public static final float ROAD = 4.0F;
    /** Added to a step onto a spot where the cat just got stuck. */
    public static final float SHUNNED = 14.0F;

    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
    private LongPredicate shunned = p -> false;

    /** Where to keep clear of (a packed {@link BlockPos}), as the cat's navigation remembers it. */
    public void shun(LongPredicate shunned) {
        this.shunned = shunned == null ? p -> false : shunned;
    }

    @Override
    protected Node findAcceptedNode(int x, int y, int z, int remainingJumpHeight, double floorLevel, Direction direction, PathType pathType) {
        Node n = super.findAcceptedNode(x, y, z, remainingJumpHeight, floorLevel, direction, pathType);
        if (n == null || n.costMalus < 0 || this.currentContext == null) return n;
        float extra = 0;
        if (n.type == PathType.WALKABLE && isRoad(this.currentContext.getBlockState(probe.set(n.x, n.y - 1, n.z)))) extra = ROAD;
        if (shunned.test(BlockPos.asLong(n.x, n.y, n.z))) extra = Math.max(extra, SHUNNED);
        // max, not sum: the same node is handed out again for every neighbour that reaches it
        if (extra > n.costMalus) n.costMalus = extra;
        return n;
    }

    /** The Thunderpath's asphalt, its patches and its painted line (see Clanlands' road builder). */
    public static boolean isRoad(BlockState s) {
        return s.is(Blocks.BLACK_CONCRETE) || s.is(Blocks.GRAY_CONCRETE) || s.is(Blocks.WHITE_CONCRETE);
    }
}
