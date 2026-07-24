// Minimal shim for 'vue' module to avoid editor errors when @types are unavailable.
declare module 'vue' {
  export type DefineComponent = any;
  export function defineComponent(...args: any[]): any;
  export const ref: any;
  export const computed: any;
  export const reactive: any;
  export const readonly: any;
  export const onMounted: any;
  export const onUnmounted: any;
  export const watch: any;
  export const nextTick: any;
  export const createApp: any;
  export const h: any;
  export default any;
}

export {};
