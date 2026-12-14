package com.nyanko.entity.ai;

import com.nyanko.entity.EntityNyanko;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

import java.util.EnumSet;

/** Tame mode 1: stay around the spot where the cat was told to (the old EntityAIWanderTerritory). */
public class WanderTerritoryGoal extends Goal {
    private final EntityNyanko cat;
    private final double speed;
    private final float startDist, stopDist;
    private int recalc;
    private float oldWaterCost;

    public WanderTerritoryGoal(EntityNyanko cat, double speed, float startDist, float stopDist) {
        this.cat = cat;
        this.speed = speed;
        this.startDist = startDist;
        this.stopDist = stopDist;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private double dist2() { return cat.distanceToSqr(cat.territoryX, cat.territoryY, cat.territoryZ); }

    @Override public boolean canUse() { return !cat.isOrderedToSit() && dist2() >= startDist * startDist; }
    @Override public boolean canContinueToUse() { return !cat.getNavigation().isDone() && dist2() > stopDist * stopDist && !cat.isOrderedToSit(); }
    @Override public void start() { recalc = 0; oldWaterCost = cat.getPathfindingMalus(BlockPathTypes.WATER); cat.setPathfindingMalus(BlockPathTypes.WATER, 0.0F); }
    @Override public void stop() { cat.getNavigation().stop(); cat.setPathfindingMalus(BlockPathTypes.WATER, oldWaterCost); }

    @Override
    public void tick() {
        cat.getLookControl().setLookAt(cat.territoryX, cat.territoryY, cat.territoryZ, 10.0F, cat.getMaxHeadXRot());
        if (--recalc > 0) return;
        recalc = 10;
        if (cat.getNavigation().moveTo(cat.territoryX, cat.territoryY, cat.territoryZ, speed) || cat.isLeashed() || dist2() < 144.0D) return;
        BlockPos home = new BlockPos(cat.territoryX, cat.territoryY, cat.territoryZ);
        for (int dx = 0; dx <= 4; dx++) for (int dz = 0; dz <= 4; dz++) { // too far to walk: jump back like a wolf does to its owner
            if (dx >= 1 && dz >= 1 && dx <= 3 && dz <= 3) continue;
            BlockPos p = home.offset(dx, 0, dz);
            if (cat.level.getBlockState(p.below()).isFaceSturdy(cat.level, p.below(), net.minecraft.core.Direction.UP)
                    && cat.level.isEmptyBlock(p) && cat.level.isEmptyBlock(p.above())) {
                cat.moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, cat.yRot, cat.xRot);
                cat.getNavigation().stop();
                return;
            }
        }
    }
}
