package com.nyanko.client.model;

import com.nyanko.entity.EntityNyanko;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import legacypets.core.JPart;

import java.util.function.Function;

/**
 * The 1.7.10 ModelNyanko's pose code, carried over by tools/port-pose.py (setRotationAngles / setLivingAnimations as they
 * were; what its render() did with glScalef is in renderScales). Bones and boxes: ModelNyankoParts / the geo file.
 */
@SuppressWarnings("all")
public class ModelNyanko extends ModelNyankoParts<EntityNyanko> {
    public ModelNyanko(Function<EntityNyanko, ResourceLocation> texture) { super(texture); }

    @Override
    protected void pose(EntityNyanko entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        oldLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
        oldRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        renderScales(entity);
    }

    int field_78163_i = 1;

    private void oldRotationAngles(float p_78087_1_, float p_78087_2_, float p_78087_3_, float p_78087_4_, float p_78087_5_, float p_78087_6_, EntityNyanko p_78087_7_) {
            EntityNyanko nyanko = p_78087_7_;
            this.head.rotateAngleX = p_78087_5_ / (180.0F / (float)Math.PI);
            this.head.rotateAngleY = p_78087_4_ / (180.0F / (float)Math.PI);
            if (this.field_78163_i != 3) {
                this.bell.rotateAngleX = (float) (Math.PI / 2);
                this.neck.rotateAngleX = (float) (Math.PI / 2);
                this.body.rotateAngleX = (float) (Math.PI / 2);
                this.body2.rotateAngleX = 1.5324843F;
                if (this.field_78163_i == 2) {
                    this.backleftleg.rotateAngleX = Mth.cos(p_78087_1_ * 0.6662F) * 1.0F * p_78087_2_;
                    this.backrightleg.rotateAngleX = Mth.cos(p_78087_1_ * 0.6662F + 0.3F) * 1.0F * p_78087_2_;
                    this.frontleftleg.rotateAngleX = Mth.cos(p_78087_1_ * 0.6662F + (float) Math.PI + 0.3F) * 1.0F * p_78087_2_;
                    this.frontrightleg.rotateAngleX = Mth.cos(p_78087_1_ * 0.6662F + (float) Math.PI) * 1.0F * p_78087_2_;
                    switch (nyanko.getTailType()) {
                        case 1:
                            this.tail2.rotateAngleX = 1.7278761F + (float) (Math.PI / 10) * Mth.cos(p_78087_1_) * p_78087_2_;
                            break;
                        case 2:
                            this.tail2.rotateAngleX = 1.7278761F + (float) (Math.PI / 10) * Mth.cos(p_78087_1_) * p_78087_2_;
                            break;
                        case 3:
                            this.tail2.rotateAngleX = 1.7278761F + (float) (Math.PI / 10) * Mth.cos(p_78087_1_) * p_78087_2_;
                            this.tail4.rotateAngleX = 1.7278761F + (float) (Math.PI / 10) * Mth.cos(p_78087_1_) * p_78087_2_;
                    }
                } else {
                    this.backleftleg.rotateAngleX = Mth.cos(p_78087_1_ * 0.6662F) * 1.0F * p_78087_2_;
                    this.backrightleg.rotateAngleX = Mth.cos(p_78087_1_ * 0.6662F + (float) Math.PI) * 1.0F * p_78087_2_;
                    this.frontleftleg.rotateAngleX = Mth.cos(p_78087_1_ * 0.6662F + (float) Math.PI) * 1.0F * p_78087_2_;
                    this.frontrightleg.rotateAngleX = Mth.cos(p_78087_1_ * 0.6662F) * 1.0F * p_78087_2_;
                    if (this.field_78163_i == 1) {
                        switch (nyanko.getTailType()) {
                            case 1:
                                this.tail2.rotateAngleX = 1.7278761F + (float) (Math.PI / 4) * Mth.cos(p_78087_1_) * p_78087_2_;
                                this.tail4.rotateAngleX = 1.7278761F + (float) (Math.PI / 4) * Mth.cos(p_78087_1_) * p_78087_2_;
                                break;
                            case 2:
                                this.tail2.rotateAngleX = 1.7278761F;
                                this.tail2.rotateAngleY = (float) (Math.PI / 4) * Mth.cos(p_78087_1_) * p_78087_2_;
                                this.tail4.rotateAngleX = 1.7278761F;
                                this.tail4.rotateAngleY = (float) (Math.PI / 4) * Mth.cos(p_78087_1_) * p_78087_2_;
                                break;
                            case 3:
                                this.tail2.rotateAngleX = 1.7278761F + (float) (Math.PI / 4) * Mth.cos(p_78087_1_) * p_78087_2_;
                                this.tail4.rotateAngleX = 1.7278761F + (float) (Math.PI / 4) * Mth.cos(p_78087_1_) * p_78087_2_;
                        }
                    } else {
                        switch (nyanko.getTailType()) {
                            case 1:
                                this.tail2.rotateAngleX = 1.7278761F + 0.47123894F * Mth.cos(p_78087_1_) * p_78087_2_;
                                break;
                            case 2:
                                this.tail2.rotateAngleX = 1.7278761F + 0.47123894F * Mth.cos(p_78087_1_) * p_78087_2_;
                                break;
                            case 3:
                                this.tail2.rotateAngleX = 1.7278761F + 0.47123894F * Mth.cos(p_78087_1_) * p_78087_2_;
                                this.tail4.rotateAngleX = 1.7278761F + 0.47123894F * Mth.cos(p_78087_1_) * p_78087_2_;
                        }
                    }
                }
            }
        }

    private void oldLivingAnimations(EntityNyanko p_78086_1_, float p_78086_2_, float p_78086_3_, float p_78086_4_) {
            EntityNyanko entityocelot = p_78086_1_;
            this.modelInit(entityocelot);
            if (entityocelot.isShiftKeyDown()) {
                this.bell.rotationPointY++;
                this.neck.rotationPointY++;
                this.body.rotationPointY++;
                this.body2.rotationPointY++;
                this.head.rotationPointY += 2.0F;
                switch (entityocelot.getTailType()) {
                    case 1:
                        this.tail1.rotationPointY++;
                        this.tail2.rotationPointY += -4.0F;
                        this.tail2.rotationPointZ += 2.0F;
                        this.tail1.rotateAngleX = (float) (Math.PI / 2);
                        this.tail2.rotateAngleX = (float) (Math.PI / 2);
                        break;
                    case 2:
                        this.tail1.rotationPointY++;
                        this.tail2.rotationPointY += 9.0F;
                        this.tail2.rotationPointZ += 7.0F;
                        this.tail1.rotateAngleX = (float) (Math.PI / 2);
                        this.tail2.rotateAngleX = (float) (Math.PI / 2);
                        break;
                    case 3:
                        this.tail1.rotateAngleY = 0.15F;
                        this.tail3.rotateAngleY = -0.15F;
                        this.tail1.rotationPointY++;
                        this.tail2.rotationPointY += -4.0F;
                        this.tail2.rotationPointZ += 2.0F;
                        this.tail1.rotateAngleX = (float) (Math.PI / 2);
                        this.tail2.rotateAngleX = (float) (Math.PI / 2);
                        this.tail3.rotationPointY++;
                        this.tail4.rotationPointY += -4.0F;
                        this.tail4.rotationPointZ += 2.0F;
                        this.tail3.rotateAngleX = (float) (Math.PI / 2);
                        this.tail4.rotateAngleX = (float) (Math.PI / 2);
                }

                this.field_78163_i = 0;
            } else if (entityocelot.isSprinting()) {
                switch (entityocelot.getTailType()) {
                    case 1:
                        this.tail2.rotationPointY = this.tail1.rotationPointY;
                        this.tail2.rotationPointZ += 2.0F;
                        this.tail1.rotateAngleX = (float) (Math.PI / 2);
                        this.tail2.rotateAngleX = (float) (Math.PI / 2);
                        break;
                    case 2:
                        this.tail2.rotationPointY = this.tail1.rotationPointY;
                        this.tail2.rotationPointZ += 2.0F;
                        this.tail1.rotateAngleX = (float) (Math.PI / 2);
                        this.tail2.rotateAngleX = (float) (Math.PI / 2);
                        break;
                    case 3:
                        this.tail1.rotateAngleY = 0.15F;
                        this.tail3.rotateAngleY = -0.15F;
                        this.tail2.rotationPointY = this.tail1.rotationPointY;
                        this.tail2.rotationPointZ += 2.0F;
                        this.tail1.rotateAngleX = (float) (Math.PI / 2);
                        this.tail2.rotateAngleX = (float) (Math.PI / 2);
                        this.tail4.rotationPointY = this.tail1.rotationPointY;
                        this.tail4.rotationPointZ += 2.0F;
                        this.tail3.rotateAngleX = (float) (Math.PI / 2);
                        this.tail4.rotateAngleX = (float) (Math.PI / 2);
                }

                this.field_78163_i = 2;
            } else if (entityocelot.getTameMode() == 2) {
                label55:
                switch (entityocelot.getSitMode()) {
                    case 0:
                        this.bell.rotateAngleX = (float) (Math.PI / 4);
                        this.bell.rotationPointY += -3.5F;
                        this.bell.rotationPointZ += 5.0F;
                        this.neck.rotateAngleX = (float) (Math.PI / 4);
                        this.neck.rotationPointY += -3.5F;
                        this.neck.rotationPointZ += 5.0F;
                        this.body.rotateAngleX = 0.7679449F;
                        this.body.rotationPointY += -4.0F;
                        this.body.rotationPointZ += 5.0F;
                        this.body2.rotateAngleX = 0.73303777F;
                        this.body2.rotationPointY += -4.0F;
                        this.body2.rotationPointZ += 5.0F;
                        this.head.rotationPointY += -3.3F;
                        this.head.rotationPointZ++;
                        switch (entityocelot.getTailType()) {
                            case 1:
                                this.tail1.rotationPointY += 8.0F;
                                this.tail1.rotationPointZ += -2.0F;
                                this.tail2.rotationPointY += 2.0F;
                                this.tail2.rotationPointZ += -0.8F;
                                this.tail1.rotateAngleX = 1.7278761F;
                                this.tail2.rotateAngleX = 2.670354F;
                                break;
                            case 2:
                                this.tail1.rotateAngleX = 3.0F;
                                this.tail1.rotationPointY = 23.0F;
                                this.tail1.rotationPointZ = 6.0F;
                                this.tail2.rotationPointY = 16.0F;
                                this.tail2.rotationPointZ = 6.5F;
                                this.tail2.rotateAngleX = 1.5F;
                                break;
                            case 3:
                                this.tail1.rotateAngleZ = 1.0F;
                                this.tail3.rotateAngleZ = -1.0F;
                                this.tail1.rotationPointY += 8.0F;
                                this.tail1.rotationPointZ += -2.0F;
                                this.tail2.rotationPointY += 2.0F;
                                this.tail2.rotationPointZ += -0.5F;
                                this.tail1.rotateAngleX = 1.7278761F;
                                this.tail2.rotateAngleX = 2.670354F;
                                this.tail3.rotationPointY += 8.0F;
                                this.tail3.rotationPointZ += -2.0F;
                                this.tail4.rotationPointY += 2.0F;
                                this.tail4.rotationPointZ += -0.5F;
                                this.tail3.rotateAngleX = 1.7278761F;
                                this.tail4.rotateAngleX = 2.670354F;
                        }

                        this.frontleftleg.rotateAngleX = this.frontrightleg.rotateAngleX = (float) (-Math.PI / 20);
                        this.frontleftleg.rotationPointY = this.frontrightleg.rotationPointY = 15.8F;
                        this.frontleftleg.rotationPointZ = this.frontrightleg.rotationPointZ = -7.0F;
                        this.backleftleg.rotateAngleX = this.backrightleg.rotateAngleX = (float) (-Math.PI / 2);
                        this.backleftleg.rotationPointY = this.backrightleg.rotationPointY = 21.0F;
                        this.backleftleg.rotationPointZ = this.backrightleg.rotationPointZ = 1.0F;
                        break;
                    case 1:
                        this.bell.rotationPointY += 4.0F;
                        this.bell.rotationPointZ += 0.0F;
                        this.bell.rotationPointX--;
                        this.neck.rotationPointY += 4.0F;
                        this.neck.rotationPointZ += 0.0F;
                        this.neck.rotationPointX--;
                        this.body.rotateAngleX = 1.553343F;
                        this.body.rotateAngleZ = (float) (-Math.PI / 5);
                        this.body.rotationPointX -= 3.5F;
                        this.body.rotationPointY += 4.5F;
                        this.body.rotationPointZ += 0.0F;
                        this.body2.rotateAngleX = 1.518436F;
                        this.body2.rotationPointX -= 9.0F;
                        this.body2.rotationPointY += 5.0F;
                        this.body2.rotationPointZ += 3.0F;
                        this.body2.rotateAngleZ = (float) (-Math.PI / 4);
                        this.body2.rotateAngleY = 0.5F;
                        this.head.rotationPointY += 4.5F;
                        this.head.rotationPointX -= 0.5F;
                        switch (entityocelot.getTailType()) {
                            case 1:
                                this.tail1.rotationPointX++;
                                this.tail1.rotationPointY += 4.0F;
                                this.tail1.rotationPointZ += 0.5F;
                                this.tail1.rotateAngleX = 1.3278761F;
                                this.tail1.rotateAngleY = 1.3278761F;
                                this.tail2.rotationPointX += 9.5F;
                                this.tail2.rotationPointY++;
                                this.tail2.rotationPointZ += -3.5F;
                                this.tail2.rotateAngleX = 1.3278761F;
                                this.tail2.rotateAngleY = 2.670354F;
                                break;
                            case 2:
                                this.tail1.rotateAngleX = 1.3278761F;
                                this.tail1.rotationPointX++;
                                this.tail1.rotationPointY += 4.0F;
                                this.tail1.rotationPointZ += 0.5F;
                                this.tail2.rotationPointX++;
                                this.tail2.rotationPointY += 14.0F;
                                this.tail2.rotationPointZ += 7.0F;
                                this.tail2.rotateAngleX = 1.5F;
                                this.tail2.rotateAngleY--;
                                break;
                            case 3:
                                this.tail1.rotationPointX++;
                                this.tail1.rotationPointY += 4.0F;
                                this.tail1.rotationPointZ += 0.5F;
                                this.tail1.rotateAngleX = 1.3278761F;
                                this.tail1.rotateAngleY = 1.3278761F;
                                this.tail2.rotationPointX += 7.5F;
                                this.tail2.rotationPointY++;
                                this.tail2.rotationPointZ += -3.0F;
                                this.tail2.rotateAngleX = 1.3278761F;
                                this.tail2.rotateAngleY = 2.670354F;
                                this.tail3.rotationPointX++;
                                this.tail3.rotationPointY += 4.0F;
                                this.tail3.rotationPointZ += 0.5F;
                                this.tail3.rotateAngleX = 1.3278761F;
                                this.tail3.rotateAngleY = 0.8278761F;
                                this.tail4.rotationPointX += 9.0F;
                                this.tail4.rotationPointY++;
                                this.tail4.rotationPointZ += -0.5F;
                                this.tail4.rotateAngleX = 1.3278761F;
                                this.tail4.rotateAngleY = 1.8278761F;
                        }

                        this.frontleftleg.rotateAngleX = (float) (-Math.PI * 2.0 / 5.0);
                        this.frontrightleg.rotateAngleX = (float) (-Math.PI * 2.0 / 5.0);
                        this.frontleftleg.rotateAngleZ = (float) (-Math.PI / 5);
                        this.frontrightleg.rotateAngleZ = (float) (-Math.PI / 5);
                        this.frontleftleg.rotateAngleY = (float) (-Math.PI / 8);
                        this.frontleftleg.rotationPointY = this.frontrightleg.rotationPointY = 20.8F;
                        this.frontleftleg.rotationPointZ = this.frontrightleg.rotationPointZ = -5.0F;
                        this.backleftleg.rotateAngleX = (float) (-Math.PI / 5);
                        this.backleftleg.rotateAngleZ = (float) (-Math.PI / 3);
                        this.backrightleg.rotateAngleZ = (float) (-Math.PI / 2);
                        this.backleftleg.rotationPointX += 2.0F;
                        this.backleftleg.rotationPointY += 2.5F;
                        this.backleftleg.rotationPointZ -= 2.5F;
                        this.backrightleg.rotationPointX += 5.0F;
                        this.backrightleg.rotationPointY += 4.5F;
                        this.backrightleg.rotationPointZ--;
                        break;
                    case 2:
                        this.head.rotateAngleZ += (float) Math.PI;
                        this.head.rotationPointY += 5.0F;
                        this.neck.rotationPointY += 4.0F;
                        this.bell.rotationPointY += -1.0F;
                        this.body.rotateAngleZ += (float) Math.PI;
                        this.body.rotationPointY += 14.0F;
                        this.body2.rotateAngleY += (float) (-Math.PI / 8);
                        this.body2.rotateAngleZ += (float) Math.PI;
                        this.body2.rotationPointX += 4.5F;
                        this.body2.rotationPointY += 14.0F;
                        this.body2.rotationPointZ += 0.5F;
                        this.frontleftleg.rotateAngleX--;
                        this.frontleftleg.rotateAngleY += 0.2F;
                        this.frontleftleg.rotateAngleZ += (float) Math.PI;
                        this.frontleftleg.rotationPointX -= 3.0F;
                        this.frontleftleg.rotationPointY += 7.0F;
                        this.frontrightleg.rotateAngleX--;
                        this.frontrightleg.rotateAngleY -= 0.2F;
                        this.frontrightleg.rotateAngleZ += (float) Math.PI;
                        this.frontrightleg.rotationPointX += 3.0F;
                        this.frontrightleg.rotationPointY += 7.0F;
                        this.backleftleg.rotateAngleY -= (float) (Math.PI / 6);
                        this.backleftleg.rotateAngleZ += (float) (Math.PI * 2.0 / 3.0);
                        this.backleftleg.rotationPointX -= 4.0F;
                        this.backleftleg.rotationPointY += 2.0F;
                        this.backleftleg.rotationPointZ -= 2.0F;
                        this.backrightleg.rotateAngleY -= (float) (Math.PI / 5);
                        this.backrightleg.rotateAngleZ -= (float) (Math.PI * 10.0 / 11.0);
                        this.backrightleg.rotationPointX += 2.5F;
                        this.backrightleg.rotationPointY += 2.0F;
                        this.backrightleg.rotationPointZ += 0.0F;
                        switch (entityocelot.getTailType()) {
                            case 1:
                                this.tail1.rotationPointY += 7.0F;
                                this.tail1.rotationPointZ--;
                                this.tail1.rotationPointX -= 2.0F;
                                this.tail1.rotateAngleX += (float) (Math.PI / 6);
                                this.tail1.rotateAngleY--;
                                this.tail2.rotationPointY += 3.0F;
                                this.tail2.rotationPointX -= 9.0F;
                                this.tail2.rotationPointZ -= 2.5F;
                                this.tail2.rotateAngleX++;
                                break;
                            case 2:
                                this.tail1.rotationPointY += 6.0F;
                                this.tail1.rotationPointZ--;
                                this.tail1.rotationPointX -= 2.0F;
                                this.tail1.rotateAngleZ += (float) Math.PI;
                                this.tail1.rotateAngleX--;
                                this.tail1.rotateAngleY--;
                                this.tail2.rotationPointY += 16.0F;
                                this.tail2.rotationPointX -= 9.5F;
                                this.tail2.rotationPointZ += 2.5F;
                                this.tail2.rotateAngleZ += (float) Math.PI;
                                this.tail2.rotateAngleX++;
                                this.tail2.rotateAngleY -= 2.5F;
                                break;
                            case 3:
                                this.tail1.rotateAngleZ += (float) Math.PI;
                                this.tail2.rotateAngleZ += (float) Math.PI;
                                this.tail3.rotateAngleZ += (float) Math.PI;
                                this.tail4.rotateAngleZ += (float) Math.PI;
                                this.tail1.rotationPointX -= 2.0F;
                                this.tail1.rotationPointY += 6.0F;
                                this.tail1.rotationPointZ--;
                                this.tail1.rotateAngleX += 0.82673496F;
                                this.tail1.rotateAngleY -= (float) (Math.PI / 4);
                                this.tail2.rotateAngleX++;
                                this.tail2.rotationPointY += 2.0F;
                                this.tail2.rotationPointX -= 9.5F;
                                this.tail2.rotationPointZ--;
                                this.tail3.rotationPointX -= 2.0F;
                                this.tail3.rotationPointY += 6.0F;
                                this.tail3.rotationPointZ--;
                                this.tail3.rotateAngleX += 0.82673496F;
                                this.tail3.rotateAngleY -= (float) (Math.PI / 6);
                                this.tail4.rotateAngleX++;
                                this.tail4.rotateAngleY -= (float) (Math.PI / 5);
                                this.tail4.rotationPointX -= 4.0F;
                                this.tail4.rotationPointY += 2.0F;
                                this.tail4.rotationPointZ -= 0.5F;
                        }
                    case 3:
                    case 4:
                    case 5:
                    case 6:
                    case 7:
                    case 8:
                    case 9:
                    default:
                        break;
                    case 10:
                        if (entityocelot.isBaby()) {
                            this.head.rotationPointY += -19.5F;
                            this.head.rotationPointZ += 4.0F;
                            this.neck.rotationPointY += -26.5F;
                            this.bell.rotationPointY += -26.5F;
                            this.body.rotationPointY += -26.5F;
                            this.body2.rotationPointY += -26.5F;
                            this.neck.rotationPointZ += 11.0F;
                            this.bell.rotationPointZ += 11.0F;
                            this.body.rotationPointZ += 11.0F;
                            this.body2.rotationPointZ += 11.0F;
                            this.backleftleg.rotationPointY += -14.0F;
                            this.backleftleg.rotationPointZ += -8.0F;
                            this.backrightleg.rotationPointY += -14.0F;
                            this.backrightleg.rotationPointZ += -8.0F;
                            this.frontleftleg.rotationPointY += -22.0F;
                            this.frontrightleg.rotationPointY += -22.0F;
                            this.frontleftleg.rotationPointZ += 3.8F;
                            this.frontrightleg.rotationPointZ += 3.8F;
                            this.neck.rotateAngleX += -1.4F;
                            this.bell.rotateAngleX += -1.4F;
                            this.body.rotateAngleX += -1.4F;
                            this.body2.rotateAngleX += -1.4F;
                            this.frontleftleg.rotateAngleY++;
                            this.frontleftleg.rotateAngleZ += -1.62F;
                            this.frontrightleg.rotateAngleY += -1.3F;
                            this.frontrightleg.rotateAngleZ++;
                            switch (entityocelot.getTailType()) {
                                case 1:
                                    this.tail1.rotationPointY += -14.0F;
                                    this.tail1.rotationPointZ += -8.0F;
                                    this.tail2.rotationPointY += -14.0F;
                                    this.tail2.rotationPointZ += -8.0F;
                                    break label55;
                                case 2:
                                    this.tail1.rotationPointY += -14.0F;
                                    this.tail1.rotationPointZ += -6.0F;
                                    this.tail2.rotationPointY += -14.0F;
                                    this.tail2.rotationPointZ += -6.0F;
                                    this.tail2.rotateAngleX += 2.5F;
                                    break label55;
                                case 3:
                                    this.tail1.rotationPointY += -14.0F;
                                    this.tail1.rotationPointZ += -8.0F;
                                    this.tail2.rotationPointY += -14.0F;
                                    this.tail2.rotationPointZ += -8.0F;
                                    this.tail3.rotationPointY += -14.0F;
                                    this.tail3.rotationPointZ += -8.0F;
                                    this.tail4.rotationPointY += -14.0F;
                                    this.tail4.rotationPointZ += -8.0F;
                            }
                        } else {
                            this.head.rotationPointY += -10.5F;
                            this.head.rotationPointZ += 6.0F;
                            this.frontleftleg.rotationPointY += -2.3F;
                            this.frontleftleg.rotationPointZ += 7.5F;
                            this.frontrightleg.rotationPointY += -2.3F;
                            this.frontrightleg.rotationPointZ += 7.5F;
                            this.body.rotateAngleX += -0.8F;
                            this.body2.rotateAngleX += -0.8F;
                            this.neck.rotateAngleX += -0.8F;
                            this.bell.rotateAngleX += -0.8F;
                            this.body.rotationPointY += -10.5F;
                            this.body2.rotationPointY += -10.5F;
                            this.neck.rotationPointY += -10.5F;
                            this.bell.rotationPointY += -10.5F;
                            this.body.rotationPointZ += 8.0F;
                            this.body2.rotationPointZ += 8.0F;
                            this.neck.rotationPointZ += 8.0F;
                            this.bell.rotationPointZ += 8.0F;
                            this.frontleftleg.rotateAngleY++;
                            this.frontleftleg.rotateAngleZ += -2.1F;
                            this.frontrightleg.rotateAngleY += -1.5F;
                            this.frontrightleg.rotateAngleZ += 2.1F;
                            this.body2.isHidden = true;
                            this.backleftleg.isHidden = true;
                            this.backrightleg.isHidden = true;
                            this.tail1.isHidden = true;
                            this.tail2.isHidden = true;
                            this.tail3.isHidden = true;
                            this.tail4.isHidden = true;
                        }
                        break;
                    case 11:
                        this.head.rotationPointY += 4.5F;
                        this.neck.rotationPointY += 3.5F;
                        this.bell.rotationPointY += 3.5F;
                        this.body.rotationPointY += 3.5F;
                        this.body2.rotationPointY += 3.5F;
                        this.frontleftleg.rotationPointY += 6.5F;
                        this.frontrightleg.rotationPointY += 6.5F;
                        this.tail1.rotationPointY += 3.5F;
                        this.tail2.rotationPointY += 3.5F;
                        this.tail3.rotationPointY += 3.5F;
                        this.tail4.rotationPointY += 3.5F;
                        this.backleftleg.rotationPointY += 3.5F;
                        this.backrightleg.rotationPointY += 3.5F;
                        this.frontleftleg.rotateAngleX += -1.5F;
                        this.frontrightleg.rotateAngleX += -1.5F;
                        this.frontleftleg.rotateAngleY += -0.2F;
                        this.frontrightleg.rotateAngleY += 0.2F;
                        this.backleftleg.rotationPointX += 2.5F;
                        this.backleftleg.rotateAngleZ += -1.2F;
                        this.backleftleg.rotateAngleY += -0.4F;
                        this.backrightleg.rotationPointX += -2.5F;
                        this.backrightleg.rotateAngleZ++;
                        this.backrightleg.rotateAngleY += 0.4F;
                        this.tail2.rotateAngleX++;
                        this.tail4.rotateAngleX++;
                }

                this.field_78163_i = 3;
            } else {
                this.field_78163_i = 1;
            }
        }

    private void modelInit(EntityNyanko entityocelot) {
            this.setRotation(this.head, 0.0F, 0.0F, 0.0F);
            this.setRotation(this.nose, 0.0872664F, 0.0F, 0.0F);
            this.setRotation(this.ear1, (float) (Math.PI / 4), (float) (-Math.PI / 6), 0.0F);
            this.setRotation(this.ear2, (float) (Math.PI / 4), (float) (Math.PI / 6), 0.0F);
            this.setRotation(this.neck, 1.570796F, 0.0F, 0.0F);
            this.setRotation(this.bell, 1.570796F, 0.0F, 0.0F);
            this.setRotation(this.body, 1.553343F, 0.0F, 0.0F);
            this.setRotation(this.body2, 1.518436F, 0.0F, 0.0F);
            this.setRotation(this.tail1, 0.8901179F, 0.0F, 0.0F);
            this.setRotation(this.tail2, 0.0F, 0.0F, 0.0F);
            this.setRotation(this.tail3, 0.8901179F, 0.0F, 0.0F);
            this.setRotation(this.tail4, 0.0F, 0.0F, 0.0F);
            this.setRotation(this.backleftleg, -0.3490659F, 0.0F, 0.0F);
            this.setRotation(this.backleftleg2, 0.0872665F, 0.0F, 0.0F);
            this.setRotation(this.backrightleg, -0.3490659F, 0.0F, 0.0F);
            this.setRotation(this.backrightleg2, 0.0872665F, 0.0F, 0.0F);
            this.setRotation(this.frontleftleg, 0.0F, 0.0F, 0.0F);
            this.setRotation(this.frontrightleg, 0.0F, 0.0F, 0.0F);
            this.setRotation(this.brim, 0.0F, 0.0F, 0.0F);
            this.setRotation(this.crown, 0.0F, 0.0F, 0.0F);
            this.setRotation(this.feather, 0.0F, 0.0F, 0.0F);
            this.head.setRotationPoint(0.0F, 16.0F, -9.0F);
            this.nose.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.ear1.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.ear2.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.neck.setRotationPoint(0.0F, 12.0F, -10.0F);
            this.bell.setRotationPoint(0.0F, 12.0F, -10.0F);
            this.body.setRotationPoint(0.0F, 12.0F, -10.0F);
            this.body2.setRotationPoint(0.0F, 12.0F, -10.0F);
            this.tail1.setRotationPoint(0.0F, 16.0F, 7.5F);
            this.tail2.setRotationPoint(0.0F, 21.0F, 13.5F);
            this.tail3.setRotationPoint(0.0F, 16.0F, 7.5F);
            this.tail4.setRotationPoint(0.0F, 21.0F, 13.5F);
            this.backleftleg.setRotationPoint(1.1F, 18.0F, 5.0F);
            this.backleftleg2.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.backrightleg.setRotationPoint(-1.1F, 18.0F, 5.0F);
            this.backrightleg2.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.frontleftleg.setRotationPoint(1.2F, 13.8F, -5.0F);
            this.frontrightleg.setRotationPoint(-1.2F, 13.8F, -5.0F);
            this.brim.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.crown.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.feather.setRotationPoint(0.0F, 0.0F, 0.0F);
            this.head.isHidden = false;
            this.bell.isHidden = false;
            this.body.isHidden = false;
            this.body2.isHidden = false;
            this.tail1.isHidden = false;
            this.tail2.isHidden = false;
            this.tail3.isHidden = false;
            this.tail4.isHidden = false;
            this.backleftleg.isHidden = false;
            this.backrightleg.isHidden = false;
            this.frontleftleg.isHidden = false;
            this.frontrightleg.isHidden = false;
            this.brim.isHidden = false;
            this.crown.isHidden = false;
            this.feather.isHidden = false;
            if (entityocelot.isBaby()) {
                this.head.rotationPointZ += -1.5F;
                this.head.rotationPointY += 0.5F;
            }

            switch (entityocelot.getTailType()) {
                case 1:
                    this.tail3.isHidden = true;
                    this.tail4.isHidden = true;
                    break;
                case 2:
                    this.tail3.isHidden = true;
                    this.tail4.isHidden = true;
                    this.tail1.rotateAngleX = 3.0F;
                    this.tail2.rotationPointY = 8.0F;
                    this.tail2.rotationPointZ = 8.5F;
                    break;
                case 3:
                    this.tail3.isHidden = false;
                    this.tail4.isHidden = false;
                    this.tail1.rotateAngleZ = 0.3F;
                    this.tail2.rotateAngleY = 0.3F;
                    this.tail2.rotationPointX = 1.5F;
                    this.tail3.rotateAngleZ = -0.3F;
                    this.tail4.rotateAngleY = -0.3F;
                    this.tail4.rotationPointX = -1.5F;
            }

            if (entityocelot.isTame()) {
                this.bell.isHidden = false;
            } else {
                this.bell.isHidden = true;
            }

            if (entityocelot.getTameMode() == 0) {
                this.brim.isHidden = false;
                this.crown.isHidden = false;
                this.feather.isHidden = false;
            } else {
                this.brim.isHidden = true;
                this.crown.isHidden = true;
                this.feather.isHidden = true;
            }
        }

    // ---- what the old render() did (hand-ported)
    private void renderScales(EntityNyanko e) {
        if (isChild) { // kitten: big head, small body
            head.renderScale(0.75F, 0.75F, 0.75F, 0.0F, 10.0F, 4.0F);
            for (JPart p : new JPart[]{neck, body, body2, tail1, tail2, tail3, tail4, backleftleg, backrightleg, frontleftleg, frontrightleg, bell})
                p.renderScale(0.5F, 0.5F, 0.5F, 0.0F, 24.0F, 0.0F);
        }
    }

}
