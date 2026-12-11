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
.map-guide { min-width: 0; padding: clamp(22px,3vw,40px); background: #183e40; color: #f7f3df; }
h1 { margin: 0 0 12px; font: 700 clamp(30px,4vw,48px)/1.2 Georgia,"Songti SC",SimSun,serif; }
p,dd { margin: 0; color: #d3e3da; line-height: 1.8; font-size: 14px; }
figure { margin: 22px 0; overflow: hidden; border: 1px solid #e2e3ce; border-radius: 6px; background: #f5f1df; color: #314f44; }
.guide-paper { position: relative; height: clamp(135px,18vw,195px); overflow: hidden; isolation: isolate;
  background: repeating-linear-gradient(28deg,transparent 0 28px,#fff9 29px 32px),repeating-linear-gradient(118deg,#dfe6cb 0 48px,#fff9 49px 53px,#eee6d1 54px 95px); }
.river,.road,.leg { position: absolute; display: block; transform-origin: left center; }
.river { inset: -60% auto auto 70%; width: 35%; height: 230%; border-left: 25px solid #98c6ce; border-radius: 50%; transform: rotate(22deg); }
.road { width: 115%; height: 7px; left: -5%; background: #fff8db; box-shadow: 0 0 0 1px #d6cda9; }
.road-one { top: 17%; transform: rotate(19deg); }.road-two { top: 89%; transform: rotate(-27deg); }
.leg { border-top: 3px dashed #a05334; }
.first { left: 17%; top: 69%; width: 34%; transform: skewY(-23deg); }
.second { left: 50%; top: 42%; width: 31%; transform: skewY(13deg); }
.pin { position: absolute; transform: translate(-50%,-50%); display: flex; align-items: center; gap: 4px; padding: 3px 7px 3px 3px; border-radius: 14px; background: #fffdf1; color: #24443a; box-shadow: 0 2px 5px #314a392b; font-size: 12px; white-space: nowrap; }
.pin b { display: grid; place-items: center; width: 20px; height: 20px; border-radius: 50%; background: #934b32; color: white; }
.park { left: 17%; top: 69%; }.street { left: 50%; top: 42%; }.lookout { left: 81%; top: 56%; }
figcaption { padding: 9px 12px; font-size: 12px; }
h2 { font-size: 17px; margin: 0 0 12px; }
dl { margin: 0; } dt { margin-top: 10px; font-size: 14px; font-weight: 700; color: #f4d79a; }
</style>
