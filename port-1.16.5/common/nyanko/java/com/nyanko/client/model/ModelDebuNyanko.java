package com.nyanko.client.model;

import com.nyanko.entity.EntityDebuNyanko;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import legacypets.core.JPart;

import java.util.function.Function;

/**
 * The 1.7.10 ModelDebuNyanko's pose code, carried over by tools/port-pose.py (setRotationAngles / setLivingAnimations as they
 * were; what its render() did with glScalef is in renderScales). Bones and boxes: ModelDebuNyankoParts / the geo file.
 */
@SuppressWarnings("all")
public class ModelDebuNyanko extends ModelDebuNyankoParts<EntityDebuNyanko> {
    public ModelDebuNyanko(Function<EntityDebuNyanko, ResourceLocation> texture) { super(texture); }

    @Override
    protected void pose(EntityDebuNyanko entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        oldLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
        oldRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        renderScales(entity);
    }

    float headOffsetX = 0.0F;

    private void oldLivingAnimations(EntityDebuNyanko p_78086_1_, float p_78086_2_, float p_78086_3_, float p_78086_4_) {
            EntityDebuNyanko entitydebunyanko = p_78086_1_;
            this.modelInit(entitydebunyanko);
            this.tail.rotateAngleY = Mth.cos(p_78086_2_ * 0.6662F) * 0.4F * p_78086_3_;
            this.body.rotationPointY = 19.0F + Mth.cos(p_78086_2_ * 1.0F) * 0.2F * p_78086_3_;
            if (entitydebunyanko.isSittingPose()) {
                if (entitydebunyanko.getSitMode() == 1) {
                    this.body.rotateAngleZ++;
                    this.head.rotateAngleZ++;
                    this.bell.rotateAngleZ++;
                    this.tail.rotateAngleZ++;
                    this.leg1.rotateAngleZ++;
                    this.leg2.rotateAngleZ++;
                    this.leg3.rotateAngleZ++;
                    this.leg4.rotateAngleZ++;
                    if (this.isChild) {
                        this.bell.rotationPointX += 0.0F;
                        this.bell.rotationPointY += 24.5F;
                        this.tail.rotationPointX += 2.0F;
                        this.tail.rotationPointY += 26.0F;
                        this.leg1.rotationPointY += 16.0F;
                        this.leg3.rotationPointY += 16.0F;
                        this.leg2.rotationPointY += 24.0F;
                        this.leg4.rotationPointY += 24.0F;
                        this.leg1.rotationPointX += -8.0F;
                        this.leg3.rotationPointX += -8.0F;
                        this.leg2.rotationPointX += 2.0F;
                        this.leg4.rotationPointX += 2.0F;
                        this.body.rotationPointY += 22.0F;
                        this.head.rotationPointY += 24.0F;
                        this.head.rotationPointZ++;
                    } else {
                        this.bell.rotationPointX += -1.0F;
                        this.bell.rotationPointY += 2.5F;
                        this.tail.rotationPointX += 4.5F;
                        this.tail.rotationPointY += 4.0F;
                        this.leg1.rotationPointY += -3.5F;
                        this.leg3.rotationPointY += -3.5F;
                        this.leg2.rotationPointY++;
                        this.leg4.rotationPointY++;
                        this.leg1.rotationPointX += -10.0F;
                        this.leg3.rotationPointX += -10.0F;
                        this.body.rotationPointY += 21.5F;
                        this.head.rotationPointY += 16.0F;
                    }
                } else if (entitydebunyanko.getSitMode() == 10) {
                    if (this.isChild) {
                        this.head.rotationPointY += -23.0F;
                        this.head.rotationPointZ += 2.5F;
                        this.body.rotationPointY += -16.5F;
                        this.body.rotationPointZ += -2.0F;
                        this.bell.rotationPointY += -15.5F;
                        this.bell.rotationPointZ += -4.0F;
                        this.tail.rotationPointY += -9.5F;
                        this.tail.rotationPointZ += -4.0F;
                        this.leg1.rotationPointY += -25.0F;
                        this.leg1.rotationPointZ += -2.5F;
                        this.leg2.rotationPointY += -25.0F;
                        this.leg2.rotationPointZ += -2.5F;
                        this.leg3.rotationPointY += -11.5F;
                        this.leg3.rotationPointZ += -7.0F;
                        this.leg4.rotationPointY += -11.5F;
                        this.leg4.rotationPointZ += -7.0F;
                        this.body.rotateAngleX += -1.4F;
                        this.leg1.rotateAngleX += -1.5F;
                        this.leg2.rotateAngleX += -1.5F;
                        this.leg3.rotateAngleX += -1.5F;
                        this.leg4.rotateAngleX += -1.5F;
                        this.tail.rotateAngleX += -1.5F;
                        this.bell.rotateAngleX += -1.5F;
                        this.headOffsetX = -1.0F;
                    } else {
                        this.head.rotationPointY += -3.0F;
                        this.head.rotationPointZ += 7.0F;
                        this.body.isHidden = true;
                        this.leg1.isHidden = true;
                        this.leg2.isHidden = true;
                        this.leg3.isHidden = true;
                        this.leg4.isHidden = true;
                        this.tail.isHidden = true;
                        this.bell.isHidden = true;
                        this.headOffsetX = -1.3F;
                    }
                } else if (entitydebunyanko.getSitMode() != 11) {
                    this.body.rotationPointY = 20.0F;
                    this.tail.rotationPointY = 18.0F;
                    this.head.rotationPointY = 21.0F;
                }
            } else {
                this.leg1.rotateAngleX = Mth.cos(p_78086_2_ * 0.6662F) * 1.4F * p_78086_3_;
                this.leg2.rotateAngleX = Mth.cos(p_78086_2_ * 0.6662F + (float) Math.PI) * 1.4F * p_78086_3_;
                this.leg3.rotateAngleX = Mth.cos(p_78086_2_ * 0.6662F + (float) Math.PI) * 1.4F * p_78086_3_;
                this.leg4.rotateAngleX = Mth.cos(p_78086_2_ * 0.6662F) * 1.4F * p_78086_3_;
            }
        }

    private void oldRotationAngles(float p_78087_1_, float p_78087_2_, float p_78087_3_, float p_78087_4_, float p_78087_5_, float p_78087_6_, EntityDebuNyanko p_78087_7_) {
            this.head.rotateAngleX = this.headOffsetX + p_78087_5_ / (180.0F / (float)Math.PI) / 3.0F;
            this.head.rotateAngleY = p_78087_4_ / (180.0F / (float)Math.PI) / 3.0F;
        }

    private void modelInit(EntityDebuNyanko nyanko) {
            this.head.setRotationPoint(0.0F, 19.0F, -6.0F);
            this.setRotation(this.head, 0.0F, 0.0F, 0.0F);
            this.nose.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.setRotation(this.nose, 0.0523599F, 0.0F, 0.0F);
            this.ear1.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.setRotation(this.ear1, 0.0F, -0.3490659F, (float) (-Math.PI / 4));
            this.ear2.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.setRotation(this.ear2, 0.0F, 0.3490659F, (float) (-Math.PI / 4));
            this.brim.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.setRotation(this.brim, 0.0F, 0.0F, 0.0F);
            this.crown.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.setRotation(this.crown, 0.0F, 0.0F, 0.0F);
            this.body.setRotationPoint(0.0F, 19.0F, 0.0F);
            this.setRotation(this.body, 0.0F, 0.0F, 0.0F);
            this.leg1.setRotationPoint(5.0F, 22.0F, -4.0F);
            this.setRotation(this.leg1, 0.0F, 0.0F, 0.0F);
            this.leg2.setRotationPoint(-5.0F, 22.0F, -4.0F);
            this.setRotation(this.leg2, 0.0F, 0.0F, 0.0F);
            this.leg3.setRotationPoint(5.0F, 22.0F, 4.0F);
            this.setRotation(this.leg3, 0.0F, 0.0F, 0.0F);
            this.leg4.setRotationPoint(-5.0F, 22.0F, 4.0F);
            this.setRotation(this.leg4, 0.0F, 0.0F, 0.0F);
            this.tail.setRotationPoint(0.0F, 17.0F, 5.0F);
            this.setRotation(this.tail, 0.0F, 0.0F, 0.0F);
            this.bell.setRotationPoint(0.0F, 19.0F, 0.0F);
            this.setRotation(this.bell, 0.0F, 0.0F, 0.0F);
            this.cheek1.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.setRotation(this.cheek1, 0.0F, 0.0F, 0.0F);
            this.cheek2.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.setRotation(this.cheek2, 0.0F, 0.0F, 0.0F);
            this.body.isHidden = false;
            this.leg1.isHidden = false;
            this.leg2.isHidden = false;
            this.leg3.isHidden = false;
            this.leg4.isHidden = false;
            this.tail.isHidden = false;
            this.bell.isHidden = false;
            this.headOffsetX = 0.0F;
            if (nyanko.isBaby()) {
                this.head.rotationPointZ = -6.5F;
                this.head.rotationPointY = 18.5F;
            } else {
                this.head.rotationPointZ = -6.0F;
            }

            if (nyanko.getTameMode() == 0) {
                this.brim.isHidden = false;
                this.crown.isHidden = false;
            } else {
                this.brim.isHidden = true;
                this.crown.isHidden = true;
            }
        }

    // ---- what the old render() did (hand-ported)
    private void renderScales(EntityDebuNyanko e) {
        JPart[] all = {head, body, leg1, leg2, leg3, leg4, tail, bell};
        for (JPart p : all) p.showModel = true;
        boolean sit = e.isSittingPose();
        if (isChild) {
            if (sit && e.getSitMode() == 1) for (JPart p : all) p.renderScale(2.5F / 3.0F, 1.0F / 3.0F, 1.5F / 3.0F, 0.0F, 24.0F, 0.0F);
            else for (JPart p : all) p.renderScale(0.5F, 0.5F, 0.5F, 0.0F, 24.0F, 0.0F);
        } else if (sit && e.getSitMode() == 1) { // flat as a rug
            body.renderScale(1.5F, 0.5F, 1.0F, 0.0F, 0.0F, 0.0F);
            head.renderScale(1.5F, 0.6F, 1.0F, 0.0F, 0.0F, 0.0F);
        } else if (sit && e.getSitMode() == 10) { // in the pot: only the head shows
            for (JPart p : all) p.showModel = false;
            head.showModel = true;
            head.renderScale(0.9F, 0.9F, 1.6F, 0.0F, 0.0F, 0.0F);
        }
    }

}
