/*
Navicat MySQL Data Transfer

Source Server         : hw
Source Server Version : 80042
Source Host           : localhost:3306
Source Database       : gym_management

Target Server Type    : MYSQL
Target Server Version : 80042
File Encoding         : 65001

Date: 2026-01-05 11:21:54
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for `gym_booking`
-- ----------------------------
DROP TABLE IF EXISTS `gym_booking`;
CREATE TABLE `gym_booking` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `user_id` bigint NOT NULL COMMENT '预约人ID (关联 sys_user)',
  `venue_id` bigint NOT NULL COMMENT '场地ID (关联 gym_venue)',
  `booking_date` date NOT NULL COMMENT '预约日期',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `status` tinyint DEFAULT '0' COMMENT '状态: 0-待审核, 1-已成功, 2-已驳回, 3-已取消',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注信息',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_venue` (`venue_id`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='场地预约表';

-- ----------------------------
-- Records of gym_booking
-- ----------------------------
INSERT INTO `gym_booking` VALUES ('5', '2', '1', '2025-12-30', '08:00:00', '09:30:00', '1', '篮球半场 1(08:00-09:30)', '2025-12-30 18:11:06');
INSERT INTO `gym_booking` VALUES ('6', '2', '1', '2025-12-30', '08:00:00', '09:30:00', '1', '篮球半场 1(08:00-09:30)', '2025-12-30 18:12:15');
INSERT INTO `gym_booking` VALUES ('7', '2', '1', '2025-12-30', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-30 18:12:19');
INSERT INTO `gym_booking` VALUES ('8', '2', '1', '2025-12-30', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-30 18:15:01');
INSERT INTO `gym_booking` VALUES ('9', '2', '1', '2025-12-30', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-30 18:15:05');
INSERT INTO `gym_booking` VALUES ('10', '2', '1', '2025-12-30', '11:00:00', '12:30:00', '3', '篮球半场 1(11:00-12:30)', '2025-12-30 18:18:49');
INSERT INTO `gym_booking` VALUES ('11', '2', '1', '2025-12-30', '12:30:00', '14:00:00', '3', '篮球半场 1(12:30-14:00)', '2025-12-30 18:22:25');
INSERT INTO `gym_booking` VALUES ('12', '2', '1', '2025-12-30', '14:00:00', '15:30:00', '3', '篮球半场 1(14:00-15:30)', '2025-12-30 18:23:01');
INSERT INTO `gym_booking` VALUES ('13', '2', '1', '2025-12-30', '11:00:00', '12:30:00', '3', '篮球半场 1(11:00-12:30)', '2025-12-30 18:32:25');
INSERT INTO `gym_booking` VALUES ('14', '2', '1', '2025-12-31', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-31 12:51:31');
INSERT INTO `gym_booking` VALUES ('15', '2', '1', '2025-12-31', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-31 12:52:13');
INSERT INTO `gym_booking` VALUES ('16', '2', '1', '2025-12-31', '09:30:00', '11:00:00', '3', '篮球半场 1(09:30-11:00)', '2025-12-31 12:52:21');
INSERT INTO `gym_booking` VALUES ('17', '2', '1', '2025-12-31', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-31 12:53:06');
INSERT INTO `gym_booking` VALUES ('18', '2', '18', '2025-12-31', '08:00:00', '09:30:00', '3', '场地 1(08:00-09:30)', '2025-12-31 13:04:20');
INSERT INTO `gym_booking` VALUES ('19', '2', '1', '2025-12-31', '08:00:00', '09:30:00', '2', '篮球半场 1(08:00-09:30)', '2025-12-31 13:05:08');
INSERT INTO `gym_booking` VALUES ('20', '2', '1', '2025-12-31', '09:30:00', '11:00:00', '2', '篮球半场 1(09:30-11:00)', '2025-12-31 13:11:26');
INSERT INTO `gym_booking` VALUES ('21', '2', '1', '2025-12-31', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-31 13:13:48');
INSERT INTO `gym_booking` VALUES ('22', '2', '18', '2025-12-31', '08:00:00', '09:30:00', '3', '场地 1(08:00-09:30)', '2025-12-31 13:18:20');
INSERT INTO `gym_booking` VALUES ('23', '2', '1', '2025-12-31', '09:30:00', '11:00:00', '3', '篮球半场 1(09:30-11:00)', '2025-12-31 13:21:28');
INSERT INTO `gym_booking` VALUES ('24', '2', '1', '2025-12-31', '09:30:00', '11:00:00', '3', '篮球半场 1(09:30-11:00)', '2025-12-31 13:27:31');
INSERT INTO `gym_booking` VALUES ('25', '2', '2', '2025-12-31', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-31 13:32:06');
INSERT INTO `gym_booking` VALUES ('26', '2', '3', '2025-12-31', '08:00:00', '09:30:00', '3', '羽毛球场 1(08:00-09:30)', '2025-12-31 13:37:47');
INSERT INTO `gym_booking` VALUES ('27', '2', '1', '2025-12-31', '09:30:00', '11:00:00', '3', '篮球半场 1(09:30-11:00)', '2025-12-31 13:38:06');
INSERT INTO `gym_booking` VALUES ('28', '2', '1', '2025-12-31', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2025-12-31 13:38:51');
INSERT INTO `gym_booking` VALUES ('29', '2', '17', '2025-12-31', '08:00:00', '09:30:00', '3', '场地 1(08:00-09:30)', '2025-12-31 13:41:46');
INSERT INTO `gym_booking` VALUES ('30', '2', '3', '2025-12-31', '08:00:00', '09:30:00', '3', '羽毛球场 1(08:00-09:30)', '2025-12-31 19:47:18');
INSERT INTO `gym_booking` VALUES ('31', '2', '1', '2026-01-01', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2026-01-01 11:55:57');
INSERT INTO `gym_booking` VALUES ('32', '2', '1', '2026-01-01', '08:00:00', '09:30:00', '3', '篮球半场 1(08:00-09:30)', '2026-01-01 15:45:19');
INSERT INTO `gym_booking` VALUES ('33', '2', '18', '2026-01-01', '09:30:00', '11:00:00', '3', '场地 1(09:30-11:00)', '2026-01-01 15:51:08');
INSERT INTO `gym_booking` VALUES ('34', '2', '18', '2026-01-01', '12:30:00', '14:00:00', '3', '场地 1(12:30-14:00)', '2026-01-01 15:55:46');
INSERT INTO `gym_booking` VALUES ('35', '2', '18', '2026-01-01', '20:00:00', '21:30:00', '3', '场地 1(20:00-21:30)', '2026-01-01 15:58:41');
INSERT INTO `gym_booking` VALUES ('36', '2', '18', '2026-01-01', '18:30:00', '20:00:00', '3', '场地 1(18:30-20:00)', '2026-01-01 16:08:20');
INSERT INTO `gym_booking` VALUES ('37', '2', '1', '2026-01-01', '18:30:00', '20:00:00', '3', '篮球半场 1(18:30-20:00)', '2026-01-01 16:28:03');
INSERT INTO `gym_booking` VALUES ('38', '2', '1', '2026-01-01', '20:00:00', '21:30:00', '3', '篮球半场 1(20:00-21:30)', '2026-01-01 20:39:56');
INSERT INTO `gym_booking` VALUES ('39', '2', '1', '2026-01-01', '20:00:00', '21:30:00', '3', '篮球半场 5(20:00-21:30)', '2026-01-01 20:40:30');
INSERT INTO `gym_booking` VALUES ('40', '2', '1', '2026-01-01', '20:00:00', '21:30:00', '3', '篮球半场 1(20:00-21:30)', '2026-01-01 20:49:46');

-- ----------------------------
-- Table structure for `gym_course`
-- ----------------------------
DROP TABLE IF EXISTS `gym_course`;
CREATE TABLE `gym_course` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `coach_id` bigint NOT NULL COMMENT '教练ID (关联sys_user)',
  `title` varchar(100) NOT NULL COMMENT '课程名称',
  `description` text COMMENT '课程描述',
  `image` varchar(255) DEFAULT NULL COMMENT '课程封面图',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `duration` int NOT NULL COMMENT '时长(分钟)',
  `price` decimal(10,2) DEFAULT '0.00' COMMENT '课程价格',
  `capacity` int DEFAULT '20' COMMENT '最大人数',
  `enrolled` int DEFAULT '0' COMMENT '已报名人数',
  `status` tinyint DEFAULT '1' COMMENT '状态: 1-招生中, 0-已结束, 2-已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='健身课程表';

-- ----------------------------
-- Records of gym_course
-- ----------------------------
INSERT INTO `gym_course` VALUES ('13', '5', '2', '', 'http://localhost:8080/files/ca405b79-c87a-4b60-888b-164f07d21bf6.jpg', '2026-01-02 20:39:00', '60', '20.00', '10', '0', '1', '2026-01-01 20:39:18');

-- ----------------------------
-- Table structure for `gym_course_order`
-- ----------------------------
DROP TABLE IF EXISTS `gym_course_order`;
CREATE TABLE `gym_course_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `price` decimal(10,2) DEFAULT NULL COMMENT '支付金额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `status` tinyint DEFAULT '1' COMMENT '状态: 1-已报名, 0-已取消',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '退课理由',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程报名记录表';

-- ----------------------------
-- Records of gym_course_order
-- ----------------------------
INSERT INTO `gym_course_order` VALUES ('1', '8', '2', '1.00', '2026-01-01 14:26:51', '0', null);
INSERT INTO `gym_course_order` VALUES ('2', '9', '2', '90.00', '2026-01-01 15:03:53', '0', null);
INSERT INTO `gym_course_order` VALUES ('3', '10', '2', '900.00', '2026-01-01 15:46:59', '0', null);
INSERT INTO `gym_course_order` VALUES ('4', '10', '2', '900.00', '2026-01-01 15:55:24', '0', null);
INSERT INTO `gym_course_order` VALUES ('5', '10', '2', '900.00', '2026-01-01 16:17:00', '0', '1');
INSERT INTO `gym_course_order` VALUES ('6', '11', '2', '12.00', '2026-01-01 20:36:42', '0', '没时间了');
INSERT INTO `gym_course_order` VALUES ('7', '13', '2', '20.00', '2026-01-01 20:39:33', '0', '1');
INSERT INTO `gym_course_order` VALUES ('8', '11', '2', '12.00', '2026-01-01 20:41:12', '0', '1');
INSERT INTO `gym_course_order` VALUES ('9', '11', '2', '12.00', '2026-01-01 20:43:18', '0', '1');
INSERT INTO `gym_course_order` VALUES ('10', '13', '2', '20.00', '2026-01-01 20:43:22', '0', '1');

-- ----------------------------
-- Table structure for `gym_repair`
-- ----------------------------
DROP TABLE IF EXISTS `gym_repair`;
CREATE TABLE `gym_repair` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '报修人ID (对应后端 Repair.userId)',
  `venue_id` bigint DEFAULT NULL COMMENT '关联场地ID',
  `title` varchar(50) NOT NULL COMMENT '标题',
  `content` text NOT NULL COMMENT '详细描述',
  `image` varchar(255) DEFAULT NULL COMMENT '故障图片路径',
  `status` tinyint DEFAULT '0' COMMENT '状态: 0-待处理, 1-处理中, 2-已修复',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='器材报修表';

-- ----------------------------
-- Records of gym_repair
-- ----------------------------
INSERT INTO `gym_repair` VALUES ('1', '2', null, '1', '1', null, '2', '2025-12-31 19:35:44', '2025-12-31 19:36:56');
INSERT INTO `gym_repair` VALUES ('2', '2', null, '1', '1', null, '2', '2025-12-31 19:40:31', '2025-12-31 19:43:54');
INSERT INTO `gym_repair` VALUES ('3', '2', null, '1', '1', null, '2', '2025-12-31 19:40:37', '2025-12-31 19:43:52');
INSERT INTO `gym_repair` VALUES ('4', '2', null, '篮球场', 'A区篮球场篮网损毁', 'http://localhost:8080/files/17f70e79-7cb6-4dfa-b04f-76aabb8b9437.jpg', '2', '2025-12-31 20:05:37', '2026-01-01 15:01:07');
INSERT INTO `gym_repair` VALUES ('5', '2', null, 'A区篮球场', 'q', 'http://localhost:8080/files/2f739bf8-13e1-4b9c-ae59-c5b7910b5761.jpg', '2', '2026-01-01 15:07:19', '2026-01-01 17:02:46');

-- ----------------------------
-- Table structure for `gym_venue`
-- ----------------------------
DROP TABLE IF EXISTS `gym_venue`;
CREATE TABLE `gym_venue` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '场地ID',
  `name` varchar(50) NOT NULL COMMENT '场地名称 (如: 篮球场A区)',
  `type` varchar(20) NOT NULL COMMENT '类型: basketball, badminton, tennis, gym',
  `capacity` int DEFAULT '0' COMMENT '容纳人数',
  `price` decimal(10,2) DEFAULT '0.00' COMMENT '每小时价格 (0代表免费)',
  `status` tinyint DEFAULT '1' COMMENT '状态: 1-正常, 0-维护中',
  `image` varchar(255) DEFAULT NULL COMMENT '图片地址',
  `description` text COMMENT '场地描述',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='体育馆场地表';

-- ----------------------------
-- Records of gym_venue
-- ----------------------------
INSERT INTO `gym_venue` VALUES ('1', 'A区篮球场', 'basketball', '20', '20.00', '1', null, '标准木地板篮球场');
INSERT INTO `gym_venue` VALUES ('2', 'B区篮球场', 'basketball', '20', '20.00', '1', null, '标准木地板篮球场');
INSERT INTO `gym_venue` VALUES ('3', 'A区羽毛球馆', 'badminton', '20', '15.00', '1', null, '专业塑胶场地');
INSERT INTO `gym_venue` VALUES ('4', 'B区羽毛球馆', 'badminton', '20', '15.00', '1', null, '可正常使用');
INSERT INTO `gym_venue` VALUES ('5', '网球场', 'tennis', '20', '20.00', '1', null, '室外硬地');
INSERT INTO `gym_venue` VALUES ('15', 'A区乒乓球', 'pingpong', '20', '15.00', '1', null, '专业比赛级球台，防滑地胶，灯光充足，环境舒适。');
INSERT INTO `gym_venue` VALUES ('16', 'B区乒乓球', 'pingpong', '20', '15.00', '1', null, '专业比赛级球台，防滑地胶，灯光充足，环境舒适。');
INSERT INTO `gym_venue` VALUES ('17', '排球', 'volleyball', '24', '60.00', '1', null, '标准排球场地，适合团队训练和比赛。');
INSERT INTO `gym_venue` VALUES ('18', '多功能操房', 'studio', '30', '100.00', '1', null, '配备整面落地镜、音响系统，适合瑜伽、舞蹈教学。');

-- ----------------------------
-- Table structure for `sys_feedback`
-- ----------------------------
DROP TABLE IF EXISTS `sys_feedback`;
CREATE TABLE `sys_feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL COMMENT '提交人ID',
  `type` varchar(50) DEFAULT NULL COMMENT '类型',
  `title` varchar(100) DEFAULT NULL COMMENT '标题',
  `content` text COMMENT '内容',
  `contact` varchar(100) DEFAULT NULL COMMENT '联系方式',
  `status` tinyint DEFAULT '0' COMMENT '状态: 0-未处理, 1-已处理',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='问题反馈表';

-- ----------------------------
-- Records of sys_feedback
-- ----------------------------
INSERT INTO `sys_feedback` VALUES ('1', '2', 'bug', 'd', 'd', '', '0', '2026-01-04 11:12:07');
INSERT INTO `sys_feedback` VALUES ('2', '2', 'other', 'ada', 'dadsa', '', '1', '2026-01-04 11:16:52');
INSERT INTO `sys_feedback` VALUES ('3', '2', 'other', 's\'d\'d', 'sddx', '', '0', '2026-01-04 16:01:16');

-- ----------------------------
-- Table structure for `sys_user`
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名/学号/工号',
  `password` varchar(100) NOT NULL COMMENT '密码 (生产环境建议加密)',
  `name` varchar(50) NOT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `role_key` varchar(20) NOT NULL COMMENT '角色标识: admin, student, maintenance, coach',
  `balance` decimal(10,2) DEFAULT '0.00' COMMENT '账户余额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `avatar` text COMMENT '头像地址',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES ('1', 'admin', '123456', '系统管理员', '13800000000', 'admin', '0.00', '2025-12-30 11:44:30', null);
INSERT INTO `sys_user` VALUES ('2', 'student1', '123456', '张三', '13900000001', 'student', '1344.00', '2025-12-30 11:44:30', 'http://localhost:8080/files/ed6ec504-23de-4f69-bd4c-9d442c0c96ff.jpg');
INSERT INTO `sys_user` VALUES ('3', 'student2', '123456', '李四', '13900000002', 'student', '1000.00', '2025-12-30 11:44:30', null);
INSERT INTO `sys_user` VALUES ('4', 'fixer1', '123456', '王师傅', '13700000001', 'maintenance', '0.00', '2025-12-30 11:44:30', null);
INSERT INTO `sys_user` VALUES ('5', 'coach1', '123456', '刘教练', '13600000001', 'coach', '0.00', '2025-12-30 11:44:30', null);
