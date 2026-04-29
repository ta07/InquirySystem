-- ==========================================
-- 云山科技 InquirySystem - 初始化数据（合并重构版）
-- 生成时间：2026-04-28
-- 说明：合并原 01~02.sql 初始化数据，以 02-auth.sql 完整权限树为基准
-- ==========================================

USE `manus_uat`;

-- ------------------------------------------
-- 1. 初始化部门
-- ------------------------------------------
INSERT INTO `yc_inquiry_dept` (`id`, `parent_id`, `dept_name`, `dept_code`, `sort`, `status`, `is_deleted`) VALUES
(1, 0, '云山科技', 'YSKC', 1, 1, 0),
(2, 1, '研发中心', 'RD', 2, 1, 0),
(3, 1, '采购部', 'PURCHASE', 3, 1, 0),
(4, 1, '财务部', 'FINANCE', 4, 1, 0)
ON DUPLICATE KEY UPDATE `dept_name` = VALUES(`dept_name`);

-- ------------------------------------------
-- 2. 初始化角色
-- ------------------------------------------
INSERT INTO `yc_inquiry_role` (`id`, `tenant_id`, `role_name`, `role_code`, `role_desc`, `role_sort`, `data_scope`, `status`, `is_deleted`) VALUES
(1, NULL, '超级管理员', 'super_admin', '系统超级管理员，拥有所有权限', 1, 1, 1, 0),
(2, NULL, '采购经理', 'purchase_manager', '负责采购业务管理', 2, 3, 1, 0),
(3, NULL, '采购专员', 'purchase_specialist', '执行采购业务', 3, 4, 1, 0),
(4, NULL, '供应商', 'supplier', '外部供应商账号', 4, 4, 1, 0)
ON DUPLICATE KEY UPDATE `role_name` = VALUES(`role_name`);

-- ------------------------------------------
-- 3. 初始化管理员用户（密码: admin123，使用BCrypt加密）
-- ------------------------------------------
INSERT INTO `yc_inquiry_user` (`id`, `username`, `password`, `real_name`, `phone`, `email`, `dept_id`, `status`, `is_deleted`) VALUES
(1, 'admin', '$2a$10$ZQBCMSvSzy5EDZyEX1k16eWgT64q0AZ.Ju19dXsPM9u9TycmxnSfW', '系统管理员', '13800138000', 'admin@yskc.cn', 1, 1, 0)
ON DUPLICATE KEY UPDATE `username` = VALUES(`username`);

-- ------------------------------------------
-- 4. 初始化用户角色关联
-- ------------------------------------------
INSERT INTO `yc_inquiry_user_role` (`id`, `user_id`, `role_id`) VALUES
(1, 1, 1)
ON DUPLICATE KEY UPDATE `user_id` = VALUES(`user_id`);

-- ------------------------------------------
-- 5. 初始化菜单数据（完整权限树）
-- ------------------------------------------
INSERT INTO `yc_inquiry_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `icon`, `path`, `component`, `sort`, `hidden`, `status`, `is_deleted`) VALUES
-- 系统管理
(1, 0, '系统管理', 'system', 1, 'Setting', '/system', NULL, 100, 0, 1, 0),
(2, 1, '用户管理', 'system:user:list', 2, 'UserFilled', '/system/user', 'system/user/index', 1, 0, 1, 0),
(3, 2, '用户新增', 'system:user:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(4, 2, '用户编辑', 'system:user:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(5, 2, '用户删除', 'system:user:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(6, 1, '角色管理', 'system:role:list', 2, 'RoleFilled', '/system/role', 'system/role/index', 2, 0, 1, 0),
(7, 6, '角色新增', 'system:role:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(8, 6, '角色编辑', 'system:role:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(9, 6, '角色删除', 'system:role:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(10, 1, '菜单管理', 'system:menu:list', 2, 'Menu', '/system/menu', 'system/menu/index', 3, 0, 1, 0),
(11, 10, '菜单新增', 'system:menu:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(12, 10, '菜单编辑', 'system:menu:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(13, 10, '菜单删除', 'system:menu:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(14, 1, '部门管理', 'system:dept:list', 2, 'OfficeBuilding', '/system/dept', 'system/dept/index', 4, 0, 1, 0),
(15, 14, '部门新增', 'system:dept:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(16, 14, '部门编辑', 'system:dept:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(17, 14, '部门删除', 'system:dept:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(18, 1, '操作日志', 'system:log:list', 2, 'Document', '/system/log', 'system/log/index', 5, 0, 1, 0),
(19, 18, '日志删除', 'system:log:delete', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(20, 18, '日志清空', 'system:log:clear', 3, NULL, NULL, NULL, 2, 1, 1, 0),

-- 基础数据
(50, 0, '基础数据', 'base', 1, 'DataAnalysis', '/base', NULL, 200, 0, 1, 0),
(51, 50, '货品管理', 'base:goods:list', 2, 'GoodsFilled', '/base/goods', 'base/goods/index', 1, 0, 1, 0),
(52, 51, '货品新增', 'base:goods:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(53, 51, '货品编辑', 'base:goods:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(54, 51, '货品删除', 'base:goods:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(55, 50, '货品分类', 'base:goods-category:list', 2, 'FolderOpened', '/base/goods-category', 'base/goods-category/index', 2, 0, 1, 0),
(56, 55, '分类新增', 'base:goods-category:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(57, 55, '分类编辑', 'base:goods-category:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(58, 55, '分类删除', 'base:goods-category:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(59, 50, '承运商管理', 'base:carrier:list', 2, 'Shop', '/base/carrier', 'base/carrier/index', 3, 0, 1, 0),
(60, 59, '承运商新增', 'base:carrier:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(61, 59, '承运商编辑', 'base:carrier:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(62, 59, '承运商删除', 'base:carrier:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(63, 59, '车辆列表', 'base:carrier:vehicle:list', 3, NULL, NULL, NULL, 4, 1, 1, 0),
(64, 59, '车辆新增', 'base:carrier:vehicle:create', 3, NULL, NULL, NULL, 5, 1, 1, 0),
(65, 59, '车辆编辑', 'base:carrier:vehicle:update', 3, NULL, NULL, NULL, 6, 1, 1, 0),
(66, 59, '车辆删除', 'base:carrier:vehicle:delete', 3, NULL, NULL, NULL, 7, 1, 1, 0),
(67, 59, '线路列表', 'base:carrier:route:list', 3, NULL, NULL, NULL, 8, 1, 1, 0),
(68, 59, '线路新增', 'base:carrier:route:create', 3, NULL, NULL, NULL, 9, 1, 1, 0),
(69, 59, '线路编辑', 'base:carrier:route:update', 3, NULL, NULL, NULL, 10, 1, 1, 0),
(70, 59, '线路删除', 'base:carrier:route:delete', 3, NULL, NULL, NULL, 11, 1, 1, 0),

-- 询价管理
(100, 0, '询价管理', 'inquiry', 1, 'DocumentChecked', '/inquiry', NULL, 300, 0, 1, 0),
(101, 100, '询价单', 'inquiry:sheet:list', 2, 'Document', '/inquiry/sheet', 'inquiry/sheet/index', 1, 0, 1, 0),
(102, 101, '询价单新增', 'inquiry:sheet:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(103, 101, '询价单编辑', 'inquiry:sheet:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(104, 101, '询价单删除', 'inquiry:sheet:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(105, 101, '提交审批', 'inquiry:sheet:submit', 3, NULL, NULL, NULL, 4, 1, 1, 0),
(106, 101, '审批通过/驳回', 'inquiry:sheet:approve', 3, NULL, NULL, NULL, 5, 1, 1, 0),
(107, 101, '发布询价', 'inquiry:sheet:publish', 3, NULL, NULL, NULL, 6, 1, 1, 0),
(108, 101, '截止报价', 'inquiry:sheet:close', 3, NULL, NULL, NULL, 7, 1, 1, 0),
(109, 101, '废标', 'inquiry:sheet:abort', 3, NULL, NULL, NULL, 8, 1, 1, 0),
(110, 100, '报价管理', 'inquiry:quote:list', 2, 'Money', '/inquiry/quote', 'inquiry/quote/index', 2, 0, 1, 0),
(111, 110, '我的询价', 'inquiry:quote:my-sheets', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(112, 110, '提交报价', 'inquiry:quote:create', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(113, 110, '修改报价', 'inquiry:quote:update', 3, NULL, NULL, NULL, 3, 1, 1, 0),
(114, 110, '撤回报价', 'inquiry:quote:withdraw', 3, NULL, NULL, NULL, 4, 1, 1, 0),
(115, 100, '比价分析', 'inquiry:compare:list', 2, 'DataLine', '/inquiry/compare', 'inquiry/compare/index', 3, 0, 1, 0),
(116, 115, '查看比价', 'inquiry:compare:view', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(117, 100, '中标管理', 'inquiry:bid:list', 2, 'TrophyBase', '/inquiry/bid', 'inquiry/bid/index', 4, 0, 1, 0),
(118, 117, '中标详情', 'inquiry:bid:detail', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(119, 117, '选标', 'inquiry:bid:select', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(120, 115, '比价选标', 'inquiry:compare:select', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(121, 117, '生成订单', 'inquiry:bid:create-order', 3, NULL, NULL, NULL, 3, 1, 1, 0),

-- 采购订单
(150, 0, '采购订单', 'order', 1, 'List', '/order', NULL, 400, 0, 1, 0),
(151, 150, '订单管理', 'order:manage:list', 2, 'DocumentCopy', '/order/manage', 'order/manage/index', 1, 0, 1, 0),
(152, 151, '订单新增', 'order:manage:create', 3, NULL, NULL, NULL, 1, 1, 1, 0),
(153, 151, '订单编辑', 'order:manage:update', 3, NULL, NULL, NULL, 2, 1, 1, 0),
(154, 151, '订单删除', 'order:manage:delete', 3, NULL, NULL, NULL, 3, 1, 1, 0)
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`);

-- ------------------------------------------
-- 6. 超级管理员关联所有菜单
-- ------------------------------------------
INSERT INTO `yc_inquiry_role_menu` (`id`, `role_id`, `menu_id`)
SELECT `id` + 10000, 1, `id` FROM `yc_inquiry_menu` WHERE `status` = 1 AND `is_deleted` = 0
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);
