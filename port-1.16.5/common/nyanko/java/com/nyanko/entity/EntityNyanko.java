package com.nyanko.entity;

import com.nyanko.Nyanko;
import com.nyanko.entity.ai.SearchToyGoal;
import com.nyanko.entity.ai.SitOnBlockGoal;
import com.nyanko.entity.ai.WanderTerritoryGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

import java.util.Random;

/**
 * The cat. Tame modes (owner right-click cycles them): 0 = follow me (wears the explorer hat), 1 = stay around here,
 * 2 = sit (a random pose; in a pot / paper bag if it holds one). Wild cats are mode 9.
 */
public class EntityNyanko extends TamableAnimal implements IAnimatable {
    private static final EntityDataAccessor<Byte> TAME_SKIN = SynchedEntityData.defineId(EntityNyanko.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> COLLAR = SynchedEntityData.defineId(EntityNyanko.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> TAME_MODE = SynchedEntityData.defineId(EntityNyanko.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> SIT_MODE = SynchedEntityData.defineId(EntityNyanko.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> EYE_TYPE = SynchedEntityData.defineId(EntityNyanko.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> TAIL_TYPE = SynchedEntityData.defineId(EntityNyanko.class, EntityDataSerializers.BYTE);
    private static final Ingredient FISH = Ingredient.of(ItemTags.FISHES);

    public double territoryX, territoryY, territoryZ;
    private TemptGoal temptGoal;
    private FollowOwnerGoal followOwnerGoal;
    private WanderTerritoryGoal wanderTerritoryGoal;
    private SitOnBlockGoal sitOnBlockGoal;
    private SearchToyGoal searchToyGoal;
    private final AnimationFactory factory = new AnimationFactory(this);

    public EntityNyanko(EntityType<? extends EntityNyanko> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    /** Like the ocelot's: on grass or leaves, above sea level. */
    public static boolean checkNyankoSpawnRules(EntityType<? extends EntityNyanko> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, Random random) {
        if (random.nextInt(3) == 0) return false;
        if (pos.getY() < level.getSeaLevel()) return false;
        net.minecraft.world.level.block.state.BlockState below = level.getBlockState(pos.below());
        return below.is(Blocks.GRASS_BLOCK) || below.is(BlockTags.LEAVES);
    }

    @Override
    protected void registerGoals() {
        followOwnerGoal = new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F, false);
        wanderTerritoryGoal = new WanderTerritoryGoal(this, 1.0D, 10.0F, 2.0F);
        sitOnBlockGoal = new SitOnBlockGoal(this, 1.33D);
        searchToyGoal = new SearchToyGoal(this, 1.33D);
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, temptGoal = new TemptGoal(this, 0.6D, FISH, true));
        goalSelector.addGoal(4, new AvoidEntityGoal<Player>(this, Player.class, 16.0F, 0.8D, 1.33D) {
            @Override public boolean canUse() { return !isTame() && super.canUse(); } // as in 1.7.10: only wild cats run
        });
        goalSelector.addGoal(7, new LeapAtTargetGoal(this, 0.3F));
        goalSelector.addGoal(8, new OcelotAttackGoal(this));
        goalSelector.addGoal(9, new BreedGoal(this, 0.8D));
        goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 0.8D, 1.0000001E-5F));
        goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 10.0F));
        goalSelector.addGoal(12, new LookAtPlayerGoal(this, EntityNyanko.class, 5.0F));
        targetSelector.addGoal(1, new NonTameRandomTargetGoal<>(this, Chicken.class, false, null));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TAME_SKIN, (byte) 0);
        entityData.define(COLLAR, (byte) DyeColor.RED.getId());
        entityData.define(TAME_MODE, (byte) 9);
        entityData.define(SIT_MODE, (byte) 0);
        entityData.define(EYE_TYPE, (byte) 0);
        entityData.define(TAIL_TYPE, (byte) 1);
    }

    // ---------------------------------------------------------------- data
    public int getTameSkin() { return entityData.get(TAME_SKIN); }
    public void setTameSkin(int v) { entityData.set(TAME_SKIN, (byte) v); }
    public int getTameMode() { return entityData.get(TAME_MODE); }
    public void setTameMode(int v) { entityData.set(TAME_MODE, (byte) v); setAITask(); }
    public int getSitMode() { return entityData.get(SIT_MODE); }
    public void setSitMode(int v) { entityData.set(SIT_MODE, (byte) v); }
    public int getEyeType() { return entityData.get(EYE_TYPE); }
    public void setEyeType(int v) { entityData.set(EYE_TYPE, (byte) v); }
    public int getTailType() { return entityData.get(TAIL_TYPE); }
    public void setTailType(int v) { entityData.set(TAIL_TYPE, (byte) v); }
    public DyeColor getCollarColor() { return DyeColor.byId(entityData.get(COLLAR) & 15); }
    public void setCollarColor(DyeColor c) { entityData.set(COLLAR, (byte) c.getId()); }
    /** Sitting as the old model saw it: told to sit (mode 2) or sitting on a bed / chest / furnace. */
    public boolean isSittingPose() { return getTameMode() == 2 || isInSittingPose(); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("CollarColor", (byte) getCollarColor().getId());
        tag.putInt("DogType", getTameSkin()); // (the old mod's name for it)
        tag.putInt("TameMode", getTameMode());
        tag.putInt("SitMode", getSitMode());
        tag.putInt("EyeType", getEyeType());
        tag.putInt("TailType", getTailType());
        tag.putDouble("territoryX", territoryX);
        tag.putDouble("territoryY", territoryY);
        tag.putDouble("territoryZ", territoryZ);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CollarColor", 99)) setCollarColor(DyeColor.byId(tag.getByte("CollarColor")));
        setTameSkin(tag.getInt("DogType"));
        entityData.set(TAME_MODE, (byte) (tag.contains("TameMode") ? tag.getInt("TameMode") : 9));
        setSitMode(tag.getInt("SitMode"));
        setEyeType(tag.getInt("EyeType"));
        setTailType(tag.contains("TailType") ? tag.getInt("TailType") : 1);
        territoryX = tag.getDouble("territoryX");
        territoryY = tag.getDouble("territoryY");
        territoryZ = tag.getDouble("territoryZ");
        setAITask();
    }

    // ---------------------------------------------------------------- behaviour
    @Override
    public void tick() {
        super.tick();
        if (getTameMode() != 0 && getTameMode() != 9 && isLeashed()) { // a leash means "come with me"
            if (!getMainHandItem().isEmpty()) {
                if (!level.isClientSide) spawnAtLocation(getMainHandItem().copy(), 0.0F);
                setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
            setTameMode(0);
        }
        if (isInWater()) setDeltaMovement(getDeltaMovement().add(0, 0.05D, 0));
        else if (!level.isClientSide && getTameMode() == 2 && !isOrderedToSit()) setOrderedToSit(true);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isTame()) {
            if (!getMainHandItem().isEmpty() && player.isShiftKeyDown()) { // take the pot / bag back
                if (!level.isClientSide) { player.inventory.add(getMainHandItem().copy()); setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY); setSitMode(0); setAITask(); }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (isOwnedBy(player) && !isFood(stack)) {
                if (stack.getItem() instanceof DyeItem) {
                    DyeColor c = ((DyeItem) stack.getItem()).getDyeColor();
                    if (c != getCollarColor()) {
                        if (!level.isClientSide) { setCollarColor(c); if (!player.abilities.instabuild) stack.shrink(1); }
                        return InteractionResult.sidedSuccess(level.isClientSide);
                    }
                }
                if (!level.isClientSide && getSitMode() < 10) setTameMode(getTameMode() == 2 ? 0 : getTameMode() + 1);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        } else if (isFood(stack) && (temptGoal == null || temptGoal.isRunning()) && player.distanceToSqr(this) < 9.0D) {
            if (!player.abilities.instabuild) stack.shrink(1);
            if (!level.isClientSide) {
                if (random.nextInt(3) == 0) {
                    tame(player);
                    int[] skins = {4, 14, 7};
                    setTameSkin(skins[random.nextInt(3)]);
                    setEyeType(1 + random.nextInt(3));
                    setTailType(1 + random.nextInt(2));
                    setTameMode(2);
                    level.broadcastEntityEvent(this, (byte) 7);
                } else {
                    level.broadcastEntityEvent(this, (byte) 6);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (isFood(stack) && getAge() == 0 && canFallInLove()) {
            if (!level.isClientSide) { usePlayerItem(player, stack); setInLove(player); }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFood(ItemStack stack) { return FISH.test(stack); }

    @Override
    public EntityNyanko getBreedOffspring(ServerLevel level, AgeableMob other) {
        EntityNyanko kid = (random.nextFloat() >= 0.9F ? Nyanko.DEBU_NYANKO : Nyanko.NYANKO).create(level);
        if (kid != null) setupKitten(kid);
        return kid;
    }

    protected void setupKitten(EntityNyanko kid) {
        if (getOwnerUUID() != null) {
            kid.setOwnerUUID(getOwnerUUID());
            kid.setTame(true);
            kid.setTameSkin(1 + random.nextInt(15));
            kid.setEyeType(random.nextFloat() >= 0.6F ? 4 + random.nextInt(6) : 1 + random.nextInt(3));
            kid.setTailType(random.nextFloat() >= 0.95F ? 3 : 1 + random.nextInt(2));
            kid.setTameMode(0);
        }
    }

    @Override
    public boolean canMate(Animal other) {
        if (other == this || !isTame() || !(other instanceof EntityNyanko)) return false;
        return ((EntityNyanko) other).isTame() && isInLove() && other.isInLove();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        data = super.finalizeSpawn(level, difficulty, reason, data, tag);
        if (reason == MobSpawnType.NATURAL && random.nextInt(7) == 0) { // a mother with two kittens
            for (int i = 0; i < 2; i++) {
                EntityNyanko kitten = Nyanko.NYANKO.create(level.getLevel());
                if (kitten == null) continue;
                kitten.moveTo(getX(), getY(), getZ(), yRot, 0.0F);
                kitten.setAge(-24000);
                level.addFreshEntity(kitten);
            }
        }
        return data;
    }

    @Override
    public void setTame(boolean tame) {
        super.setTame(tame);
        if (level != null && !level.isClientSide) setAITask();
    }

    /** The old mod's setAITask: the goals that go with the tame mode. */
    public void setAITask() {
        if (level == null || level.isClientSide || followOwnerGoal == null) return;
        goalSelector.removeGoal(wanderTerritoryGoal);
        goalSelector.removeGoal(followOwnerGoal);
        goalSelector.removeGoal(sitOnBlockGoal);
        goalSelector.removeGoal(searchToyGoal);
        if (Nyanko.cfgNyankoSit) goalSelector.addGoal(6, sitOnBlockGoal);
        if (isTame() && getTameSkin() == 0) { entityData.set(TAME_SKIN, (byte) 1); entityData.set(TAME_MODE, (byte) 2); setEyeType(1); }
        if (isTame() && getTailType() == 0) setTailType(1);
        if (isTame() && getEyeType() == 0) setEyeType(1);
        switch (getTameMode()) {
            case 0:
                setSitMode(0);
                setOrderedToSit(false);
                territoryX = territoryY = territoryZ = 0;
                goalSelector.addGoal(1, searchToyGoal);
                goalSelector.addGoal(5, followOwnerGoal);
                break;
            case 1:
                setSitMode(0);
                setOrderedToSit(false);
                if (territoryX == 0 && territoryY == 0 && territoryZ == 0) { territoryX = getX(); territoryY = getY(); territoryZ = getZ(); }
                goalSelector.addGoal(1, searchToyGoal);
                goalSelector.addGoal(5, wanderTerritoryGoal);
                break;
            case 2:
                setOrderedToSit(true);
                ItemStack held = getMainHandItem();
                if (held.getItem() == Nyanko.ITEM_TSUBO) setSitMode(10);
                else if (held.getItem() == Nyanko.ITEM_KAMIBUKURO) setSitMode(11);
                else setSitMode(random.nextInt(3));
                territoryX = territoryY = territoryZ = 0;
                break;
            default:
                territoryX = territoryY = territoryZ = 0;
        }
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) { return !isTame(); }

    // ---------------------------------------------------------------- GeckoLib
    @Override
    public void registerControllers(AnimationData data) {
        String idle = "animation." + (this instanceof EntityDebuNyanko ? "debunyanko" : "nyanko") + ".idle";
        data.addAnimationController(new AnimationController<>(this, "idle", 0, e -> {
            e.getController().setAnimation(new AnimationBuilder().addAnimation(idle, true));
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimationFactory getFactory() { return factory; }
}
