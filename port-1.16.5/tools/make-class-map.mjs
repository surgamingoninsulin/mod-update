// Builds forge/class-map.tsv: Mojang class name -> Forge 1.16.5 (MCP) class name, for every class whose name differs.
// Forge 1.16.5 "official" mappings rename only fields and methods; classes keep their MCP names. The shared code is
// written with Mojang names (what Fabric uses), and the Forge build renames the classes it uses (see forge/build.gradle).
//   node tools/make-class-map.mjs <client_mappings.txt> <joined.tsrg>
import fs from 'fs';
const [moj, tsrg] = process.argv.slice(2);
const obf2moj = new Map();
for (const l of fs.readFileSync(moj, 'utf8').split('\n')) { const m = /^(\S+) -> (\S+):$/.exec(l.trim()); if (m && !l.startsWith(' ')) obf2moj.set(m[2], m[1]); }
const out = [];
for (const l of fs.readFileSync(tsrg, 'utf8').split('\n')) {
  if (/^\s/.test(l) || !l.trim()) continue;
  const [obf, srg] = l.trim().split(/\s+/); if (!srg || srg.includes('(')) continue;
  const mo = obf2moj.get(obf.replace(/\//g, '.')); const mc = srg.replace(/\//g, '.');
  if (mo && mo !== mc) out.push(mo + '\t' + mc);
}
fs.writeFileSync('forge/class-map.tsv', out.sort().join('\n') + '\n');
console.log(out.length + ' classes differ');
