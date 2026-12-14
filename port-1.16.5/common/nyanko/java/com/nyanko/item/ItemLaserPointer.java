package com.nyanko.item;

import com.nyanko.entity.LaserPoints;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Hold right-click: a red dot up to 100 blocks away that cats chase. */
public class ItemLaserPointer extends Item {
    public ItemLaserPointer(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override public int getUseDuration(ItemStack stack) { return 24000; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.NONE; }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (level.isClientSide) return;
        stack.hurtAndBreak(1, user, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
        Vec3 from = user.getEyePosition(1.0F);
        Vec3 to = from.add(user.getViewVector(1.0F).scale(100.0D));
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, user));
        if (hit.getType() != HitResult.Type.BLOCK) return;
        Vec3 p = hit.getLocation();
        LaserPoints.add(level, p);
        ((ServerLevel) level).sendParticles(ParticleTypes.FIREWORK, p.x, p.y, p.z, 5, 0.0D, 0.0D, 0.0D, 0.001D);
    }
}
