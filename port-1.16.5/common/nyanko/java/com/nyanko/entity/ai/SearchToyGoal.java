package com.nyanko.entity.ai;

import com.nyanko.entity.EntityCatBox;
import com.nyanko.entity.EntityNyanko;
import com.nyanko.entity.LaserPoints;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/** Run to a laser dot, a dropped fish, or a pot / paper bag nearby (the old EntityAISearchToy). */
public class SearchToyGoal extends Goal {
    private final EntityNyanko cat;
    private final double speed;
    private Vec3 target;

    public SearchToyGoal(EntityNyanko cat, double speed) {
        this.cat = cat;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private Vec3 find() {
        if (cat.isLeashed() || cat.getTameMode() == 2 || cat.getTameMode() == 3 || !cat.getMainHandItem().isEmpty()) return null;
        Vec3 laser = LaserPoints.nearest(cat.level, cat.position(), 16, 8, 16);
        if (laser != null) return laser;
        AABB box = cat.getBoundingBox().inflate(16.0D, 8.0D, 16.0D);
        List<Entity> list = cat.level.getEntities(cat, box, e -> e.isAlive() && (e instanceof EntityCatBox
                || e instanceof ItemEntity && ((ItemEntity) e).getItem().getItem().is(ItemTags.FISHES)));
        Entity best = null; double bestD = Double.MAX_VALUE;
        for (Entity e : list) { double d = e.distanceToSqr(cat); if (d < bestD) { bestD = d; best = e; } }
        return best == null ? null : best.position();
    }

    @Override public boolean canUse() { return (target = find()) != null; }
    @Override public boolean canContinueToUse() { return target != null && !cat.getNavigation().isDone(); }
    @Override public void start() { cat.getNavigation().moveTo(target.x, target.y, target.z, speed); }
    @Override public void stop() { target = null; }

    @Override
    public void tick() {
        if (cat.tickCount % 5 == 0) { // the dot moves: follow it
            Vec3 t = find();
            if (t != null && (target == null || t.distanceToSqr(target) > 0.25D)) { target = t; cat.getNavigation().moveTo(t.x, t.y, t.z, speed); }
        }
        if (target != null) cat.getLookControl().setLookAt(target.x, target.y, target.z, 10.0F, cat.getMaxHeadXRot());
    }
}
