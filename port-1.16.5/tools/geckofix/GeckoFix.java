import org.objectweb.asm.*;
import java.io.*;
import java.util.zip.*;

/**
 * Makes a compile-only copy of Fabric GeckoLib 1.16.5 that Loom can remap to Mojang names: GeckoLib's own
 * getTextureLocation(Entity) on GeoProjectilesRenderer has the same Mojang name and descriptor as vanilla's
 * EntityRenderer#getTextureLocation, which Loom refuses. That one method (declarations + calls) is renamed.
 *   java -cp asm.jar;. GeckoFix in.jar out.jar
 */
public class GeckoFix {
    static final String NAME = "getTextureLocation", DESC = "(Lnet/minecraft/class_1297;)Lnet/minecraft/class_2960;", NEW = "geoTextureLocation";
    public static void main(String[] a) throws Exception {
        int n = 0;
        try (ZipInputStream in = new ZipInputStream(new FileInputStream(a[0])); ZipOutputStream out = new ZipOutputStream(new FileOutputStream(a[1]))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
                byte[] b = in.readAllBytes();
                if (e.getName().endsWith(".class")) {
                    ClassReader cr = new ClassReader(b); ClassWriter cw = new ClassWriter(0); int[] hit = {0};
                    cr.accept(new ClassVisitor(Opcodes.ASM9, cw) {
                        @Override public MethodVisitor visitMethod(int acc, String name, String desc, String sig, String[] ex) {
                            if (name.equals(NAME) && desc.equals(DESC)) { name = NEW; hit[0]++; }
                            return new MethodVisitor(Opcodes.ASM9, super.visitMethod(acc, name, desc, sig, ex)) {
                                @Override public void visitMethodInsn(int op, String owner, String nm, String d, boolean itf) {
                                    if (nm.equals(NAME) && d.equals(DESC) && owner.startsWith("software/bernie/")) { nm = NEW; hit[0]++; }
                                    super.visitMethodInsn(op, owner, nm, d, itf);
                                }
                            };
                        }
                    }, 0);
                    if (hit[0] > 0) { b = cw.toByteArray(); n += hit[0]; System.out.println("patched " + e.getName() + " x" + hit[0]); }
                }
                out.putNextEntry(new ZipEntry(e.getName())); out.write(b); out.closeEntry();
            }
        }
        System.out.println(n + " changes");
    }
}
