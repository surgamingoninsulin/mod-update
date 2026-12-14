package legacypets.core;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * The old renderers' GL calls, in GeckoLib's render space. The 1.7.10 model space has its origin 24 pixels above the
 * feet, Y down and X mirrored; GeckoLib's has the origin at the feet, Y up, in blocks.
 */
public final class OldGl {
    private OldGl() { }

    /** glScalef(sx, sy, sz) then glTranslatef(tx, ty, tz) (pixels, i.e. the old "* f5" values ×16) in old model space. */
    public static void scaleTranslate(PoseStack stack, float sx, float sy, float sz, float txPixels, float tyPixels, float tzPixels) {
        stack.translate(0, 1.5, 0);
        stack.scale(sx, sy, sz);
        stack.translate(-txPixels / 16f, -tyPixels / 16f, tzPixels / 16f);
        stack.translate(0, -1.5, 0);
    }

    public static void scale(PoseStack stack, float s) { scaleTranslate(stack, s, s, s, 0, 0, 0); }
}
