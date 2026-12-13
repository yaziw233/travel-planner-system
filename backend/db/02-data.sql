-- 请先执行 01-schema.sql，再执行本文件。无需另外导入旧的景点样例。
USE trip_planning;

-- 景点联调种子数据，10 个城市，每城 3 条真实景点。
-- 在已创建 pois 表的目标测试数据库执行。城市名采用“北京”“杭州”等简称。
-- 按城市和景点名称跳过已有记录。建议游览时长是课程联调估算，单位为分钟。
-- 北京两处坐标为 WGS84 地标参考点。其余坐标留空，可用于列表筛选和行程关联。
-- 景点名称与地址范围参考以下公开资料。
-- 北京 https://whlyj.beijing.gov.cn/zwgk/tzgg/202006/t20200624_1932269.html
-- 北京 https://en.wikipedia.org/wiki/Forbidden_City
-- 北京 https://www.wikidata.org/wiki/Q133650
-- 杭州 https://travel.hangzhou.com.cn/lyzx/content/2026-11/27/content_9377707.html
-- 杭州 https://www.hzrd.gov.cn/art/2023/10/31/art_1229690462_19026.html
-- 上海 https://rsj.sh.gov.cn/t05_17891/20260611/t0035_1441416.html
-- 南京 https://wlj.nanjing.gov.cn/zwfw/bszlxz/202601/t20260121_5773976.html
-- 南京 https://www.xwzf.gov.cn/xwqrmzf/202507/t20250711_5605821.html
-- 苏州 https://sjfw.mct.gov.cn/site/dataservice/culdetails?curId=10&id=34852
-- 成都 https://www.cdairport.com/en/traffic3.aspx?t=169
-- 成都 https://www.panda.org.cn/yd/about/
-- 成都 https://www.cddfct.cn/
-- 西安 https://www.xa.gov.cn/gk/wtly/ssml/1824366329290301442.html
-- 重庆 https://admin.cq.gov.cn/zjcq/sqgk/cqsq/202412/t20241231_14378519.html
-- 重庆 https://whlyw.cq.gov.cn/zjwl/yzq/jqjd_1/202203/t20220304_10463056.html
-- 桂林 https://sjfw.mct.gov.cn/site/dataservice/culdetails?curId=10&id=35020
-- 桂林 https://www.liriver.org.cn/page/article/zjlj.ljjj
-- 桂林 https://kjdf.cn/d/guilin/intro/
-- 三亚 https://www.visitsanya.com/zh/%E5%8D%B0%E8%B1%A1%E4%B8%89%E4%BA%9A?language=chinese_traditional
-- 三亚 https://ty.sanya.gov.cn/tyqsite/jrty/202604/dbba77c214ad4980bfdb0f42ae40cb12.shtml

SET NAMES utf8mb4;

INSERT INTO pois (name, city, category, address, latitude, longitude, intro, suggested_duration, status)
SELECT seed.name, seed.city, seed.category, seed.address, seed.latitude, seed.longitude,
       seed.intro, seed.suggested_duration, 'ACTIVE'
FROM (
    SELECT '北京故宫' AS name, '北京' AS city, '历史文化' AS category,
           '北京市东城区景山前街4号' AS address, 39.91583 AS latitude, 116.39083 AS longitude,
           '明清皇宫建筑群，现为故宫博物院。' AS intro, 180 AS suggested_duration
    UNION ALL SELECT '北海公园', '北京', '公园', '北京市西城区文津街1号',
           39.924444, 116.383056, '位于北京老城的皇家园林，园内有琼华岛。', 90
    UNION ALL SELECT '天坛公园', '北京', '历史文化', '北京市东城区天坛公园',
           NULL, NULL, '明清时期的祭祀建筑群，祈年殿为主要建筑之一。', 120
    UNION ALL SELECT '杭州西湖', '杭州', '自然风光', '杭州市西湖风景名胜区',
           NULL, NULL, '湖面、堤岸与周边山地构成的风景区。', 180
    UNION ALL SELECT '灵隐寺', '杭州', '历史文化', '杭州市灵隐飞来峰景区',
           NULL, NULL, '西湖西侧的佛教寺院，与飞来峰相邻。', 90
    UNION ALL SELECT '西溪国家湿地公园', '杭州', '自然风光', '杭州市西溪国家湿地公园',
           NULL, NULL, '以河港、池塘与湿地景观为特色。', 150
    UNION ALL SELECT '外滩', '上海', '城市地标', '上海市黄浦区中山东一路沿江',
           NULL, NULL, '黄浦江畔的观景步道，沿线有多座历史建筑。', 60
    UNION ALL SELECT '东方明珠广播电视塔', '上海', '城市地标', '上海市浦东新区陆家嘴',
           NULL, NULL, '陆家嘴的高塔，可用于认识浦东城市天际线。', 90
    UNION ALL SELECT '豫园', '上海', '历史文化', '上海市黄浦区豫园',
           NULL, NULL, '老城厢内的传统园林，园内有亭台和假山。', 90
    UNION ALL SELECT '中山陵', '南京', '历史文化', '南京市玄武区钟山风景名胜区',
           NULL, NULL, '位于紫金山南麓的纪念建筑群。', 120
    UNION ALL SELECT '夫子庙', '南京', '历史文化', '南京市秦淮区贡院西街一带',
           NULL, NULL, '秦淮河沿岸的历史文化街区，有文庙及周边传统建筑。', 90
    UNION ALL SELECT '南京博物院', '南京', '博物馆', '南京市玄武区中山东路321号',
           NULL, NULL, '馆内展出历史文物、艺术品和专题展览。', 150
    UNION ALL SELECT '拙政园', '苏州', '历史文化', '苏州市姑苏区拙政园',
           NULL, NULL, '苏州古典园林，以池水和环水建筑布局见长。', 90
    UNION ALL SELECT '留园', '苏州', '历史文化', '苏州市姑苏区留园',
           NULL, NULL, '由厅堂、山石、庭院与水景组成的古典园林。', 90
    UNION ALL SELECT '虎丘', '苏州', '历史文化', '苏州市姑苏区虎丘山',
           NULL, NULL, '拥有云岩寺塔、剑池等历史景观。', 120
    UNION ALL SELECT '成都大熊猫繁育研究基地', '成都', '公园', '成都市成华区熊猫大道1375号',
           NULL, NULL, '开展大熊猫保护、繁育和科普的参观园区。', 180
    UNION ALL SELECT '武侯祠', '成都', '历史文化', '成都市武侯区武侯祠',
           NULL, NULL, '与三国历史相关的纪念建筑及博物馆。', 90
    UNION ALL SELECT '杜甫草堂', '成都', '博物馆', '成都市青羊区青华路37号',
           NULL, NULL, '以杜甫在成都的生活和诗歌为主题的纪念园区。', 120
    UNION ALL SELECT '秦始皇帝陵博物院（兵马俑）', '西安', '博物馆', '西安市临潼区秦始皇帝陵博物院',
           NULL, NULL, '以秦兵马俑及秦代考古遗存为主要展示内容。', 180
    UNION ALL SELECT '大雁塔', '西安', '历史文化', '西安市雁塔区大慈恩寺内',
           NULL, NULL, '大慈恩寺内的古塔，与唐代佛教文化相关。', 90
    UNION ALL SELECT '西安城墙', '西安', '历史文化', '西安市碑林区西安城墙',
           NULL, NULL, '围绕西安老城区的历史城防建筑。', 120
    UNION ALL SELECT '洪崖洞', '重庆', '城市地标', '重庆市渝中区嘉陵江滨江路88号',
           NULL, NULL, '嘉陵江边的观景与商业街区，以吊脚楼式建筑为特色。', 90
    UNION ALL SELECT '解放碑', '重庆', '城市地标', '重庆市渝中区解放碑步行街',
           NULL, NULL, '重庆市中心的纪念地标及步行街区。', 60
    UNION ALL SELECT '磁器口古镇', '重庆', '休闲街区', '重庆市沙坪坝区磁器口古镇',
           NULL, NULL, '保留巴渝街巷风貌的传统商业街区。', 120
    UNION ALL SELECT '漓江', '桂林', '自然风光', '桂林漓江景区（桂林至阳朔段）',
           NULL, NULL, '两岸有典型的喀斯特峰林，可视行程安排不同游览区段。', 240
    UNION ALL SELECT '象鼻山', '桂林', '自然风光', '桂林市象山区象山景区',
           NULL, NULL, '位于漓江与桃花江交汇处，山体外形近似大象。', 60
    UNION ALL SELECT '阳朔西街', '桂林', '休闲街区', '桂林市阳朔县西街',
           NULL, NULL, '位于阳朔县城的步行街，沿街有餐饮和商铺。', 90
    UNION ALL SELECT '天涯海角', '三亚', '自然风光', '三亚市天涯区天涯海角游览区',
           NULL, NULL, '海湾沿岸有沙滩、岩石和石刻景观。', 120
    UNION ALL SELECT '亚龙湾', '三亚', '自然风光', '三亚市吉阳区亚龙湾',
           NULL, NULL, '以沙滩和海湾风光为特色的滨海区域。', 150
    UNION ALL SELECT '蜈支洲岛', '三亚', '自然风光', '三亚市海棠区蜈支洲岛',
           NULL, NULL, '位于海棠湾外的海岛景区。', 240
) AS seed
WHERE NOT EXISTS (
    SELECT 1
    FROM pois AS current_poi
    WHERE current_poi.city = seed.city AND current_poi.name = seed.name
);

-- 空库首次导入应有 10 个城市、30 个景点。
SELECT COUNT(DISTINCT city) AS city_count, COUNT(*) AS poi_count FROM pois;
