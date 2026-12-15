# 基于SpringBoot+Vue的野草体育俱乐部管理平台的设计与实现

**项目编号** `A-204`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-204，基于SpringBoot+Vue的野草体育俱乐部管理平台的设计与实现」。具体材料以回复为准。

## 项目简介

基于SpringBoot+MyBatis+Vue3+ElementPlus的野草体育俱乐部管理平台，实现俱乐部活动、场地、器材、会员等综合管理。

为管理员提供用户、设备、角色、注册、轮播图、反馈等后台管理能力，保证基础数据可维护、业务记录可追溯。

后端由 EquipmentBorrowController、EquipmentController 承载，对应前端页面 1 个。

#### 适用角色

- **管理员（admin）**　系统全局管理。
- **员工（employee）**　日常运营操作。
- **用户/会员（user）**　前台使用。

#### 核心功能

查看所有注册用户列表（分页、搜索）。

隐藏菜单管理中的"菜单管理"选项。

- **活动信息**　名称、类型、时间、地点、人数上限、费用、图片、描述、状态。

- **场地信息**　名称、类型、位置、容量、费用、图片、状态、描述。

- **器材信息**　名称、类型、数量、状态、图片、描述。

会员等级管理（普通、银牌、金牌、钻石）。

- **公告信息**　标题、内容、类型、发布时间、状态。

反馈状态管理（待处理/已回复/已关闭）。

头像实时同步到右上角显示。

近7天活动报名趋势图（折线图）。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　用户名 / 密码 / 昵称 / 头像路径 / 手机号 / 邮箱 / 性别: 0-男 1-女 / 状态: 0-禁用 1-启用。

- **展示列**　活动名称 / 活动类型: 篮球/足球/羽毛球/游泳/健身/瑜伽/跑步/其他 / 开始时间 / 结束时间 / 活动地点 / 人数上限 / 当前报名人数 / 费用。

- **展示列**　场地名称 / 场地类型: 篮球场/足球场/羽毛球场/游泳池/健身房/瑜伽室/跑道 / 位置 / 容量 / 费用/小时 / 场地图片 / 状态: 0-维护中 1-可用 / 描述。

- **展示列**　器材名称 / 器材类型: 球类/健身器械/防护装备/训练辅助/其他 / 总数量 / 可用数量 / 器材图片 / 状态: 0-报废 1-正常 / 描述 / 创建时间。

**界面设计原则**

- **布局**　管理端固定侧边栏 + 自适应内容区。小程序单列纵向滚动，底部 tabBar 不超过 5 项。
- **适配**　管理端最小宽度 1280px。小程序适配 iPhone 与主流安卓机型安全区。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

**安全设计**

- **认证机制**　登录成功后签发 Token，后续请求在请求头携带。服务端拦截器统一校验。
- **越权防护**　查询与修改操作均带当前登录用户 ID 作为条件，防止通过改 URL 参数访问他人数据。

**性能优化**

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。
- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 01:21](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/01.jpg)
[![演示视频 01:37](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/02.jpg)

[![演示视频 01:52](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/03.jpg)
[![演示视频 02:10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/04.jpg)

[![演示视频 02:25](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-204/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-204」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
