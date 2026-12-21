// Gera os vetores de teste das missões do dia a partir do PROTÓTIPO (fonte da verdade).
// Uso: node gerar-vetores-missoes.js <caminho do Main.dc.html> <saida.json> [inicio AAAA-MM-DD] [fim AAAA-MM-DD]
// Extrai do protótipo só as constantes e funções puras das missões (CIRCUITS_MIN/MAX, MISSION, hashSeed,
// mulberry32, clampN, missionsFor) e executa o código ORIGINAL, sem reescrevê-lo.
const fs = require('fs');
const [,, arquivo, saida, ini = '2026-01-01', fim = '2029-12-31'] = process.argv;
const src = fs.readFileSync(arquivo, 'utf8');
const a = src.indexOf('const CIRCUITS_MIN');
const b = src.indexOf('\n', a);
const c = src.indexOf('const MISSION = {');
const d = src.indexOf('function pad(n)');
if (a < 0 || c < 0 || d < 0) throw new Error('trechos do protótipo não encontrados');
const codigo = src.slice(a, b) + '\n' + src.slice(c, d) + '\nreturn missionsFor;';
const missionsFor = new Function(codigo)();
const dias = {};
let t = Date.UTC(+ini.slice(0, 4), +ini.slice(5, 7) - 1, +ini.slice(8, 10));
const fimT = Date.UTC(+fim.slice(0, 4), +fim.slice(5, 7) - 1, +fim.slice(8, 10));
for (; t <= fimT; t += 86400000) {
  const dt = new Date(t);
  const k = dt.getUTCFullYear() + '-' + String(dt.getUTCMonth() + 1).padStart(2, '0') + '-' + String(dt.getUTCDate()).padStart(2, '0');
  const m = missionsFor(k);
  dias[k] = {
    estudo: m.estudo.target,
    leitura: { tipo: m.leitura.kind, meta: m.leitura.target },
    projeto: m.projeto.target,
    dificuldade: m.level,
    circuitos: m.circuits,
  };
}
fs.writeFileSync(saida, JSON.stringify({ gerado_de: 'Main.dc.html (protótipo)', inicio: ini, fim, dias }, null, 0));
console.log('dias:', Object.keys(dias).length);
