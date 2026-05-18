<template>
  <div class="tab-pane">
    <h2>景区简介</h2>
    <div class="intro-content">
      <div class="intro-section">
        <p>芷江侗族自治县位于湖南省西部，云贵高原东缘，区域面积2099平方公里，辖9镇9乡，总人口36.62万。芷江历史悠久，文化底蕴深厚。建县于汉高祖五年（公元前202年），至今已有2200多年历史，多次为州府治所，是省级历史文化名城。1945年8月21日中国人民抗日战争胜利受降仪式在此举行，已成功举办五届国际和平文化节和湖南省纪念抗日战争胜利69周年、70周年纪念大会，2021年获准成为继南京之后中国第二座国际和平城市，是全国海峡两岸交流基地、国家级海峡两岸少数民族交流与合作基地、中国华侨国际文化交流基地。</p>
        
        <img src="@/assets/images/jqgl/jqjj/t1.jpeg" alt="芷江风光" class="intro-image">
        
        <p>芷江交通便捷，区位优势独特。芷江机场10条航线通达北京、上海等全国重要大中城市，沪昆高铁直达全国各地，320国道与沪昆、包茂、长芷、芷铜高速交错连结，形成铁路、公路、航空"三位一体"立体交通网络。芷江生态优美，旅游资源丰富。境内有中国人民抗日战争胜利受降旧址、湖南抗日战争纪念馆、飞虎队纪念馆、沈从文旧居陈列馆、红军长征在芷江陈列馆、天后宫、芷江文庙、三道坑自然保护区、芷江孽龙、沅州石雕等一大批历史人文自然景观，年吸引游客超过500万人次。芷江鸭、芷江甜茶、虫白蜡、芷江高山葡萄、柑橘等特产品质优良、广受欢迎。森林覆盖率达70.28%，是国家生态文明建设示范区、中国天然氧吧。</p>
        
        <img src="@/assets/images/jqgl/jqjj/t2.jpeg" alt="和平文化" class="intro-image">
        
        <p>芷江锐意进取，发展态势良好。近年来，芷江坚持以习近平新时代中国特色社会主义思想为指导，深入学习贯彻党的二十大精神，认真落实省委十二届历次全会、市委六届历次全会精神，锚定"三高四新"美好蓝图，深入落实"五新四城"战略，紧紧围绕"三城一中心"（国际和平名城、中国魅力侗城、湖南临空产业新城，怀化城市副中心）建设目标，持续用力抓好"基础发展"（项目、产业、园区、招商、平台）和"提质发展"（城镇化、乡村振兴、绿色发展、社会治理、共同富裕）两篇文章，奋力推动县域经济社会高质量发展。全年共荣获国家级荣誉13项，省级荣誉80余项，市级荣誉100余项，长江十年禁渔、"一件事一次办"、信访工作获省政府真抓实干督查激励，基层治理、水权改革、文旅产业发展、农村交通安全等工作经验获中央、省级各大媒体和内部工作情况交流多次推介。</p>
        
        <img src="@/assets/images/jqgl/jqjj/t3.jpeg" alt="交通便利" class="intro-image">
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ScenicIntro'
}
</script>

<style scoped>
.tab-pane {
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.tab-pane h2 {
  font-size: 24px;
  color: #333;
  margin-bottom: 20px;
  text-align: center;
}

.intro-content {
  line-height: 1.8;
  color: #333;
}

.intro-content p {
  margin-bottom: 20px;
  text-indent: 2em;
}

.intro-section {
  display: flex;
  flex-direction: column;
  margin-bottom: 30px;
  background-color: #f9f9f9;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.intro-image {
  width: 100%;
  height: auto;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin: 15px 0 25px;
}

/* 移动端样式适配 */
@media (max-width: 768px) {
  .tab-pane h2 {
    font-size: 20px;
  }
  
  .intro-section {
    padding: 15px;
  }
  
  .intro-image {
    margin: 10px 0 20px;
  }
}
</style> 