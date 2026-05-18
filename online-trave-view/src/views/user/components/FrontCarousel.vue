<template>
  <div class="carousel-container">
    <el-carousel :interval="5000" type="card" height="300px" v-if="carouselList.length > 0">
      <el-carousel-item v-for="item in carouselList" :key="item.id">
        <el-image :src="item.imageUrl" fit="cover" class="carousel-image"></el-image>
      </el-carousel-item>
    </el-carousel>
    <div v-else class="empty-carousel">
      <i class="el-icon-picture-outline"></i>
      <p>暂无轮播图</p>
    </div>
  </div>
</template>

<script>
import { queryFrontList } from '@/api/carousel'

export default {
  name: 'FrontCarousel',
  data() {
    return {
      carouselList: []
    }
  },
  created() {
    this.getCarouselList()
  },
  methods: {
    // 获取前台展示的轮播图列表
    getCarouselList() {
      queryFrontList().then(res => {
        this.carouselList = res.data || []
      }).catch(() => {
        this.carouselList = []
      })
    }
  }
}
</script>

<style scoped>
.carousel-container {
  width: 100%;
  margin: 0 auto;
}

.carousel-image {
  width: 100%;
  height: 100%;
}

.empty-carousel {
  height: 300px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.empty-carousel i {
  font-size: 48px;
  color: #909399;
  margin-bottom: 10px;
}

.empty-carousel p {
  color: #909399;
  font-size: 14px;
}
</style> 