-- ============================================================
-- 农产品管理系统数据库初始化脚本
-- 数据库: farm_product
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `farm_product` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `farm_product`;

-- ============================================================
-- 1. 用户表
-- ============================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像路径',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `status` tinyint DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
  `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 角色表
-- ============================================================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_key` varchar(50) NOT NULL COMMENT '角色标识',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================
-- 3. 菜单表
-- ============================================================
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint DEFAULT 0 COMMENT '父菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `icon` varchar(100) DEFAULT NULL COMMENT '菜单图标',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `menu_type` tinyint DEFAULT 1 COMMENT '菜单类型(0:目录 1:菜单 2:按钮)',
  `status` tinyint DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
  `visible` tinyint DEFAULT 1 COMMENT '是否可见(1:是 0:否)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ============================================================
-- 4. 角色-菜单关联表
-- ============================================================
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================================
-- 5. 农产品分类表
-- ============================================================
DROP TABLE IF EXISTS `product_category`;
CREATE TABLE `product_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `image` varchar(255) DEFAULT NULL COMMENT '分类图片',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农产品分类表';

-- ============================================================
-- 6. 农产品表
-- ============================================================
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '产品ID',
  `name` varchar(100) NOT NULL COMMENT '产品名称',
  `image` varchar(255) DEFAULT NULL COMMENT '产品图片',
  `category_id` bigint DEFAULT NULL COMMENT '分类ID',
  `origin` varchar(100) DEFAULT NULL COMMENT '产地',
  `price` decimal(10,2) DEFAULT 0.00 COMMENT '单价',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位(斤/公斤/个/箱)',
  `description` text COMMENT '产品描述',
  `status` tinyint DEFAULT 1 COMMENT '状态(1:上架 0:下架)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农产品表';

-- ============================================================
-- 7. 库存表
-- ============================================================
DROP TABLE IF EXISTS `stock`;
CREATE TABLE `stock` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '库存ID',
  `product_id` bigint NOT NULL COMMENT '农产品ID',
  `quantity` int DEFAULT 0 COMMENT '当前库存量',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `warning_threshold` int DEFAULT 10 COMMENT '预警阈值',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- ============================================================
-- 8. 出入库记录表
-- ============================================================
DROP TABLE IF EXISTS `stock_record`;
CREATE TABLE `stock_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `product_id` bigint NOT NULL COMMENT '农产品ID',
  `type` tinyint NOT NULL COMMENT '操作类型(1:入库 2:出库)',
  `quantity` int NOT NULL COMMENT '数量',
  `operator` varchar(50) DEFAULT NULL COMMENT '操作人',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出入库记录表';

-- ============================================================
-- 9. 销售订单表
-- ============================================================
DROP TABLE IF EXISTS `sale_order`;
CREATE TABLE `sale_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `customer_name` varchar(100) DEFAULT NULL COMMENT '客户名称',
  `total_amount` decimal(12,2) DEFAULT 0.00 COMMENT '总金额',
  `status` tinyint DEFAULT 0 COMMENT '订单状态(0:待处理 1:已确认 2:已完成 3:已取消)',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- ============================================================
-- 10. 订单详情表
-- ============================================================
DROP TABLE IF EXISTS `sale_order_item`;
CREATE TABLE `sale_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '详情ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `product_id` bigint NOT NULL COMMENT '农产品ID',
  `product_name` varchar(100) DEFAULT NULL COMMENT '产品名称',
  `price` decimal(10,2) DEFAULT 0.00 COMMENT '单价',
  `quantity` int DEFAULT 0 COMMENT '数量',
  `subtotal` decimal(10,2) DEFAULT 0.00 COMMENT '小计',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';


-- ============================================================
-- 初始数据
-- ============================================================

-- 角色数据
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `description`, `create_time`) VALUES
(1, '管理员', 'admin', '系统管理员，拥有所有权限', '2025-11-20 09:00:00'),
(2, '操作员', 'operator', '业务操作员，拥有业务管理权限', '2025-11-20 09:00:00');

-- 菜单数据
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `path`, `component`, `icon`, `sort_order`, `menu_type`, `status`, `visible`, `create_time`) VALUES
-- 首页
(1, 0, '首页', '/dashboard', 'dashboard/index', 'Odometer', 1, 1, 1, 1, '2025-11-20 09:00:00'),
-- 系统管理目录
(2, 0, '系统管理', '/system', NULL, 'Setting', 2, 0, 1, 1, '2025-11-20 09:00:00'),
(3, 2, '用户管理', '/system/user', 'system/user/index', 'User', 1, 1, 1, 1, '2025-11-20 09:00:00'),
(4, 2, '角色管理', '/system/role', 'system/role/index', 'UserFilled', 2, 1, 1, 1, '2025-11-20 09:00:00'),
(5, 2, '菜单管理', '/system/menu', 'system/menu/index', 'Menu', 3, 1, 1, 1, '2025-11-20 09:00:00'),
-- 农产品管理目录
(6, 0, '农产品管理', '/product', NULL, 'GoodsFilled', 3, 0, 1, 1, '2025-11-20 09:00:00'),
(7, 6, '分类管理', '/product/category', 'product/category/index', 'Files', 1, 1, 1, 1, '2025-11-20 09:00:00'),
(8, 6, '产品管理', '/product/list', 'product/list/index', 'Goods', 2, 1, 1, 1, '2025-11-20 09:00:00'),
-- 库存管理目录
(9, 0, '库存管理', '/stock', NULL, 'Box', 4, 0, 1, 1, '2025-11-20 09:00:00'),
(10, 9, '库存列表', '/stock/list', 'stock/list/index', 'List', 1, 1, 1, 1, '2025-11-20 09:00:00'),
(11, 9, '出入库记录', '/stock/record', 'stock/record/index', 'Document', 2, 1, 1, 1, '2025-11-20 09:00:00'),
-- 销售管理目录
(12, 0, '销售管理', '/sale', NULL, 'ShoppingCart', 5, 0, 1, 1, '2025-11-20 09:00:00'),
(13, 12, '订单管理', '/sale/order', 'sale/order/index', 'Tickets', 1, 1, 1, 1, '2025-11-20 09:00:00'),
-- 个人中心
(14, 0, '个人中心', '/profile', 'profile/index', 'Avatar', 6, 1, 1, 0, '2025-11-20 09:00:00');

-- 角色菜单关联（管理员拥有所有菜单）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14);

-- 操作员菜单权限（不含系统管理中的菜单管理）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1), (2, 6), (2, 7), (2, 8), (2, 9), (2, 10), (2, 11), (2, 12), (2, 13), (2, 14);

-- 用户数据（密码均为 123456 的BCrypt加密值）
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `phone`, `status`, `role_id`, `create_time`) VALUES
(1, 'admin', '$2a$10$S9rgQmPo1UGEQ6be4aIG.uMExLteW4b/clhYTvHCYLV1d6jDTCjEW', '系统管理员', '13800000001', 1, 1, '2025-11-20 09:30:00'),
(2, 'zhangsan', '$2a$10$S9rgQmPo1UGEQ6be4aIG.uMExLteW4b/clhYTvHCYLV1d6jDTCjEW', '张三', '13800000002', 1, 2, '2025-12-05 14:20:00'),
(3, 'lisi', '$2a$10$S9rgQmPo1UGEQ6be4aIG.uMExLteW4b/clhYTvHCYLV1d6jDTCjEW', '李四', '13800000003', 1, 2, '2025-12-15 10:45:00'),
(4, 'wangwu', '$2a$10$S9rgQmPo1UGEQ6be4aIG.uMExLteW4b/clhYTvHCYLV1d6jDTCjEW', '王五', '13800000004', 1, 2, '2026-01-08 08:30:00'),
(5, 'zhaoliu', '$2a$10$S9rgQmPo1UGEQ6be4aIG.uMExLteW4b/clhYTvHCYLV1d6jDTCjEW', '赵六', '13800000005', 0, 2, '2026-01-20 16:00:00'),
(6, 'sunqi', '$2a$10$S9rgQmPo1UGEQ6be4aIG.uMExLteW4b/clhYTvHCYLV1d6jDTCjEW', '孙七', '13800000006', 1, 2, '2026-02-10 11:15:00');

-- 农产品分类
INSERT INTO `product_category` (`id`, `name`, `description`, `sort_order`, `create_time`) VALUES
(1, '新鲜水果', '各类应季新鲜水果', 1, '2025-12-01 10:00:00'),
(2, '蔬菜', '各类新鲜有机蔬菜', 2, '2025-12-01 10:05:00'),
(3, '粮油', '大米、面粉、食用油等', 3, '2025-12-02 09:30:00'),
(4, '畜禽蛋', '鸡蛋、鸭蛋、禽肉等', 4, '2025-12-03 14:00:00'),
(5, '水产', '各类淡水鱼、海鲜产品', 5, '2025-12-05 11:20:00'),
(6, '干货', '各类干果、干菜、调味品', 6, '2025-12-08 16:45:00');

-- 农产品数据
INSERT INTO `product` (`id`, `name`, `category_id`, `origin`, `price`, `unit`, `description`, `status`, `create_time`) VALUES
(1, '红富士苹果', 1, '山东烟台', 8.50, '斤', '正宗烟台红富士，脆甜多汁', 1, '2025-12-10 09:00:00'),
(2, '赣南脐橙', 1, '江西赣州', 6.80, '斤', '赣南脐橙，皮薄汁多', 1, '2025-12-12 10:30:00'),
(3, '巨峰葡萄', 1, '新疆吐鲁番', 12.00, '斤', '新疆巨峰葡萄，甜度高', 1, '2025-12-15 14:00:00'),
(4, '海南芒果', 1, '海南三亚', 15.00, '斤', '热带芒果，香甜软糯', 1, '2025-12-18 11:00:00'),
(5, '有机西红柿', 2, '山东寿光', 5.50, '斤', '有机种植，无农药残留', 1, '2025-12-20 08:30:00'),
(6, '大白菜', 2, '河北张家口', 2.00, '斤', '冬储大白菜，叶嫩鲜美', 1, '2025-12-22 09:15:00'),
(7, '黄瓜', 2, '山东寿光', 4.00, '斤', '新鲜黄瓜，翠绿爽口', 1, '2025-12-25 10:00:00'),
(8, '土豆', 2, '甘肃定西', 3.00, '斤', '沙地土豆，粉糯香甜', 1, '2026-01-02 08:00:00'),
(9, '胡萝卜', 2, '内蒙古', 3.50, '斤', '有机胡萝卜，营养丰富', 1, '2026-01-05 09:30:00'),
(10, '东北大米', 3, '黑龙江五常', 35.00, '袋(10斤)', '五常大米，米香浓郁', 1, '2026-01-08 10:00:00'),
(11, '山东面粉', 3, '山东济南', 28.00, '袋(10斤)', '优质小麦面粉，面筋含量高', 1, '2026-01-10 11:20:00'),
(12, '花生油', 3, '山东莱阳', 68.00, '桶(5L)', '压榨花生油，纯正浓香', 1, '2026-01-12 14:00:00'),
(13, '土鸡蛋', 4, '安徽六安', 1.50, '个', '散养土鸡蛋，蛋黄饱满', 1, '2026-01-15 08:45:00'),
(14, '鲜鸡腿', 4, '江苏南京', 16.00, '斤', '新鲜鸡腿肉，肉质紧实', 1, '2026-01-18 10:30:00'),
(15, '草鱼', 5, '湖北荆州', 12.00, '斤', '活水养殖草鱼，肉质鲜嫩', 1, '2026-01-22 09:00:00'),
(16, '基围虾', 5, '广东湛江', 45.00, '斤', '南美白对虾，鲜活配送', 1, '2026-01-25 11:00:00'),
(17, '新疆红枣', 6, '新疆和田', 25.00, '斤', '和田大枣，甜度高营养丰富', 1, '2026-01-28 14:30:00'),
(18, '枸杞', 6, '宁夏中宁', 38.00, '斤', '宁夏枸杞，颗粒饱满', 1, '2026-02-01 09:00:00'),
(19, '香蕉', 1, '广西南宁', 4.50, '斤', '广西香蕉，香甜可口', 0, '2026-02-05 10:00:00'),
(20, '菠菜', 2, '河南郑州', 5.00, '斤', '新鲜菠菜，叶片厚实', 1, '2026-02-08 08:30:00');

-- 库存数据
INSERT INTO `stock` (`product_id`, `quantity`, `unit`, `warning_threshold`, `update_time`) VALUES
(1, 500, '斤', 50, '2026-03-10 10:00:00'),
(2, 300, '斤', 40, '2026-03-10 10:00:00'),
(3, 200, '斤', 30, '2026-03-09 14:00:00'),
(4, 150, '斤', 20, '2026-03-08 11:00:00'),
(5, 400, '斤', 50, '2026-03-10 09:00:00'),
(6, 800, '斤', 100, '2026-03-10 08:30:00'),
(7, 350, '斤', 40, '2026-03-09 10:00:00'),
(8, 600, '斤', 80, '2026-03-08 14:30:00'),
(9, 250, '斤', 30, '2026-03-07 11:00:00'),
(10, 100, '袋(10斤)', 15, '2026-03-10 10:30:00'),
(11, 80, '袋(10斤)', 10, '2026-03-09 09:00:00'),
(12, 45, '桶(5L)', 8, '2026-03-08 15:00:00'),
(13, 2000, '个', 200, '2026-03-10 08:00:00'),
(14, 8, '斤', 20, '2026-03-10 11:00:00'),
(15, 5, '斤', 15, '2026-03-09 10:00:00'),
(16, 60, '斤', 10, '2026-03-08 09:30:00'),
(17, 120, '斤', 15, '2026-03-07 14:00:00'),
(18, 3, '斤', 10, '2026-03-06 11:00:00'),
(19, 200, '斤', 30, '2026-03-05 10:00:00'),
(20, 300, '斤', 40, '2026-03-10 09:30:00');

-- 出入库记录
INSERT INTO `stock_record` (`product_id`, `type`, `quantity`, `operator`, `remark`, `create_time`) VALUES
(1, 1, 200, 'admin', '烟台直供到货', '2026-02-15 09:00:00'),
(1, 1, 300, 'zhangsan', '第二批到货', '2026-02-28 10:30:00'),
(1, 2, 50, 'zhangsan', '发往超市A', '2026-03-02 14:00:00'),
(2, 1, 200, 'admin', '赣州基地到货', '2026-02-18 08:30:00'),
(2, 1, 150, 'lisi', '补货', '2026-03-01 09:00:00'),
(2, 2, 80, 'lisi', '发往批发市场', '2026-03-05 11:00:00'),
(5, 1, 300, 'wangwu', '寿光蔬菜基地到货', '2026-02-20 08:00:00'),
(5, 1, 200, 'wangwu', '补货', '2026-03-03 09:30:00'),
(5, 2, 100, 'zhangsan', '发往餐厅B', '2026-03-07 10:00:00'),
(6, 1, 500, 'admin', '冬储大白菜入库', '2026-02-22 10:00:00'),
(6, 1, 400, 'lisi', '追加入库', '2026-03-04 08:30:00'),
(6, 2, 100, 'wangwu', '发往社区团购', '2026-03-08 14:00:00'),
(10, 1, 80, 'admin', '五常大米到货', '2026-02-25 11:00:00'),
(10, 1, 50, 'zhangsan', '补货', '2026-03-06 10:00:00'),
(10, 2, 30, 'lisi', '发往超市C', '2026-03-09 09:00:00'),
(13, 1, 1000, 'wangwu', '六安土鸡蛋到货', '2026-02-26 08:00:00'),
(13, 1, 1200, 'admin', '追加到货', '2026-03-05 09:30:00'),
(13, 2, 200, 'zhangsan', '发往早餐店', '2026-03-10 08:00:00'),
(15, 1, 30, 'lisi', '荆州草鱼到货', '2026-03-01 10:00:00'),
(15, 2, 25, 'wangwu', '发往鱼庄', '2026-03-09 14:00:00'),
(3, 1, 150, 'admin', '新疆葡萄到货', '2026-03-02 09:00:00'),
(3, 1, 100, 'zhangsan', '补货', '2026-03-08 10:30:00'),
(3, 2, 50, 'lisi', '发往水果店', '2026-03-10 11:00:00'),
(7, 1, 200, 'wangwu', '寿光黄瓜到货', '2026-03-03 08:00:00'),
(7, 1, 200, 'admin', '追加入库', '2026-03-07 09:00:00'),
(7, 2, 50, 'zhangsan', '发往餐厅D', '2026-03-10 10:30:00'),
(14, 1, 20, 'lisi', '南京鸡腿到货', '2026-03-05 10:00:00'),
(14, 2, 12, 'wangwu', '发往卤味店', '2026-03-10 09:00:00'),
(18, 1, 15, 'admin', '宁夏枸杞到货', '2026-03-02 11:00:00'),
(18, 2, 12, 'zhangsan', '发往药店', '2026-03-09 14:00:00');

-- 销售订单数据
INSERT INTO `sale_order` (`id`, `order_no`, `customer_name`, `total_amount`, `status`, `remark`, `create_time`) VALUES
(1, 'SO202602150001', '永辉超市', 2550.00, 2, '长期合作客户', '2026-02-15 14:00:00'),
(2, 'SO202602180001', '大润发', 1860.00, 2, '新客户首单', '2026-02-18 10:30:00'),
(3, 'SO202602250001', '沃尔玛', 3200.00, 2, '月度订单', '2026-02-25 09:00:00'),
(4, 'SO202603010001', '盒马鲜生', 4500.00, 2, '线上平台订单', '2026-03-01 11:00:00'),
(5, 'SO202603030001', '社区团购A', 980.00, 2, '社区团购配送', '2026-03-03 08:30:00'),
(6, 'SO202603050001', '餐饮公司B', 2100.00, 1, '大宗采购', '2026-03-05 14:00:00'),
(7, 'SO202603070001', '学校食堂C', 1500.00, 1, '学校食堂配送', '2026-03-07 09:00:00'),
(8, 'SO202603080001', '家乐福', 2800.00, 1, '新店开业备货', '2026-03-08 10:00:00'),
(9, 'SO202603090001', '农贸市场D', 750.00, 0, '散户批发', '2026-03-09 11:30:00'),
(10, 'SO202603100001', '电商平台E', 1200.00, 0, '线上订单', '2026-03-10 08:00:00'),
(11, 'SO202603100002', '便利店F', 560.00, 0, '小额订单', '2026-03-10 14:00:00'),
(12, 'SO202603110001', '酒店G', 3600.00, 3, '已取消-客户原因', '2026-03-11 09:00:00'),
(13, 'SO202603120001', '连锁超市H', 5200.00, 0, '月度大额订单', '2026-03-12 10:30:00'),
(14, 'SO202603130001', '餐厅I', 880.00, 0, '周度配送', '2026-03-13 11:00:00'),
(15, 'SO202603140001', '水果店J', 1650.00, 0, '水果采购', '2026-03-14 14:00:00');

-- 订单详情数据
INSERT INTO `sale_order_item` (`order_id`, `product_id`, `product_name`, `price`, `quantity`, `subtotal`) VALUES
(1, 1, '红富士苹果', 8.50, 100, 850.00),
(1, 2, '赣南脐橙', 6.80, 100, 680.00),
(1, 5, '有机西红柿', 5.50, 80, 440.00),
(1, 10, '东北大米', 35.00, 10, 350.00),
(1, 13, '土鸡蛋', 1.50, 100, 150.00),
(1, 12, '花生油', 68.00, 1, 68.00),
(2, 3, '巨峰葡萄', 12.00, 50, 600.00),
(2, 6, '大白菜', 2.00, 200, 400.00),
(2, 8, '土豆', 3.00, 100, 300.00),
(2, 9, '胡萝卜', 3.50, 80, 280.00),
(2, 11, '山东面粉', 28.00, 10, 280.00),
(3, 1, '红富士苹果', 8.50, 150, 1275.00),
(3, 4, '海南芒果', 15.00, 50, 750.00),
(3, 7, '黄瓜', 4.00, 100, 400.00),
(3, 15, '草鱼', 12.00, 30, 360.00),
(3, 17, '新疆红枣', 25.00, 15, 375.00),
(4, 1, '红富士苹果', 8.50, 200, 1700.00),
(4, 2, '赣南脐橙', 6.80, 150, 1020.00),
(4, 5, '有机西红柿', 5.50, 100, 550.00),
(4, 16, '基围虾', 45.00, 20, 900.00),
(4, 13, '土鸡蛋', 1.50, 200, 300.00),
(5, 6, '大白菜', 2.00, 100, 200.00),
(5, 8, '土豆', 3.00, 80, 240.00),
(5, 9, '胡萝卜', 3.50, 60, 210.00),
(5, 20, '菠菜', 5.00, 50, 250.00),
(5, 7, '黄瓜', 4.00, 20, 80.00),
(6, 10, '东北大米', 35.00, 30, 1050.00),
(6, 11, '山东面粉', 28.00, 20, 560.00),
(6, 12, '花生油', 68.00, 5, 340.00),
(6, 13, '土鸡蛋', 1.50, 100, 150.00),
(7, 5, '有机西红柿', 5.50, 60, 330.00),
(7, 6, '大白菜', 2.00, 100, 200.00),
(7, 8, '土豆', 3.00, 100, 300.00),
(7, 14, '鲜鸡腿', 16.00, 30, 480.00),
(7, 13, '土鸡蛋', 1.50, 100, 150.00),
(8, 1, '红富士苹果', 8.50, 100, 850.00),
(8, 3, '巨峰葡萄', 12.00, 60, 720.00),
(8, 4, '海南芒果', 15.00, 40, 600.00),
(8, 16, '基围虾', 45.00, 10, 450.00),
(8, 18, '枸杞', 38.00, 5, 190.00),
(9, 6, '大白菜', 2.00, 150, 300.00),
(9, 7, '黄瓜', 4.00, 50, 200.00),
(9, 9, '胡萝卜', 3.50, 50, 175.00),
(9, 20, '菠菜', 5.00, 15, 75.00),
(10, 2, '赣南脐橙', 6.80, 80, 544.00),
(10, 4, '海南芒果', 15.00, 20, 300.00),
(10, 17, '新疆红枣', 25.00, 10, 250.00),
(10, 18, '枸杞', 38.00, 3, 114.00),
(11, 13, '土鸡蛋', 1.50, 200, 300.00),
(11, 5, '有机西红柿', 5.50, 20, 110.00),
(11, 8, '土豆', 3.00, 50, 150.00),
(12, 1, '红富士苹果', 8.50, 200, 1700.00),
(12, 16, '基围虾', 45.00, 30, 1350.00),
(12, 15, '草鱼', 12.00, 20, 240.00),
(12, 18, '枸杞', 38.00, 8, 304.00),
(13, 1, '红富士苹果', 8.50, 300, 2550.00),
(13, 2, '赣南脐橙', 6.80, 200, 1360.00),
(13, 10, '东北大米', 35.00, 20, 700.00),
(13, 12, '花生油', 68.00, 8, 544.00),
(14, 5, '有机西红柿', 5.50, 40, 220.00),
(14, 7, '黄瓜', 4.00, 30, 120.00),
(14, 14, '鲜鸡腿', 16.00, 20, 320.00),
(14, 15, '草鱼', 12.00, 15, 180.00),
(15, 1, '红富士苹果', 8.50, 80, 680.00),
(15, 3, '巨峰葡萄', 12.00, 30, 360.00),
(15, 4, '海南芒果', 15.00, 25, 375.00),
(15, 17, '新疆红枣', 25.00, 10, 250.00);
