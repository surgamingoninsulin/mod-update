package com.nyanko.entity;

import com.nyanko.Nyanko;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** The fat cat. Its owner can sneak-click it to carry it on their head; more fat cats stack on top. */
public class EntityDebuNyanko extends EntityNyanko {
    public EntityDebuNyanko(EntityType<? extends EntityDebuNyanko> type, Level level) {
        super(type, level);
    }

    /** Sits on top of the player's head (the old -1.2 offset from 1.7.10's eye-level player position). */
    @Override
    public double getMyRidingOffset() {
        return getVehicle() instanceof Player ? 0.42D : super.getMyRidingOffset();
    }

    /** The next cat of the stack sits on top of this one. */
    @Override
    public double getPassengersRidingOffset() {
        return getBbHeight();
    }

    @Override
    public void rideTick() {
        super.rideTick();
        Entity v = getVehicle();
        if (v != null) { yRot = v.yRot; yHeadRot = v.yRot; yBodyRot = v.yRot; }
    }

    private Entity topOf(Entity e) {
        while (!e.getPassengers().isEmpty()) e = e.getPassengers().get(0);
        return e;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() && isOwnedBy(player) && getSitMode() < 10 && player.getItemInHand(hand).isEmpty()) {
            if (!level.isClientSide) {
                setTameMode(2);
                setSitMode(random.nextInt(2));
                boolean mount;
                if (getVehicle() != null) { // take the top cat of the stack off
                    Entity top = topOf(this);
                    top.stopRiding();
                    mount = false;
                } else {
                    Entity top = topOf(player);
                    if (top != player && !(top instanceof EntityDebuNyanko)) { top.stopRiding(); top = topOf(player); }
                    mount = startRiding(top, true);
                }
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, getSoundSource(), 0.7F, (mount ? 0.6F : 0.3F) + random.nextFloat() * 0.1F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public EntityNyanko getBreedOffspring(ServerLevel level, AgeableMob other) {
        EntityNyanko kid = Nyanko.DEBU_NYANKO.create(level);
        if (kid != null) setupKitten(kid);
        return kid;
    }
}
