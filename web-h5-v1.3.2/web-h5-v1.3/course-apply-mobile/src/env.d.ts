/// <reference types="vite/client" />

/// <reference path="./types/module-vue.d.ts" />
/// <reference path="./types/shims-uni.d.ts" />
/// <reference path="./types/shims-vue.d.ts" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'

  const component: DefineComponent<object, object, any>
  export default component
}
