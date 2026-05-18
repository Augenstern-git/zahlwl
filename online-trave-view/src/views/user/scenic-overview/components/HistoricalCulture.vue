<template>
  <div class="tab-pane">
    <h2>历史人文</h2>
    <div class="history-content">
      <div class="history-section">
        <p>芷江侗族自治县，地处湘黔交界的舞水河畔，因屈原《九歌・湘夫人》中 "沅有芷兮澧有兰" 的诗意得名，自汉高祖五年（公元前 202 年）建县以来，已有 2200 余年历史，素以 "滇黔孔道、全楚咽喉" 闻名。这片土地不仅孕育了璀璨的侗族文化，更因见证了中国抗日战争的伟大胜利，成为享誉世界的和平之城。</p>
        
        <h3>一、千年文脉：诗意地名与民族交融</h3>
        <p>芷江之名，源自战国时期屈原流放沅水流域时的吟诵。诗中 "芷" 为香草，象征高洁品格，既暗合当地遍植白芷的自然风貌，更赋予这片土地深厚的文化底蕴。明清时期，作为川黔滇交通要冲，芷江汇聚了侗族、汉族、苗族等多民族文化，形成了以侗族大歌、风雨桥建筑、酸食文化为代表的独特民俗体系。至今，县城内的天后宫、文庙等古建筑群，仍留存着闽商文化与侗族木构技艺交融的印记。</p>
        
        <img src="@/assets/images/jqgl/lsrw/t1.jpeg" alt="千年文脉" class="history-image">
        
        <h3>二、抗战史诗：受降名城的历史荣光</h3>
        <p>1945 年 8 月 21 日，中国战区日军洽降仪式在芷江七里桥举行，这是近代中国首次以战胜国身份接受外敌投降，标志着十四年抗战的伟大胜利。如今矗立在受降旧址的 "血" 字形纪念坊，以明山贡石砌成，镌刻着 "和平未到绝望，绝不放弃和平" 的铭文，成为中华民族不屈精神的象征。芷江机场作为当时远东第二大军用机场，曾是飞虎队抗击日寇的重要基地，现存的飞虎队纪念馆陈列着 1387 件珍贵文物，生动再现了中美军民并肩作战的历史场景。</p>
        
        <img src="@/assets/images/jqgl/lsrw/t2.jpg" alt="抗战史诗" class="history-image">
        
        <h3>三、和平之光：从历史战场到国际舞台</h3>
        <p>芷江以 "受降之城" 为起点，积极践行和平理念。2003 年起，每两年举办一届的 "中国芷江国际和平文化节"，吸引全球和平组织、二战老兵共话人类命运共同体。2021 年，芷江成为继南京之后中国第二座国际和平城市，其 "和平文化" 品牌通过大型水陆光影秀、海峡两岸少数民族交流活动等形式，向世界传递 "铭记历史、珍爱和平" 的心声。受降纪念馆年均接待游客超 500 万人次，成为国家级爱国主义教育基地和海峡两岸交流基地。</p>
        
        <img src="@/assets/images/jqgl/lsrw/t3.jpg" alt="和平之光" class="history-image">
        
        <h3>四、古今辉映：山水之城的文化新篇</h3>
        <p>如今的芷江，既保留着明清古街、侗族风雨桥等历史遗迹，又在和平湖光影秀中以现代科技演绎 "沅芷澧兰" 的千年文脉。这里不仅是 "中国侗文化之都"，更依托芷江鸭美食文化节、三道坑生态旅游等品牌，将历史资源转化为文化生产力。从屈原笔下的香草之地，到世界瞩目的和平之城，芷江正以开放包容的姿态，续写着山水人文与时代精神交融的新篇章。</p>
        
        <img src="@/assets/images/jqgl/lsrw/t4.jpeg" alt="古今辉映" class="history-image">
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'HistoricalCulture'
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

.tab-pane h3 {
  font-size: 20px;
  color: #222;
  margin: 25px 0 15px;
  border-left: 4px solid #4CAF50;
  padding-left: 10px;
}

.history-content {
  line-height: 1.8;
  color: #333;
}

.history-content p {
  margin-bottom: 15px;
  text-indent: 2em;
}

.history-section {
  display: flex;
  flex-direction: column;
  margin-bottom: 30px;
  background-color: #f9f9f9;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.history-image {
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
  
  .tab-pane h3 {
    font-size: 18px;
    margin: 20px 0 12px;
  }
  
  .history-section {
    padding: 15px;
  }
  
  .history-image {
    margin: 10px 0 20px;
  }
}
</style> 