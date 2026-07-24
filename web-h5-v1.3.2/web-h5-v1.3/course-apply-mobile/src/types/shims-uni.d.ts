// Minimal shims for @dcloudio/uni-app and global `uni` to satisfy editor typing
// These are intentionally permissive (any) to improve DX when upstream types are missing.
declare module '@dcloudio/uni-app' {
  export function onAddToFavorites(...args: any[]): any;
  export function onBackPress(...args: any[]): any;
  export function onError(...args: any[]): any;
  export function onHide(...args: any[]): any;
  export function onLaunch(...args: any[]): any;
  export function onLoad(...args: any[]): any;
  export function onMounted(...args: any[]): any;
  export function onReady(...args: any[]): any;
  export function onShow(...args: any[]): any;
  export function onUnload(...args: any[]): any;
  export function onPullDownRefresh(...args: any[]): any;
  export function onReachBottom(...args: any[]): any;
  export function onPageNotFound(...args: any[]): any;
  export function onShareAppMessage(...args: any[]): any;
  export function onShareTimeline(...args: any[]): any;
  export function onTabItemTap(...args: any[]): any;
  export function onNavigationBarButtonTap(...args: any[]): any;
  export function onNavigationBarSearchInputChanged(...args: any[]): any;
  export function onNavigationBarSearchInputClicked(...args: any[]): any;
  export function onNavigationBarSearchInputConfirmed(...args: any[]): any;
  export function onNavigationBarSearchInputFocusChanged(...args: any[]): any;
  export function onResize(...args: any[]): any;
  export function onUnhandledRejection(...args: any[]): any;
  export function onThemeChange(...args: any[]): any;

  const _default: any;
  export default _default;
}

declare global {
  // provide a simple global `uni` so templates and scripts resolve
  const uni: any;
  interface Window {
    uni: any;
  }
}

export {};
