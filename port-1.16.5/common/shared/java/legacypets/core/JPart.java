package legacypets.core;

import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.snapshot.BoneSnapshot;

/**
 * One part of a 1.7.10 model, kept with the old ModelRenderer field names so the original pose code runs unchanged,
 * driving one GeckoLib bone. Values are in the old model's units: rotation point (pixels, Y down, child points relative
 * to the parent) and angles in radians.
 *
 * GeckoLib bones are loaded from geo files made by tools/gen-models.mjs (geo pivot = [x, 24 - y, z] of the rest pose),
 * so a part maps onto its bone as: position = (x - x0, -(y - y0), z - z0), rotation = (-ax, -ay, az).
 */
public class JPart {
    public final String name;
    public float rotationPointX, rotationPointY, rotationPointZ;
    public float rotateAngleX, rotateAngleY, rotateAngleZ;
    public boolean isHidden, showModel = true, mirror;
    /** Extra scale from the old render() (glScalef around the model origin); 1 = none. */
    public float scaleX = 1, scaleY = 1, scaleZ = 1;
    private float tx, ty, tz; // translate that went with that scale (old model units, applied inside the scale)

    final float restX, restY, restZ; // rotation point of the geo file's rest pose
    IBone bone;
    // keyframe animation offsets of the last processed frame (GeckoLib resets every bone each frame)
    float offRX, offRY, offRZ, offPX, offPY, offPZ;

    public JPart(String name, float x, float y, float z, float ax, float ay, float az, boolean hidden, float restX, float restY, float restZ) {
        this.name = name;
        setRotationPoint(x, y, z);
        rotateAngleX = ax; rotateAngleY = ay; rotateAngleZ = az;
        isHidden = hidden;
        this.restX = restX; this.restY = restY; this.restZ = restZ;
    }

    public void setRotationPoint(float x, float y, float z) { rotationPointX = x; rotationPointY = y; rotationPointZ = z; }

    /** Like the old render()'s glScalef(sx, sy, sz) + glTranslatef(t * scale) around a group of parts. */
    public void renderScale(float sx, float sy, float sz, float txPixels, float tyPixels, float tzPixels) {
        scaleX = sx; scaleY = sy; scaleZ = sz; tx = txPixels; ty = tyPixels; tz = tzPixels;
    }
    public void renderScale(float s) { renderScale(s, s, s, 0, 0, 0); }

    void resetRenderScale() { scaleX = scaleY = scaleZ = 1; tx = ty = tz = 0; }

    /** Reads what the keyframe animations put on the bone this frame (call right after GeckoLib processed it). */
    void readAnimation() {
        if (bone == null) return;
        BoneSnapshot init = bone.getInitialSnapshot();
        offRX = bone.getRotationX() - init.rotationValueX; offRY = bone.getRotationY() - init.rotationValueY; offRZ = bone.getRotationZ() - init.rotationValueZ;
        offPX = bone.getPositionX() - init.positionOffsetX; offPY = bone.getPositionY() - init.positionOffsetY; offPZ = bone.getPositionZ() - init.positionOffsetZ;
    }

    /** Writes this part's pose (+ the animation offsets) onto its bone. */
    void apply() {
        if (bone == null) return;
        float x = rotationPointX, y = rotationPointY, z = rotationPointZ;
        if (scaleX != 1 || scaleY != 1 || scaleZ != 1 || tx != 0 || ty != 0 || tz != 0) {
            // old: point' = S * (point + t) around the model origin. Root parts only; children ride on their parent.
            x = scaleX * (x + tx); y = scaleY * (y + ty); z = scaleZ * (z + tz);
        }
        bone.setPositionX(x - restX + offPX);
        bone.setPositionY(-(y - restY) + offPY);
        bone.setPositionZ(z - restZ + offPZ);
        bone.setRotationX(-rotateAngleX + offRX);
        bone.setRotationY(-rotateAngleY + offRY);
        bone.setRotationZ(rotateAngleZ + offRZ);
        bone.setScaleX(scaleX); bone.setScaleY(scaleY); bone.setScaleZ(scaleZ);
        bone.setHidden(isHidden || !showModel);
    }
}
