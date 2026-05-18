import Vue from 'vue'
import { DEFAULT_IMAGE_URL } from '@/utils/constants'

// 图片错误处理指令
Vue.directive('img-error', {
  inserted: function (el, binding) {
    // 处理图片加载错误
    el.onerror = () => {
      // 使用传入的值或默认图片URL
      el.src = binding.value || DEFAULT_IMAGE_URL
      // 防止死循环（如果默认图片也加载失败）
      el.onerror = null
    }
    
    // 如果图片为空，直接使用默认图片
    if (!el.src || el.src === 'null' || el.src === 'undefined' || el.src === '') {
      el.src = binding.value || DEFAULT_IMAGE_URL
    }
  }
})

// 导出所有指令（方便将来添加更多指令）
export default {
  imgError: 'img-error'
} 