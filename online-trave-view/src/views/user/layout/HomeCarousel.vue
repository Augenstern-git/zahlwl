<template>
  <div class="carousel-container">
    <!-- 轮播图 -->
    <el-carousel ref="carousel" v-loading="loading" :interval="10000" :autoplay="true" indicator-position="none"
      arrow="never" :height="carouselHeight" class="full-carousel"
      @mouseenter.native="handleMouseEnter"
      @mouseleave.native="handleMouseLeave"
      @change="handleCarouselChange"
    >
      <el-carousel-item v-for="(item, index) in carouselList" :key="item.id || index">
        <div class="carousel-content" 
          :style="{ backgroundImage: `url(${item.loadedImageUrl || placeholderImage})` }"
          ref="carouselItems"
          @mousedown="handleMouseDown"
          @mouseup="handleMouseUp"
          @mousemove="handleMouseMove"
          @touchstart="handleTouchStart"
          @touchend="handleTouchEnd"
          @touchmove="handleTouchMove"
        >
          <!-- 移除了文字内容 -->
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 公告栏 - 底部全宽黑色遮罩 -->
    <div v-if="!loading" class="announcement-bar">
      <div class="announcement-container">
        <div class="announcement-content">
          <i class="el-icon-sound"></i>
          <span class="announcement-label">最新动态：</span>
          <span class="announcement-text" @click="goToNotice">{{ latestAnnouncementTitle }}</span>
        </div>
        <div class="announcement-nav">
          <i class="el-icon-arrow-left nav-arrow" @click="prevSlide"></i>
          <i class="el-icon-arrow-right nav-arrow" @click="nextSlide"></i>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { queryFrontList } from '@/api/carousel'
import { queryAnnouncementList } from '@/api/announcement'

export default {
  name: 'HomeCarousel',
  data() {
    return {
      carouselList: [],
      loading: true, // 默认为加载中状态
      carouselHeight: '80vh',
      latestAnnouncementTitle: '加载中...',
      defaultCarousels: [
        {
          id: 0,
          imageUrl: require('@/assets/images/lbt.jpeg'),
          status: 1
        }
      ],
      // 鼠标滑动相关变量
      isDragging: false,
      startX: 0,
      startY: 0,
      endX: 0,
      minSwipeDistance: 50, // 最小滑动距离，小于这个距离不触发切换
      isAutoplay: true, // 自动播放状态
      placeholderImage: require('@/assets/images/lbt.jpeg'), // 占位图改为本地图片
      imageObserver: null // 图片观察器
    }
  },
  created() {
    this.initData()
  },
  mounted() {
    // 在mounted阶段初始化数据，避免加载时的闪烁
    this.handleResize()
    window.addEventListener('resize', this.handleResize)
    
    // 使用setTimeout延迟加载数据，优化页面跳转体验
    setTimeout(() => {
      this.fetchData().then(() => {
        // 预先加载第一张图片
        if (this.carouselList.length > 0 && this.carouselList[0].imageUrl) {
          const firstImg = new Image()
          firstImg.onload = () => {
            this.$set(this.carouselList[0], 'loadedImageUrl', this.carouselList[0].imageUrl)
            // 在第一张图片加载完成后初始化懒加载
            this.$nextTick(() => {
              this.initLazyLoading()
            })
          }
          firstImg.onerror = () => {
            this.$set(this.carouselList[0], 'loadedImageUrl', 'http://oss-scoc.oss-cn-chengdu.aliyuncs.com/402781af8d0d1f3f018d0d1f416d0001.jpg')
            this.$nextTick(() => {
              this.initLazyLoading()
            })
          }
          firstImg.src = this.carouselList[0].imageUrl
        } else {
          this.initLazyLoading()
        }
      })
      this.fetchLatestAnnouncement()
    }, 100)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    // 销毁观察器
    if (this.imageObserver) {
      this.imageObserver.disconnect()
    }
  },
  methods: {
    // 预加载所有轮播图
    preloadAllImages() {
      if (this.carouselList && this.carouselList.length > 0) {
        // 遍历所有轮播图项
        this.carouselList.forEach((item, index) => {
          if (item && item.imageUrl && !item.loadedImageUrl) {
            // 创建图片对象预加载
            const img = new Image()
            img.onload = () => {
              this.$set(item, 'loadedImageUrl', item.imageUrl)
            }
            img.onerror = () => {
              // 加载失败时使用默认图片
              this.$set(item, 'loadedImageUrl', require('@/assets/images/lbt.jpeg'))
            }
            // 设置延迟加载，避免同时加载过多图片导致性能问题
            setTimeout(() => {
              img.src = item.imageUrl
            }, index * 200) // 每张图片间隔200ms加载
          }
        })
      }
    },
    // 初始化懒加载功能
    initLazyLoading() {
      // 预加载所有图片，不再依赖IntersectionObserver
      this.preloadAllImages()
      
      // 检查浏览器是否支持 IntersectionObserver
      if ('IntersectionObserver' in window) {
        this.imageObserver = new IntersectionObserver((entries, observer) => {
          entries.forEach((entry) => {
            if (entry.isIntersecting) {
              // 当元素进入视口时，加载实际图片
              // 使用自定义属性获取索引，而不是使用entries的索引
              const index = parseInt(entry.target.dataset.index)
              const item = this.carouselList[index]
              
              if (item && item.imageUrl) {
                // 预加载图片
                const img = new Image()
                img.onload = () => {
                  // 图片加载完成后更新到对应的轮播项
                  this.$set(item, 'loadedImageUrl', item.imageUrl)
                }
                img.onerror = () => {
                  // 加载失败时使用默认图片
                  this.$set(item, 'loadedImageUrl', require('@/assets/images/lbt.jpeg'))
                }
                img.src = item.imageUrl
                
                // 加载完成后取消观察
                observer.unobserve(entry.target)
              }
            }
          })
        }, {
          root: null, // 使用视口作为根元素
          rootMargin: '0px',
          threshold: 0.1 // 当元素10%进入视口时触发
        })
        
        // 开始观察所有轮播项
        this.$nextTick(() => {
          if (this.$refs.carouselItems) {
            const items = Array.isArray(this.$refs.carouselItems) 
              ? this.$refs.carouselItems 
              : [this.$refs.carouselItems]
              
            items.forEach((item, idx) => {
              if (item) {
                // 设置自定义属性存储索引
                item.dataset.index = idx.toString()
                this.imageObserver.observe(item)
              }
            })
          }
        })
      } else {
        // 如果浏览器不支持 IntersectionObserver，直接加载所有图片
        this.carouselList.forEach(item => {
          this.$set(item, 'loadedImageUrl', item.imageUrl || require('@/assets/images/lbt.jpeg'))
        })
      }
    },
    // 切换到上一张轮播图
    prevSlide() {
      if (this.$refs.carousel) {
        this.$refs.carousel.prev()
      }
    },
    // 切换到下一张轮播图
    nextSlide() {
      if (this.$refs.carousel) {
        this.$refs.carousel.next()
      }
    },
    initData() {
      // 初始化默认数据
      this.carouselList = JSON.parse(JSON.stringify(this.defaultCarousels))
    },
    handleResize() {
      // 检查是否为移动端设备
      if (window.innerWidth <= 768) {
        // 移动端设置固定高度为200px
        this.carouselHeight = '200px'
      } else {
        // 桌面端保持原来的80%视口高度
        this.carouselHeight = `${window.innerHeight * 0.8}px`
      }
    },
    fetchData() {
      this.loading = true

      // 返回Promise以便在异步调用时正确处理
      return new Promise((resolve, reject) => {
        // 调用接口获取轮播图数据
        queryFrontList()
          .then(response => {
            if (response && response.code === 200 && response.data && response.data.length > 0) {
              // 更新轮播图数据
              this.carouselList = response.data.map(item => {
                // 如果没有图片URL，使用默认图片
                if (!item.imageUrl) {
                  item.imageUrl = require('@/assets/images/lbt.jpeg')
                  // 预先设置loadedImageUrl，避免懒加载
                  item.loadedImageUrl = item.imageUrl
                }
                return item
              })
              
              resolve(true) // 成功返回
            } else {
              console.warn('接口返回数据为空或格式不正确，使用默认轮播图')
              // 使用默认数据
              this.carouselList = JSON.parse(JSON.stringify(this.defaultCarousels))
              // 预先设置loadedImageUrl，避免懒加载
              this.carouselList.forEach(item => {
                item.loadedImageUrl = item.imageUrl
              })
              resolve(false) // 没有数据也算成功完成
            }
          })
          .catch(error => {
            console.error('获取轮播图数据失败:', error)
            // 使用默认数据
            this.carouselList = JSON.parse(JSON.stringify(this.defaultCarousels))
            // 预先设置loadedImageUrl，避免懒加载
            this.carouselList.forEach(item => {
              item.loadedImageUrl = item.imageUrl
            })
            reject(error) // 返回错误
          })
          .finally(() => {
            this.loading = false
          })
      })
    },
    // 获取最新公告
    fetchLatestAnnouncement() {
      // 返回Promise以便在异步调用时正确处理
      return new Promise((resolve, reject) => {
        // 使用现有的queryAnnouncementList接口，按创建时间降序排序并只获取第一条
        const params = {
          pageNum: 1,
          pageSize: 1,
          orderByColumn: 'createTime',
          isAsc: 'desc'
        }

        queryAnnouncementList(params)
          .then(response => {
            if (response && response.code === 200 && response.data && response.data.length > 0) {
              // 获取最新的一条公告
              const latestAnnouncement = response.data[0]
              // 提取公告标题，如果没有则使用默认文本
              this.latestAnnouncementTitle = latestAnnouncement.title || '暂无最新公告'
              
              resolve(true) // 成功返回
            } else {
              this.latestAnnouncementTitle = '暂无最新公告'
              console.warn('未获取到公告数据')
              resolve(false) // 没有数据也算成功完成
            }
          })
          .catch(error => {
            console.error('获取公告数据失败:', error)
            this.latestAnnouncementTitle = '暂无最新公告'
            reject(error) // 返回错误
          })
      })
    },
    // 图片加载失败处理
    handleImageError(event) {
      event.target.src = require('@/assets/images/lbt.jpeg')
    },
    
    // 鼠标进入轮播图区域
    handleMouseEnter() {
      // 记住当前自动播放状态
      if (this.$refs.carousel) {
        this.isAutoplay = this.$refs.carousel.autoplay
        // 暂停自动播放
        this.$refs.carousel.pauseTimer()
      }
    },
    
    // 鼠标离开轮播图区域
    handleMouseLeave() {
      // 如果之前是自动播放状态，恢复自动播放
      if (this.isAutoplay && this.$refs.carousel) {
        this.$refs.carousel.startTimer()
      }
      // 重置拖拽状态
      this.isDragging = false
    },
    
    // 鼠标按下事件
    handleMouseDown(event) {
      this.isDragging = true
      this.startX = event.clientX
      // 阻止默认行为，避免拖动图片
      event.preventDefault()
    },
    
    // 鼠标移动事件
    handleMouseMove(event) {
      if (!this.isDragging) return
      // 阻止默认行为，避免选中文本
      event.preventDefault()
    },
    
    // 鼠标释放事件
    handleMouseUp(event) {
      if (!this.isDragging) return
      
      this.endX = event.clientX
      const distance = this.endX - this.startX
      
      // 根据滑动距离和方向切换轮播图
      if (Math.abs(distance) > this.minSwipeDistance) {
        if (distance > 0) {
          // 向右滑动，显示上一张
          this.prevSlide()
        } else {
          // 向左滑动，显示下一张
          this.nextSlide()
        }
      }
      
      // 重置拖拽状态
      this.isDragging = false
    },
    
    // 触摸开始事件
    handleTouchStart(event) {
      if (event.touches.length === 1) {
        this.startX = event.touches[0].clientX;
        this.startY = event.touches[0].clientY;
      }
    },
    
    // 触摸移动事件
    handleTouchMove(event) {
      // 只在水平滑动时阻止默认行为，允许垂直滚动
      const touch = event.touches[0];
      const deltaX = touch.clientX - this.startX;
      const deltaY = touch.clientY - (this.startY || touch.clientY);
      
      // 如果水平移动距离大于垂直移动距离，才阻止默认行为
      if (Math.abs(deltaX) > Math.abs(deltaY)) {
        event.preventDefault();
      }
    },
    
    // 触摸结束事件
    handleTouchEnd(event) {
      if (event.changedTouches.length === 1) {
        this.endX = event.changedTouches[0].clientX
        const distance = this.endX - this.startX
        
        // 根据滑动距离和方向切换轮播图
        if (Math.abs(distance) > this.minSwipeDistance) {
          if (distance > 0) {
            // 向右滑动，显示上一张
            this.prevSlide()
          } else {
            // 向左滑动，显示下一张
            this.nextSlide()
          }
        }
      }
    },
    
    // 跳转到公告页面
    goToNotice() {
      this.$router.push('/user/system-notice');
    },
    // 处理轮播图切换事件
    handleCarouselChange(index) {
      // 确保当前显示的轮播图已加载
      const currentItem = this.carouselList[index]
      if (currentItem && currentItem.imageUrl && !currentItem.loadedImageUrl) {
        // 如果当前轮播图还没有加载，立即加载
        const img = new Image()
        img.onload = () => {
          this.$set(currentItem, 'loadedImageUrl', currentItem.imageUrl)
        }
        img.onerror = () => {
          // 加载失败时使用默认图片
          this.$set(currentItem, 'loadedImageUrl', require('@/assets/images/lbt.jpeg'))
        }
        img.src = currentItem.imageUrl
      }
      
      // 预加载下一张图片
      const nextIndex = (index + 1) % this.carouselList.length
      const nextItem = this.carouselList[nextIndex]
      if (nextItem && nextItem.imageUrl && !nextItem.loadedImageUrl) {
        const nextImg = new Image()
        nextImg.onload = () => {
          this.$set(nextItem, 'loadedImageUrl', nextItem.imageUrl)
        }
        nextImg.onerror = () => {
          // 加载失败时使用默认图片
          this.$set(nextItem, 'loadedImageUrl', require('@/assets/images/lbt.jpeg'))
        }
        nextImg.src = nextItem.imageUrl
      }
    }
  }
}
</script>

<style scoped>
.carousel-container {
  width: 100%;
  margin: 0;
  padding: 0;
  position: relative;
  box-sizing: border-box;
  overflow: hidden; /* 修改为hidden，防止内容溢出 */
  min-height: 80vh;
}

/* 轮播图样式优化 */
.full-carousel {
  width: 100%;
  overflow: hidden;
  margin: 0;
  padding: 0;
  cursor: grab;
  min-height: 300px;
  position: relative; /* 添加相对定位 */
}

.full-carousel:active {
  cursor: grabbing;
}

.carousel-content {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  margin: 0;
  padding: 0;
  user-select: none;
  -webkit-user-drag: none;
}

/* 公告栏样式 - 黑色遮罩拉满 */
.announcement-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  width: 100%;
  height: 60px;
  z-index: 10;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  margin: 0;
  padding: 0;
  transition: opacity 0.3s ease;
  overflow: hidden; /* 防止内容溢出 */
}

/* 内容容器 - 两侧留空 */
.announcement-container {
  width: 80%;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  box-sizing: border-box;
  overflow: hidden; /* 防止内容溢出 */
}

.announcement-content {
  display: flex;
  align-items: center;
  max-width: 80%;
  overflow: hidden;
  white-space: nowrap; /* 防止文本换行 */
}

.announcement-label {
  margin-right: 5px;
  flex-shrink: 0;
}

.announcement-text {
  font-size: 16px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  cursor: pointer; /* 添加手型光标 */
  transition: all 0.3s ease;
}

.announcement-text:hover {
  color: #0f9876; /* 鼠标悬停时改变颜色 */
}

.el-icon-sound {
  margin-right: 10px;
  font-size: 18px;
  flex-shrink: 0;
}

.announcement-nav {
  display: flex;
  gap: 15px;
  flex-shrink: 0;
}

.nav-arrow {
  cursor: pointer;
  font-size: 18px;
  padding: 5px;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.nav-arrow:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

@media (max-width: 768px) {
  .carousel-container {
    min-height: 200px;
    margin-top: 0; /* 移动端移除顶部间距 */
  }

  .announcement-container {
    width: 90%;
    padding: 0 5px;
  }

  .announcement-text {
    font-size: 14px;
  }

  .nav-arrow {
    font-size: 16px;
  }

  /* 移动端轮播图高度设置 */
  .full-carousel {
    height: 200px !important;
    max-width: 100vw;
    min-height: 150px;
  }

  /* 移动端公告遮罩高度调低 */
  .announcement-bar {
    height: 40px;
    max-width: 100%;
  }

  /* 移动端不需要顶部内边距 */
  .carousel-container {
    padding-top: 0;
    margin-top: 0;
    max-width: 100vw;
    overflow: hidden;
  }
  
  .carousel-content {
    max-width: 100vw;
  }
}

@media (max-width: 480px) {
  .announcement-container {
    width: 95%;
  }

  .announcement-text {
    font-size: 12px;
  }

  .nav-arrow {
    font-size: 14px;
    padding: 3px;
  }

  /* 更小屏幕设备公告遮罩高度进一步调低 */
  .announcement-bar {
    height: 30px;
  }
}
</style>
