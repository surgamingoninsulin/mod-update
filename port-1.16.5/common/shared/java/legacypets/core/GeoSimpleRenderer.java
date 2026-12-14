package legacypets.core;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.GeoModelProvider;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;

import java.util.Collections;

/** GeckoLib renderer for entities that are not mobs (placed props); yaw from the entity, no layers. */
public class GeoSimpleRenderer<T extends Entity & IAnimatable> extends EntityRenderer<T> implements IGeoRenderer<T> {
    protected final AnimatedGeoModel<T> model;
    private MultiBufferSource rtb;

    public GeoSimpleRenderer(EntityRenderDispatcher dispatcher, AnimatedGeoModel<T> model, float shadow) {
        super(dispatcher);
        this.model = model;
        this.shadowRadius = shadow;
    }

    /** Extra transforms before the model is drawn (the old renderer's glRotate/glScale); default: face the entity's yaw. */
    protected void transform(T entity, float entityYaw, float partialTicks, PoseStack stack) {
        stack.mulPose(Vector3f.YP.rotationDegrees(180.0F - entityYaw));
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void render(T entity, float entityYaw, float partialTicks, PoseStack stack, MultiBufferSource buffer, int light) {
        stack.pushPose();
        transform(entity, entityYaw, partialTicks, stack);
        GeoModel geo = model.getModel(model.getModelLocation(entity));
        AnimationEvent event = new AnimationEvent(entity, 0, 0, partialTicks, false, Collections.emptyList());
        model.setLivingAnimations(entity, getUniqueID(entity), event);
        ResourceLocation tex = getTextureLocation(entity);
        RenderType type = RenderType.entityCutoutNoCull(tex);
        render(geo, entity, partialTicks, type, stack, buffer, buffer.getBuffer(type), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        stack.popPose();
        super.render(entity, entityYaw, partialTicks, stack, buffer, light);
    }

    @Override public ResourceLocation getTextureLocation(T entity) { return model.getTextureLocation(entity); }
    @Override public GeoModelProvider getGeoModelProvider() { return model; }
    @Override public MultiBufferSource getCurrentRTB() { return rtb; }
    @Override public void setCurrentRTB(MultiBufferSource b) { rtb = b; }
}
