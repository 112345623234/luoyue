// ============================================================
// 版本同步脚本: package.json → manifest.json
// 用法: node scripts/sync-version.js
// ============================================================

const fs = require('fs');
const path = require('path');

const pkgPath = path.join(__dirname, '..', 'package.json');
const manifestPath = path.join(__dirname, '..', 'src', 'manifest.json');

const pkg = JSON.parse(fs.readFileSync(pkgPath, 'utf-8'));
let manifestRaw = fs.readFileSync(manifestPath, 'utf-8');
manifestRaw = manifestRaw.replace(/\/\*[\s\S]*?\*\//g, '').replace(/\/\/.*/g, '');
const manifest = JSON.parse(manifestRaw);

const version = pkg.version;
const [major, minor, patch] = version.split('.').map(Number);
const versionCode = major * 100 + minor * 10 + patch;

console.log(`[sync-version] package.json version: ${version}`);
console.log(`[sync-version] current manifest: versionName=${manifest.versionName} versionCode=${manifest.versionCode}`);

manifest.versionName = version;
manifest.versionCode = String(versionCode);

fs.writeFileSync(manifestPath, JSON.stringify(manifest, null, 4) + '\n', 'utf-8');
console.log(`[sync-version] manifest updated: versionName=${version} versionCode=${versionCode}`);
