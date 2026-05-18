import E from 'wangeditor'
import store from '@/store'

/**
 * 初始化富文本编辑器
 * @param {String} selector 编辑器容器选择器
 * @param {Object} options 编辑器配置选项
 * @returns {Object} 编辑器实例和销毁方法
 */
export function initEditor(selector, options = {}) {
  // 默认配置
  const defaultOptions = {
    height: 400,
    placeholder: '请输入内容',
    zIndex: 1,
    initialContent: '',
    onChange: null
  }

  // 合并配置
  const config = { ...defaultOptions, ...options }
  
  // 确保DOM元素存在
  const editorElem = document.querySelector(selector)
  if (!editorElem) {
    console.error(`找不到编辑器DOM元素: ${selector}`)
    return { editor: null, destroy: () => {} }
  }
  
  // 创建编辑器实例
  const editor = new E(selector)
  
  // 设置编辑器配置
  editor.config.height = config.height
  editor.config.placeholder = config.placeholder
  editor.config.zIndex = config.zIndex
  
  // 移除默认的占位图片配置
  editor.config.placeholderImg = ''
  
  // 设置图片上传配置
  editor.config.uploadImgServer = '/api/online-travel-sys/v1.0/file/editor/image'
  editor.config.uploadFileName = 'file'
  editor.config.uploadImgHeaders = {
    token: store.state.user.token
  }

  // 设置视频上传配置（如果需要）
  editor.config.uploadVideoServer = '/api/online-travel-sys/v1.0/file/editor/video'
  editor.config.uploadVideoName = 'file'
  editor.config.uploadVideoHeaders = {
    token: store.state.user.token
  }
  
  // 自定义视频上传处理
  editor.config.customUploadVideo = function(resultFiles, insertVideoFn) {
    // resultFiles 是 input 中选中的文件列表
    // insertVideoFn 是用来插入视频的函数
    // 上传视频，返回结果，将视频插入到编辑器中
    if (resultFiles.length === 0) {
      return
    }
    const file = resultFiles[0]
    const formData = new FormData()
    formData.append('file', file)
    
    // 发送请求
    fetch('/api/online-travel-sys/v1.0/file/editor/video', {
      method: 'POST',
      body: formData,
      headers: {
        token: store.state.user.token
      }
    })
    .then(res => res.json())
    .then(res => {
      if (res.errno === 0 && res.data && Array.isArray(res.data) && res.data.length > 0) {
        // 从返回结构中提取视频URL
        const videoUrl = res.data[0].url
        if (videoUrl) {
          insertVideoFn(videoUrl)
        } else {
          console.error('视频上传响应格式错误:', res)
        }
      } else {
        console.error('视频上传失败:', res)
      }
    })
    .catch(err => {
      console.error('视频上传出错:', err)
    })
  }

  // 创建编辑器
  try {
    editor.create()
    
    // 设置初始内容
    if (config.initialContent) {
      editor.txt.html(config.initialContent)
    }
    
    // 设置内容变化回调
    if (typeof config.onChange === 'function') {
      editor.config.onchange = (html) => {
        config.onChange(html)
      }
    }
  } catch (error) {
    console.error('初始化编辑器失败:', error)
    return { editor: null, destroy: () => {} }
  }

  // 返回编辑器实例和销毁方法
  return {
    editor,
    destroy: () => {
      try {
        if (editor) {
          editor.destroy()
        }
      } catch (error) {
        console.error('销毁编辑器失败:', error)
      }
    }
  }
} 