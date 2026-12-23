# 附近活动怎么排序，最后一个名额怎么分？

假设集合点是江畔公园，用户只想找步行范围内的活动。前端传递预设坐标和半径，后端用 Haversine 公式计算两点之间的球面距离，再筛选、排序。页面展示的公里数是直线距离。隔江的两处地点即使相距很近，实际步行也可能很远。

| 情况 | 返回结果 |
| --- | --- |
| 经纬度超出范围或半径不在 (0, 500] 公里 | 400 |
| 同一人重试报名 | 200，人数不变 |
| 两人同时申请最后一个名额 | 一人成功，另一人收到 409 |
| 已到开始时间，新用户报名 | 409 |
| 活动记录不存在 | 404 |

服务在事务中按活动 ID 加行锁，先判断该成员是否已经报名，再检查开始时间和容量。报名表用活动 ID 和成员名作为联合主键。测试同时启动两个请求，验证只有一个人抢到最后的名额，再验证取消后可重新报名。

页面预设三个示例地点，不读取设备位置。当前遍历全部活动计算距离，适合小数据演示。扩大到多个城市时，可以先用城市、时间窗和经纬度边界框缩小候选集，再计算精确距离。公开部署还需要确定集合点的可见范围和退出规则。

## 在本机验证

按[运行说明](../README.md#快速开始)启动 Java 服务后，使用初始示例数据执行以下请求。

```bash
curl 'http://127.0.0.1:8092/api/outings?lat=23.114&lng=113.321&radius=10&nickname=demo'
curl -X PUT 'http://127.0.0.1:8092/api/outings/-3/guests' -H 'Content-Type: application/json' -d '{"nickname":"demo"}'
curl -X DELETE 'http://127.0.0.1:8092/api/outings/-3/guests?nickname=demo'
```

[查看实现](../src/main/java/org/community/meetup/CommunityController.java) · [查看测试](../src/test/java/org/community/meetup/CommunityTest.java) · [返回项目首页](../README.md)
