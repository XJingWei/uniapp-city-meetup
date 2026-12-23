# City meetups and nearby activities

Explore local meetups by distance from a preset location, create outings, join a limited-capacity activity and cancel a reservation. No device location is requested.

[Youmao H5](https://m.youmao.pro/) · [App download](https://app.youmao.pro/) · [Official website](https://www.chongyou.info/) · [中文介绍与体验二维码](README.md#友猫产品演示与体验)

The links and QR codes open the full Youmao community product. This repository is a standalone sample with a uni-app / Vue 3 client and a Java Spring Boot service. For local development only. Switchable demo names do not provide authentication.

## Run locally

With JDK 17 and Maven, run `mvn spring-boot:run`. In a second terminal in the same directory, use Node.js 22+ to run `npm ci` and `npm run dev:h5`. Open http://127.0.0.1:4182/. The API runs on port 8092 and stores data in H2 under `data/`.

Run `mvn verify`, `npm run build:h5` and `npm run build:mp-weixin` to verify the service and build both client targets.

[HTTP examples](docs/design.md) · [MIT license for sample code](LICENSE). Product artwork and QR codes are excluded.
