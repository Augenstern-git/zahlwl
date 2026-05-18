/*
 Navicat Premium Dump SQL

 Source Server         : mysql-alibaba
 Source Server Type    : MySQL
 Source Server Version : 50740 (5.7.40-log)
 Source Host           : 120.27.134.71:3306
 Source Schema         : online-travel

 Target Server Type    : MySQL
 Target Server Version : 50740 (5.7.40-log)
 File Encoding         : 65001

 Date: 05/07/2025 10:25:41
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for announcement
-- ----------------------------
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告内容',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '公告管理' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of announcement
-- ----------------------------
INSERT INTO `announcement` VALUES (9, '项目运行公告', '本项目将在2025年7月15日进行试运行，如遇到问题请在页面右侧的意见反馈填写', '2025-07-04 23:49:20');

-- ----------------------------
-- Table structure for carousel
-- ----------------------------
DROP TABLE IF EXISTS `carousel`;
CREATE TABLE `carousel`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '轮播图片URL',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '轮播图表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of carousel
-- ----------------------------
INSERT INTO `carousel` VALUES (6, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/c519828a-7b68-472b-9c13-fc5b33de1c67.png', 1);
INSERT INTO `carousel` VALUES (7, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/87e38cbc-2f60-4abe-9bfc-c3503e90d201.jpg', 1);
INSERT INTO `carousel` VALUES (8, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/785685e0-fafd-48c1-8462-e8a949061958.jpg', 1);
INSERT INTO `carousel` VALUES (9, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/82fb781a-89b8-4297-b424-feb16fd45c3f.png', 0);
INSERT INTO `carousel` VALUES (11, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/a975de3c-89c4-45fa-a29f-06de372be588.jpeg', 1);
INSERT INTO `carousel` VALUES (13, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/a0e24d95-c046-440e-bfdf-66e04d1f6296.jpeg', 1);

-- ----------------------------
-- Table structure for evaluations
-- ----------------------------
DROP TABLE IF EXISTS `evaluations`;
CREATE TABLE `evaluations`  (
  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` int(11) NULL DEFAULT NULL COMMENT '父级评论ID',
  `commenter_id` int(11) NULL DEFAULT NULL COMMENT '评论者ID',
  `replier_id` int(11) NULL DEFAULT NULL COMMENT '回复者ID',
  `content_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容类型',
  `content_id` int(11) NULL DEFAULT NULL COMMENT '内容ID',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '评论内容',
  `upvote_list` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '点赞列表，以\",\"分割',
  `create_time` datetime NULL DEFAULT NULL COMMENT '评论时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 193 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of evaluations
-- ----------------------------
INSERT INTO `evaluations` VALUES (190, NULL, 151, NULL, 'scenic', 179, '很好玩，值得推荐', NULL, '2025-06-19 17:43:57');
INSERT INTO `evaluations` VALUES (191, NULL, 151, NULL, 'scenic', 183, '你好\n', NULL, '2025-06-24 15:11:45');
INSERT INTO `evaluations` VALUES (192, NULL, 151, NULL, 'scenic', 182, '欢迎大家来到芷江', '151', '2025-06-24 16:21:07');

-- ----------------------------
-- Table structure for logs
-- ----------------------------
DROP TABLE IF EXISTS `logs`;
CREATE TABLE `logs`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `operation` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作名称',
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作类型',
  `ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'ip地址',
  `user` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作人',
  `time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 257 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统日志' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of logs
-- ----------------------------
INSERT INTO `logs` VALUES (44, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-18 16:10:52');
INSERT INTO `logs` VALUES (45, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-18 16:11:21');
INSERT INTO `logs` VALUES (46, '新增用户', '新增', '127.0.0.1', '未登录用户', '2025-06-18 16:16:27');
INSERT INTO `logs` VALUES (47, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-18 16:16:44');
INSERT INTO `logs` VALUES (48, '用户登录', '登录', '127.0.0.1', '老王', '2025-06-18 16:17:41');
INSERT INTO `logs` VALUES (49, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-18 18:09:44');
INSERT INTO `logs` VALUES (50, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-18 18:13:10');
INSERT INTO `logs` VALUES (51, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-18 18:14:08');
INSERT INTO `logs` VALUES (52, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-19 10:01:39');
INSERT INTO `logs` VALUES (53, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-19 10:04:02');
INSERT INTO `logs` VALUES (54, '新增资讯', '新增', '127.0.0.1', '杨源', '2025-06-19 10:17:58');
INSERT INTO `logs` VALUES (55, '更新资讯发布状态', '修改', '127.0.0.1', '杨源', '2025-06-19 10:18:00');
INSERT INTO `logs` VALUES (56, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 10:18:05');
INSERT INTO `logs` VALUES (57, '修改资讯', '修改', '127.0.0.1', '杨源', '2025-06-19 10:34:59');
INSERT INTO `logs` VALUES (58, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 10:35:04');
INSERT INTO `logs` VALUES (59, '批量删除资讯', '批量删除', '127.0.0.1', '杨源', '2025-06-19 10:36:09');
INSERT INTO `logs` VALUES (60, '新增资讯', '新增', '127.0.0.1', '杨源', '2025-06-19 10:41:54');
INSERT INTO `logs` VALUES (61, '更新资讯发布状态', '修改', '127.0.0.1', '杨源', '2025-06-19 10:42:04');
INSERT INTO `logs` VALUES (62, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 10:42:07');
INSERT INTO `logs` VALUES (63, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 10:43:24');
INSERT INTO `logs` VALUES (64, '新增资讯', '新增', '127.0.0.1', '杨源', '2025-06-19 10:48:08');
INSERT INTO `logs` VALUES (65, '更新资讯发布状态', '修改', '127.0.0.1', '杨源', '2025-06-19 10:48:12');
INSERT INTO `logs` VALUES (66, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 10:48:16');
INSERT INTO `logs` VALUES (67, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 10:48:19');
INSERT INTO `logs` VALUES (68, '修改资讯', '修改', '127.0.0.1', '杨源', '2025-06-19 10:53:22');
INSERT INTO `logs` VALUES (69, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 10:54:47');
INSERT INTO `logs` VALUES (70, '新增资讯', '新增', '127.0.0.1', '杨源', '2025-06-19 11:01:24');
INSERT INTO `logs` VALUES (71, '更新资讯发布状态', '修改', '127.0.0.1', '杨源', '2025-06-19 11:01:28');
INSERT INTO `logs` VALUES (72, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 11:01:34');
INSERT INTO `logs` VALUES (73, '新增资讯', '新增', '127.0.0.1', '杨源', '2025-06-19 11:07:37');
INSERT INTO `logs` VALUES (74, '更新资讯发布状态', '修改', '127.0.0.1', '杨源', '2025-06-19 11:07:40');
INSERT INTO `logs` VALUES (75, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 11:07:46');
INSERT INTO `logs` VALUES (76, '新增资讯', '新增', '127.0.0.1', '杨源', '2025-06-19 11:19:09');
INSERT INTO `logs` VALUES (77, '更新资讯发布状态', '修改', '127.0.0.1', '杨源', '2025-06-19 11:19:11');
INSERT INTO `logs` VALUES (78, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 11:19:20');
INSERT INTO `logs` VALUES (79, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-19 11:56:42');
INSERT INTO `logs` VALUES (80, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-19 14:49:32');
INSERT INTO `logs` VALUES (81, '用户登录', '登录', '192.168.56.25', '花开富贵', '2025-06-19 15:03:08');
INSERT INTO `logs` VALUES (82, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-19 15:20:01');
INSERT INTO `logs` VALUES (83, '用户登录', '登录', '192.168.56.25', '杨源', '2025-06-19 16:18:30');
INSERT INTO `logs` VALUES (84, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-19 16:34:45');
INSERT INTO `logs` VALUES (85, '后台修改用户信息', '修改', '127.0.0.1', '老王', '2025-06-19 17:04:52');
INSERT INTO `logs` VALUES (86, '后台修改用户信息', '修改', '127.0.0.1', '杨源', '2025-06-19 17:05:00');
INSERT INTO `logs` VALUES (87, '后台修改用户信息', '修改', '127.0.0.1', '花开富贵', '2025-06-19 17:05:06');
INSERT INTO `logs` VALUES (88, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-19 17:13:56');
INSERT INTO `logs` VALUES (89, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-19 17:14:01');
INSERT INTO `logs` VALUES (90, '修改用户信息', '修改', '127.0.0.1', '未登录用户', '2025-06-19 17:16:49');
INSERT INTO `logs` VALUES (91, '修改用户信息', '修改', '127.0.0.1', '未登录用户', '2025-06-19 17:17:11');
INSERT INTO `logs` VALUES (92, '景区信息', '新增', '127.0.0.1', '杨源', '2025-06-19 17:36:16');
INSERT INTO `logs` VALUES (93, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-06-19 17:36:18');
INSERT INTO `logs` VALUES (94, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-19 17:36:39');
INSERT INTO `logs` VALUES (95, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:36:46');
INSERT INTO `logs` VALUES (96, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:37:36');
INSERT INTO `logs` VALUES (97, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:37:48');
INSERT INTO `logs` VALUES (98, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:37:57');
INSERT INTO `logs` VALUES (99, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:38:10');
INSERT INTO `logs` VALUES (100, '新增价格', '新增', '127.0.0.1', '杨源', '2025-06-19 17:41:15');
INSERT INTO `logs` VALUES (101, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:41:23');
INSERT INTO `logs` VALUES (102, '修改价格', '修改', '127.0.0.1', '杨源', '2025-06-19 17:42:16');
INSERT INTO `logs` VALUES (103, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:42:25');
INSERT INTO `logs` VALUES (104, '修改价格', '修改', '127.0.0.1', '杨源', '2025-06-19 17:43:19');
INSERT INTO `logs` VALUES (105, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:43:22');
INSERT INTO `logs` VALUES (106, '创建订单', '新增', '127.0.0.1', '花开富贵', '2025-06-19 17:47:43');
INSERT INTO `logs` VALUES (107, '更新订单支付状态', '修改', '127.0.0.1', '花开富贵', '2025-06-19 17:48:24');
INSERT INTO `logs` VALUES (108, '根据ID查询订单', '查询', '127.0.0.1', '杨源', '2025-06-19 17:48:40');
INSERT INTO `logs` VALUES (109, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:49:26');
INSERT INTO `logs` VALUES (110, '添加收藏', '收藏', '127.0.0.1', '花开富贵', '2025-06-19 17:50:12');
INSERT INTO `logs` VALUES (111, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:50:15');
INSERT INTO `logs` VALUES (112, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:50:18');
INSERT INTO `logs` VALUES (113, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:51:42');
INSERT INTO `logs` VALUES (114, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:56:47');
INSERT INTO `logs` VALUES (115, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-19 17:57:12');
INSERT INTO `logs` VALUES (116, '新增景点攻略', '新增', '127.0.0.1', '花开富贵', '2025-06-19 18:01:05');
INSERT INTO `logs` VALUES (117, '审核景点攻略', '审核', '127.0.0.1', '未登录用户', '2025-06-19 18:01:13');
INSERT INTO `logs` VALUES (118, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-19 18:11:20');
INSERT INTO `logs` VALUES (119, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-19 18:21:12');
INSERT INTO `logs` VALUES (120, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-19 18:33:06');
INSERT INTO `logs` VALUES (121, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 18:34:26');
INSERT INTO `logs` VALUES (122, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 18:34:29');
INSERT INTO `logs` VALUES (123, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 18:34:33');
INSERT INTO `logs` VALUES (124, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-19 18:34:44');
INSERT INTO `logs` VALUES (125, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-19 18:34:56');
INSERT INTO `logs` VALUES (126, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-19 18:35:37');
INSERT INTO `logs` VALUES (127, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-20 10:04:31');
INSERT INTO `logs` VALUES (128, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-20 11:02:21');
INSERT INTO `logs` VALUES (129, '景区信息', '新增', '127.0.0.1', '杨源', '2025-06-20 11:24:37');
INSERT INTO `logs` VALUES (130, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-06-20 11:24:39');
INSERT INTO `logs` VALUES (131, '景区信息', '修改', '127.0.0.1', '杨源', '2025-06-20 11:25:15');
INSERT INTO `logs` VALUES (132, '新增价格', '新增', '127.0.0.1', '杨源', '2025-06-20 11:28:19');
INSERT INTO `logs` VALUES (133, '景区信息', '新增', '127.0.0.1', '杨源', '2025-06-20 11:39:21');
INSERT INTO `logs` VALUES (134, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-06-20 11:39:22');
INSERT INTO `logs` VALUES (135, '新增价格', '新增', '127.0.0.1', '杨源', '2025-06-20 11:43:19');
INSERT INTO `logs` VALUES (136, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-20 11:44:00');
INSERT INTO `logs` VALUES (137, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 11:44:30');
INSERT INTO `logs` VALUES (138, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 11:45:01');
INSERT INTO `logs` VALUES (139, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-20 11:49:13');
INSERT INTO `logs` VALUES (140, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 11:49:31');
INSERT INTO `logs` VALUES (141, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-20 11:49:47');
INSERT INTO `logs` VALUES (142, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-20 15:06:16');
INSERT INTO `logs` VALUES (143, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-20 15:07:27');
INSERT INTO `logs` VALUES (144, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:07:35');
INSERT INTO `logs` VALUES (145, '取消收藏', '收藏', '127.0.0.1', '花开富贵', '2025-06-20 15:08:11');
INSERT INTO `logs` VALUES (146, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:08:16');
INSERT INTO `logs` VALUES (147, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-20 15:11:12');
INSERT INTO `logs` VALUES (148, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-20 15:16:29');
INSERT INTO `logs` VALUES (149, '景区信息', '新增', '127.0.0.1', '杨源', '2025-06-20 15:29:33');
INSERT INTO `logs` VALUES (150, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-06-20 15:29:34');
INSERT INTO `logs` VALUES (151, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:30:01');
INSERT INTO `logs` VALUES (152, '景区信息', '修改', '127.0.0.1', '杨源', '2025-06-20 15:30:42');
INSERT INTO `logs` VALUES (153, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:30:46');
INSERT INTO `logs` VALUES (154, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:30:50');
INSERT INTO `logs` VALUES (155, '景区信息', '新增', '127.0.0.1', '杨源', '2025-06-20 15:48:00');
INSERT INTO `logs` VALUES (156, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-06-20 15:48:02');
INSERT INTO `logs` VALUES (157, '新增价格', '新增', '127.0.0.1', '杨源', '2025-06-20 15:49:20');
INSERT INTO `logs` VALUES (158, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:49:27');
INSERT INTO `logs` VALUES (159, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:49:36');
INSERT INTO `logs` VALUES (160, '景区信息', '修改', '127.0.0.1', '杨源', '2025-06-20 15:50:47');
INSERT INTO `logs` VALUES (161, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:50:51');
INSERT INTO `logs` VALUES (162, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-20 15:51:03');
INSERT INTO `logs` VALUES (163, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-20 16:08:07');
INSERT INTO `logs` VALUES (164, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-20 16:08:40');
INSERT INTO `logs` VALUES (165, '用户登录', '登录', '127.0.0.1', '老王', '2025-06-20 16:18:04');
INSERT INTO `logs` VALUES (166, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-20 16:23:18');
INSERT INTO `logs` VALUES (167, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-20 16:26:42');
INSERT INTO `logs` VALUES (168, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-20 16:27:10');
INSERT INTO `logs` VALUES (169, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-20 16:27:38');
INSERT INTO `logs` VALUES (170, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-20 16:31:24');
INSERT INTO `logs` VALUES (171, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-20 16:31:59');
INSERT INTO `logs` VALUES (172, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-20 16:33:20');
INSERT INTO `logs` VALUES (173, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-20 16:37:16');
INSERT INTO `logs` VALUES (174, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-20 18:00:51');
INSERT INTO `logs` VALUES (175, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-20 18:00:57');
INSERT INTO `logs` VALUES (176, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-20 18:01:10');
INSERT INTO `logs` VALUES (177, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-24 15:10:33');
INSERT INTO `logs` VALUES (178, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 15:10:46');
INSERT INTO `logs` VALUES (179, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 15:11:34');
INSERT INTO `logs` VALUES (180, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-24 15:12:47');
INSERT INTO `logs` VALUES (181, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-24 16:18:15');
INSERT INTO `logs` VALUES (182, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-24 16:19:13');
INSERT INTO `logs` VALUES (183, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-24 16:19:41');
INSERT INTO `logs` VALUES (184, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 16:19:51');
INSERT INTO `logs` VALUES (185, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 16:20:12');
INSERT INTO `logs` VALUES (186, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 16:20:45');
INSERT INTO `logs` VALUES (187, '添加收藏', '收藏', '127.0.0.1', '花开富贵', '2025-06-24 16:20:47');
INSERT INTO `logs` VALUES (188, '查询收藏列表', '查询', '127.0.0.1', '花开富贵', '2025-06-24 16:20:49');
INSERT INTO `logs` VALUES (189, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 16:20:52');
INSERT INTO `logs` VALUES (190, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-24 21:07:18');
INSERT INTO `logs` VALUES (191, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 21:07:38');
INSERT INTO `logs` VALUES (192, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-24 21:08:44');
INSERT INTO `logs` VALUES (193, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-24 21:08:58');
INSERT INTO `logs` VALUES (194, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 21:09:09');
INSERT INTO `logs` VALUES (195, '检查收藏状态', '查询', '127.0.0.1', '花开富贵', '2025-06-24 21:09:36');
INSERT INTO `logs` VALUES (196, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-25 09:21:45');
INSERT INTO `logs` VALUES (197, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-25 15:24:36');
INSERT INTO `logs` VALUES (198, '用户登录', '登录', '127.0.0.1', '杨源', '2025-06-25 15:24:55');
INSERT INTO `logs` VALUES (199, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-28 09:44:44');
INSERT INTO `logs` VALUES (200, '添加收藏', '收藏', '127.0.0.1', '花开富贵', '2025-06-28 09:59:23');
INSERT INTO `logs` VALUES (201, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-28 10:00:17');
INSERT INTO `logs` VALUES (202, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-28 10:00:24');
INSERT INTO `logs` VALUES (203, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-28 10:00:38');
INSERT INTO `logs` VALUES (204, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-28 10:06:38');
INSERT INTO `logs` VALUES (205, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-28 10:07:14');
INSERT INTO `logs` VALUES (206, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-06-29 22:32:02');
INSERT INTO `logs` VALUES (207, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-06-29 22:32:46');
INSERT INTO `logs` VALUES (208, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-06-29 22:33:39');
INSERT INTO `logs` VALUES (209, '修改用户信息', '修改', '127.0.0.1', '未登录用户', '2025-06-29 22:34:13');
INSERT INTO `logs` VALUES (210, '后台修改用户信息', '修改', '127.0.0.1', '花开富贵', '2025-06-29 22:34:19');
INSERT INTO `logs` VALUES (211, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-07-03 09:58:23');
INSERT INTO `logs` VALUES (212, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-07-03 09:58:41');
INSERT INTO `logs` VALUES (213, '用户登录', '登录', '127.0.0.1', '未登录用户', '2025-07-04 21:13:42');
INSERT INTO `logs` VALUES (214, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-07-04 21:20:02');
INSERT INTO `logs` VALUES (215, '用户登录', '登录', '127.0.0.1', '花开富贵', '2025-07-04 21:22:02');
INSERT INTO `logs` VALUES (216, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 21:35:17');
INSERT INTO `logs` VALUES (217, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 21:35:23');
INSERT INTO `logs` VALUES (218, '景区信息', '修改', '127.0.0.1', '杨源', '2025-07-04 21:37:06');
INSERT INTO `logs` VALUES (219, '新增价格', '新增', '127.0.0.1', '杨源', '2025-07-04 21:38:59');
INSERT INTO `logs` VALUES (220, '新增价格', '新增', '127.0.0.1', '杨源', '2025-07-04 21:40:13');
INSERT INTO `logs` VALUES (221, '景区信息', '修改', '127.0.0.1', '杨源', '2025-07-04 21:42:42');
INSERT INTO `logs` VALUES (222, '用户登录', '登录', '127.0.0.1', '杨源', '2025-07-04 21:51:12');
INSERT INTO `logs` VALUES (223, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 22:05:21');
INSERT INTO `logs` VALUES (224, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 22:16:50');
INSERT INTO `logs` VALUES (225, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 22:16:53');
INSERT INTO `logs` VALUES (226, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 22:16:54');
INSERT INTO `logs` VALUES (227, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 22:33:36');
INSERT INTO `logs` VALUES (228, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 22:33:38');
INSERT INTO `logs` VALUES (229, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 22:46:06');
INSERT INTO `logs` VALUES (230, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 22:46:08');
INSERT INTO `logs` VALUES (231, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 22:50:08');
INSERT INTO `logs` VALUES (232, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 22:50:10');
INSERT INTO `logs` VALUES (233, '景区信息', '修改', '127.0.0.1', '杨源', '2025-07-04 22:53:20');
INSERT INTO `logs` VALUES (234, '景区信息', '修改', '127.0.0.1', '杨源', '2025-07-04 22:55:16');
INSERT INTO `logs` VALUES (235, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 23:03:42');
INSERT INTO `logs` VALUES (236, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 23:03:43');
INSERT INTO `logs` VALUES (237, '景区信息', '修改', '127.0.0.1', '杨源', '2025-07-04 23:04:30');
INSERT INTO `logs` VALUES (238, '景区信息', '修改', '127.0.0.1', '杨源', '2025-07-04 23:04:38');
INSERT INTO `logs` VALUES (239, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 23:10:54');
INSERT INTO `logs` VALUES (240, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 23:10:56');
INSERT INTO `logs` VALUES (241, '景区信息', '修改', '127.0.0.1', '杨源', '2025-07-04 23:13:25');
INSERT INTO `logs` VALUES (242, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 23:21:51');
INSERT INTO `logs` VALUES (243, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 23:21:53');
INSERT INTO `logs` VALUES (244, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 23:30:32');
INSERT INTO `logs` VALUES (245, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 23:30:34');
INSERT INTO `logs` VALUES (246, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 23:35:28');
INSERT INTO `logs` VALUES (247, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 23:35:29');
INSERT INTO `logs` VALUES (248, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 23:38:16');
INSERT INTO `logs` VALUES (249, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 23:38:18');
INSERT INTO `logs` VALUES (250, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 23:40:45');
INSERT INTO `logs` VALUES (251, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 23:40:47');
INSERT INTO `logs` VALUES (252, '景区信息', '新增', '127.0.0.1', '杨源', '2025-07-04 23:45:52');
INSERT INTO `logs` VALUES (253, '景区信息', '修改状态', '127.0.0.1', '杨源', '2025-07-04 23:45:54');
INSERT INTO `logs` VALUES (254, '景区信息', '修改', '127.0.0.1', '杨源', '2025-07-04 23:46:30');
INSERT INTO `logs` VALUES (255, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-07-04 23:46:49');
INSERT INTO `logs` VALUES (256, '更新资讯浏览量', '修改', '127.0.0.1', '花开富贵', '2025-07-04 23:59:00');

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单编号',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `scenic_area_id` int(11) NOT NULL COMMENT '景区ID',
  `scenic_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '景点名称',
  `ticket_price_id` int(11) NOT NULL COMMENT '票价ID',
  `ticket_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '票价类型',
  `ticket_count` int(11) NULL DEFAULT 1 COMMENT '购票数量',
  `amount` decimal(10, 2) NOT NULL COMMENT '订单金额',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `payment_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '支付状态：0-未支付，1-已支付，2-已取消',
  `alipay_trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付宝交易号',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_order_no`(`order_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_payment_status`(`payment_status`) USING BTREE,
  INDEX `fk_soid`(`scenic_area_id`) USING BTREE,
  INDEX `fk_oid`(`ticket_price_id`) USING BTREE,
  CONSTRAINT `fk_oid` FOREIGN KEY (`ticket_price_id`) REFERENCES `ticket_prices` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_soid` FOREIGN KEY (`scenic_area_id`) REFERENCES `scenic_areas` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_uoid` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 67 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of order
-- ----------------------------
INSERT INTO `order` VALUES (66, '2025061917474310009152', 151, 179, '芷江和平湖景区', 25, '和平湖单人票', 1, 88.00, '2025-06-19 17:48:25', 1, '2025061922001425050506336873', '2025-06-19 17:47:44', '2025-06-19 17:48:25');

-- ----------------------------
-- Table structure for scenic_area_pics
-- ----------------------------
DROP TABLE IF EXISTS `scenic_area_pics`;
CREATE TABLE `scenic_area_pics`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scenic_area_id` int(11) NULL DEFAULT NULL COMMENT '景区ID',
  `pic_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片链接（JSON格式存储多个URL）',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片描述',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `scenic_area_id`(`scenic_area_id`) USING BTREE,
  INDEX `scenic_area_pics_ibfk_1`(`scenic_area_id`) USING BTREE,
  CONSTRAINT `scenic_area_pics_ibfk_1` FOREIGN KEY (`scenic_area_id`) REFERENCES `scenic_areas` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 44 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '景区图片表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of scenic_area_pics
-- ----------------------------
INSERT INTO `scenic_area_pics` VALUES (39, 179, '[\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/a27eb561-3d53-43c4-a299-99498de8826f.jpeg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/e96bb595-a410-4c50-b054-ccd5d72b38c7.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/bd9de850-f998-4007-baa5-a476f7186a16.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/b70cf65e-4137-44b8-8388-8af488a74eea.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/2337db49-1680-40b2-a75c-2ea9d1487d0c.jpeg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/3ea2c8fa-a151-4969-9224-f514a0a6bd9c.jpg\"]', '', '2025-06-19 17:37:32', '2025-06-19 17:38:06');
INSERT INTO `scenic_area_pics` VALUES (40, 180, '[\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/f35f5101-4828-469e-b48b-2de72c1817f7.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/e0255e77-2023-46be-9ab8-8448bef4feba.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/1289ee13-2a6b-44f3-abd3-002eecbf2615.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/e0041e7b-91d0-4a1a-a401-2c299f4d0bea.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/4c283e2d-8e85-4ac3-847e-a4c6f55e9254.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/5f8f9bc7-d845-40b7-905b-a9b96356596b.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/fbea062e-a354-4de3-981c-ac67a6bb41d9.jpg\"]', NULL, '2025-06-20 11:25:33', '2025-06-20 11:25:33');
INSERT INTO `scenic_area_pics` VALUES (41, 181, '[\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/7f68adeb-1b52-44c6-b95f-51ee3ecaa568.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/cc3be434-a4b2-45ae-9df6-53f96389b65b.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/cdc8134f-601f-4eaa-81fb-70ff9b160fab.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/b017cba9-92c6-4b9f-8b91-ff2a2afc90a3.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/d7b634e8-59ae-450a-8a08-ecc278bf6bde.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/d9e689d9-74bb-4109-b427-e29eec4f9235.jpg\"]', NULL, '2025-06-20 11:39:32', '2025-06-20 11:39:32');
INSERT INTO `scenic_area_pics` VALUES (42, 182, '[\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/220f13d3-eed9-45b2-8040-e902e1c8d426.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/a7802bc6-9c1a-47c9-9fac-6d5bc3678282.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/2e5af791-17b2-48f7-8d95-aa5fd098c564.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/b695d343-7f35-413d-b28b-241a65489c82.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/d64bab96-f9af-4bfe-a775-e494e26fe9a5.jpg\"]', NULL, '2025-06-20 15:29:50', '2025-06-20 15:29:50');
INSERT INTO `scenic_area_pics` VALUES (43, 183, '[\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/e3cade95-c6d1-441b-9c59-7fa33a433587.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/3675b37b-061e-4967-bdc4-2bbbae1157d9.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/1de14b21-2173-4e21-b208-92fd308b1886.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/95da2f9c-cf4c-4397-93ae-6a5f51f92d63.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/2954a862-52ce-42e9-8257-39dc211d832c.jpg\",\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/1395890e-5ab1-4e8d-8b33-9e04dd48911e.jpg\"]', NULL, '2025-06-20 15:48:13', '2025-06-20 15:48:13');

-- ----------------------------
-- Table structure for scenic_areas
-- ----------------------------
DROP TABLE IF EXISTS `scenic_areas`;
CREATE TABLE `scenic_areas`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '景区名称',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '位置',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '简介',
  `open_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '开放时间',
  `contact_phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `category_id` int(11) NULL DEFAULT NULL COMMENT '景区分类ID',
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `info_status` int(11) NULL DEFAULT 0 COMMENT '景区信息状态：0-草稿，1-已发布',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `category_id`(`category_id`) USING BTREE,
  INDEX `idx_scenic_info_status`(`info_status`) USING BTREE,
  CONSTRAINT `scenic_areas_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `scenic_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 198 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '景区主表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of scenic_areas
-- ----------------------------
INSERT INTO `scenic_areas` VALUES (179, '芷江和平湖景区', '湖南省怀化市芷江侗族自治县鼓楼路与和平路交叉口西南160米', '<h2 id=\"61lia\"><font color=\"#000000\" id=\"xq8ot\">预订信息&nbsp;</font></h2><ul><li>可订今日，今日19:30后可用</li><li>无需预约，高峰期可能排队&nbsp;</li><li>有效期：购买当日起31日内（含）有效</li></ul><h2 id=\"klxqr\"><font color=\"#000000\">&nbsp;随时退&nbsp;</font></h2><ul><li>未使用可随时退款，过期后未使用系统自动发起退款</li><li>&nbsp;一次性购买多份商品时，支持未使用商品部分退款\n\n无需取票\n凭「券码」或「券号」直接入园&nbsp;</li></ul><h2 id=\"x4tqd\"><font color=\"#000000\">&nbsp;适用人群&nbsp;</font></h2><ul><li>每份包含1名成人&nbsp;</li><li>成人：限制身高120厘米（含）至190厘米（含）\n\n使用说明&nbsp;</li><li>入园时间：19:30 - 22:00</li><li>入园地址：鼓楼路与和平路交叉口西南160米&nbsp;</li><li>入园有效期：所选日期当日有效\n- 入园次数：仅可入园1次</li></ul>', '19:30-22:00开放', '0745-6825670', 1, '旅游景点', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/6e55c3bf-7c0b-4e5c-8aa9-b7148c5003ea.jpg', '2025-06-19 17:36:16', '2025-06-20 15:30:42', 1);
INSERT INTO `scenic_areas` VALUES (180, '嘎小黄侗家民族餐厅（龙津风雨桥店）', '芷江镇西街（汇丰宾馆一楼对面）', '<p>- **基本信息**<br/>    - **门店分布**：在芷江有多家门店，如飞虎路一店等，且生意较为火爆，据非遗传承人杨才华介绍，嘎小黄三家门店每天要卖出百只鸭子。<br/>    - **营业时间**：目前没有统一明确的官方公布营业时间，但作为餐饮门店，通常会在午餐和晚餐时间段营业，以满足顾客用餐需求。<br/>    - **菜系特色**：以芷江当地特色美食为主，主打芷江鸭，同时还有小炒牛肝菌、擂椒皮蛋等特色菜品，此外，芷江酸萝卜、芷江鸭肉粉等当地特色小吃也可能会出现在菜单中。<br/>- **菜品分析**<br/>    - **芷江鸭**：作为中国国家地理标志产品，是芷江的代表性美食。嘎小黄家的芷江鸭用料新鲜，鸭肉紧实不肥腻、没有腥味，咸辣适中有嚼劲，烹饪方式以炒居多，符合当地人的口味偏好。<br/>    - **小炒牛肝菌**：是一道美味的下饭菜品，牛肝菌质地鲜嫩，经过炒制后香气四溢，搭配辣椒等调料，味道浓郁，能为食客带来丰富的口感体验。<br/>    - **擂椒皮蛋**：将辣椒烤熟后与皮蛋一起擂碎混合，辣椒的辣味与皮蛋的独特风味相互融合，口感细腻，具有浓郁的地方特色，是一道经典的湘菜凉菜，也是嘎小黄店内的热门菜品之一。<br/>- **市场定位与顾客评价**<br/>    - **市场定位**：主要面向当地居民以及到芷江旅游的游客，提供具有当地特色的美食体验，价格定位适中，适合大众消费。<br/>    - **顾客评价**：在携程等旅游平台上获得了不少游客的好评，顾客普遍认为其菜品味道地道，能够代表芷江的美食文化，服务也比较热情周到，是体验芷江美食的不错选择。<br/>- **品牌发展与影响力**<br/>    - **品牌推广**：通过非遗传承人杨才华等团队成员到广州、深圳等地学习交流，积极宣传推广芷江鸭这道名菜，提升了品牌在大湾区的知名度，也为芷江鸭走向更广阔的市场奠定了基础。<br/>    - **带动作用**：嘎小黄的发展不仅让更多人品尝到了正宗的芷江鸭，也在一定程度上带动了当地养鸭、炒鸭等相关产业的发展，为当地百姓开拓了致富新路子。<br/></p>', '10:00-21:00', '0745-6826977', 3, '餐厅', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/c62d9c29-3d89-4ba5-b073-d2accfc27d91.jpg', '2025-06-20 11:24:37', '2025-06-20 11:25:15', 1);
INSERT INTO `scenic_areas` VALUES (181, '山水大酒店', '芷江县龙津路山水大酒店（沿河路店）', '<p>- 基本概况<br/>    - 地理位置：位于湖南省怀化市芷江侗族自治县龙津路西50米，地处㵲水河畔，毗邻龙津风雨桥和天后宫，距抗日受降纪念馆及太和塔约3公里，距高速公路口约2公里，交通十分便利。<br/>    - 开业与装修时间：酒店开业于2010年，2022年进行了装修，整体环境较新，能够为客人提供舒适的住宿体验。<br/>    - 客房数量：拥有84间客房，能满足不同客人的住宿需求。<br/>- 酒店设施<br/>    - 基础服务设施：提供免费无线WIFI、行李寄存、24小时前台服务、叫醒服务、洗衣服务等，还设有大堂吧、茶室、棋牌室等休闲场所，为客人提供丰富的休闲选择。<br/>    - 餐饮设施：酒店内有餐厅，提供中式自助餐，价格为20元每份，营业时间为每天07：30-09：30。此外，还可提供送餐服务，满足客人在房间内用餐的需求。<br/>    - 会议设施：拥有大中小型的宴会厅及多功能会议室，可承办各类宴席及会议，配备了多媒体演示系统等会议设备，能够满足商务客人的会议需求。<br/>    - 其他设施：酒店设有私人停车场，为自驾的客人提供了便利。同时提供送站、接站、叫车、租车等服务，还设有无障碍设施服务和无障碍客房，体现了酒店的人性化设计。<br/>- 周边环境<br/>    - 旅游景点：出门便是龙津风雨桥，步行可达天后宫、万和鼓楼、芷江文庙等景点，距飞虎队纪念馆、芷江博物馆、中国人民抗日战争胜利受降纪念馆等也较近，方便游客游览芷江的历史文化景点。<br/>    - 餐饮购物：周边有和平国际大酒店中西餐厅、佰家粥铺、龙津食府等众多餐饮场所，还有汇丰购物中心、华盛堂购物中心、步步前超市等，满足客人的餐饮和购物需求。<br/>- 服务品质<br/>    - 前台服务：前台工作人员热情周到，提供24小时营业服务，能够及时为客人解决各种问题，还设有VIP通道入住和快速入住退房服务，节省客人的时间。<br/>    - 特色服务：酒店提供免费接送机服务，对于人生地不熟的游客来说十分贴心，能够给客人留下良好的第一印象。</p>', '11:00-20:30', '0745-6778777', 2, '酒店', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/03ff3663-c1da-4f66-a8b0-92e604353e41.jpg', '2025-06-20 11:39:21', '2025-06-20 11:39:22', 1);
INSERT INTO `scenic_areas` VALUES (182, '芷江天后宫', '芷江三桥附近', '<p>在舞水西岸，与县城隔河相望。清同治八年（1869年）《芷江县志》载：\"乾隆十三年（1748年）福建客民创建。\"占地3700多平方米，现保存建筑面积1970平方米。坐西朝东，南北建耳室，中间三进；戏台、正殿、观音堂，左为财神殿，右为武圣殿和五通神殿，梳妆楼已拆，建消防池。全部建筑结构完整。解放后，驻进电厂、乡政府、财贸学校。建筑上盖保持原状，下部随着需要改装成宿舍、课堂、餐厅。为人交口称赞的是门坊的青石浮雕。</p><p>&nbsp;</p><p>　　坊高10．6米，宽6．3米，重檐歇山顶，门楼形状。两侧雄狮蹲踞，石鼓对峙；顶盖斗拱飞椽，十二金鲤咬脊，葫芦攒尖；左右青石铺地平台，围夔龙、规矩龙栏杆；中间十七级石阶紧接沿河大道。面临滔滔舞水，门坊显得格外雄伟。</p><p>&nbsp;</p><p>　　坊上浮雕，凡95幅。大幅2．62平方米，小幅0．09平方米。鱼龙凤狮，花草木竹，神鬼人仙，形象生动逼真，画面清晰如故。或一幅为一的典，或数幅为一据。华?quot;鱼樵唱和\"与\"耕读为本\"相对，侧柱八幅为\"八仙飘海\"、\"丹凤朝阳\"、\"二龙争珠\"、\"狮子滚绣球\"、\"八王巡天\"、\"魁星点斗\"、\"连升三级\"……大雕细刻，镂空镌深，堪称鬼斧神工。\"五龙拱圣\"中\"天后宫\"三个大字，用笔浑厚圆润；\"武汉三镇\"、\"洛阳桥\"，施刀细腻入微。参观石雕艺术的专家，无不称扬此坊工艺之绝无仅有。</p><p>&nbsp;</p><p>　　1979年，天后宫已公布为县级文物保护单位，1983年，石坊公布为省级文物保护单位。参观者，春夏秋冬，络绎不绝。 浙江嵊泗县天后宫 坐落在金平乡金鸡岙，建于清同治元年(1862年)，1949年《奋进中的嵊泗列岛》载：\"金鸡澳内天后宫庙，殿宇极大，全山共建\"，现尚存前殿，是本县仅存的古建筑。前殿分正堂、左右两偏殿。殿宇整肃，装饰古朴，正门洞壁上方，左右各镌有一幅宗教题材的浮雕。门外左右墙上，各镌刻一幅金鸡奋飞图案，有一定艺术性。(《嵊泗县志》编一建置P17、《嵊泗地名志》卷四风景名胜P208)</p>', '8:30-16:00', '18307427415', 1, '人文古迹', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/73784f8d-c1ad-4771-91e2-5f34d6c3bcc8.jpeg', '2025-06-20 15:29:33', '2025-07-04 21:42:42', 1);
INSERT INTO `scenic_areas` VALUES (183, '芷江桃花溪景区', '湖南省怀化市芷江侗族自治县039县道与709乡道交叉口西南400米', '<p>&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp;芷江桃花溪景区位于芷江侗族自治县芷江镇桃花溪村，与县城相距仅3.5公里，北靠蟒塘溪电站，东临舞水河。这里集休闲度假、文化体验、乡村游玩、餐饮住宿、娱乐休闲等功能于一体，是一处综合性旅游胜地。&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp;&nbsp;</p><p>&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; 景区坐拥㵲水河畔的秀丽风光，河水澄澈如镜，波光流转。146亩的露营基地镶嵌在山水之间，周边山峦连绵，森林覆盖率高达85%，宛如天然氧吧。基地中央景观花道种植数十种花卉，四季繁花不断，春日樱花、桃花灼灼其华，夏日荷花、向日葵亭亭玉立，秋日菊花、桂花馥郁芬芳，处处弥漫着自然的浪漫气息。<br/>               在娱乐体验上，桃花溪景区亮点纷呈。露营场地提供多种轻奢帐篷，内部设施一应俱全，夜晚可枕着虫鸣赏月观星；桃花溪水上世界设有高速滑道、大喇叭、造浪池等刺激项目，还有专为儿童打造的戏水区。沙滩排球区、卡丁车区满足运动爱好者需求，儿童无动力活动区的攀爬架、秋千等设施，为孩子们带来欢乐与成长。<br/>                景区深度融合地域文化特色。桃花溪村90%村民为侗族，景区建筑、装饰融入侗族元素，游客能观赏侗族歌舞，品尝油茶、酸汤鱼等特色美食，参与侗族传统节庆活动。此外，景区内的抗战山留存着防空监视哨所、木质碉堡等遗迹，铭记着敌机被击坠毁的历史，承载着厚重的抗战文化。</p><p style=\"text-align:center;\"><br/><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/91bbe37f-aadf-4dfa-a18d-13e644ee544c.jpg\" width=\"100%\"/><br/>&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; 在配套服务方面，景区交通便捷，除陆路外还开通水上航线，乘船可饱览两岸风光。景区餐厅提供丰富餐饮选择，既有侗族风味美食，也有烧烤、火锅等多样餐食，游客还能体验户外烧烤的乐趣。游客服务中心提供全方位服务，停车场、卫生间等基础设施完善，保障游客出行无忧。<br/>&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp;此外，景区还会定期举办露营音乐节、武侠风团建、腊八节民俗体验、侗语侗歌抗战歌曲培训等特色活动，为游客带来多元的文化娱乐体验。无论是想亲近自然、体验文化，还是享受休闲娱乐，芷江桃花溪景区都将为你带来难忘的旅行回忆。&nbsp;</p>', '9:00-23:00', '0745-6825650', 1, '露营地', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/e5427f11-d54b-456d-8115-2d35cf737f4c.jpg', '2025-06-20 15:48:00', '2025-06-20 15:50:47', 1);
INSERT INTO `scenic_areas` VALUES (184, '芷江茅丛河漂流', '湖南省怀化市芷江侗族自治县056乡道', '<p>&nbsp;茅丛河漂流位于芷江大树坳乡境内，距芷江县城40余公里，怀化80公里，贵州铜仁100公里；这里的农家山庄集农家休闲，田园风光，古树观赏，攀岩探险，原始漂流等为一体的旅游套餐。该漂流溪水晶莹清澈，河道有急有缓，落差较大的河滩就达20多个，两岸奇山相峙，森林茂密，鸟语花香，清山绿水达到了完美和谐的统一。</p><p>&nbsp; &nbsp;茅丛河漂流的起漂点，专门修建了漂槽。这个漂槽，是国内唯一的、全长米的双渠错层漂槽，它起到了加速和刺激的作用。有惊无险，有张有弛，刺激浪漫，追求原始，避暑健身，是茅丛河的特色。漂流全长8公里，途经情侣滩，侗乡吊桥，龙塘，飞来石，虎跳峡，古磷岩，等十多处景点。</p>', '12:30-15:00', '0745-6933555', 1, '水上体验', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/d1447568-e18b-43f7-899f-ee993f481e72.jpg', '2025-07-04 21:35:17', '2025-07-04 21:37:06', 1);
INSERT INTO `scenic_areas` VALUES (185, '三道坑自然保护区', '湖南省怀化市芷江侗族自治县无郎溪乡牛皮寨村', '<p style=\"\">&nbsp; &nbsp; &nbsp; &nbsp; 芷江三道坑景区，地处五郎溪乡，距县城 46 公里，是国家 3A 级旅游景区，宛如一颗镶嵌在武陵山脉间的绿色明珠。景区总面积 13768 公顷，90% 的森林覆盖率，让这里成为名副其实的 “天然氧吧”，漫步其中，清新空气沁人心脾，令人心旷神怡。</p><p>&nbsp; &nbsp; &nbsp; &nbsp; 踏入景区，山峦叠嶂，10 多条溪流穿梭其中，孕育出 50 余处形态各异的瀑布。最为壮观的当属三道坑百米高瀑布，水流自高空倾泻而下，如银河落九天，轰鸣声震耳欲聋，溅起的水花在阳光下折射出七彩光芒；飞龙瀑布宛如一条银色巨龙腾空而起，身姿矫健；虎啸瀑布似猛虎怒吼，气势磅礴，每一处瀑布都展现着大自然的雄浑力量。</p><p>&nbsp; &nbsp; &nbsp; &nbsp; &nbsp;溪谷沿途，景观独特迷人。横生桥古朴典雅，静静横跨溪流之上，成为连接自然与人文的纽带；情人岩形似相拥的恋人，流传着动人的爱情传说，吸引无数情侣前来打卡；夫妻树相依相偎，根系缠绕，见证岁月变迁；万缕根从悬崖垂下，坚韧顽强，彰显生命的不屈。</p><p>&nbsp; &nbsp; &nbsp; &nbsp;这里更是生物多样性的宝库，55 种国家级重点保护野生植物，如南方红豆杉、鹅掌楸在此生长，湖南地方重点保护植物也达 23 种。29 种二级以上国家级保护动物，像白冠长尾雉、中国小鲵在此栖息繁衍，构成生机勃勃的生态画卷。无论是想避暑休闲，还是探索自然奥秘，三道坑景区都将带给你难忘的体验。</p>', '开放时间请联系景区', '17775920478', 1, '自然景观', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/f2e80ac9-6c23-40e9-a75f-38a451a66bd1.jpg', '2025-07-04 22:05:21', '2025-07-04 22:16:54', 1);
INSERT INTO `scenic_areas` VALUES (186, '日月湖康乐谷', '湖南省怀化市芷江侗族自治县320国道国侗文化城', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;芷江侗文化城坐落于芷江侗族自治县象狮坡省级森林公园内，距怀化市中心仅6公里 ，西距芷江抗战胜利受降纪念馆20余公里，南依舞水河，北靠湘黔铁路与320国道，优越的区位与便捷交通，使其成为游客纷至沓来的旅游佳地。景区占地3500亩，阳光倾洒、松林繁茂、溪流潺潺、草滩如茵，共同绘就了一幅独特而秀美的自然图景。<br/><br/>	&nbsp;&nbsp;&nbsp;&nbsp;作为国家2A级景区，这里围绕侗民族文化主题精心打造，是一座集民俗风情、现代娱乐、度假休闲、森林观光为一体的旅游大观园 。踏入其中，侗族特色建筑群定会令你眼前一亮。高达70米的侗族鼓楼巍峨耸立，它不仅是侗文化城的标志性建筑，更是国内最高的侗族鼓楼，彰显着侗族人民高超的建筑技艺；多功能风雨桥横跨溪流，桥身雕梁画栋，既可供行人遮风避雨，又承载着深厚的侗族文化内涵，漫步其上，仿若穿越千年，感受侗族先辈的智慧与匠心。<br/><br/>	&nbsp;&nbsp;&nbsp;&nbsp;在侗族风情游览区，你能深入体验到原汁原味的侗族风情。穿上绚丽多彩的侗族服饰，跟着热情好客的侗家阿哥阿妹，一同吹奏悠扬的芦笙，唱响动人的侗族大歌，品尝清甜的侗乡米酒与太婆茶。夜幕降临，参与热闹非凡的合拢宴，众人围坐长桌，边歌边舞，共享美食，在欢声笑语中感受侗族人民的豪爽与热情 。<br/><br/>	&nbsp;&nbsp;&nbsp;&nbsp;文化城内的中国侗文化博物馆，系统展示着侗族的历史变迁、民俗文化、艺术传承等内容，馆内丰富的藏品与详实的史料，是了解侗族文化的一扇窗。民俗饮食一条街汇聚了腌鱼、腌肉等侗乡特色美食，让你大饱口福；民族工艺一条街里，侗族刺绣、竹编、木雕等手工艺品琳琅满目，每一件都凝聚着侗族工匠的心血与创意 。<br/><br/>	&nbsp;&nbsp;&nbsp;&nbsp;此外，景区内还设有日月湖旅游度假区、水上乐园、民族文化广场、斗牛场等近20个景点，无论你是想在炎炎夏日投身水上乐园的清凉怀抱，还是在民族文化广场欣赏侗族歌舞表演，亦或是在森林中漫步吸氧，享受静谧时光，芷江侗文化城都能满足你的需求，带给你一段难忘的侗族文化探索之旅。&nbsp;</p>', '09:00-21:00开放', '15874537773', 1, '旅游景点', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/9f0db6e0-cc94-45c9-adee-e95d538da969.jpg', '2025-07-04 22:16:50', '2025-07-04 22:16:53', 1);
INSERT INTO `scenic_areas` VALUES (187, '飞虎队纪念馆', '湖南省怀化市芷江侗族自治县解放路', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;17年3月启动飞虎队纪念馆改扩建工程，17年9月完工并对外开放。馆名由陈纳德将军夫人陈香梅女士亲笔题写，主题展览《虎啸长空》全面反映飞虎队从创建到发展、结束整个过程，是目前中国国内规模大、资料多、内容丰富、文物多的飞虎队专题纪念馆；展览囊括了东方主战场、“飞虎”将军来华、“飞虎”展翅翱翔、“飞虎”长空制胜、英烈墙、“飞虎”彪炳史册六部分，馆内首次面向全球公布882名中国籍航空烈士名单，将其与2193名牺牲的美籍飞虎队员名单一同镌刻在英烈墙上，供世人瞻仰缅怀。</p><p>&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;飞虎队纪念馆占地63亩，2005年建成并对外开放。原中美空军联队俱乐部、供电房、总机房和中美空军联队指挥塔等二战遗址至今保存完好。完整、详实的飞虎队援华作战文献资料、历史照片、实物真实再现了飞虎队在中国抗战期间的英雄事迹和生活场景，成为维系中美友谊，推动国际和平的桥梁和纽带。2014年9月被国务院公布为首批抗战纪念设施、遗址，2016年被列入全国红色旅游经典景区。</p>', '09:00-17:00', '18074505858', 1, '红色景点', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/77822386-979c-4d37-a003-61995b9a631c.jpg', '2025-07-04 22:33:36', '2025-07-04 23:04:38', 1);
INSERT INTO `scenic_areas` VALUES (188, '中国人民抗日战争胜利受降纪念馆', '湖南省怀化市芷江侗族自治县七里桥村', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;中国人民抗日战争胜利受降旧址位于湖南省芷江侗族自治县芷江镇七里桥村，是中国人民接受侵华日军投降之地。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;“八年烽火起卢沟，一纸降书落芷江”。1945年8月15日，日本政府宣布无条件投降，8月18日，中国政府在湖南芷江成立了日本投降签字典礼筹备处，8月21日至23日，中国政府在芷江举行了震惊中外的中国战区受降典礼，办理了百万侵华日军投降具体条款，日本投降代表在此献交了侵华日军兵力分布图，接受了载有各战区日军投降详细规定的备忘录。随后，中国战区受降全权代表何应钦在芷江20天内，指挥部署了全国16个受降区和101处缴械点的受降事宜，签发24份备忘录，史称“芷江受降”。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;馆内主题展览《胜利的见证——中国人民抗日战争芷江受降史实陈列》由“胜利的见证”“历史选择芷江受降”、“芷江受降”、“全国受降”、“彪炳青史的受降城”及《胜利的见证——芷江受降》专题影视厅6个部分组成。展出珍贵历史图片675幅，文献资料127件，历史文物278件，原始视频、音频资料35′27″。被誉为国内首 家“抗战胜利受降博览窗”。</p><p>&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;受降旧址于1985年正式对外开放，主要包括受降纪念坊、中国战区受降旧址（中国战区受降典礼会场旧址、中国陆军总司令部旧址、何应钦办 公室旧址）、受降专题史料陈列展馆、兵器陈列馆、受降亭等纪念性构筑物和少量辅助建筑物。</p><p>&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;\"芷江受降”宣告了日本帝国主义灭亡中国的美梦彻底破产，写下了中国近现代史上洗雪百年国耻，抵御外敌入侵首次最光辉的一页。</p><p>&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;为纪念“芷江受降”这一史实，1946年中国政府在中国战区受降地芷江修建代表抗战胜利的标志性建筑物——受降纪念坊。该坊为华夏大地上唯 一 一处纪念抗战胜利的标志性建筑物，是世界反法西斯战争取得胜利的重要历史见证，被誉为“中国凯旋门”之美称。坊体为三门四柱牌坊式建筑，高11.52米，宽13.37米，厚1.4米，呈“血”字造型，寓意中国的抗日战争胜利是3500万军民用鲜血和生命换来的，警示后人要牢记历史，珍爱和平，坊上镌刻有国民政府要员亲笔题联、题额共12幅以及“芷江受降纪念坊”223字铭文。</p>', '09:00-16:30', '0745-6859677', 1, '红色景点', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/9cb67961-b8b2-4a67-8ae4-7f3d03c77101.jpg', '2025-07-04 22:46:06', '2025-07-04 23:04:30', 1);
INSERT INTO `scenic_areas` VALUES (189, '湖南抗日战争纪念馆', '湖南省怀化市芷江侗族自治县七里桥村', '<p>&nbsp; &nbsp; &nbsp; &nbsp;芷江和平园位于中国人民抗日战争胜利受降名城——芷江七里桥，占地面积175亩。园内建有胜利塔、景观回廊、胜利广场、橄榄湖、抗战胜利主题雕塑等。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;胜利塔是中华和谐与和平的标志性建筑，由已故全国人大常委会副委 员长、华夏文化纽带工程组委会主 任委员程思远先生于1995年提出并倡议。经国务院批准在芷江修建的，是华夏文化纽带工程组委会“立文化标志、建精神家园”主题活动的重点工程。主体建筑由清华大学建筑设计院设计，上下五层，塔体高约53.99米，建筑面积为10532平方米，为一座上塔下殿的传统官式建筑风格高塔建筑，塔基部设有地上两层与地下一层，为方形现代建筑，以这座方形现代基底建筑为衬托，中央向上隆起的是一座三层四檐八角形屋顶的传统官式建筑风格的高塔，塔基为方形，其外环绕一条圆形水带，形成外圆内方的平面格局。塔底层方形平面四周为传统周匝副阶式的廊子，四面设门。此建筑较好的表现了中国传统观念上圆下方、外圆内方的理念和天地和合、阴阳和合、万物和合的思想。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;湖南抗日战争纪念馆《中流砥柱 血肉长城》主题展览，将为我们更好地铭记历史、缅怀先烈、珍视和平、警示未来，拓展新的空间。这也是我们研究、传播抗战文化，弘扬社会主义核心价值观的重要平台，芷江和平园，必将成为爱国主义和革命传统教育的重要阵地。为湖南省纪念抗日战争最 大的综合性纪念馆。</p>', '09:00-17:00', '0745-6839343', 1, '红色景点', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/598f2650-dd5b-4ba2-a79f-8d75bef6f174.jpg', '2025-07-04 22:50:08', '2025-07-04 22:50:10', 1);
INSERT INTO `scenic_areas` VALUES (190, '芷江龙津风雨桥', '湖南省怀化市芷江侗族自治县前进路13号附近', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;芷江龙津风雨桥，为古沅州外八景之一，是世界上最长的侗乡风雨桥。2000年12月，上海大世界基尼斯总部授予该桥为“大世界基尼斯之最。”这座被誉为“三楚西南第一桥”的建筑瑰宝，静静横跨在芷江舞水河之上，宛如一条长虹卧波，不仅是芷江的标志性建筑，更是侗族建筑艺术与历史文化的璀璨结晶。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;龙津风雨桥始建于明代万历十九年（1591年），由名僧宽云带头募捐修建，历经四百余年岁月沧桑，多次修缮重建，见证了芷江的兴衰变迁。它全长246.7米，宽12.2米，桥身采用全木质结构，无一钉一铆，仅靠榫卯衔接，展现出侗族工匠精湛绝伦的技艺。整座桥由桥墩、桥身、桥廊、桥亭组成，桥墩以青石筑成，坚固沉稳；桥身宛如巨龙，气势恢宏；桥廊两侧设有栏杆与长凳，可供行人休憩观景；桥亭飞檐翘角，造型别致，既有侗族鼓楼的神韵，又融入了汉族建筑的风格，体现了多民族文化的交融。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;在历史的长河中，龙津风雨桥承载着重要的交通与商贸功能，曾是湘黔古道上的重要枢纽，商贾云集，热闹非凡，见证了无数的货物往来与文化交流，也留下了众多动人的故事。如今，它依然是当地百姓日常通行的要道，更是传播侗族文化的重要窗口。漫步桥上，两侧店铺林立，摆满了侗族刺绣、银饰、竹编等特色手工艺品，弥漫着浓郁的民族风情；耳边不时传来侗族大歌的悠扬旋律，让人仿佛穿越时空，沉醉在侗族的历史与文化之中。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;每当夜幕降临，华灯初上，龙津风雨桥在灯光的映照下更显璀璨夺目。五彩的灯光勾勒出桥身的轮廓，倒映在波光粼粼的舞水河中，如梦如幻。此时的风雨桥，既是游客拍照打卡的胜地，也是当地人休闲娱乐的好去处，桥上人来人往，欢声笑语，尽显这座古桥的生机与活力。无论你是对历史文化感兴趣，还是想领略独特的民族风情，芷江龙津风雨桥都值得你驻足欣赏，感受它跨越数百年的魅力。&nbsp;<br/></p>', '全天开放', '15526138468', 1, '人文古迹', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/a4bebe02-1200-4dbe-89c0-9b88ca5237e2.jpg', '2025-07-04 23:03:42', '2025-07-04 23:13:25', 1);
INSERT INTO `scenic_areas` VALUES (191, '芷江和平国际酒店', '湖南省怀化市芷江侗族自治县北正街32号', '<p>服务设施<br/>- 停车场 免费<br/>  - 位置：酒店内<br/>  - 提供：公共停车场<br/>  - 预订方式：需要预定<br/>- 接机服务<br/>  - 是否需要预约：是<br/>  - 接送方式：专车<br/>  - 车型品牌：丰田<br/>- 接站服务<br/>  - 是否需要预约：是<br/>  - 接送方式：专车<br/>  - 车型品牌：丰田<br/>- 前台<br/>  - 24小时前台</p>', '全天开放', '0745-6845199', 2, '酒店', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/f7698fd0-df9a-41d3-932e-7ccee5ea45d3.jpg', '2025-07-04 23:10:54', '2025-07-04 23:10:56', 1);
INSERT INTO `scenic_areas` VALUES (192, '侗古佬酸萝卜（总店）', '湖南省怀化市芷江侗族自治县和平路与鼓楼路交叉口芷江镇湘运车站门面', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;踏入芷江，街巷间弥漫的酸香气息，定会将你引入侗古佬酸萝卜店。这家坐落于芷江汽车站旁的小店，承载着独特风味与深厚文化，是当地当之无愧的 “网红” 名店。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;2021 年，“芷江侗古佬酸萝卜” 被列入《怀化市第六批非物质文化遗产代表性名录》，这一荣誉背后，是店主张艳艳坚守传统的匠心。张艳艳作为 “芷江酸萝卜制作技艺” 怀化市级非遗传承人，始终秉持传统老坛发酵手工艺，拒绝机器介入，只为呈现原生态的脆爽口感。在她手中，每一根酸萝卜都历经时光雕琢，从精心挑选的本地优质白萝卜，到经雪水熬煮、自然发酵而成的珍贵 “母水”，再到入坛发酵，过程严格遵循传统，夏天 24 小时、冬天一个礼拜，精准把控时间，只为让萝卜充分吸收母水精华，酝酿出地道风味。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;侗古佬酸萝卜的独特之处，还在于配方的创新。出坛后的酸萝卜，添加冰糖增添清甜，柠檬赋予清新果酸，野山椒与小米椒巧妙搭配，释放鲜辣滋味，祖传秘制的油辣椒更是点睛之笔，让酸、甜、辣、鲜在舌尖交织碰撞，层次丰富，开胃解腻，引得无数食客欲罢不能。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;店铺虽不大，却总是门庭若市。过往游客与本地居民纷至沓来，店内酸萝卜整齐码放，色泽诱人。除堂食外，侗古佬酸萝卜紧跟时代潮流，构建线上销售平台，线上线下同步发力，将这一口芷江味道送往全国各地，慰藉游子乡愁。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;若你来到芷江，务必走进侗古佬酸萝卜店，品尝这份传承与创新兼具的非遗美味，让舌尖在酸甜辣爽间，感受芷江的独特魅力与悠悠历史。</p>', '07:00-22:00', '0745-6839710', 3, '小吃', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/2fb0da2b-b3f3-4326-8f0e-c91e167705c3.jpg', '2025-07-04 23:21:51', '2025-07-04 23:21:53', 1);
INSERT INTO `scenic_areas` VALUES (193, '郎州府-曾氏粉馆', '湖南省怀化市芷江侗族自治县北正街', '<p>芷江特色店铺之一，有芷江鸭粉等特色</p>', '07:00-23:00', '13397699250', 3, '美食', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/de4f4b1a-7f87-4be8-ad55-e5fbfdf7e5bf.jpg', '2025-07-04 23:30:32', '2025-07-04 23:46:30', 1);
INSERT INTO `scenic_areas` VALUES (194, '体育场的乱七八糟', '湖南省怀化市芷江侗族自治县烈士巷59号第二家老店', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;在芷江热闹的街头巷尾，藏着一家颇具传奇色彩的小店 —— 乱七八糟。这家店铺虽名字随意，却凭借独一无二的美味，成为了当地人和游客心中的美食地标，每天门庭若市，烟火气十足。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;“乱七八糟” 之名，源于店内丰富多样的美食组合。这里主打特色凉拌菜，将荤与素、酸与辣、脆与糯奇妙融合。牛肉、牛肚等新鲜荤菜，搭配黄瓜、豆皮、海带等清爽素菜，看似杂乱无章，却在秘制调料的调和下，碰撞出令人惊艳的味蕾盛宴。而这份独特风味的关键，在于店铺传承多年的独家酱料配方。店家精选数十种香料，历经多道工序精心熬制，醇厚的酱香中透着恰到好处的香辣，浓郁却不腻口，让每一口凉拌菜都鲜香入味，令人回味无穷。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;为保证菜品新鲜可口，店铺坚持每日采购最新鲜的食材。清晨，老板便穿梭于当地菜市场，严格挑选品质上乘的肉类和蔬菜，回到店里后，又马不停蹄地清洗、切配、卤制、凉拌，每一个环节都亲力亲为、一丝不苟。无论是爽脆弹牙的牛肚，还是鲜嫩多汁的牛肉，亦或是吸饱酱汁的蔬菜，口感都无可挑剔，满满都是诚意。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;走进乱七八糟店铺，不大的空间里总是挤满了食客。墙上斑驳的痕迹，记录着岁月的流逝；简陋却干净的桌椅，承载着无数人的美食记忆。店铺不仅吸引了本地老饕们日复一日前来光顾，更凭借口口相传的好口碑，引得八方游客慕名而来。许多人吃完后，还会打包几份带走，让这份芷江独有的美味，能与亲朋好友一同分享。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;若你来到芷江，千万不要被 “乱七八糟” 这个名字迷惑，一定要走进这家宝藏店铺，尝一尝这看似 “杂乱” 却无比美味的凉拌菜，感受它用味道书写的独特魅力，相信定会让你不虚此行。</p>', '07:00-22:00', '18274584566', 3, '快餐', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/c019fe09-8eb1-470a-b251-693b53a00b63.jpg', '2025-07-04 23:35:28', '2025-07-04 23:35:29', 1);
INSERT INTO `scenic_areas` VALUES (195, '芷江鸭', '湖南省怀化市芷江侗族自治县', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;芷江鸭是我县的一大传统基础产业，已初步形成了加工企业+基地+农户的格局。芷江鸭已获得国家地理标志，芷江鸭相对饲养周期较长，室外放养，其肉质较好，深受消费者的喜爱。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;2013年全县芷江鸭存笼127万羽、出笼560万羽。芷江鸭养殖主要分布的乡镇为芷江镇、岩桥、竹坪铺、麻缨塘等，占全县年出笼量的60%。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;芷江和翔鸭业有限公司为省级龙头企业，主营芷江鸭加工，年加工能力200万羽，年销售收7000多万元。公司主要产品有芷江炒鸭、芷江口味鸭、分割鸭肉、酱板鸭、老鸭煲、鸭腿、礼盒三件宝等制品60多种。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;芷江民丰农牧实业有限公司是市级龙头企业，公司按照“公司+基地+农户”的产业化之路运营，主要从事芷江鸭养殖，旗下的宏鑫畜禽养殖专业合作社，积极探索和推广“EM生态菌发酵床”实现零排放养殖，年出栏芷江鸭达160万羽，已通过无公害农产品认证。</p>', '', '15088788335', 4, '', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/a92f530f-f60f-414c-bdc0-4f9ac3d0af12.jpg', '2025-07-04 23:38:16', '2025-07-04 23:38:18', 1);
INSERT INTO `scenic_areas` VALUES (196, '芷江白蜡', '湖南省怀化市芷江侗族自治县', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;芷江白蜡即虫白蜡，国际上称中国蜡，在工业、军事、航空上有极其广泛的用途。芷江历来就有“白蜡之乡”的美称。每年的八月，白蜡林丰产的时候，远远望去犹如皑皑白雪，“侗乡八月雪”的美誉由此而来。芷江的自然气候、地理条件，均宜白蜡生产，早在明万历年间，就有“年产白蜡几百担”的记载。1942年《湖南白蜡调查》载：湖南产蜡之区，首推芷江。</p><p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;芷江生产的白蜡，色白，表面光滑有光泽，无明显杂质，断面致密呈马牙状，质硬而脆，有浓蜡香味，其熔点、酸值、皂化值、磺值、苯不溶物等多项指标均高于林业部所颁布的米白蜡标准。如今芷江的白蜡年产量占全国总产量的二分之一。</p>', '', '', 4, '特色', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/943bfb35-39bf-40da-ae50-b2e78db995b5.jpg', '2025-07-04 23:40:45', '2025-07-04 23:40:47', 1);
INSERT INTO `scenic_areas` VALUES (197, '芷江酸萝卜', '湖南省怀化市芷江侗族自治县', '<p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;在芷江的美食版图中，酸萝卜无疑是浓墨重彩的一笔，它不仅是街头巷尾随处可见的特色小吃，更是承载着当地百姓生活记忆与饮食文化的标志性美食。<br/>芷江酸萝卜的制作工艺传承悠久，充满智慧。当地人精选本地优质白萝卜，其肉质紧实、水分适中，为酸萝卜的绝佳口感奠定基础。制作时，先将萝卜切成粗细均匀的条或片，随后放入特制的 “母水” 中发酵。这 “母水” 堪称酸萝卜美味的灵魂，是用雪水熬煮，再经自然发酵而成，其中蕴含着丰富的微生物菌群，能赋予萝卜独特的酸爽风味。发酵过程中，时间把控极为关键，夏天约 24 小时，冬天则需一个礼拜，确保萝卜充分吸收母水精华，变得脆嫩多汁。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;如今，芷江酸萝卜在传统工艺基础上不断创新。出坛后的酸萝卜，会加入冰糖增添清甜，柠檬赋予清新果酸，野山椒与小米椒巧妙搭配带来鲜辣刺激，祖传秘制的油辣椒更是点睛之笔。酸、甜、辣、鲜多种滋味在舌尖交织碰撞，层次丰富，咬上一口，“嘎吱” 一声脆响，瞬间开胃解腻，令人欲罢不能。<br/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;在芷江，酸萝卜的吃法多样。既可作为餐前小菜，刺激食欲；也能搭配米粉，为平淡的米粉增添酸爽口感；还可作为逛街时的解馋小食，边走边吃，感受独特风味。无论是街边小店，还是老字号店铺，酸萝卜总是人气爆棚，深受本地居民喜爱，更吸引着无数游客慕名品尝。许多人品尝后，还会购买真空包装的酸萝卜，将这份芷江味道带回家，与亲朋好友一同分享，让更多人领略到芷江酸萝卜的独特魅力。<br/></p>', '', '', 4, '小吃', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/7768ac69-d543-456d-960f-08397178108b.jpg', '2025-07-04 23:45:52', '2025-07-04 23:45:54', 1);

-- ----------------------------
-- Table structure for scenic_category
-- ----------------------------
DROP TABLE IF EXISTS `scenic_category`;
CREATE TABLE `scenic_category`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '景区分类的主键ID，自增',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '景区分类名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '景区分类表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of scenic_category
-- ----------------------------
INSERT INTO `scenic_category` VALUES (1, '热门景点');
INSERT INTO `scenic_category` VALUES (2, '酒店民宿');
INSERT INTO `scenic_category` VALUES (3, '美食推荐');
INSERT INTO `scenic_category` VALUES (4, '特色产品');

-- ----------------------------
-- Table structure for scenic_info
-- ----------------------------
DROP TABLE IF EXISTS `scenic_info`;
CREATE TABLE `scenic_info`  (
  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '资讯id',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '封面',
  `infoTitle` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资讯标题',
  `infoAbstract` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文章摘要',
  `author` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '作者',
  `pageview` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量/阅读',
  `source` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文章来源',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文章内容',
  `createtime` datetime(6) NULL DEFAULT NULL COMMENT '创建时间',
  `infoStatus` int(11) NOT NULL DEFAULT 1 COMMENT '是否发布(0为不发布，1为发布）',
  `infoType_id` int(11) NOT NULL COMMENT '资讯分类id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `scenic_info_infoType_id_2ba69cb1`(`infoType_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 58 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of scenic_info
-- ----------------------------
INSERT INTO `scenic_info` VALUES (53, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/2d64acb0-7298-4595-967a-47e36bc64c72.png', '福地怀化·康养季｜漫步“三江一湾” 聆听怀化絮语', '漫步“三江一湾”  聆听怀化絮语', '怀化日报全媒体记者 李青青', 6, '怀化新闻网', '<p>悠悠沅水携五溪入怀，唱响了一段水写的历史赞歌。赞歌里有安江、洪江、芷江、榆树湾等古城古镇古村的灿烂与辉煌。<br/></p><section></section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/c65b444f-dd1a-4ca4-88e5-d6acb2e333f7.png\" style=\"max-width:100%;\" contenteditable=\"false\"/><p>（千里沅江 资料图）</p><p>相传，“沅有芷兮澧有兰”，芷江因此得名。洪江的‌“洪”暗喻两江交汇的浩荡水势。而沅水流至安江流速趋缓，寓意“安宁”，便有了安江。更传神的是，舞水河一路奔腾流淌，到了现在的舞水一桥和三桥地段，犹如“悬崖勒马”般猛然回头，产生了“回水倒流”的奇特景象。而在这一“弯”处的岸边，几株古老的榆树屹立，因此，人们将这个因榆树而得名的“弯”，命名为榆树湾。‌</p><p>这些地名不仅承载着地理印记，更折射出沅水流域的商贸与文化脉络。</p><p>近年来，怀化以“福地怀化”为定位，以“一粒种子 改变世界——中国·怀化”为形象，以“怀化，一个怀景怀乡怀味的地方”为内涵，大力打造“安江农耕-黔阳古城-洪江古商城”旅游金三角世界级农耕文化旅游名片，建设鹤中芷区域性文旅消费中心。当游客踏访“三江一湾”，关于怀化的印记便逐渐清晰起来。</p><p><strong>安江</strong><strong>：</strong><strong>一粒种子</strong><strong>，</strong><strong>改变世界</strong></p><p>“上下七千年，古今两神农。”安江镇孕育了绚烂多姿的农耕文化。</p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/13e6b837-bd30-465b-ac99-487c78593ca0.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p>&nbsp; &nbsp; &nbsp;（高庙遗址博物馆 怀化日报全媒体记者 李青青 摄）</p><p>安江镇境内的全国重点文物保护单位高庙遗址，是2005年中国十大考古新发现之一，其中发掘的碳化稻谷粒，将稻作文明推至距今7800。</p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/ba454b0b-eebf-4354-ad62-c6f6967577ad.jpg\"/><br/></p><p>（安江农校纪念园饱饭碑）</p><p>无独有偶，与高庙遗址隔江相望的安江农校纪念园，“杂交水稻之父”袁隆平院士在这里从事教学及杂交水稻研究长达37年。</p><p><br/><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/13bc5af5-d300-4d09-aa54-f647082aa0fa.jpg\"/><br/></p><p>（杂交水稻发源地博物馆 &nbsp;全媒体记者 李青青 摄）</p><p>安江依托独特的历史文化资源，建设高庙遗址博物馆、杂交水稻发源地博物馆，并以“一园一苑”为核心，培塑高庙遗址考古公园和杂交水稻发源地博物苑两大片区，高质量打造安江农耕文化旅游区，擦亮农耕文化旅游名片。</p><p>在这里，不仅能探“稻”寻源，行至大畲坪·白陶岭时，还能逛各种美食城、奇石博物馆、工业遗存博物馆、航天种子馆、隆平书店等，享受到宛如墨画般的悠然生活。</p><p><strong>洪江</strong><strong>：千里沅江双古城</strong></p><p>“一个包袱一把伞，来到洪江当老板。”从安江溯沅水而上，至巫水交汇处，留存下一座因水而兴的千年古城——洪江古商城。</p><br/><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/0f0ef16a-2490-4a25-a3f9-e149edfd31f9.jpg\"/><br/><p>（洪江古商城 全媒体记者 李青青 摄）</p><p>在这里，药号、油号、会馆、商行、巨商宅第等古建筑林立，蕴藏着深厚商道文化的商业警语、楹联壁画镌刻等随处可见。</p><p>洪江古商城是全国重点文物保护单位，国家4A级旅游景区，现完好地保存着明清及民国时期的会馆、钱庄、报社、烟馆等古建筑380余栋，总面积达30多万平方米，被誉为“中国第一古商城”“资本主义萌芽时期的活化石”。</p><p>备受世人推崇的是，洪江古商城形成了“以重义轻利的诚信坚守、敢为人先的创新追求、和谐共生的发展理念、心忧天下的家国情怀”为核心的洪商文化。</p><p>一条沅江，串起洪江古商城和洪江市黔阳古城两座历史古城。</p><p>沿沅水继续逆行，仅半小时航程，在舞水汇入沅水处，看到一片古建筑群，便是洪江市黔阳古城。</p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/6485cd31-d137-4363-b92a-a3b8347356be.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p>&nbsp; &nbsp; &nbsp;（洪江市黔阳古城 杨锡建 摄）</p><p>这片约0.85平方公里的古城，距今已有2200多年，保存了明清、民国时期的数百栋建筑，是湘西地区明清时期的典型代表。2013年，黔阳古建筑群成为全国重点文物保护单位。</p><p>这座古城留下了不少文人墨客的佳话，在古城外沅水之畔的芙蓉楼，是全国重点文物保护单位，唐代诗人王昌龄在此留下了“洛阳亲友如相问，一片冰心在玉壶”的千古佳句。</p><p>走进黔阳古城，踩着老街的石板路，沿着斑驳的古墙，一路品味市井烟火气。在文创咖啡馆，古典与现代交相辉映；黔阳剪纸、黔阳竹编、辰河棕编、十里窑侗陶等穿越千年的非物质文化遗产，散发着古韵芳香……</p><p><strong>芷江：一纸降书落芷江</strong></p><p>全面抗战起卢沟，一纸降书落芷江。1945年8月21日，日本降使今井武夫一行飞抵芷江，交出侵华日军兵力分布图，签署了投降备忘录。作为日本投降重大历史事件见证地，芷江以胜利之城享誉中外。</p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/3e8e7725-ab04-47d7-8813-8c1bf69212e3.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p><p>（芷江受降纪念坊）</p><p>位于七里桥的中国人民抗日战争胜利受降旧址，“血”字造型的受降纪念坊，是华夏大地唯一纪念中国抗日战争胜利受降的标志性建筑，以中国的“凯旋门”著称于世。</p><p>中国人民抗日战争胜利受降纪念馆运用丰富的历史文献资料和现代科技展示手段，生动再现了芷江受降的场景。目前，馆里收藏着3000多件珍贵的抗战文物和资料。飞虎队纪念馆则再现了飞虎队在中国抗战期间的英雄事迹和生活场景。</p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/30b9dfd7-604a-4ba6-90fa-72cd344b94ee.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p><p>&nbsp; &nbsp; &nbsp;（龙津风雨桥夜景 全媒体记者 李青青 摄）</p><p>芷江是中国五个侗族自治县之一，侗族风情独具魅力。来到芷江，不容错过的还有龙津风雨桥。该桥全木架构无钉铆，气势宏大，始建于明万历十九年，历经多次修复和重建，是中国侗族地区极具特色的建筑之一。登上风雨桥观赏亭，舞水两岸四面风光尽收眼底。</p><p><strong>榆树湾：从小镇到对外开放前沿</strong></p><p>“一条老木楼，烧一袋烟走通头，三个人吵架满街听得见，三千多居民散住在山窝的小集镇。”在沈从文一篇名为《怀化镇》的小文里，这样描述榆树湾的生活场景。</p><p>然而，时光荏苒，如今的榆树湾已经发生了翻天覆地的变化。</p><p>1972年湘黔铁路通车、1978年枝柳铁路通车之后，怀化从一个不知名的小镇迅速跃升为全国性综合交通枢纽城市，被誉为“火车拖来的城市”。</p><p>近年来，依托怀化国际陆港，怀化更是从一座不沿边、不靠海、不临江的内陆山城，一跃成为对外开放的前沿。</p><p>沧桑巨变，辉煌再续。</p><p>今年9月，怀化将承办（2025年秋季）第五届湖南旅游发展大会。主城区鹤城区借力筹备第五届湖南旅发大会，重点规划打造“一轴三点”城市文旅会客厅，全方位展现怀化厚重文化和绚丽风光。</p><p>天问岛（屈原文化公园）项目，将通过3D数字技术塑造屈子文化新场景新业态。榆树湾文旅商综合体项目，将以独特烟火气息展示怀化生活风貌。国际陆港东盟集项目，将聚焦东盟风情、国际元素，让游客在怀化就能领略世界的缤纷多彩。</p><p>漫步“三江一湾”，聆听怀化絮语，更生文旅新景期盼！</p>', '2025-06-19 10:41:54.494000', 1, 13);
INSERT INTO `scenic_info` VALUES (54, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/c363aa29-fb9f-4d74-90a3-35751f0c834c.png', '喜报｜和平国际酒店、维也纳国际酒店斩获多项行业殊荣！', '湖南省旅游饭店协会第七届一次会员代表大会在长沙举行', '海   洋', 12, '芷江文旅', '<section style=\"text-align:center;\"><section><section><p>6月11日，湖南省旅游饭店协会第七届一次会员代表大会在长沙举行。本次大会对2024年度湖南旅游饭店行业表现突出的单位和个人进行表彰，芷江多家酒店及从业人员脱颖而出，载誉而归。</p><p><br/></p></section><section><p><strong><font color=\"#c24f4a\">凭借卓越的服务品质</font></strong></p><p><strong><font color=\"#c24f4a\">芷江和平国际酒店荣获<br/></font></strong></p><p><strong><font color=\"#c24f4a\">“2024湖南最受宾客喜爱酒店”</font></strong></p><p><strong><font color=\"#c24f4a\">朱登科同志获“创新经理人”称号</font></strong></p><p><strong><font color=\"#c24f4a\">芷江维也纳国际酒店</font></strong></p><p><font color=\"#c24f4a\"><strong>唐娟同志获“岗位明星”称号</strong><br/></font></p><p><br/></p></section></section></section><section><section><section><section><section><section><section><p><strong>2024湖南最受宾客</strong><strong></strong></p><p><strong>喜爱酒店</strong></p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/376d549e-7bf5-401a-a9ef-00af2a4002cd.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p></section></section></section></section></section><section><section><section><p>和平国际酒店始终秉持“以客为尊”的理念，通过精细化服务、个性化体验和数字化创新，持续提升宾客满意度，最终从全省同行中脱颖而出，荣获“2024湖南最受宾客喜爱酒店”。</p></section></section></section><section><p><strong>朱登科同志获</strong></p></section><section><section><section><section><section><section><section><p><strong>“创新经理人”称号</strong></p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/67593e61-59e2-4e9f-9704-05b226a7eb91.png\" style=\"max-width:100%;\" contenteditable=\"false\"/></p></section></section><section></section></section></section></section></section><section><section><section></section></section></section></section><section><p>作为和平国际酒店的管理骨干，朱登科同志凭借在酒店运营模式创新、经营发展及团队管理中的突出贡献，获评行业权威奖项。他的创新实践为酒店赢得了口碑与效益的双提升，也为旅游饭店业的高质量发展提供了新思路。</p></section><section><p><br/></p></section><section><p><strong>唐娟同志获</strong></p></section><section><section><section><section><section><section><section><p><strong>“岗位明星”称号</strong></p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/64e7b4fd-b6cb-4b81-9d7d-dd0b6fabadf8.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p></section></section></section></section></section></section></section><section><section><section><section><section><section></section></section></section><section><section><section></section></section></section></section><section><p>&nbsp; 作为芷江维也纳国际酒店的中坚力量，唐娟同志深耕服务一线，凭借扎实的专业素养、卓越的服务意识和高效的执行能力，在日常运营、客户服务及团队协作中表现突出。她始终以精益求精的态度对待岗位工作，通过个性化服务优化、流程细节把控，大幅提升宾客入住体验，赢得客户广泛赞誉，为酒店树立了优质服务标杆，此次荣获“岗位明星”称号，是对其专业能力与敬业精神的高度认可，更为行业青年从业者树立了榜样。</p></section><section><section></section></section></section></section><section><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/21bb4a56-ae3f-4226-aad5-7fb8cae7f5ed.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p></section><section><section><section><p>此次芷江旅游饭店行业获得多项荣誉，不仅是对酒店服务品质和从业人员专业能力的高度认可，也将进一步推动芷江旅游饭店业朝着更高质量的方向发展，提升芷江旅游的接待水平和服务质量，助力芷江文旅产业再上新台阶。</p></section></section></section></section></section>', '2025-06-19 10:48:08.476000', 1, 13);
INSERT INTO `scenic_info` VALUES (55, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/12be5d3a-41ea-4643-ba5e-8d906f5d1f0b.jpg', '湖南文艺工作者最懂湖南！“百团百角唱潇湘”全省文艺院团竞演启动', '“百团百角唱潇湘”全省文艺院团竞演启动', '胡雪怡 摄影 童迪', 2, '湖南日报·新湖南客户端', '<p>湖南日报·新湖南客户端5月14日讯（记者 胡雪怡 摄影 童迪）5月14日，由中共湖南省委宣传部、湖南省文化和旅游厅、湖南省演艺集团主办，湖南日报社、湖南广播电视台、湖南省文学艺术界联合会协办的“百团百角唱潇湘”全省文艺院团竞演活动启动。</p><section></section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/48ef5cb2-f2f1-461e-bf3b-7170572aad35.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p>本次活动以实际行动落实习近平总书记考察湖南重要讲话和指示精神，着力答好文化和科技、文化和旅游两道“融合命题”，弘扬好湖南悠久的历史文化、厚重的革命文化、活跃的现代文化，旨在集结全省文艺战线力量，新创一批小而美、形式活泼、易于传播的主旋律作品，推荐一批德艺双馨的优秀青年演员同台竞演，号召湖南文艺工作者讲好湖南故事，为当地文旅发展注入艺术灵魂。</p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/bd7abf03-5c6a-43e1-b6b7-7caab5fb0071.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p>发布会现场。</p><p>全省注册登记备案的文艺院团皆可参加本次活动。竞演节目不分舞台艺术门类，应为原创节目，或院团自有经典IP创新改编节目，且无版权争议；节目内容突出湖南“人、事、景”的情感联结，弘扬中华美学精神和社会主义核心价值观，展现湖南文艺创作的守正创新和多元突破；节目时长不超过5分钟，适合传播。</p><p>竞演演员为节目主演，德艺双馨，年龄不超过45周岁（1980年1月1日后出生），且入职所属院团1年以上，将进行节目表演、技巧表演（30秒以上，1分钟以内）、知识考核。</p><p>为展示各文艺院团整体面貌及文旅融合成果，本次活动设有主题讲述“团长说潇湘”、文艺院团“全家福”等“云展演”展示项目。其中，“团长说潇湘”由各院团负责人围绕院团发展，结合演出节目，在当地文旅景点进行录制，讲述时长控制在100秒以内。文艺院团“全家福”由各文艺院团根据实际情况，拍摄能够清晰呈现当地文旅景观或具有院团特色的合影。</p><p>5月-6月，各市州组织初赛，择优推选院团节目和演员参加全省“云展演”。7月初，在省内各大网络平台开设“百团百角唱潇湘”全省文艺院团竞演活动“云展演”专栏，开通观众网络投票通道。7月中旬，组委会综合复审评分和网络投票，推选15个院团优秀节目和演员参加决赛。7月底，在长沙举行决赛暨颁奖仪式，现场评选并公布“十佳节目”“十佳演员”“优秀节目”“优秀演员”“优秀组织单位”等获奖名单。</p><p>不同于往届，本次活动将突出“名角效应”，竞演排名前三的演员可直通2026湖南卫视小年夜春晚，获奖节目和演员将优先参与全省重点文艺项目、大小文艺活动演出、小剧场演出等，让院团和演员“演”有所得。</p><p>据悉，“百团百角”全省文艺院团竞演活动自2021年举办，两年一届，已连续举办两届，共吸引800余家文艺院团近12000名演员参与，新创节目454个，超5000万人次关注，网络总票数达3000余万，推出了一批佳作名角，激活文艺院团创新创造活力，已成为我省文艺“出精品、出人才、出影响、出效益”的重要平台与品牌。</p>', '2025-06-19 11:01:24.186000', 1, 15);
INSERT INTO `scenic_info` VALUES (56, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/b60b6944-aa14-43cb-9f4d-caa117644b33.jpg', '文化馆服务宣传周｜——芷江县文化馆2025年\"文化馆服务宣传周\"系列活动拉开序幕', '芷江县文化馆2025年\"文化馆服务宣传周\"系列活动拉开序幕', '刘 阳', 1, '芷江侗族自治县文化馆', '<section>为深入贯彻落实党的二十大精神及习近平总书记关于公共文化服务的重要论述及国家文化和旅游部办公厅下发了《关于组织开展2025年公共图书馆、文化馆服务宣传周活动的通知》和《2025年文化馆服务宣传周活动方案》的指示精神和具体要求。芷江侗族自治县文化馆围绕“文化馆服务宣传周”主题，精心策划、组织实施“艺韵芷江”全民艺术节、文旅志愿服务、送戏下乡、全民艺术普及公益培训、“我们的歌”群文歌曲征集、“我与文化馆”短视频征集等系列活动，“文化馆服务宣传周”在以“艺韵芷江”全民艺术节群众文艺汇演为主会场活动中拉开序幕。</section><p>活动（一）“艺韵芷江”全民艺术节：全民共创，群文赋能</p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/dd48ff2a-68f7-4b3a-a668-dd04859384f7.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><br/><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/c8883c51-ca32-4f69-8326-2378ea0c29f5.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/a85306e7-10fc-474b-b11b-b83f8a25d3b4.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p><section></section><section></section><section></section><section></section><section></section><section></section><section></section><section></section><p>活动（二）文旅志愿服务：文旅融合，景区助力</p><section></section><section></section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/2801f03d-f328-4951-a6e3-95705774ccbd.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p>活动（三） 送戏下乡：文化惠民，精准覆盖</p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/dd2462b6-aa27-434e-87af-761c5a2eb925.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><section><span style=\"font-size: 16px;\">活动（四）全民艺术普及公益培训：精准供给，提升素养</span></section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/f8f346e1-4ca3-422e-afa9-6077a65f3199.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><section><span style=\"font-size: 16px;\">活动（五）公益大课堂讲座：专业赋能，激发活力</span><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/3893c7a5-9416-483f-9616-4dfa08c223fa.jpg\" contenteditable=\"false\" style=\"max-width: 100%;\"/></section><section></section><section></section>', '2025-06-19 11:07:37.296000', 1, 15);
INSERT INTO `scenic_info` VALUES (57, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/15076569-9388-40a4-ab0a-f12f085ba002.jpg', '藏不住了！超绝机位，“追机大片”还有谁没来打卡啊？', '芷江的天空火出圈了！', '海   洋', 3, '芷江文旅', '<section style=\"text-align:center;\"><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/793253e6-1342-4a7b-8a25-d00954ba4f15.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><section><span style=\"font-size: 16px;\"><font color=\"#46acc8\">芷江的天空火出圈了！</font></span></section></section><section style=\"text-align:center;\"><p><font color=\"#46acc8\">芷江机场附近</font></p><p><font color=\"#46acc8\">拍摄飞机的绝佳机位，</font></p><p><font color=\"#46acc8\">已经成为大家</font></p><p><font color=\"#46acc8\">“追飞机”的热门打卡地。</font></p><p><font color=\"#46acc8\">飞机从头顶近距离呼啸而过，</font></p><p><font color=\"#46acc8\">那种震撼的体验绝对让人难忘。</font></p><p><font color=\"#46acc8\">赶紧收藏，找个好天气，</font></p><p><font color=\"#46acc8\">留下属于你的人生照片吧！</font></p></section><p><br/></p><section><section><section><section></section></section></section></section><section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/079ec4b5-fae4-417a-a798-9d9ee51270ee.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><br/><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/521ee1dc-175e-43cd-9732-894d31491cb1.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p><strong>&nbsp; 📍位置导航</strong><br/>▶富华新城东南50米（芷江市民之家县政务服务中心指引牌马路正对面、映山红餐馆马路斜对面）</p><p>🚗自驾：车子可以停在市民之家停车场内</p></section><section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/540e4cec-593c-451d-be5c-3b9c035164cb.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><br/><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/9086e23e-f034-4090-a675-9b7153d129c4.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><section><span style=\"font-size: 16px;\">▶超详细芷江机场航班时刻表，找准时间来打卡哦！</span></section></section><section><section></section></section><section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/d01f660d-8206-42f4-ba2f-3c76cfeac03f.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p><strong>&nbsp; ▶打卡指南</strong></p></section><section><p>1.建议穿亮色衣服，拍照更出片。</p><p>2.怕久站的朋友，可以自备露营椅，坐着看，更舒适。</p></section><section><section><section><section><section><section></section></section></section></section></section><section><section><section><section><p><strong>芷江还有很多打卡地哦！欢迎大家来打卡。</strong></p><p><strong><br/></strong></p></section></section></section></section></section><section style=\"text-align:center;\"><section><section><section><p><strong><font color=\"#f9963b\" size=\"5\">1.中国人民抗日战争胜利受降纪念馆</font></strong></p></section></section><section><section></section></section></section></section><section style=\"text-align:center;\"><section><section><section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/44497e96-366d-4598-b1f3-0e65cf323ff1.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p><strong><font size=\"5\" color=\"#f9963b\">2.和平湖乘船夜游</font></strong></p></section></section><section><section></section></section></section></section><section style=\"text-align:center;\"><section><section><section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/e8f230e6-5c6c-479f-b163-e08e0e93ba62.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p><strong><font size=\"5\" color=\"#f9963b\">3.龙津风雨桥夜景</font></strong></p></section></section><section><section></section></section></section></section><section style=\"text-align:center;\"><section><section><section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/61cc67f3-7704-4c6f-99b1-3349b0dc1464.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p><strong><font size=\"5\" color=\"#f9963b\">4.桃花溪露营基地</font></strong></p></section></section><section><section></section></section></section></section><section style=\"text-align:center;\"><section><section><section><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/049ef5ca-5cd5-4967-ac20-456e6dccf30c.jpg\" style=\"max-width:100%;\" contenteditable=\"false\"/><p><strong><font size=\"5\" color=\"#f9963b\">5.天后宫</font></strong></p></section></section><section><section></section></section></section></section><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/d4998434-9058-4f02-b87c-e7437293cb5f.jpg\" style=\"max-width:100%;\" contenteditable=\"false\" width=\"100%\"/></p><section style=\"text-align:center;\"><p><strong>【END】</strong></p></section>', '2025-06-19 11:19:09.759000', 1, 16);

-- ----------------------------
-- Table structure for scenic_info_category
-- ----------------------------
DROP TABLE IF EXISTS `scenic_info_category`;
CREATE TABLE `scenic_info_category`  (
  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '景点分类的主键ID，自增',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '景点分类名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of scenic_info_category
-- ----------------------------
INSERT INTO `scenic_info_category` VALUES (13, '景区资讯');
INSERT INTO `scenic_info_category` VALUES (15, '景区活动');
INSERT INTO `scenic_info_category` VALUES (16, '游玩攻略');

-- ----------------------------
-- Table structure for scenic_rating
-- ----------------------------
DROP TABLE IF EXISTS `scenic_rating`;
CREATE TABLE `scenic_rating`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '景点评分主键ID，自增',
  `scenic_id` int(11) NOT NULL COMMENT '景点ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `score` int(11) NULL DEFAULT NULL COMMENT '评分分数',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_user`(`user_id`) USING BTREE,
  INDEX `fk_scenic`(`scenic_id`) USING BTREE,
  CONSTRAINT `fk_scenic` FOREIGN KEY (`scenic_id`) REFERENCES `scenic_areas` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of scenic_rating
-- ----------------------------
INSERT INTO `scenic_rating` VALUES (30, 179, 151, 5, '2025-06-19 17:44:00');
INSERT INTO `scenic_rating` VALUES (31, 183, 151, 3, '2025-06-24 16:19:58');

-- ----------------------------
-- Table structure for scenic_strategy
-- ----------------------------
DROP TABLE IF EXISTS `scenic_strategy`;
CREATE TABLE `scenic_strategy`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '景点攻略主键ID，自增',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `scenic_id` int(11) NOT NULL COMMENT '景点ID',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '景点攻略封面',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '景点标题',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '景点攻略内容',
  `audit_status` int(11) NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-审核通过，2-审核不通过',
  `audit_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审核不通过原因',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_uid`(`user_id`) USING BTREE,
  INDEX `fk_sid`(`scenic_id`) USING BTREE,
  CONSTRAINT `fk_sid` FOREIGN KEY (`scenic_id`) REFERENCES `scenic_areas` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_uid` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 42 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of scenic_strategy
-- ----------------------------
INSERT INTO `scenic_strategy` VALUES (41, 151, 179, 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/115517d2-7d82-4478-afef-f08c20343289.jpeg', '和平湖游玩记', '<h1><span style=\"font-size: 24px;\">前期准备</span></h1><h3>交通指南</h3><ul><li><b>飞机</b>：芷江机场有直飞航班，落地后打车约 15 分钟就能抵达市区，方便快捷。</li></ul><ul><li><b>高铁</b>：芷江高铁站交通便利，出站可选择乘坐公交，也能打车前往目的地。</li></ul><ul><li><b>市内交通</b>：县城不大，骑共享单车是不错的选择，自在又随性；部分公交可直达景点，出行前可查询好线路。</li></ul><h3>物品携带</h3><ul><li><b>衣物</b>：根据季节备好衣物，夏季防晒衣、短裤、短裙，冬季厚棉衣、围巾、手套等。</li></ul><ul><li><b>证件</b>：身份证必带，若有可带上学生证、老年证等享受景区优惠。</li></ul><ul><li><b>其他</b>：雨伞或雨衣应对天气变化，充电宝保证电子设备电量，防晒用品如防晒霜、太阳镜、遮阳帽等。</li></ul><h2>行程规划</h2><h3>一日游</h3><p>上午：抵达芷江后，前往万和鼓楼群，欣赏这规模宏大、极具特色的侗族鼓楼群，感受侗族建筑艺术魅力，还能与当地人一起跳舞。</p><p>中午：在鼓楼群附近品尝芷江鸭、社饭等特色美食。</p><p>下午：游览龙津风雨桥，漫步桥上，欣赏木质结构的精巧设计，逛逛桥上小店；接着去天后宫，领略内陆最大妈祖庙的独特风貌。</p><p>晚上：从万和鼓楼码头乘坐游船夜游和平湖，欣赏两岸灯光夜景，船行约 4 公里，时长约 40 分钟，途经多个景观，光影交错，如梦如幻。下船后，在风雨桥附近品尝酸萝卜、米豆腐等小吃。</p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/732c5d0d-7cc1-4954-8872-940c0b538278.jpeg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p><h3>两日游</h3><p>Day1：</p><p>上午：到达芷江，办理入住后，前往中国人民抗日战争胜利受降旧址参观，免费参观但需在公众号预约，开放时间为 08：30 - 17：00（16：30 停止入馆），这里庄严肃穆，能让你深刻感受那段波澜壮阔的历史。</p><p>中午：在附近餐馆品尝芷江特色美食。</p><p>下午：前往杨溪云树国际和平村，感受宁静氛围与和平文化。</p><p>晚上：到和平湖附近，可选择乘船夜游，也能在岸上欣赏灯光夜景，随后在周边街区品尝美食，体验当地夜生活。</p><p>Day2：</p><p>上午：参观飞虎队纪念馆，了解飞虎队在抗战中的英勇事迹。</p><p>中午：用餐后准备返程。</p><p><img src=\"http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/d6a296fb-a623-4bab-87de-815ad5f4dcfa.jpeg\" style=\"max-width:100%;\" contenteditable=\"false\"/></p><h2>游玩项目</h2><h3>和平湖游船</h3><ul><li><b>线路</b>：全程约 4 公里，从万和鼓楼码头出发，沿途经过龙津风雨桥、风雨连廊、和平大桥、天后宫等 11 处景观。</li></ul><ul><li><b>特色</b>：运用声、光、电技术，将侗族风情与和平文化完美融合，游客仿佛置身于一幅流动的画卷之中，感受 “船在水中走，人在画中游” 的美妙意境。</li></ul><ul><li><b>票价</b>：50 - 100 元左右，具体价格可关注景区官方渠道或现场咨询。</li></ul><h3>文化景点游览</h3><ul><li><b>龙津风雨桥</b>：世界最长的侗乡风雨桥，全长 146.7 米，宽 12.2 米，亭高 17.99 米。白天桥上充满生活气息，有各种美食和特色小店；夜晚灯光亮起，五彩斑斓，十分壮观，桥中间可登顶观景台（5 元 / 人）。</li></ul><ul><li><b>天后宫</b>：内陆最大的妈祖庙，建于乾隆十三年（1748 年），占地 3700 平方米，现存建筑面积 1970 平方米。门坊青石浮雕精美绝伦，各种花草木竹、鱼龙凤狮栩栩如生，开放时间为 08：00 - 17：00（过年免费）。</li></ul><ul><li><b>万和鼓楼群</b>：当今规模最大、最具特色的侗族鼓楼群，建于 2005 年，由中心芦笙楼、琵琶楼、地简楼与两个对歌楼组成，全木质结构，无钉无铆。这里是侗家人聚会、休闲的场所，也是游客打卡的热门地。</li></ul><h2>美食推荐</h2><ul><li><b>芷江鸭</b>：芷江招牌美食，鸭肉紧实，香辣入味，肉质鲜嫩，口感层次丰富，令人回味无穷。</li></ul><ul><li><b>社饭</b>：野蒿与糯米完美融合，散发着独特的清香，口感软糯，营养丰富，是一道极具地方特色的美食。</li></ul><ul><li><b>酸萝卜</b>：爽脆开胃，酸辣恰到好处，咬上一口，汁水四溢，瞬间打开味蕾，让人欲罢不能。</li></ul><ul><li><b>米豆腐</b>：细腻嫩滑，搭配特制酱汁，咸香可口，口感爽滑，是不可错过的特色小吃。</li></ul><ul><li><b>乱七八糟</b>：食材丰富多样，包含各类豆制品、蔬菜、肉类等，经独特烹饪方式制作而成，口感层次分明，味道独特。</li></ul><h2>住宿建议</h2><p>推荐住在龙津风雨桥或者步行街附近，出行方便，周边美食众多，且靠近和平湖等景点，便于游玩和欣赏夜景。可在各大旅游平台提前预订，根据自己的预算和喜好选择合适的酒店或民宿。</p>', 1, '', '2025-06-19 18:01:05');

-- ----------------------------
-- Table structure for t_feedback
-- ----------------------------
DROP TABLE IF EXISTS `t_feedback`;
CREATE TABLE `t_feedback`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '意见反馈表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_feedback
-- ----------------------------
INSERT INTO `t_feedback` VALUES (8, '智能客服存在问题', '我每次询问智能客服的回答都不是我想要的回答，请问是不是deepseek回答的', '2025-06-19 18:10:08', '2025-06-19 18:10:07');
INSERT INTO `t_feedback` VALUES (9, '图片问题', '我打开了很多页面图片都不能够正常的加载', '2025-06-20 15:17:03', '2025-06-20 15:17:03');

-- ----------------------------
-- Table structure for ticket_prices
-- ----------------------------
DROP TABLE IF EXISTS `ticket_prices`;
CREATE TABLE `ticket_prices`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scenic_area_id` int(11) NULL DEFAULT NULL COMMENT '景区ID',
  `ticket_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '票价标题',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格',
  `quantity` int(11) NULL DEFAULT 0 COMMENT '数量',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '票价描述',
  `cover_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '封面图片URL',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `scenic_area_id`(`scenic_area_id`) USING BTREE,
  CONSTRAINT `ticket_prices_ibfk_1` FOREIGN KEY (`scenic_area_id`) REFERENCES `scenic_areas` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '价格表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ticket_prices
-- ----------------------------
INSERT INTO `ticket_prices` VALUES (25, 179, '和平湖单人票', 88.00, 100, '- 发票说明：该订单发票由商家开具\n- 不与店内优惠同享\n- 平台温馨提示：出行游玩请做好防护注意安全 \n- 温馨提示：\n  1、此团购券需前往服务台核销后领取纸质票，方可使用。\n  2、高峰期可能存在排队现象，敬请理解，详细游览须知见纸质票背面。\n  3、1.2米以下小朋友免费（需成人陪同）但需购买4元保险。\n  4、本优惠券大小同价（含1.2以上小朋友及老人同价）。 ', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/a43c0378-d394-4d77-95b1-aba6def82ab8.jpg', '2025-06-19 17:41:15', '2025-06-19 17:43:19');
INSERT INTO `ticket_prices` VALUES (26, 180, '芷江鸭', 128.00, 10, '味道丰富，咸香辣，肉质紧实有嚼劲，肉香回味无穷', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/bc72ca39-2ab9-4776-8c89-a4c17e98cd38.jpg', '2025-06-20 11:28:19', '2025-06-20 11:28:19');
INSERT INTO `ticket_prices` VALUES (27, 181, '水悦-江景精致大床房', 227.00, 5, 'WiFi免费  可吸烟  无早餐 提供基础洗漱用品\n取消在当前18:00前免费取消', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/79219528-df75-4e79-9563-7a62d0077f7c.jpg', '2025-06-20 11:43:19', '2025-06-20 11:43:19');
INSERT INTO `ticket_prices` VALUES (28, 183, '单人畅玩入园门票', 19.90, 0, '芷江桃花溪门票', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/cde5644b-6748-4c33-ac29-a96ebaf89df9.jpg', '2025-06-20 15:49:20', '2025-06-20 15:49:20');
INSERT INTO `ticket_prices` VALUES (29, 184, '单人票', 168.00, 10, '茅丛河单人漂流门票+免费接驳车+热水沐浴+漂流护具+免费停车场 提前2小时下单+预约', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/10e70c34-cda2-400b-9918-e54fb80567d7.jpg', '2025-07-04 21:38:59', '2025-07-04 21:38:59');
INSERT INTO `ticket_prices` VALUES (30, 184, '儿童票', 90.00, 5, '茅丛河[儿童] 漂流门票+免费接驳车+热水沐浴+漂流护具+免费停车场 提前2小时下单+预约', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/07/4405c3a9-0e4d-44d4-8292-32049395ce69.jpg', '2025-07-04 21:40:13', '2025-07-04 21:40:13');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用户编号',
  `user_account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户账号',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户昵称',
  `user_pwd` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户密码',
  `user_avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户头像',
  `user_email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户邮箱',
  `user_role` int(11) NULL DEFAULT 1 COMMENT '用户角色',
  `is_login` tinyint(1) NULL DEFAULT 1 COMMENT '可登录状态(0：可用，1：不可用)',
  `is_word` tinyint(1) NULL DEFAULT NULL COMMENT '禁言状态(0：可用，1：不可用)',
  `create_time` datetime NULL DEFAULT NULL COMMENT '用户注册时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '用户修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `fk_wy`(`user_account`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 159 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (120, '18474520281', '杨源', 'mrrABZdfTJAmbYG+sGoyap4iu+d3Fbnw07Nyhd8ulQs=', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/8afbe2a3-f309-4f7b-b392-23f62b12709f.jpg', '18474520281@163.com', 0, 1, 0, '2025-05-30 09:57:29', '2025-06-19 17:05:00');
INSERT INTO `user` VALUES (151, '18474520280', '花开富贵', 'mrrABZdfTJAmbYG+sGoyap4iu+d3Fbnw07Nyhd8ulQs=', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/e49fec35-c85a-4ae6-b8c7-c3db850195a2.png', '2904390296@qq.com', 1, 1, 0, '2025-06-04 16:03:44', '2025-06-29 22:34:20');
INSERT INTO `user` VALUES (158, 'laowang', '老王', 'mrrABZdfTJAmbYG+sGoyap4iu+d3Fbnw07Nyhd8ulQs=', 'http://localhost:21091/api/online-travel-sys/v1.0/files/images/2025/06/d86256f6-0a45-4108-8ce5-2b4f89a8ecdb.png', '2904000000@qq.com', 2, 1, 0, '2025-06-18 16:16:28', '2025-06-19 17:04:52');

-- ----------------------------
-- Table structure for user_favorite
-- ----------------------------
DROP TABLE IF EXISTS `user_favorite`;
CREATE TABLE `user_favorite`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `scenic_area_id` int(11) NOT NULL COMMENT '景区ID',
  `type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '收藏类型：1-景区，2-攻略',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_scenic_area_id`(`scenic_area_id`) USING BTREE,
  INDEX `idx_user_scenic`(`user_id`, `scenic_area_id`, `type`) USING BTREE,
  CONSTRAINT `fks_id` FOREIGN KEY (`scenic_area_id`) REFERENCES `scenic_areas` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fku_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户收藏表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_favorite
-- ----------------------------
INSERT INTO `user_favorite` VALUES (18, 151, 182, 1, '2025-06-24 16:20:47', '2025-06-24 16:20:47');
INSERT INTO `user_favorite` VALUES (19, 151, 179, 1, '2025-06-28 09:59:23', '2025-06-28 09:59:23');

SET FOREIGN_KEY_CHECKS = 1;
