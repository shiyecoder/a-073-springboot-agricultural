# 基于SpringBoot+Vue的农产品管理系统的设计与实现

**项目编号** `A-073`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-073，基于SpringBoot+Vue的农产品管理系统的设计与实现」。具体材料以回复为准。

## 项目简介

本系统是一个基于SpringBoot + MyBatis（后端）和 Vue3 + Element Plus（前端）的农产品管理系统，采用前后端分离架构，MySQL作为数据库。系统围绕农产品的"进—存—销"流程，实现农产品信息的集中管理、快速查询、数据可视化与业务流程优化。

为管理员提供仪表盘、角色、订单、菜单、文件、分类等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **管理员(admin)**　拥有系统所有权限，可管理用户、角色、菜单等。
- **操作员(operator)**　拥有农产品管理、库存管理、销售管理等业务权限。
- **角色列表展示（分页）**　编号、角色名称、角色标识、描述、创建时间。
- 为角色分配菜单权限（树形结构选择菜单）。

#### 核心功能

**登录功能**

用户输入用户名和密码进行登录。登录页面需精心设计，符合农产品主题，配有主题背景图。

**注册功能**

- **用户注册需填写**　用户名、密码、确认密码、昵称、手机号。
- 注册页面与登录页面风格统一。

**用户管理**

- **用户列表展示（分页）**　编号、用户名、昵称、头像、手机号、角色、状态、创建时间。
- **搜索条件**　用户名、手机号、角色（下拉框）、状态（下拉框）。
- **新增用户**　填写用户名、密码、昵称、手机号、角色、状态。

**菜单管理**

- **菜单树形列表展示**　菜单名称、图标、路由路径、组件路径、排序、类型、状态。
- **注意**　菜单管理和分配菜单中需隐藏"菜单管理"选项。

- **分类列表展示（分页）**　编号、分类名称、分类图片、描述、排序、创建时间。

**农产品信息管理**

- **农产品列表展示（分页）**　编号、产品名称、产品图片、分类、产地、单价、单位、状态、创建时间。
- **搜索条件**　产品名称、分类（下拉框）、产地、状态（下拉框）。
- 新增农产品（含图片上传组件）。

**库存管理**

- **库存列表展示（分页）**　编号、农产品名称、农产品图片、分类、当前库存量、单位、预警阈值、最后更新时间。
- **搜索条件**　农产品名称、分类（下拉框）。
- 编辑库存信息（库存量、预警阈值）。
- 库存预警标识（低于阈值标红）。

**出入库记录**

- **记录列表展示（分页）**　编号、农产品名称、操作类型（入库/出库）、数量、操作人、备注、操作时间。
- **搜索条件**　农产品名称、操作类型（下拉框）、操作时间范围。

**销售订单管理**

- **订单列表展示（分页）**　编号、订单号、客户名称、总金额、订单状态、创建时间。
- **搜索条件**　订单号、客户名称、订单状态（下拉框）、创建时间范围。

- **订单商品明细列表**　农产品名称、单价、数量、小计。

**数据统计模块（首页Dashboard）**

- **农产品分类占比饼图**　各分类下农产品数量占比。
- **库存预警柱状图**　展示库存量低于预警阈值的产品。
- **近7天销售趋势折线图**　展示近7天的销售额变化。
- **销售额TOP5农产品柱状图**　销售额前5的农产品。
- **近6个月销售趋势图**　月度销售额趋势。
- **出入库统计图**　近7天入库和出库数量对比。
- **关键指标卡片**　农产品总数、订单总数、总销售额、库存预警数。

**个人信息模块**

修改个人基本信息（昵称、手机号）。上传头像（使用图片上传组件，上传后右上角同步显示）。

#### 系统设计

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:13](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/01.jpg)
[![订单状态流转图](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-073/10.jpg)

图片来自项目原始截图、演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-073」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
