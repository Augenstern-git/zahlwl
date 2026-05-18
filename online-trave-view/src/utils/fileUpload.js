import request from '@/utils/request'
import { uploadImage, uploadVideo } from '@/api/file'

// 图片文件验证
export function validateImage(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    throw new Error('只能上传图片文件!')
  }
  if (!isLt2M) {
    throw new Error('图片大小不能超过 10MB!')
  }
  return true
}

// 视频文件验证
export function validateVideo(file) {
  const isVideo = file.type.startsWith('video/')
  const isLt50M = file.size / 1024 / 1024 < 50

  if (!isVideo) {
    throw new Error('只能上传视频文件!')
  }
  if (!isLt50M) {
    throw new Error('视频大小不能超过 50MB!')
  }
  return true
}

// 处理图片上传
export async function handleImageUpload(file) {
  try {
    // 先验证图片
    validateImage(file)
    // 验证通过后调用上传接口
    const response = await uploadImage(file)
    if (response.code === 200) {
      return response.data
    } else {
      throw new Error(response.msg || '图片上传失败')
    }
  } catch (error) {
    this.$message.error(error.message || '图片上传失败')
    throw error
  }
}

// 处理视频上传
export async function handleVideoUpload(file) {
  try {
    // 先验证视频
    validateVideo(file)
    // 验证通过后调用上传接口
    const response = await uploadVideo(file)
    if (response.code === 200) {
      return response.msg
    } else {
      throw new Error(response.msg || '视频上传失败')
    }
  } catch (error) {
    this.$message.error(error.message || '视频上传失败')
    throw error
  }
} 