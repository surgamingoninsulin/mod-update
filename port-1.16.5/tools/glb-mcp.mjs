// Minimal client for the Simple GLB Editor MCP server (mcp/server.mjs): starts it, calls tools, saves screenshots.
//   node tools/glb-mcp.mjs <script.json>   — script = [{tool, args, save?: "out.png"}, ...]
// Prints each result's text; image results are written to `save` (or skipped).
import { spawn } from 'child_process';
import fs from 'fs';

const SERVER = process.env.GLB_MCP || 'i:/Projects/tools/simple_glb_editor_app/mcp/server.mjs';
const steps = JSON.parse(fs.readFileSync(process.argv[2], 'utf8'));
const p = spawn(process.execPath, [SERVER], { stdio: ['pipe', 'pipe', 'inherit'], env: { ...process.env, GLB_SESSION_NAME: process.env.GLB_SESSION_NAME || 'Mod port' } });
let buf = '', id = 0; const waiting = new Map();
p.stdout.on('data', d => { buf += d; let i; while ((i = buf.indexOf('\n')) >= 0) { const line = buf.slice(0, i); buf = buf.slice(i + 1); if (!line.trim()) continue; const m = JSON.parse(line); waiting.get(m.id)?.(m); waiting.delete(m.id); } });
const call = (method, params) => new Promise(ok => { const k = ++id; waiting.set(k, ok); p.stdin.write(JSON.stringify({ jsonrpc: '2.0', id: k, method, params }) + '\n'); });

await call('initialize', { protocolVersion: '2025-06-18', capabilities: {}, clientInfo: { name: 'port-tool', version: '1' } });
let failed = 0;
for (const s of steps) {
  const r = await call('tools/call', { name: s.tool, arguments: s.args || {} });
  const res = r.result || { content: [{ type: 'text', text: 'RPC error: ' + JSON.stringify(r.error) }], isError: true };
  if (res.isError) failed++;
  for (const c of res.content) {
    if (c.type === 'image') { if (s.save) { fs.writeFileSync(s.save, Buffer.from(c.data, 'base64')); console.log(`[${s.tool}] image -> ${s.save}`); } }
    else console.log(`[${s.tool}${s.label ? ' ' + s.label : ''}] ${String(c.text).slice(0, s.max || 1500)}`);
  }
}
p.stdin.end();
process.exitCode = failed ? 1 : 0;
