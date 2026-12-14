// Reads the decompiled 1.7.10 model classes (ModelBase subclasses) and writes their geometry as JSON.
// It runs each constructor as JavaScript against stand-in ModelRenderer objects that record every box,
// so loops, local variables and constructor arguments come out exactly as the original code built them.
//   node tools/extract-models.mjs <decompiled src root> <out dir>
import fs from 'fs';
import path from 'path';

const [srcRoot, outDir] = process.argv.slice(2);
fs.mkdirSync(outDir, { recursive: true });

class Part {
  constructor(model, name, u = 0, v = 0) {
    this.name = name; this.texOffX = u; this.texOffY = v;
    this.textureWidth = model.textureWidth; this.textureHeight = model.textureHeight;
    this.rotationPointX = this.rotationPointY = this.rotationPointZ = 0;
    this.rotateAngleX = this.rotateAngleY = this.rotateAngleZ = 0;
    this.mirror = false; this.isHidden = false; this.showModel = true; this.boxes = []; this.childModels = [];
    this.offsetX = this.offsetY = this.offsetZ = 0;
  }
  setTextureOffset(u, v) { this.texOffX = u; this.texOffY = v; return this; }
  setTextureSize(w, h) { this.textureWidth = w; this.textureHeight = h; return this; }
  addBox(x, y, z, w, h, d, inflate = 0) { this.boxes.push({ x, y, z, w, h, d, inflate, u: this.texOffX, v: this.texOffY, mirror: this.mirror }); return this; }
  setRotationPoint(x, y, z) { this.rotationPointX = x; this.rotationPointY = y; this.rotationPointZ = z; }
  addChild(c) { this.childModels.push(c); }
}

/** Java constructor body -> JS. Only what these model classes use. */
function toJS(body) {
  return body
    .replace(/\/\/.*$/gm, '')
    .replace(/new (?:Ex)?ModelRenderer\(\s*this\s*(?:,\s*([^,()]+)\s*,\s*([^,()]+))?\s*\)/g, (m, u, v) => `__part(${u ?? 0}, ${v ?? 0})`)
    .replace(/\((?:float|double|int|byte)\)\s*/g, '')
    .replace(/(\d+(?:\.\d+)?(?:[eE][-+]?\d+)?)[FfDdL]\b/g, '$1')
    .replace(/^\s*(?:final\s+)?(?:float|double|int|byte|boolean|short|long)\s+(?=\w+\s*=)/gm, 'let ')
    .replace(/super\([^)]*\);/g, '')
    .replace(/\bfunc_175521_o\b/g, 'addBox');
}

/** A pose method (setRotationAngles, setLivingAnimations, modelInit…) -> JS: drop types and casts, MathHelper -> Math. */
function poseJS(body) {
  return toJS(body)
    .replace(/^\s*super\.\w+\([^;]*\);/gm, '')
    .replace(/^(\s*)(?:float|double|int|byte|boolean)\s+(\w+)\s*;/gm, '$1let $2;')
    .replace(/^\s*(?:final\s+)?[A-Z][\w.]*(?:<[^>]*>)?(?:\[\])?\s+(\w+)\s*=/gm, 'let $1 =')
    .replace(/\(([A-Z]\w*)\)\s*(?=[\w(])/g, '')
    .replace(/MathHelper\.(cos|sin|abs|sqrt)\w*/g, 'Math.$1')
    .replace(/MathHelper\.clamp\w*/g, '((v,a,b)=>Math.min(b,Math.max(a,v)))');
}
// what the stand-in entity answers while working out the rest pose (anything else: is* -> false, get* -> 0)
const POSE_DEFAULTS = {
  ModelNyanko: { getTailType: 1, getTameMode: 1, getSitMode: 0, isTamed: true },
  ModelDebuNyanko: { getTailType: 1, getTameMode: 1, getSitMode: 0, isTamed: true },
};

function extract(file) {
  const src = fs.readFileSync(file, 'utf8');
  const cls = path.basename(file, '.java');
  // first constructor (the one the renderer uses: no args, or (float f) / (int i))
  const m = new RegExp(`public ${cls}\\(([^)]*)\\)\\s*\\{`).exec(src);
  if (!m) throw new Error('no constructor in ' + cls);
  let i = m.index + m[0].length, depth = 1;
  for (; depth && i < src.length; i++) { if (src[i] === '{') depth++; else if (src[i] === '}') depth--; }
  const body = src.slice(m.index + m[0].length, i - 1);
  const params = m[1].split(',').map(s => s.trim()).filter(Boolean).map(s => s.split(/\s+/).pop());
  const model = { textureWidth: 64, textureHeight: 32, isChild: false };
  model.setRotation = model.setRotateAngle = model.setRotationAngle = (p, x, y, z) => { p.rotateAngleX = x; p.rotateAngleY = y; p.rotateAngleZ = z; };
  const order = [];
  // a part is named after the field it is first stored in: track assignments
  const js = toJS(body).replace(/this\.(\w+)\s*=\s*__part\(/g, (mm, f) => `this.${f} = __part('${f}', `);
  const fn = new Function('__part', ...params, js);
  const parts = {};
  const __part = (name, u, v) => { const p = new Part(model, name, u, v); parts[name] = p; order.push(name); return p; };
  fn.call(model, (n, u, v) => typeof n === 'string' ? __part(n, u, v) : __part('part' + order.length, n, u), ...params.map(() => 0));
  const ctor = {}; // the constructor's own values (where the old pose code starts from)
  for (const n of order) { const p = parts[n]; ctor[n] = { pivot: [p.rotationPointX, p.rotationPointY, p.rotationPointZ], rotation: [p.rotateAngleX, p.rotateAngleY, p.rotateAngleZ], hidden: !!p.isHidden || p.showModel === false }; }
  // rest pose = what the pose code makes of an idle, standing adult: run setLivingAnimations + setRotationAngles once
  const poseLog = [];
  for (const mm of src.matchAll(/(?:public|private|protected)\s+void\s+(\w+)\(([^)]*)\)\s*\{/g)) {
    const [, mname, plist] = mm; if (mname === 'render') continue;
    let j = mm.index + mm[0].length, dd = 1;
    for (; dd && j < src.length; j++) { if (src[j] === '{') dd++; else if (src[j] === '}') dd--; }
    const pnames = plist.split(',').map(s => s.trim()).filter(Boolean).map(s => s.split(/\s+/).pop());
    try { model[mname] = new Function(...pnames, poseJS(src.slice(mm.index + mm[0].length, j - 1))); } catch (e) { poseLog.push(`${mname}: ${e.message}`); }
  }
  const entity = new Proxy(POSE_DEFAULTS[cls] || {}, { get: (o, k) => (k in o ? (typeof o[k] === 'function' ? o[k] : () => o[k]) : String(k).startsWith('is') || String(k).startsWith('get') && String(k).endsWith('ed') ? () => false : () => 0) });
  for (const [mname, args] of [['setLivingAnimations', [entity, 0, 0, 1]], ['setRotationAngles', [0, 0, 0, 0, 0, 0.0625, entity]]]) {
    if (!model[mname]) continue;
    try { model[mname].apply(model, args); poseLog.push(mname + ' ok'); } catch (e) { poseLog.push(`${mname} FAILED: ${e.message}`); }
  }
  // children: who is whose child
  const parentOf = {};
  for (const p of Object.values(parts)) for (const c of p.childModels) parentOf[c.name] = p.name;
  // roots that are actually drawn: named in a .render( call anywhere in the class
  const rendered = new Set([...src.matchAll(/this\.(\w+)\.render(?:WithRotation)?\(/g)].map(x => x[1]));
  const out = { model: cls, textureWidth: model.textureWidth, textureHeight: model.textureHeight, params, poseLog, parts: {}, roots: [] };
  for (const name of order) {
    const p = parts[name];
    out.parts[name] = {
      parent: parentOf[name] || null,
      ctor: ctor[name],
      children: p.childModels.map(c => c.name),
      pivot: [p.rotationPointX, p.rotationPointY, p.rotationPointZ],
      rotation: [p.rotateAngleX, p.rotateAngleY, p.rotateAngleZ],
      offset: [p.offsetX, p.offsetY, p.offsetZ],
      texture: [p.textureWidth, p.textureHeight],
      hidden: !!p.isHidden || p.showModel === false,
      boxes: p.boxes,
    };
    if (!parentOf[name] && rendered.has(name)) out.roots.push(name);
  }
  out.unrendered = order.filter(n => !parentOf[n] && !rendered.has(n));
  return out;
}

const files = [];
(function walk(d) { for (const f of fs.readdirSync(d)) { const p = path.join(d, f); if (fs.statSync(p).isDirectory()) walk(p); else if (/^Model\w+\.java$/.test(f)) files.push(p); } })(srcRoot);
for (const f of files) {
  const mod = path.relative(srcRoot, f).split(path.sep)[0];
  try {
    const r = extract(f);
    fs.mkdirSync(path.join(outDir, mod), { recursive: true });
    fs.writeFileSync(path.join(outDir, mod, r.model + '.json'), JSON.stringify(r, null, 1));
    const boxes = Object.values(r.parts).reduce((s, p) => s + p.boxes.length, 0);
    console.log(`${mod}/${r.model} [${r.poseLog.join('; ')}]: ${Object.keys(r.parts).length} parts, ${boxes} boxes, tex ${r.textureWidth}x${r.textureHeight}, roots ${r.roots.length}${r.unrendered.length ? ', not drawn: ' + r.unrendered.join(' ') : ''}`);
  } catch (e) { console.log(`FAIL ${mod}/${path.basename(f)}: ${e.message}`); }
}
