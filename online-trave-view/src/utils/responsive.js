/**
 * 移动端适配工具
 */

// 判断是否为移动设备
export const isMobile = () => {
  return /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent) || window.innerWidth < 768;
};

// 设置视口缩放
export const setViewport = () => {
  const viewportMeta = document.querySelector('meta[name="viewport"]');
  if (viewportMeta) {
    if (isMobile()) {
      viewportMeta.setAttribute('content', 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no');
    } else {
      viewportMeta.setAttribute('content', 'width=device-width, initial-scale=1.0');
    }
  }
};

// 获取设备类型
export const getDeviceType = () => {
  if (isMobile()) {
    return 'mobile';
  }
  return 'desktop';
};

// 添加设备类名到body
export const addDeviceClass = () => {
  const deviceType = getDeviceType();
  document.body.classList.add(deviceType);
};

// 初始化响应式设置
export const initResponsive = () => {
  setViewport();
  addDeviceClass();
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    addDeviceClass();
  });
}; 