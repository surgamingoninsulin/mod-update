// Turns the extracted 1.7.10 model geometry (models-1.7.10/*/*.json) into
//   * GeckoLib geometry:  common/<mod>/resources/assets/<ns>/geo/<id>.geo.json (box UV, so every original texture fits)
//   * Blockbench models:  bbmodel/<mod>/<id>.bbmodel (texture embedded, per-face UVs) — opened in the Simple GLB Editor to check them
//   node tools/gen-models.mjs <legacy assets root (folder holding Nyanko/, Shibainu/, Usausa/ unpacked jars)>
//
// Coordinates. A 1.7.10 part: rotation point P (child points are relative to the parent), boxes at P + (x,y,z), Y down,
// 24 = the ground, model faces -Z. The entity renderer turns it 180° about Z (scale -1,-1,1).
//   GeckoLib geo:  pivot [Px, 24-Py, Pz]; cube origin [Px+x, 24-(Py+y+h), Pz+z]; rotation = the Java angles in degrees
//                  (GeckoLib negates X of the geo file and the X/Y rotations when it loads it, which is exactly that 180° turn).
//   Blockbench:    the same with X negated and the X/Y rotations negated (Blockbench = GeckoLib's loaded space).
import fs from 'fs';
import path from 'path';
import crypto from 'crypto';
import { fileURLToPath } from 'url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const LEGACY = process.argv[2];
const MODS = { Nyanko: 'nyanko', Shibainu: 'shibainu', Usausa: 'usausamod' };
// model class -> [geo id, texture shown in the editor (inside the legacy jar's assets/<ns>/textures/)]
const MODELS = {
  ModelNyanko: ['nyanko', 'entity/nyanko_tora.png'],
  ModelDebuNyanko: ['debunyanko', 'entity/debunyanko/debunyanko.png'],
  ModelKamibukuro: ['kamibukuro', 'entity/armor/kamibukuro.png'],
  ModelTsubo: ['tsubo', 'entity/armor/tsubo.png'],
  ModelShibainu: ['shibainu', 'entity/shibainu/shibainu.png'],
  ModelDachshund: ['dachshund', 'entity/dachshund/dachshund.png'],
  ModelNewWolf: ['shiba_wolf', 'entity/wolf/wolf_tame.png'],
  ModelWolfCap: ['wolf_cap', 'entity/wolf/wolf_cap.png'],
  ModelDogFood: ['dog_food', 'blocks/dogfood.png'],
  ModelUsausa: ['usausa', 'entity/rabbit/brown.png'],
  ModelAngora: ['angora', 'entity/rabbit/angora.png'],
  ModelAngoraCup: ['angora_cup', 'entity/rabbit/angora_cup.png'],
  ModelKirenenko: ['kirenenko', 'entity/usavich/kirenenko.png'],
  ModelKirenenkoBag: ['kirenenko_bag', 'entity/usavich/kirenenkobag.png'],
  ModelMagazine: ['magazine', 'entity/usavich/magazine.png'],
  ModelPutin: ['putin', 'entity/usavich/putin.png'],
  ModelPutinDoll: ['putin_doll', 'entity/usavich/putindoll.png'],
};
// GeckoLib keyframe idle loops, added on top of the ported pose code: bone -> [channel, axis, amplitude, period s, phase 0..1]
// (rotation in degrees, position in pixels). Models not listed get an empty idle animation.
const IDLE = {
  nyanko: [['ear1', 'rotation', 0, 8, 3, 0], ['ear2', 'rotation', 0, 8, 3, 0.15], ['tail2', 'rotation', 1, 10, 2.4, 0], ['tail4', 'rotation', 1, -10, 2.4, 0]],
  debunyanko: [['ear1', 'rotation', 2, 6, 3, 0], ['ear2', 'rotation', 2, -6, 3, 0.2], ['tail', 'rotation', 1, 12, 2, 0], ['body', 'position', 1, 0.2, 3, 0]],
  shibainu: [['Tail', 'rotation', 1, 15, 0.6, 0], ['Ear1', 'rotation', 0, 5, 3, 0], ['Ear2', 'rotation', 0, 5, 3, 0.1]],
  dachshund: [['Tail', 'rotation', 1, 15, 0.6, 0], ['Ear1', 'rotation', 2, 4, 3, 0], ['Ear2', 'rotation', 2, -4, 3, 0.1]],
  shiba_wolf: [['wolfTail', 'rotation', 1, 10, 1, 0], ['wolfEar1', 'rotation', 0, 4, 3, 0], ['wolfEar2', 'rotation', 0, 4, 3, 0.1]],
  usausa: [['rabbitNose', 'position', 1, 0.15, 0.5, 0], ['rabbitLeftEar', 'rotation', 0, 4, 3, 0], ['rabbitRightEar', 'rotation', 0, 4, 3, 0.2]],
  angora: [['ear1', 'rotation', 2, 6, 3, 0], ['ear2', 'rotation', 2, -6, 3, 0.2]],
  kirenenko: [['rabbitLeftEar', 'rotation', 0, 5, 2.5, 0], ['rabbitRightEar', 'rotation', 0, 5, 2.5, 0.2]],
  putin: [['rabbitLeftEar', 'rotation', 0, 5, 2.5, 0], ['rabbitRightEar', 'rotation', 0, 5, 2.5, 0.2], ['rabbitCenterEar', 'rotation', 0, 4, 2.5, 0.4]],
};
const r = v => Math.round(v * 1e4) / 1e4;
const jf = v => { const x = r(v); return (Number.isInteger(x) ? x + '.0' : String(x)) + 'F'; };
const deg = a => r(a * 180 / Math.PI);
const uuid = () => crypto.randomUUID();

for (const [mod, ns] of Object.entries(MODS)) {
  const dir = path.join(ROOT, 'models-1.7.10', mod);
  for (const f of fs.readdirSync(dir)) {
    const m = JSON.parse(fs.readFileSync(path.join(dir, f), 'utf8'));
    const spec = MODELS[m.model]; if (!spec) { console.log('skip', m.model); continue; }
    const [id, tex] = spec;
    const P = m.parts;
    const [TW, TH] = Object.values(P)[0].texture;
    // absolute rotation points (rest pose), following the parent chain
    const abs = {};
    const absOf = n => abs[n] ||= (P[n].parent ? absOf(P[n].parent).map((v, i) => v + P[n].pivot[i]) : P[n].pivot);
    // only parts that are drawn: the roots named in render() and everything under them
    const drawn = [];
    const visit = n => { drawn.push(n); for (const c of P[n].children) visit(c); };
    m.roots.forEach(visit);

    // ---- GeckoLib geo
    const bones = drawn.map(n => {
      const p = P[n], a = absOf(n);
      const b = { name: n, ...(p.parent ? { parent: p.parent } : {}), pivot: [r(a[0]), r(24 - a[1]), r(a[2])] };
      if (p.rotation.some(Boolean)) b.rotation = p.rotation.map(deg);
      b.cubes = p.boxes.map(x => ({
        origin: [r(a[0] + x.x), r(24 - (a[1] + x.y + x.h)), r(a[2] + x.z)], size: [x.w, x.h, x.d], uv: [x.u, x.v],
        ...(x.inflate ? { inflate: x.inflate } : {}), ...(x.mirror ? { mirror: true } : {}),
      }));
      return b;
    });
    const geo = {
      format_version: '1.12.0',
      'minecraft:geometry': [{
        description: { identifier: 'geometry.' + id, texture_width: TW, texture_height: TH, visible_bounds_width: 3, visible_bounds_height: 3, visible_bounds_offset: [0, 1, 0] },
        bones,
      }],
    };
    const geoDir = path.join(ROOT, 'common', mod.toLowerCase(), 'resources', 'assets', ns, 'geo');
    fs.mkdirSync(geoDir, { recursive: true });
    fs.writeFileSync(path.join(geoDir, id + '.geo.json'), JSON.stringify(geo, null, '\t'));

    // ---- Blockbench model for the editor (per-face UVs worked out the way Blockbench lays out box UV)
    const png = fs.readFileSync(path.join(LEGACY, mod, 'assets', ns, 'textures', tex));
    const elements = [], groups = {};
    for (const n of drawn) {
      const p = P[n], a = absOf(n);
      if (p.hidden || (p.parent && P[p.parent].hidden)) continue; // hidden in this pose (e.g. the cat's hat)
      groups[n] = { name: n, origin: [r(-a[0]), r(24 - a[1]), r(a[2])], rotation: [-deg(p.rotation[0]), -deg(p.rotation[1]), deg(p.rotation[2])], uuid: uuid(), export: true, isOpen: true, visibility: true, children: [] };
      p.boxes.forEach((x, k) => {
        const from = [r(-(a[0] + x.x + x.w)), r(24 - (a[1] + x.y + x.h)), r(a[2] + x.z)], to = [r(from[0] + x.w), r(from[1] + x.h), r(from[2] + x.d)];
        const { u, v, w, h, d } = x;
        let faces = {
          east: [u, v + d, u + d, v + d + h], west: [u + d + w, v + d, u + 2 * d + w, v + d + h],
          north: [u + d, v + d, u + d + w, v + d + h], south: [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h],
          up: [u + d + w, v + d, u + d, v], down: [u + d + 2 * w, v, u + d + w, v + d],
        };
        if (x.mirror) { const e = faces.east, wst = faces.west; faces.east = [wst[2], wst[1], wst[0], wst[3]]; faces.west = [e[2], e[1], e[0], e[3]]; for (const s of ['north', 'south', 'up', 'down']) { const q = faces[s]; faces[s] = [q[2], q[1], q[0], q[3]]; } }
        const el = { name: p.boxes.length > 1 ? `${n}_${k}` : n, type: 'cube', box_uv: false, rescale: false, from, to, inflate: x.inflate || 0, origin: groups[n].origin, uv_offset: [u, v], faces: Object.fromEntries(Object.entries(faces).map(([s, uv]) => [s, { uv, texture: 0 }])), uuid: uuid() };
        elements.push(el); groups[n].children.push(el.uuid);
      });
    }
    const outline = n => groups[n] && ({ ...groups[n], children: [...groups[n].children, ...P[n].children.filter(c => groups[c]).map(outline)] });
    const bb = {
      meta: { format_version: '4.10', model_format: 'modded_entity', box_uv: false }, name: id, model_identifier: id, visible_box: [3, 3, 1],
      resolution: { width: TW, height: TH }, elements, outliner: m.roots.map(outline).filter(Boolean),
      textures: [{ path: '', name: path.basename(tex), folder: '', namespace: ns, id: '0', particle: false, render_mode: 'default', visible: true, mode: 'bitmap', saved: true, uuid: uuid(), relative_path: '', source: 'data:image/png;base64,' + png.toString('base64'), uv_width: TW, uv_height: TH }],
      animations: [],
    };
    // ---- GeckoLib idle animation (sine loops sampled into keyframes)
    const anim = { format_version: '1.8.0', animations: { [`animation.${id}.idle`]: { loop: true, animation_length: 0, bones: {} } } };
    const A = anim.animations[`animation.${id}.idle`];
    for (const [bone, ch, axis, amp, period, phase] of IDLE[id] || []) {
      A.animation_length = Math.max(A.animation_length, period);
      const keys = (A.bones[bone] ||= {})[ch] ||= {};
      for (let k = 0; k <= 8; k++) { const t = r(period * k / 8); const v = [0, 0, 0]; v[axis] = r(amp * Math.sin(2 * Math.PI * (k / 8 + phase))); keys[t.toFixed(4)] = v; }
    }
    if (!A.animation_length) A.animation_length = 1;
    const animDir = path.join(ROOT, 'common', mod.toLowerCase(), 'resources', 'assets', ns, 'animations');
    fs.mkdirSync(animDir, { recursive: true });
    fs.writeFileSync(path.join(animDir, id + '.animation.json'), JSON.stringify(anim, null, '	'));

    // ---- Java: every part with its constructor values and rest pivot (the old field names), for the ported pose code
    const cls = m.model + 'Parts', pkg = `com.${mod.toLowerCase()}.client.model`;
    const javaDir = path.join(ROOT, 'common', mod.toLowerCase(), 'java', ...pkg.split('.'));
    fs.mkdirSync(javaDir, { recursive: true });
    fs.writeFileSync(path.join(javaDir, cls + '.java'), `package ${pkg};

import legacypets.core.JPart;
import legacypets.core.PosedGeoModel;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib3.core.IAnimatable;

import java.util.function.Function;

/** Generated by tools/gen-models.mjs from the 1.7.10 ${m.model}: its parts, as the constructor left them. Do not edit. */
public abstract class ${cls}<T extends IAnimatable> extends PosedGeoModel<T> {
${Object.entries(P).map(([n, p]) => `    protected final JPart ${n} = part("${n}", ${[...p.ctor.pivot, ...p.ctor.rotation].map(jf).join(', ')}, ${p.ctor.hidden}, ${p.pivot.map(jf).join(', ')});`).join('\n')}

    protected ${cls}(Function<T, ResourceLocation> texture) { super("${ns}", "${id}", texture); }
}
`);

    const bbDir = path.join(ROOT, 'bbmodel', mod.toLowerCase());
    fs.mkdirSync(bbDir, { recursive: true });
    fs.writeFileSync(path.join(bbDir, id + '.bbmodel'), JSON.stringify(bb));
    console.log(`${mod}/${id}: ${bones.length} bones, ${bones.reduce((s, b) => s + b.cubes.length, 0)} cubes`);
  }
}
