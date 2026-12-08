// Runs every composeApp/solutions/js/<Task>.js against Kotlin's answers.
// Usage: node tools/cross/run_js.mjs composeApp/build/cross-lang/cases.json
import { readFileSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..', '..');
const { tasks: cases, bigo } = JSON.parse(readFileSync(process.argv[2], 'utf8'));

const ints = (s) => (s.match(/-?\d+/g) ?? []).map(Number);
function parseArgs(line, kinds) {
  const parts = line.split(';');
  return kinds.split(';').flatMap((kind, i) => {
    const part = parts[i] ?? '';
    if (kind === 'a') return [ints(part)];
    if (kind === 'i') return [ints(part)[0]];
    if (kind === 'I') return ints(part);
    return [part.trim()];
  });
}
const format = (v) => (Array.isArray(v) ? `[${v.join(', ')}]` : String(v));

let failed = 0;
let total = 0;
for (const [id, { kinds, cases: list }] of Object.entries(cases)) {
  const src = readFileSync(join(root, 'composeApp/solutions/js', `${id}.js`), 'utf8');
  const solution = new Function(`${src}\nreturn solution;`)();
  for (const [line, expected] of list) {
    total++;
    const got = format(solution(...parseArgs(line, kinds)));
    if (got !== expected) {
      failed++;
      if (failed <= 20) console.log(`FAIL ${id}: ${line} -> ${got}, expected ${expected}`);
    }
  }
}
console.log(`JavaScript: ${total - failed}/${total} cases match Kotlin across ${Object.keys(cases).length} tasks`);

// Big O: same result and same step count as Kotlin.
let bigoFailed = 0;
let bigoTotal = 0;
for (const { file, fn, kinds, cases: list } of bigo) {
  const src = readFileSync(join(root, 'composeApp/solutions/bigo_js', `${file}.js`), 'utf8');
  const f = new Function(`${src}\nreturn ${fn};`)();
  for (const [line, expected] of list) {
    bigoTotal++;
    const ops = { count: 0 };
    const got = `${format(f(...parseArgs(line, kinds), ops))}|${ops.count}`;
    if (got !== expected) {
      bigoFailed++;
      if (bigoFailed <= 20) console.log(`FAIL bigo ${file}.${fn}: ${line} -> ${got}, expected ${expected}`);
    }
  }
}
console.log(`JavaScript Big O: ${bigoTotal - bigoFailed}/${bigoTotal} cases match Kotlin (result and step count) across ${bigo.length} functions`);
failed += bigoFailed;
process.exit(failed ? 1 : 0);
