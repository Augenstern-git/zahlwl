<template>
  <div class="publish-strategy">
    <!-- 使用通用页面头部组件 -->
    <page-header title="景区攻略"></page-header>

    <div class="content-container">
      <!-- 子页面导航 - 使用与景区概况相同的样式 -->
      <div class="tab-navigation">
        <div class="tab-item" :class="{ active: $route.path === '/user/scenic-strategy/strategy-list' }"
          @click="$router.push('/user/scenic-strategy/strategy-list')">
          攻略专区
        </div>
        <div class="tab-item" :class="{ active: $route.path === '/user/scenic-strategy/publish-strategy' }"
          @click="$router.push('/user/scenic-strategy/publish-strategy')">
          发布攻略
        </div>
        <div class="tab-item" :class="{ active: $route.path === '/user/scenic-strategy/my-strategy' }"
          @click="$router.push('/user/scenic-strategy/my-strategy')">
          我的攻略
        </div>
      </div>

      <div class="publish-content">
        <h2 class="page-title">发布您的旅游攻略</h2>
        <p class="page-description">分享您的旅行经验和建议，帮助其他游客更好地规划行程</p>

        <!-- PC端表单 - Element UI -->
        <el-form v-if="!isMobile" ref="strategyForm" :model="strategyForm" :rules="rules" label-width="100px"
          class="strategy-form">
          <!-- 选择景区 -->
          <el-form-item label="选择景区" prop="scenicId">
            <el-select v-model="strategyForm.scenicId" placeholder="请选择景区" filterable clearable class="form-select">
              <el-option v-for="item in scenicOptions" :key="item.id" :label="item.name" :value="item.id"></el-option>
            </el-select>
          </el-form-item>

          <!-- 攻略标题 -->
          <el-form-item label="攻略标题" prop="title">
            <el-input v-model="strategyForm.title" placeholder="请输入攻略标题（30字以内）" maxlength="30"
              show-word-limit></el-input>
          </el-form-item>

          <!-- 封面图片 -->
          <el-form-item label="封面图片" prop="cover">
            <el-upload class="cover-uploader" :action="'#'" :http-request="handleCoverUpload" :show-file-list="false"
              :before-upload="beforeUpload">
              <img v-if="strategyForm.cover" :src="formatImageUrl(strategyForm.cover)" class="cover-image" @error="handleImageError">
              <div v-else class="upload-placeholder">
                <i class="el-icon-plus"></i>
                <div class="upload-text">上传封面图片</div>
              </div>
            </el-upload>
            <div class="upload-tip">推荐尺寸: 800 x 600 像素，大小不超过 10MB</div>
          </el-form-item>

          <!-- 攻略内容 -->
          <el-form-item label="攻略内容">
            <div class="editor-container">
              <div id="strategyEditor"></div>
            </div>
          </el-form-item>

          <!-- 提交按钮 -->
          <el-form-item class="form-buttons">
            <el-button type="primary" :loading="submitting" @click="submitForm">发布攻略</el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>

        <!-- 移动端表单 - Vant UI -->
        <div v-else class="mobile-form">
          <van-form @submit="submitForm" ref="mobileForm">
            <!-- 选择景区 -->
            <van-field name="scenicId" label="选择景区" :rules="[{ required: true, message: '请选择景区' }]" readonly
              :value="getScenicName()" right-icon="arrow-down" placeholder="请选择景区" @click="showScenicPicker = true"
              class="mobile-field" />

            <!-- 景区选择器 -->
            <van-popup v-model="showScenicPicker" position="bottom" round>
              <van-picker show-toolbar title="选择景区" :columns="scenicOptions.map(item => item.name)"
                @confirm="onScenicConfirm" @cancel="showScenicPicker = false" />
            </van-popup>

            <!-- 攻略标题 -->
            <van-field v-model="strategyForm.title" name="title" label="攻略标题" placeholder="请输入攻略标题（30字以内）" :rules="[
              { required: true, message: '请输入攻略标题' },
              { min: 2, max: 30, message: '标题长度在 2 到 30 个字符' }
            ]" maxlength="30" show-word-limit class="mobile-field" />

            <!-- 封面图片 -->
            <van-field name="cover" label="封面图片" :rules="[{ required: true, message: '请上传封面图片' }]" class="mobile-field">
              <template #input>
                <div class="mobile-uploader">
                  <van-uploader v-model="mobileFileList" :max-count="1" :before-read="beforeMobileUpload"
                    :after-read="afterMobileUpload">
                    <div class="van-uploader-slot">
                      <van-icon name="plus" size="20" />
                      <span class="upload-text">上传封面</span>
                    </div>
                  </van-uploader>
                </div>
                <div class="upload-tip">推荐尺寸: 800 x 600 像素，大小不超过 10MB</div>
              </template>
            </van-field>

            <!-- 攻略内容 - 使用富文本编辑器 -->
            <van-field name="content" label="" class="content-field">
              <template #input>
                <div class="mobile-content-editor">
                  <!-- 富文本编辑器 -->
                  <div id="mobileStrategyEditor"></div>
                </div>
              </template>
            </van-field>

            <!-- 提交按钮 -->
            <div class="mobile-buttons">
              <van-button round block type="primary" native-type="submit" :loading="submitting">
                发布攻略
              </van-button>
              <van-button round block plain class="reset-btn" @click="resetMobileForm">
                重置
              </van-button>
            </div>
          </van-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import PageHeader from '@/views/user/components/PageHeader.vue';
import { saveStrategy } from '@/api/scenicStrategy';
import { uploadImage } from '@/api/file';
import { initEditor } from '@/utils/editor';
import { queryScenicAreas } from '@/api/scenicArea';
import { getFullFileUrl } from '@/api/file';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: 'PublishStrategy',
  components: {
    PageHeader
  },
  data() {
    return {
      // 攻略表单
      strategyForm: {
        scenicId: '',
        title: '',
        cover: '',
        content: ''
      },
      // 表单验证规则
      rules: {
        scenicId: [
          { required: true, message: '请选择景区', trigger: 'change' }
        ],
        title: [
          { required: true, message: '请输入攻略标题', trigger: 'blur' },
          { min: 2, max: 30, message: '标题长度在 2 到 30 个字符', trigger: 'blur' }
        ],
        cover: [
          { required: true, message: '请上传封面图片', trigger: 'change' }
        ],
        content: []
      },
      // 景区选项
      scenicOptions: [],
      // 编辑器实例
      editorInstance: null,
      mobileEditorInstance: null,
      // 提交状态
      submitting: false,
      // 是否为移动设备
      isMobile: window.innerWidth <= 768,
      // 移动端特有数据
      showScenicPicker: false,
      mobileFileList: [],
      editorContentTimer: null,
      // 默认图片
      defaultImage: DEFAULT_IMAGE_URL
    }
  },
  created() {
    // 获取景区列表
    this.getScenicList();
    // 检测设备类型
    this.checkDevice();
    window.addEventListener('resize', this.checkDevice);
  },
  mounted() {
    // 初始化富文本编辑器
    this.$nextTick(() => {
      if (!this.isMobile) {
        this.initEditor();
      } else {
        // 延迟初始化移动端编辑器，确保DOM已完全渲染
        setTimeout(() => {
          this.initMobileEditor();
        }, 300);
      }
    });
  },
  beforeDestroy() {
    // 销毁编辑器
    this.destroyEditor();
    window.removeEventListener('resize', this.checkDevice);

    // 清除定时器
    if (this.editorContentTimer) {
      clearInterval(this.editorContentTimer);
      this.editorContentTimer = null;
    }
  },
  methods: {
    // 检查设备类型
    checkDevice() {
      const oldValue = this.isMobile;
      this.isMobile = window.innerWidth <= 768;

      // 如果设备类型发生变化，需要重新初始化
      if (oldValue !== this.isMobile) {
        this.$nextTick(() => {
          this.destroyEditor();
          if (!this.isMobile) {
            this.initEditor();
          } else {
            this.initMobileEditor();
          }
        });
      }
    },

    // 获取景区列表
    getScenicList() {
      queryScenicAreas({
        pageNum: 1,
        pageSize: 100,
        status: 1 // 只获取启用的景区
      })
        .then(response => {
          if (response.data) {
            this.scenicOptions = response.data.map(item => ({
              id: item.id,
              name: item.name
            }));
          }
        })
        .catch(error => {
          console.error('获取景区列表失败:', error);
          // 使用备用数据
          this.scenicOptions = [
            { id: 1, name: '芷岸花澜景区' },
            { id: 2, name: '青山湖景区' }
          ];
        });
    },

    // 获取选中景区名称
    getScenicName() {
      if (!this.strategyForm.scenicId) return '';
      const scenic = this.scenicOptions.find(item => item.id === this.strategyForm.scenicId);
      return scenic ? scenic.name : '';
    },

    // 景区选择确认
    onScenicConfirm(value, index) {
      this.strategyForm.scenicId = this.scenicOptions[index].id;
      this.showScenicPicker = false;
    },

    // 初始化PC端富文本编辑器
    initEditor() {
      this.destroyEditor();

      const { editor, destroy } = initEditor('#strategyEditor', {
        height: 400,
        placeholder: '请输入攻略内容...',
        onChange: (html) => {
          this.strategyForm.content = html;
        }
      });

      this.editorInstance = { editor, destroy };
    },

    // 初始化移动端富文本编辑器
    initMobileEditor() {
      // 确保DOM元素已经加载
      const editorContainer = document.getElementById('mobileStrategyEditor');
      if (!editorContainer) {
        console.error('找不到移动端编辑器DOM元素');
        // 尝试再次延迟初始化
        setTimeout(() => {
          this.initMobileEditor();
        }, 300);
        return;
      }

      try {
        const { editor, destroy } = initEditor('#mobileStrategyEditor', {
          height: 300,
          placeholder: '请输入攻略内容...',
          onChange: (html) => {
            this.strategyForm.content = html;
          }
        });

        this.mobileEditorInstance = { editor, destroy };

        // 直接设置onchange事件，不使用eventTarget
        if (this.mobileEditorInstance && this.mobileEditorInstance.editor) {
          // 安全地设置onchange事件
          try {
            this.mobileEditorInstance.editor.config.onchange = (html) => {
              this.strategyForm.content = html;
            };

            // 定期检查编辑器内容
            this.editorContentTimer = setInterval(() => {
              if (this.mobileEditorInstance && this.mobileEditorInstance.editor) {
                const currentContent = this.mobileEditorInstance.editor.txt.html();
                if (currentContent !== this.strategyForm.content) {
                  this.strategyForm.content = currentContent;
                }
              }
            }, 1000); // 每秒检查一次
          } catch (e) {
            console.error('设置编辑器事件监听失败:', e);
          }
        }
      } catch (error) {
        console.error('初始化移动端编辑器失败:', error);
      }
    },

    // 销毁编辑器
    destroyEditor() {
      if (this.editorInstance) {
        this.editorInstance.destroy();
        this.editorInstance = null;
      }

      if (this.mobileEditorInstance) {
        this.mobileEditorInstance.destroy();
        this.mobileEditorInstance = null;
      }
    },

    // 上传封面前的验证
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt10M = file.size / 1024 / 1024 < 10;

      if (!isImage) {
        this.$message.error('上传封面图片只能是图片格式!');
      }
      if (!isLt10M) {
        this.$message.error('上传封面图片大小不能超过 10MB!');
      }

      return isImage && isLt10M;
    },
    
    // 格式化图片URL
    formatImageUrl(url) {
      if (!url) {
        // 如果没有图片URL，返回默认图片
        return this.defaultImage;
      }
      
      // 检查URL是否包含localhost，如果包含则替换为实际的服务器地址
      if (url.includes('localhost')) {
        // 根据环境替换服务器地址
        const baseUrl = process.env.VUE_APP_BASE_API || '';
        // 提取API路径部分，移除localhost部分
        const apiPath = url.substring(url.indexOf('/api'));
        // 组合新的URL
        return baseUrl + apiPath;
      }
      
      return url;
    },
    
    // 处理图片加载错误
    handleImageError(e) {
      e.target.src = this.defaultImage;
    },

    // 移动端上传前验证
    beforeMobileUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt10M = file.size / 1024 / 1024 < 10;

      if (!isImage) {
        this.$toast('只能上传图片文件!');
        return false;
      }
      if (!isLt10M) {
        this.$toast('图片大小不能超过 10MB!');
        return false;
      }
      return true;
    },

    // 移动端上传后处理
    async afterMobileUpload(file) {
      try {
        const response = await uploadImage(file.file);
        console.log('移动端封面上传响应:', response);
        
        if (response && response.code === 200 && response.data) {
          // 直接使用返回的完整URL
          this.strategyForm.cover = response.data;
          console.log('设置封面URL:', this.strategyForm.cover);
          this.$toast.success('封面图片上传成功');
        } else {
          this.$toast.fail(response.msg || '封面图片上传失败');
          this.mobileFileList = [];
        }
      } catch (error) {
        console.error('封面图片上传失败:', error);
        this.$toast.fail(error.message || '封面图片上传失败');
        this.mobileFileList = [];
      }
    },

    // 处理封面上传
    async handleCoverUpload({ file }) {
      try {
        const response = await uploadImage(file);
        console.log('PC端封面上传响应:', response);
        
        if (response && response.code === 200 && response.data) {
          // 直接使用返回的完整URL
          this.strategyForm.cover = response.data;
          console.log('设置封面URL:', this.strategyForm.cover);
          this.$message.success('封面图片上传成功');
        } else {
          this.$message.error(response.msg || '封面图片上传失败');
        }
      } catch (error) {
        console.error('封面图片上传失败:', error);
        this.$message.error(error.message || '封面图片上传失败');
      }
    },

    // 提交表单
    submitForm() {
      if (this.isMobile) {
        // 移动端表单验证
        if (!this.strategyForm.scenicId) {
          this.$toast('请选择景区');
          return;
        }

        if (!this.strategyForm.title || this.strategyForm.title.length < 2) {
          this.$toast('请输入有效的攻略标题');
          return;
        }

        if (!this.strategyForm.cover) {
          this.$toast('请上传封面图片');
          return;
        }

        // 如果编辑器存在，尝试直接从编辑器获取内容
        if (this.mobileEditorInstance && this.mobileEditorInstance.editor) {
          const editorContent = this.mobileEditorInstance.editor.txt.html();
          this.strategyForm.content = editorContent || ''; // 确保内容不为undefined
        }

        // 移除内容检测，允许空内容
      } else {
        // PC端表单验证
        let valid = false;
        this.$refs.strategyForm.validate(isValid => {
          valid = isValid;
        });

        if (!valid) {
          return;
        }

        // 移除PC端内容检测，允许空内容
      }

      // 确保内容不为undefined
      if (this.strategyForm.content === undefined) {
        this.strategyForm.content = '';
      }

      console.log('提交攻略表单数据:', JSON.stringify(this.strategyForm));
      
      this.submitting = true;

      // 提交表单
      saveStrategy(this.strategyForm)
        .then(response => {
          console.log('攻略提交响应:', response);
          if (this.isMobile) {
            this.$toast.success('攻略提交成功，等待审核');
          } else {
            this.$message.success('攻略提交成功，等待审核');
          }

          this.resetForm();
          // 跳转到我的攻略页面
          this.$router.push('/user/scenic-strategy/my-strategy');
        })
        .catch(error => {
          console.error('提交失败:', error);
          if (this.isMobile) {
            this.$toast.fail(error.message || '提交失败，请稍后重试');
          } else {
            this.$message.error(error.message || '提交失败，请稍后重试');
          }
        })
        .finally(() => {
          this.submitting = false;
        });
    },

    // 重置表单
    resetForm() {
      if (this.isMobile) {
        this.resetMobileForm();
      } else {
        this.$refs.strategyForm.resetFields();
        this.strategyForm.content = '';
        if (this.editorInstance && this.editorInstance.editor) {
          this.editorInstance.editor.txt.html('');
        }
      }
    },

    // 重置移动端表单
    resetMobileForm() {
      this.strategyForm.scenicId = '';
      this.strategyForm.title = '';
      this.strategyForm.cover = '';
      this.strategyForm.content = '';
      this.mobileFileList = [];

      // 重置移动端编辑器内容
      if (this.mobileEditorInstance && this.mobileEditorInstance.editor) {
        this.mobileEditorInstance.editor.txt.html('');
      }
    }
  }
}
</script>

<style scoped>
.publish-strategy {
  width: 100%;
}

.content-container {
  min-height: 500px;
  padding: 30px 20px 50px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 标签导航样式 - 与景区概况页面保持一致 */
.tab-navigation {
  display: flex;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 30px;
  position: relative;
  /* 添加相对定位 */
}

.tab-item {
  padding: 10px 20px;
  margin-right: 10px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
  color: #333;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
  position: relative;
  /* 添加相对定位 */
  bottom: -1px;
  /* 确保下划线与导航栏下边框对齐 */
}

.tab-item:hover {
  color: #0f9876;
}

.tab-item.active {
  color: #0f9876;
  border-bottom-color: #0f9876;
}

.publish-content {
  background-color: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.page-title {
  font-size: 24px;
  color: #333;
  margin-bottom: 15px;
  text-align: center;
}

.page-description {
  font-size: 16px;
  color: #666;
  margin-bottom: 30px;
  text-align: center;
}

.strategy-form {
  max-width: 800px;
  margin: 0 auto;
}

.form-select {
  width: 100%;
}

.cover-uploader {
  display: flex;
  justify-content: center;
}

.cover-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.cover-uploader .el-upload:hover {
  border-color: #409EFF;
}

.upload-placeholder {
  width: 300px;
  height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
}

.upload-placeholder i {
  font-size: 28px;
  color: #8c939d;
  margin-bottom: 10px;
}

.upload-text {
  color: #8c939d;
  font-size: 14px;
}

.cover-image {
  width: 300px;
  height: 200px;
  display: block;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 10px;
  text-align: center;
}

.editor-container {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  min-height: 400px;
  margin-bottom: 20px;
}

.form-buttons {
  text-align: center;
  margin-top: 30px;
}

/* 移动端样式 */
.mobile-form {
  padding: 0;
  width: 100%;
  max-width: 100%;
}

.mobile-field {
  margin-bottom: 10px;
}

.content-field {
  padding: 0;
  margin-top: 10px;
  width: 100%;
}

.content-field .van-field__value {
  width: 100%;
}

.content-field .van-cell__value {
  width: 100%;
}

.mobile-content-editor {
  margin-top: 0;
  width: 100%;
  border: 1px solid #ebedf0;
  border-radius: 8px;
  overflow: hidden;
  min-height: 300px;
  padding: 0;
  display: block;
  background-color: #fff;
}

.mobile-content-editor .w-e-text-container {
  height: 300px !important;
}

.mobile-uploader {
  display: flex;
  justify-content: center;
  margin: 10px 0;
}

.van-uploader-slot {
  width: 100px;
  height: 100px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f7f8fa;
  border: 1px dashed #dcdee0;
  border-radius: 4px;
}

.mobile-buttons {
  margin: 20px 15px;
}

.reset-btn {
  margin-top: 12px;
}

/* 确保编辑器工具栏可见 */
.w-e-toolbar {
  flex-wrap: wrap;
  overflow-x: auto;
  padding: 0 5px;
}

.w-e-toolbar .w-e-menu {
  padding: 5px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .tab-navigation {
    overflow-x: auto;
    white-space: nowrap;
    padding-bottom: 0;
    /* 移除底部内边距 */
  }

  .tab-item {
    padding: 10px 15px;
    font-size: 14px;
    bottom: -1px;
    /* 确保下划线与导航栏下边框对齐 */
  }

  .publish-content {
    padding: 15px 0;
    border-radius: 0;
    box-shadow: none;
  }

  .page-title {
    font-size: 20px;
    margin-bottom: 10px;
  }

  .page-description {
    font-size: 14px;
    margin-bottom: 20px;
    padding: 0 15px;
  }

  .cover-image,
  .upload-placeholder {
    width: 100%;
    max-width: 300px;
  }
}
</style>