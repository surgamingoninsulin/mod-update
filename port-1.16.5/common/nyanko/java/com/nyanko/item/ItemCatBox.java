package com.nyanko.item;

import com.nyanko.entity.EntityCatBox;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Puts a pot / paper bag down where you click. */
public class ItemCatBox extends Item {
    private final Supplier<EntityType<EntityCatBox>> type;

    public ItemCatBox(Supplier<EntityType<EntityCatBox>> type, Properties props) {
        super(props);
        this.type = type;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
        EntityCatBox box = type.get().create(level);
        if (box == null) return InteractionResult.FAIL;
        box.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F - 180.0F, 0.0F);
        level.addFreshEntity(box);
        if (ctx.getPlayer() == null || !ctx.getPlayer().abilities.instabuild) ctx.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
