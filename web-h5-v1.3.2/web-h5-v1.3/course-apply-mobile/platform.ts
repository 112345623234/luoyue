const isH5 = process.env.UNI_PLATFORM === 'h5'
const isApp = process.env.UNI_PLATFORM === 'app'
const weappTailwindcssDisabled = isH5 || isApp
const isMp = !isH5 && !isApp

function resolveTerminal() {
  const platform = process.env.UNI_PLATFORM || ''

  if (isH5) {
    return 'H5'
  }

  if (isApp) {
    return 'APP'
  }

  if (platform.startsWith('mp-')) {
    return platform.toUpperCase().replace('-', '_')
  }

  return platform ? platform.toUpperCase() : 'H5'
}

export {
  isApp,
  isH5,
  isMp,
  resolveTerminal,
  weappTailwindcssDisabled,
}
