package com.nyanko.entity;

import com.nyanko.Nyanko;
import legacypets.core.Platform;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

/** A paper bag (kamibukuro) or a pot (tsubo) put down in the world. A tame cat that bumps into it climbs in. */
public class EntityCatBox extends Entity implements IAnimatable {
    private static final EntityDataAccessor<Integer> HURT_TIME = SynchedEntityData.defineId(EntityCatBox.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(EntityCatBox.class, EntityDataSerializers.FLOAT);
    private final AnimationFactory factory = new AnimationFactory(this);

    public EntityCatBox(EntityType<? extends EntityCatBox> type, Level level) {
        super(type, level);
    }

    public boolean isTsubo() { return getType() == Nyanko.TSUBO; }
    public Item item() { return isTsubo() ? Nyanko.ITEM_TSUBO : Nyanko.ITEM_KAMIBUKURO; }

    @Override protected void defineSynchedData() { entityData.define(HURT_TIME, 0); entityData.define(DAMAGE, 0.0F); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { }
    @Override public Packet<?> getAddEntityPacket() { return Platform.INSTANCE.spawnPacket(this); }
    @Override public boolean isPickable() { return isAlive(); }
    @Override public boolean isPushable() { return true; }

    public int getHurtTime() { return entityData.get(HURT_TIME); }
    public float getDamage() { return entityData.get(DAMAGE); }

    @Override
    public void tick() {
        super.tick();
        if (getHurtTime() > 0) entityData.set(HURT_TIME, getHurtTime() - 1);
        if (getDamage() > 0) entityData.set(DAMAGE, Math.max(0, getDamage() - 1.0F));
        if (!isNoGravity()) {
            setDeltaMovement(getDeltaMovement().add(0, -0.04D, 0));
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().multiply(0.5D, 0.98D, 0.5D));
            if (onGround) setDeltaMovement(getDeltaMovement().multiply(0.7D, -0.5D, 0.7D));
        }
    }

    /** A tame cat with empty paws that walks into it climbs in (1 in 10: the pot breaks / the bag tears). */
    @Override
    public void push(Entity entity) {
        if (!level.isClientSide && isAlive() && entity instanceof EntityNyanko) {
            EntityNyanko cat = (EntityNyanko) entity;
            if (cat.isTame() && cat.getMainHandItem().isEmpty() && !cat.isLeashed() && !cat.isPassenger()) {
                if (random.nextFloat() >= 0.9F) {
                    playSound(isTsubo() ? Nyanko.SOUND_WARE : Nyanko.SOUND_PAPER, 1.0F, 1.0F);
                } else {
                    playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                    cat.moveTo(getX(), getY(), getZ(), yRot, 0.0F);
                    cat.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item()));
                    cat.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
                    cat.setTameMode(2);
                }
                remove();
                return;
            }
        }
        super.push(entity);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) return false;
        if (!level.isClientSide && isAlive()) {
            entityData.set(HURT_TIME, 10);
            entityData.set(DAMAGE, getDamage() + amount * 10.0F);
            markHurt();
            boolean creative = source.getEntity() instanceof Player && ((Player) source.getEntity()).abilities.instabuild;
            if (creative || getDamage() > 40.0F) {
                if (!creative) spawnAtLocation(item());
                remove();
            }
        }
        return true;
    }

    @Override public void registerControllers(AnimationData data) { }
    @Override public AnimationFactory getFactory() { return factory; }
}
