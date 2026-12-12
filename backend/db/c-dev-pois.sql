-- 供成员 C 本地联调用。执行前请先导入同目录的建表脚本。
INSERT INTO pois (name, city, category, address, latitude, longitude, intro, suggested_duration)
VALUES
    ('北京故宫', '北京', '历史文化', '北京市东城区景山前街 4 号', 39.916345, 116.397155, '明清皇宫遗址。', 180),
    ('北海公园', '北京', '公园', '北京市西城区文津街 1 号', 39.924101, 116.389080, '北京的古典园林。', 90),
    ('示例休息点', '北京', '休息点', '示例地址', NULL, NULL, NULL, NULL);
