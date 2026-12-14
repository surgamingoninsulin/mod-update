"""Carry a 1.7.10 ModelBase's pose code (setRotationAngles / setLivingAnimations / helper methods) over onto the
generated <Model>Parts class (GeckoLib bones driven through JPart). The old render() is not copied: what it did with
glScalef / which parts it drew goes into a hand-written renderScales(entity) passed in with --render.

  python tools/port-pose.py <old Model.java> <package> <EntityClass> <entity import> <out.java> [render-snippet.java]
"""
import re, sys

src, pkg, ent, ent_import, out = sys.argv[1:6]
render = open(sys.argv[6], encoding='utf8').read() if len(sys.argv) > 6 else ''
text = open(src, encoding='utf8').read()
cls = re.search(r'public class (\w+) extends ModelBase', text).group(1)
body = text[text.index('{', text.index('public class')) + 1: text.rindex('}')]

def members(b):
    """split a class body into top-level members (fields end with ';', methods with a balanced {...})"""
    out, i, n = [], 0, len(b)
    while i < n:
        while i < n and b[i].isspace(): i += 1
        if i >= n: break
        j, depth = i, 0
        while j < n:
            c = b[j]
            if c == '{': depth += 1
            elif c == '}':
                depth -= 1
                if depth == 0: j += 1; break
            elif c == ';' and depth == 0: j += 1; break
            j += 1
        out.append(b[i:j].strip()); i = j
    return out

keep = []
for m in members(body):
    head = m.split('{')[0]
    if re.match(r'(public |private |protected )?(static )?ExModelRenderer\b|(public |private |protected )?ModelRenderer\b', m): continue  # parts: in the Parts class
    if re.search(r'\b%s\s*\(' % cls, head): continue          # constructor
    if re.search(r'\bvoid (render|setRotation)\s*\(', head): continue
    keep.append(m)

code = '\n\n'.join(keep)
code = re.sub(r'public void setLivingAnimations\(EntityLivingBase (\w+),', r'private void oldLivingAnimations(%s \1,' % ent, code)
code = re.sub(r'public void setRotationAngles\(([^)]*?), Entity (\w+)\)', r'private void oldRotationAngles(\1, %s \2)' % ent, code)
code = re.sub(r'\s*super\.(setRotationAngles|setLivingAnimations|render)\([^;]*\);', '', code)
code = re.sub(r'\((Entity\w*)\)(\w+)', r'\2', code)            # casts: the parameter is already the entity
code = re.sub(r'\b(Entity(Nyanko|DebuNyanko))\b(?=\s+\w+\s*=)', ent, code)
code = code.replace('ExModelRenderer', 'JPart').replace('MathHelper.', 'Mth.')
for a, b in {'.isSneaking()': '.isShiftKeyDown()', '.isChild()': '.isBaby()', '.isTamed()': '.isTame()', '.isSitting()': '.isSittingPose()',
             'Mth.sqrt_float(': 'Mth.sqrt(', 'Mth.sqrt_double(': '(float) Math.sqrt(', 'Mth.abs(': 'Math.abs('}.items():
    code = code.replace(a, b)
code = re.sub(r'^', '    ', code, flags=re.M).replace('\n    \n', '\n\n')
code = re.sub(r'\n {7}', '\n        ', code)  # 3-space indents (decompiler) -> 4
code = re.sub(r'(?m)^( +)', lambda m: ' ' * (4 + (len(m.group(1)) - 4) // 3 * 4) if len(m.group(1)) > 4 else m.group(1), code)

parts = cls + 'Parts'
java = f'''package {pkg};

import {ent_import};
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import legacypets.core.JPart;

import java.util.function.Function;

/**
 * The 1.7.10 {cls}'s pose code, carried over by tools/port-pose.py (setRotationAngles / setLivingAnimations as they
 * were; what its render() did with glScalef is in renderScales). Bones and boxes: {parts} / the geo file.
 */
@SuppressWarnings("all")
public class {cls} extends {parts}<{ent}> {{
    public {cls}(Function<{ent}, ResourceLocation> texture) {{ super(texture); }}

    @Override
    protected void pose({ent} entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {{
        oldLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
        oldRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        renderScales(entity);
    }}

{code}

    // ---- what the old render() did (hand-ported)
{render}
}}
'''
open(out, 'w', encoding='utf8').write(java)
print('wrote', out, len(java.splitlines()), 'lines')
