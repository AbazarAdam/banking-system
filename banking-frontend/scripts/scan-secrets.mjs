import { readdir, readFile } from 'node:fs/promises';
import path from 'node:path';

const assetsDirectory = path.resolve('dist/assets');
const patterns = {
  'api[_-]?key': /api[_-]?key/gi,
  secret: /secret/gi,
  password: /password/gi,
  token: /token/gi,
  'BEGIN PRIVATE KEY': /BEGIN PRIVATE KEY/gi,
  sk_live: /sk_live/gi,
  pk_live: /pk_live/gi,
};
const highConfidence = /(?:api[_-]?key|secret)\s*[:=]|BEGIN PRIVATE KEY|sk_live|pk_live/i;

let files;
try {
  files = (await readdir(assetsDirectory)).filter((file) => file.endsWith('.js'));
} catch {
  console.error('Build output not found. Run "npm run build" first.');
  process.exit(1);
}

let highConfidenceMatch = false;
for (const file of files) {
  const content = await readFile(path.join(assetsDirectory, file), 'utf8');
  const counts = Object.entries(patterns)
    .map(([name, pattern]) => [name, content.match(pattern)?.length ?? 0])
    .filter(([, count]) => count > 0);

  if (counts.length > 0) {
    console.log(`${file}: ${counts.map(([name, count]) => `${name}=${count}`).join(', ')}`);
  }
  if (highConfidence.test(content)) {
    highConfidenceMatch = true;
  }
}

if (highConfidenceMatch) {
  console.error('Potential hardcoded secret detected in the frontend bundle.');
  process.exit(1);
}

console.log(`Scanned ${files.length} JavaScript bundle(s); no high-confidence secrets detected.`);
