// ============================================================
// 校园跑腿系统 - 统一构建脚本
// 用法:
//   node scripts/build.js --target h5 --mode production
//   node scripts/build.js --target mp-weixin --mode production
//   node scripts/build.js --target app --mode production
// ============================================================

const { execSync } = require('child_process');

const args = process.argv.slice(2);
const getArg = (name, fallback) => {
  const idx = args.indexOf(`--${name}`);
  return idx >= 0 ? args[idx + 1] : fallback;
};

const target = getArg('target', 'h5');
const mode = getArg('mode', 'development');

const targetMap = {
  h5: { build: 'build:h5', platform: 'H5' },
  'mp-weixin': { build: 'build:mp-weixin', platform: 'MP_WEIXIN' },
  'mp-alipay': { build: 'build:mp-alipay', platform: 'MP_ALIPAY' },
  app: { build: 'build:app', platform: 'APP' },
};

const config = targetMap[target];
if (!config) {
  console.error(`Unknown target: ${target}. Valid: ${Object.keys(targetMap).join(', ')}`);
  process.exit(1);
}

console.log(`[build] target=${target} platform=${config.platform} mode=${mode}`);

try {
  execSync(`pnpm ${config.build} --mode ${mode}`, { stdio: 'inherit' });
  console.log(`[build] ${target} build completed successfully.`);
} catch (err) {
  console.error(`[build] ${target} build failed.`);
  process.exit(1);
}
