# 同城搭子小程序源码 · 附近活动与兴趣约伴

想找附近一起跑步、打球、看展的人，可以从集合点出发，先看距离，再看时间和剩余名额。社群主理人能发起限额活动，成员能报名或退出。适合城市兴趣社群、运动搭子和周末活动小程序。

**开源项目操作流程**　选择出发点 → 设定距离范围 → 发起约伴 → 报名占位 → 满员提示 → 取消释放名额

uni-app · Vue 3 · 微信小程序 · H5 · Java 17 · Spring Boot · H2

[本地运行](#快速开始) · [技术实现](docs/design.md) · [GitHub](https://github.com/XJingWei/uniapp-city-meetup) · [Gitee](https://gitee.com/hjw_Blog/uniapp-city-meetup) · [English](README.en.md)

## 友猫产品演示与体验

[直接打开 H5](https://m.youmao.pro/) · [下载友猫 App](https://app.youmao.pro/) · [友猫 Web 入口](https://www.youmao.pro/) · [产品官网](https://www.chongyou.info/) · [功能文档](https://www.yuque.com/ecvnlg/bi6m7t)

<table>
  <thead>
    <tr>
      <th>App 体验（Android / iOS）</th>
      <th>手机 H5 体验</th>
      <th>微信小程序体验</th>
      <th>微信联系</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><a href="https://app.youmao.pro/"><img src="./docs/product/app-qr.png" alt="友猫 App 下载与体验二维码" width="126"></a></td>
      <td align="center"><a href="https://m.youmao.pro/"><img src="./docs/product/h5-qr.png" alt="友猫 H5 体验二维码" width="126"></a></td>
      <td align="center"><img src="./docs/product/mini-qr.jpg" alt="友猫微信小程序体验码" width="126"></td>
      <td align="center"><img src="./docs/product/wechat.png" alt="友猫微信联系二维码" width="144"></td>
    </tr>
  </tbody>
</table>

**体验建议**　打开 H5 后按页面提示登录。先从友猫首页查看社区动态，再进入话题或圈子，体验如何找到同好、在评论区讨论和通过消息继续沟通。附近活动计算与限额报名可按下方步骤在本地验证。

友猫完整社区采用 uni-app 前端和 Java Spring Boot 微服务架构，涵盖图文与短视频动态、话题圈子、问答、互动消息和 IM 即时通讯。二维码和下方产品图展示友猫产品。本仓库提供可独立运行的同城搭子示例，包含一个前端和一个 Java 服务。

![友猫真实产品首页，展示发现入口、社区内容流、常用功能和底部导航](./docs/product/youmao-preview.webp)

## 如何体验同城搭子

1. 选择「江畔公园」，先看 1 km，再切换到 10 km。列表会出现更多集合点，按直线距离从近到远排列。
2. 找到「一起打羽毛球」，点击「报名」。这场示例活动只开放 1 个名额，切换身份后会显示「已满员」。
3. 切回报名者并取消报名，另一个身份就可以报名。演示活动以首次启动后约 24 小时为开始时间。
4. 选一个集合点，点击「发起约伴」，填入活动名、几小时后开始和招募人数。示例活动已过期时，可新建一场单人活动重试。

## 快速开始

准备 JDK 17、Maven、Node.js 22 或更高版本。克隆仓库后在根目录启动后端。

```bash
git clone https://github.com/XJingWei/uniapp-city-meetup.git
cd uniapp-city-meetup
mvn spring-boot:run
```

在同一个项目根目录另开终端启动前端。

```bash
npm ci
npm run dev:h5
```

打开 [本地 H5](http://127.0.0.1:4182/)。服务端监听 `127.0.0.1:8092`，首次启动创建样例，数据保存在 `data/`。切换身份可以模拟多人使用。示例通过昵称区分用户，仅供本机开发。接入真实社区前需实现登录、服务端权限校验、内容审核与访问限制。

### 微信小程序与 H5 构建

```bash
mvn verify
npm run build:h5
npm run build:mp-weixin
```

H5 构建产物在 `dist/build/h5`。用微信开发者工具导入 `dist/build/mp-weixin` 并配置自己的 AppID。真机联调需在构建前将 `VITE_API` 指向自己的 HTTPS 服务地址（含 `/api`），并在小程序后台配置合法域名。部署 H5 时也要为实际域名调整服务端跨域配置。

## 接口与实现

| 路由 | 行为 |
| --- | --- |
| GET /api/outings | 传入 lat、lng、radius（公里）和 nickname，按直线距离返回活动 |
| POST /api/outings | 提交 title、place、lat、lng、capacity 和 hours，按服务端时间推算开始时刻 |
| PUT /api/outings/{id}/guests | 提交 nickname 报名，重复请求保留一个名额 |
| DELETE /api/outings/{id}/guests | 传入 nickname 取消本人的报名 |

**[附近活动怎么排序，最后一个名额怎么分？](docs/design.md)**

- [uni-app 页面](src/pages/home/index.vue) · [请求与刷新](src/api.js)
- [Java 接口实现](src/main/java/org/community/meetup/CommunityController.java) · [建表与样例](src/main/resources/schema.sql)
- [接口测试](src/test/java/org/community/meetup/CommunityTest.java)

## 相关开源项目

- 图文笔记社区源码 · 双列瀑布流与收藏夹　[GitHub](https://github.com/XJingWei/uniapp-social-notes) · [Gitee](https://gitee.com/hjw_Blog/uniapp-social-notes)
- 校园二手交易平台源码 · 闲置发布与校内面交　[GitHub](https://github.com/XJingWei/campus-secondhand-market) · [Gitee](https://gitee.com/hjw_Blog/campus-secondhand-market)
- 社区论坛、话题动态与评论　[GitHub](https://github.com/XJingWei/uniapp-community-starter) · [Gitee](https://gitee.com/hjw_Blog/uniapp-community-starter)
- 社区运营后台与举报审核　[GitHub](https://github.com/XJingWei/springboot-community-admin) · [Gitee](https://gitee.com/hjw_Blog/springboot-community-admin)

## 许可

示例代码使用 [MIT 许可](LICENSE)。友猫名称、产品图片与二维码保留相关权利。

## 友猫 V2 完整产品界面

两张长图直接展示首页、动态广场、圈子、个人中心、即时通讯与运营模块。

![友猫社区 V2 产品界面长图一，包括首页、动态广场、话题与圈子](./docs/product/youmao-v2-1.webp)

![友猫社区 V2 产品界面长图二，包括个人中心、消息、即时通讯和运营模块](./docs/product/youmao-v2-2.webp)
