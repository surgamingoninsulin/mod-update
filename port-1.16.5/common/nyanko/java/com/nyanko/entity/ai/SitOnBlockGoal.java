package com.nyanko.entity.ai;

import com.nyanko.entity.EntityNyanko;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

/** Tame cats go and sit on a closed chest, a lit furnace or a bed (what the 1.7.10 ocelot's sit AI did). */
public class SitOnBlockGoal extends MoveToBlockGoal {
    private final EntityNyanko cat;

    public SitOnBlockGoal(EntityNyanko cat, double speed) {
        super(cat, speed, 8);
        this.cat = cat;
    }

    @Override public boolean canUse() { return cat.isTame() && !cat.isOrderedToSit() && cat.getTameMode() != 0 && cat.getMainHandItem().isEmpty() && super.canUse(); }
    @Override public void start() { super.start(); cat.setInSittingPose(false); }
    @Override public void stop() { super.stop(); cat.setInSittingPose(false); }

    @Override
    public void tick() {
        super.tick();
        cat.setInSittingPose(isReachedTarget());
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        if (!level.isEmptyBlock(pos.above())) return false;
        BlockState s = level.getBlockState(pos);
        if (s.is(Blocks.CHEST)) return ChestBlockEntity.getOpenCount(level, pos) < 1;
        if (s.is(Blocks.FURNACE)) return s.getValue(FurnaceBlock.LIT);
        return s.is(BlockTags.BEDS) && s.getValue(BedBlock.PART) != BedPart.HEAD;
    }
}
