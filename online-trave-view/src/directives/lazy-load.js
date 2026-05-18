/**
 * 图片懒加载指令
 * 使用方法：v-lazy="图片URL"
 * 
 * 示例：<img v-lazy="item.imageUrl" alt="图片描述">
 */

// 默认占位图，使用内联SVG作为占位符
const defaultPlaceholder = "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%23cccccc'/%3E%3Ctext x='50%25' y='50%25' font-size='18' text-anchor='middle' alignment-baseline='middle' font-family='monospace, sans-serif' fill='%23333333'%3E加载中...%3C/text%3E%3C/svg%3E";

// 默认错误图片
const defaultErrorImage = "http://www.chnzj.gov.cn/chnzj/c102445/202502/0a85737a2d8646eab1591f5c2c98dba6/images/a4a85c785fd740fe8caa00e21ef66b6a.png";

// 创建一个观察器实例
let observer = null;

// 检查是否支持 IntersectionObserver
const canUseIntersectionObserver = typeof window !== 'undefined' && 'IntersectionObserver' in window;

// 创建观察器
function createObserver() {
  if (canUseIntersectionObserver && !observer) {
    observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          const img = entry.target;
          const imgSrc = img.getAttribute('data-src');
          
          if (imgSrc) {
            // 创建一个新的图片对象来预加载
            const newImg = new Image();
            newImg.onload = () => {
              img.src = imgSrc;
              img.classList.add('lazy-loaded');
            };
            newImg.onerror = () => {
              img.src = defaultErrorImage;
              img.classList.add('lazy-error');
            };
            newImg.src = imgSrc;
            
            // 加载后取消观察
            observer.unobserve(img);
          }
        }
      });
    }, {
      root: null,
      rootMargin: '0px',
      threshold: 0.1
    });
  }
  return observer;
}

export default {
  // 指令绑定到元素时
  bind(el, binding) {
    // 保存原始图片URL
    el.setAttribute('data-src', binding.value);
    
    // 设置占位图
    el.src = defaultPlaceholder;
    
    // 添加懒加载类
    el.classList.add('lazy-image');
    
    // 如果不支持 IntersectionObserver，直接加载图片
    if (!canUseIntersectionObserver) {
      const img = new Image();
      img.onload = () => {
        el.src = binding.value;
        el.classList.add('lazy-loaded');
      };
      img.onerror = () => {
        el.src = defaultErrorImage;
        el.classList.add('lazy-error');
      };
      img.src = binding.value;
    }
  },
  
  // 元素插入到DOM时
  inserted(el) {
    if (canUseIntersectionObserver) {
      const obs = createObserver();
      if (obs) {
        obs.observe(el);
      }
    }
  },
  
  // 指令值更新时
  update(el, binding) {
    if (binding.oldValue !== binding.value) {
      // 更新data-src属性
      el.setAttribute('data-src', binding.value);
      
      // 如果元素已经加载过，重新加载
      if (el.classList.contains('lazy-loaded') || el.classList.contains('lazy-error')) {
        el.src = defaultPlaceholder;
        el.classList.remove('lazy-loaded', 'lazy-error');
        
        if (canUseIntersectionObserver) {
          const obs = createObserver();
          if (obs) {
            obs.observe(el);
          }
        } else {
          const img = new Image();
          img.onload = () => {
            el.src = binding.value;
            el.classList.add('lazy-loaded');
          };
          img.onerror = () => {
            el.src = defaultErrorImage;
            el.classList.add('lazy-error');
          };
          img.src = binding.value;
        }
      }
    }
  },
  
  // 元素从DOM中解绑时
  unbind(el) {
    if (canUseIntersectionObserver && observer) {
      observer.unobserve(el);
    }
  }
}; 