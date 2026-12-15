<template>
  <header class="map-guide">
    <h1>行程地图</h1>
    <p>选一段旅行，把每天的安排摊开在地图上。从第一站到最后一站，看看哪些地点相邻，哪些活动之间需要留出路上的时间。</p>
    <figure aria-label="游览顺序示意图，从公园出发，经过街区，到达观景台">
      <div class="guide-paper" aria-hidden="true">
        <i class="river"></i><i class="road road-one"></i><i class="road road-two"></i>
        <i class="leg first"></i><i class="leg second"></i>
        <span class="pin park"><b>1</b>公园</span><span class="pin street"><b>2</b>街区</span><span class="pin lookout"><b>3</b>观景台</span>
      </div>
      <figcaption>读图示例 · 虚线按游览顺序连接停靠点</figcaption>
    </figure>
    <h2>如何看一天的路线</h2>
    <dl>
      <dt>切换日期</dt><dd>选中旅行后，点击日期即可查看当天的地图和活动清单。</dd>
      <dt>定位与总览</dt><dd>点击停靠点可以定位，点「查看全程」回到整条路线。没有坐标的活动仍会列在清单里。</dd>
    </dl>
  </header>
</template>
<style scoped>


.map-guide {
  min-width: 0;
  padding: clamp(24px, 3vw, 40px);
  color: #293f5e;
  background: #ffffff;
  border: 1px solid #e7edf5;
  border-radius: 18px;
  box-shadow: 0 5px 18px rgba(41, 63, 94, .05);
  font-family: var(--font-main, "Microsoft YaHei", sans-serif);
}

.map-guide h1 {
  margin: 0 0 12px;
  color: #293f5e;
  font-size: clamp(30px, 4vw, 40px);
  font-weight: 700;
  line-height: 1.4;
}

.map-guide p,
.map-guide dd {
  margin: 0;
  color: #657d9a;
  line-height: 1.9;
  font-size: 14px;
}

.map-guide figure {
  margin: 24px 0;
  overflow: hidden;
  border: 1px solid #e7edf5;
  border-radius: 14px;
  background: #ffffff;
  color: #293f5e;
}

.guide-paper {
  position: relative;
  height: clamp(155px, 19vw, 210px);
  overflow: hidden;
  isolation: isolate;
  background:
    repeating-linear-gradient(
      28deg,
      transparent 0 28px,
      #ffffffaa 29px 32px
    ),
    repeating-linear-gradient(
      118deg,
      #e8f0e9 0 48px,
      #ffffff 49px 53px,
      #edf3ed 54px 95px
    );
}

.river,
.road,
.leg {
  position: absolute;
  display: block;
  transform-origin: left center;
}

.river {
  inset: -60% auto auto 70%;
  width: 35%;
  height: 230%;
  border-left: 25px solid #b8d8f7;
  border-radius: 50%;
  transform: rotate(22deg);
}

.road {
  width: 115%;
  height: 7px;
  left: -5%;
  background: #ffffff;
  box-shadow: 0 0 0 1px #dce4eb;
}

.road-one {
  top: 17%;
  transform: rotate(19deg);
}

.road-two {
  top: 89%;
  transform: rotate(-27deg);
}

/* 蓝色路线 */
.leg {
  border-top: 3px dashed #438cf5;
}

.first {
  left: 17%;
  top: 69%;
  width: 34%;
  transform: skewY(-23deg);
}

.second {
  left: 50%;
  top: 42%;
  width: 31%;
  transform: skewY(13deg);
}

/* 地点信息卡 */
.pin {
  position: absolute;
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 4px 9px 4px 4px;
  color: #405673;
  background: #ffffff;
  border: 1px solid #e7edf5;
  border-radius: 20px;
  box-shadow: 0 3px 9px rgba(41, 63, 94, .1);
  font-size: 12px;
  white-space: nowrap;
  transform: translate(-50%, -50%);
}

/* 绿色地点标记 */
.pin b {
  display: grid;
  width: 22px;
  height: 22px;
  place-items: center;
  color: #ffffff;
  background: #287966;
  border-radius: 50%;
}

.park {
  left: 17%;
  top: 69%;
}

.street {
  left: 50%;
  top: 42%;
}

.lookout {
  left: 81%;
  top: 56%;
}

.map-guide figcaption {
  padding: 12px 15px;
  color: #8295af;
  background: #ffffff;
  border-top: 1px solid #e7edf5;
  font-size: 12px;
}

.map-guide h2 {
  margin: 25px 0 14px;
  color: #293f5e;
  font-size: 19px;
  font-weight: 700;
}

.map-guide dl {
  margin: 0;
}

.map-guide dt {
  margin-top: 17px;
  color: #287966;
  font-size: 14px;
  font-weight: 700;
}

.map-guide dd {
  margin-top: 6px;
  padding: 12px 15px;
  background: #eaf4ef;
  border: 1px solid #d8e9df;
  border-radius: 10px;
}

@media (max-width: 600px) {
  .map-guide {
    padding: 20px;
  }

  .guide-paper {
    height: 155px;
  }
}

</style>