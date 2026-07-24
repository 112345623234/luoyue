import type { Config } from 'tailwindcss'
import { getIconCollections, iconsPlugin } from '@egoist/tailwindcss-icons'
import cssMacro from 'weapp-tailwindcss/css-macro'
import { isMp } from './platform'

export default <Config>{
  content: [
    './index.html',
    './src/**/*.{html,js,ts,jsx,tsx,vue}',
    '!./src/uni_modules/**/*',
  ],
  theme: {
    extend: {
      // ==================== 统一色彩系统 ====================
      colors: {
        // 主题色系
        primary: {
          DEFAULT: 'rgb(0, 137, 255)',        // #0089FF
          light: 'rgb(85, 199, 255)',         // #55C7FF
          lighter: 'rgb(175, 235, 255)',      // #AFEBFF
          lightest: 'rgb(219, 252, 255)',     // #DBFCFF
          dark: 'rgb(0, 135, 204)',           // #0087CC
        },
        // 成功色系
        success: {
          DEFAULT: 'rgb(13, 148, 97)',        // #0D9461
          light: 'rgb(112, 192, 149)',        // #70C095
          lighter: 'rgb(211, 239, 227)',      // #D3EFE3
          lightest: 'rgb(245, 250, 248)',     // #F5FAF8
        },
        // 警告色系
        warning: {
          DEFAULT: 'rgb(255, 159, 64)',       // #FF9F40
          light: 'rgb(255, 187, 130)',        // #FFBB82
          lighter: 'rgb(255, 235, 205)',      // #FFEBCD
          lightest: 'rgb(255, 250, 240)',     // #FFFAF0
        },
        // 错误色系
        error: {
          DEFAULT: 'rgb(240, 63, 63)',        // #F03F3F
          light: 'rgb(255, 128, 128)',        // #FF8080
          lighter: 'rgb(255, 220, 220)',      // #FFDCDC
          lightest: 'rgb(255, 245, 245)',     // #FFF5F5
        },
        // 中性灰度
        gray: {
          50: 'rgb(249, 250, 251)',           // 背景浅
          100: 'rgb(243, 244, 246)',          // 背景
          200: 'rgb(229, 231, 235)',          // 边框/分割线
          300: 'rgb(209, 213, 219)',          // 禁用状态
          400: 'rgb(156, 163, 175)',          // 次要文本
          500: 'rgb(107, 114, 128)',          // 辅助文本
          600: 'rgb(75, 85, 99)',             // 主要文本
          700: 'rgb(55, 65, 81)',             // 加强文本
          900: 'rgb(17, 24, 39)',             // 正文
        },
      },
      
      // ==================== 统一字体系统 ====================
      fontSize: {
        // 文本层级：用于标题、正文、辅助文本
        'h1': ['28px', { lineHeight: '1.3', fontWeight: '700', letterSpacing: '-0.02em' }],      // 大标题
        'h2': ['24px', { lineHeight: '1.35', fontWeight: '700', letterSpacing: '-0.01em' }],    // 小标题
        'h3': ['20px', { lineHeight: '1.4', fontWeight: '600', letterSpacing: '0em' }],         // 模块标题
        'h4': ['18px', { lineHeight: '1.45', fontWeight: '600', letterSpacing: '0em' }],        // 卡片标题
        'body': ['16px', { lineHeight: '1.5', fontWeight: '400', letterSpacing: '0em' }],       // 正文（默认）
        'body-sm': ['14px', { lineHeight: '1.5', fontWeight: '400', letterSpacing: '0em' }],    // 小正文
        'caption': ['12px', { lineHeight: '1.4', fontWeight: '400', letterSpacing: '0em' }],    // 辅助文本
        'caption-sm': ['11px', { lineHeight: '1.4', fontWeight: '400', letterSpacing: '0.02em' }], // 极小文本
      },
      
      // ==================== 统一间距系统 ====================
      spacing: {
        'xs': '2px',       // 极小
        'sm': '4px',       // 小
        'md': '8px',       // 中小
        'lg': '12px',      // 中
        'xl': '16px',      // 中大
        '2xl': '24px',     // 大
        '3xl': '32px',     // 加大
        '4xl': '40px',     // 特大
      },
      
      // ==================== 统一圆角系统 ====================
      borderRadius: {
        'none': '0px',
        'xs': '2px',       // 极小
        'sm': '4px',       // 小
        'md': '6px',       // 中小
        'lg': '8px',       // 中
        'xl': '12px',      // 中大
        '2xl': '16px',     // 大
      },
      
      // ==================== 统一阴影系统 ====================
      boxShadow: {
        'none': 'none',
        'xs': '0 1px 2px 0 rgb(0 0 0 / 0.05)',
        'sm': '0 1px 3px 0 rgb(0 0 0 / 0.08)',
        'md': '0 4px 6px -1px rgb(0 0 0 / 0.1)',
        'lg': '0 10px 15px -3px rgb(0 0 0 / 0.12)',
        'xl': '0 20px 25px -5px rgb(0 0 0 / 0.15)',
      },
    },
  },
  // https://tw.icebreaker.top/docs/quick-start/uni-app-css-macro
  plugins: [
    cssMacro({
      variantsMap: {
        'wx': 'MP-WEIXIN',
        '-wx': {
          value: 'MP-WEIXIN',
          negative: true,
        },
        // 定义多个条件判断
        // mv: {
        //   value: 'H5 || MP-WEIXIN'
        // },
        // '-mv': {
        //   value: 'H5 || MP-WEIXIN',
        //   negative: true
        // }
      },
    }),
    iconsPlugin({
      // 在这里可以选择你要使用的 icon, 更多详见:
      // https://icon-sets.iconify.design/
      collections: getIconCollections(['svg-spinners', 'mdi']),
    }),
  ],
  corePlugins: {
    // 小程序去使用 h5 的 preflight 和响应式 container 没有意义
    preflight: !isMp,
    container: !isMp,
  },
}
