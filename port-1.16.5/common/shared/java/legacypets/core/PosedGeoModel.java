package legacypets.core;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A GeckoLib model whose bones are posed by the original 1.7.10 pose code (setLivingAnimations / setRotationAngles,
 * ported almost line for line onto {@link JPart}s), with the GeckoLib keyframe animations of the .animation.json
 * added on top. Geometry: assets/<ns>/geo/<id>.geo.json; animations: assets/<ns>/animations/<id>.animation.json.
 */
public abstract class PosedGeoModel<T extends IAnimatable> extends AnimatedGeoModel<T> {
    private final ResourceLocation geo, animations;
    private final Function<T, ResourceLocation> texture;
    protected final List<JPart> parts = new ArrayList<>();
    /** Old ModelBase flags the pose code reads. */
    public boolean isChild, isRiding;
    public float swingProgress;
    private int lastId = Integer.MIN_VALUE;
    private double lastTick = Double.NaN;

    protected PosedGeoModel(String namespace, String id, Function<T, ResourceLocation> texture) {
        this.geo = new ResourceLocation(namespace, "geo/" + id + ".geo.json");
        this.animations = new ResourceLocation(namespace, "animations/" + id + ".animation.json");
        this.texture = texture;
    }

    protected JPart part(String name, float x, float y, float z, float ax, float ay, float az, boolean hidden, float rx, float ry, float rz) {
        JPart p = new JPart(name, x, y, z, ax, ay, az, hidden, rx, ry, rz);
        parts.add(p);
        return p;
    }

    @Override public ResourceLocation getModelLocation(T o) { return geo; }
    @Override public ResourceLocation getTextureLocation(T o) { return texture.apply(o); }
    @Override public ResourceLocation getAnimationFileLocation(T o) { return animations; }

    /**
     * The old pose code: what setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks) and then
     * setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625, entity) did.
     */
    protected abstract void pose(T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch);

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Override
    public void setLivingAnimations(T entity, Integer uniqueID, AnimationEvent event) {
        super.setLivingAnimations(entity, uniqueID, event);
        bindBones();
        // GeckoLib processes an entity once per frame; a second render in the same frame keeps the offsets read before
        double tick = event == null ? 0 : event.animationTick;
        if (uniqueID != lastId || tick != lastTick) for (JPart p : parts) p.readAnimation();
        lastId = uniqueID; lastTick = tick;

        float ls = 0, la = 0, pt = 0, yaw = 0, pitch = 0;
        if (event != null) {
            ls = event.getLimbSwing(); la = event.getLimbSwingAmount(); pt = event.getPartialTick();
            List<EntityModelData> d = event.getExtraDataOfType(EntityModelData.class);
            // GeckoLib hands these over negated (for bone.setRotation); the old pose code wants vanilla's values
            if (!d.isEmpty()) { yaw = -d.get(0).netHeadYaw; pitch = -d.get(0).headPitch; }
        }
        isChild = entity instanceof LivingEntity && ((LivingEntity) entity).isBaby();
        isRiding = entity instanceof Entity && ((Entity) entity).isPassenger();
        float age = entity instanceof Entity ? ((Entity) entity).tickCount + pt : 0;
        lastYaw = yaw; lastPitch = pitch; lastAge = age;
        for (JPart p : parts) p.resetRenderScale();
        pose(entity, ls, la, pt, age, yaw, pitch);
        for (JPart p : parts) p.apply();
    }

    /** Head angles / age of the last posed frame (for models drawn over this one, like a pot over a cat). */
    public float lastYaw, lastPitch, lastAge;

    private void bindBones() {
        // looked up every frame: a resource reload builds new bones
        for (JPart p : parts) p.bone = getAnimationProcessor().getBone(p.name);
    }

    /**
     * Poses this model as an overlay drawn in another model's space (the old render passes: a pot or paper bag over a
     * cat), with no keyframe animation of its own; then returns the geo model to draw.
     */
    public software.bernie.geckolib3.geo.render.built.GeoModel poseOverlay(T entity, PosedGeoModel<?> host, float partialTicks) {
        software.bernie.geckolib3.geo.render.built.GeoModel geoModel = getModel(getModelLocation(entity));
        bindBones();
        isChild = host.isChild; isRiding = host.isRiding;
        for (JPart p : parts) p.resetRenderScale();
        pose(entity, 0, 0, partialTicks, host.lastAge, host.lastYaw, host.lastPitch);
        for (JPart p : parts) p.apply();
        return geoModel;
    }

    protected static void setRotation(JPart p, float x, float y, float z) { p.rotateAngleX = x; p.rotateAngleY = y; p.rotateAngleZ = z; }
}
