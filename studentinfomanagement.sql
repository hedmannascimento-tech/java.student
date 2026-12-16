-- 学生信息管理系统数据库
-- 依据《java课程设计》第五章 数据库设计（概念结构设计 / 物理结构设计）及附录建表代码建立
-- 数据库名与附录 DBUtils.java 中 JDBC URL 一致：studentinfomanagement

CREATE DATABASE IF NOT EXISTS `studentinfomanagement`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `studentinfomanagement`;

-- ----------------------------
-- 表 5-4 User 表（用户表）
-- ----------------------------
CREATE TABLE `User` (
  `username` char(12) NOT NULL COMMENT '用户名',
  `password` char(12) NOT NULL COMMENT '密码',
  `level` char(6) DEFAULT NULL COMMENT '权限级别：用户 / 管理员',
  CONSTRAINT `PK_User` PRIMARY KEY (`username`),
  CONSTRAINT `CK_User_level` CHECK (`level` IN ('用户','管理员'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ----------------------------
-- 表 5-5 Department 表（院系表）
-- ----------------------------
CREATE TABLE `Department` (
  `Dno` char(12) NOT NULL COMMENT '院系编号',
  `Dname` char(12) DEFAULT NULL COMMENT '院系名称',
  CONSTRAINT `PK_Department` PRIMARY KEY (`Dno`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='院系表';

-- ----------------------------
-- 表 5-6 Class 表（班级表）
-- ----------------------------
CREATE TABLE `Class` (
  `Clno` char(12) NOT NULL COMMENT '班级编号',
  `Clname` char(12) DEFAULT NULL COMMENT '班级名称',
  `Dno` char(12) DEFAULT NULL COMMENT '所属院系编号',
  CONSTRAINT `PK_Class` PRIMARY KEY (`Clno`),
  CONSTRAINT `FK_Class_Department` FOREIGN KEY (`Dno`) REFERENCES `Department` (`Dno`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='班级表';

-- ----------------------------
-- 表 5-7 Student 表（学生表）
-- ----------------------------
CREATE TABLE `Student` (
  `Sno` char(12) NOT NULL COMMENT '学号',
  `Sname` char(8) DEFAULT NULL COMMENT '姓名',
  `Ssex` char(2) DEFAULT NULL COMMENT '性别：男 / 女',
  `Sage` smallint DEFAULT NULL COMMENT '年龄',
  `Clno` char(12) DEFAULT NULL COMMENT '所属班级编号',
  CONSTRAINT `PK_Student` PRIMARY KEY (`Sno`),
  CONSTRAINT `FK_Student_Class` FOREIGN KEY (`Clno`) REFERENCES `Class` (`Clno`),
  CONSTRAINT `CK_Student_Ssex` CHECK (`Ssex` IN ('男','女')),
  CONSTRAINT `CK_Student_Sage` CHECK (`Sage` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学生表';

-- ----------------------------
-- Course 表（课程表）
-- ----------------------------
CREATE TABLE `Course` (
  `Cno` char(12) NOT NULL COMMENT '课程号',
  `Cname` char(12) DEFAULT NULL COMMENT '课程名称',
  `Cteacher` char(8) DEFAULT NULL COMMENT '执教老师',
  `Ccredit` smallint DEFAULT NULL COMMENT '学分',
  CONSTRAINT `PK_Course` PRIMARY KEY (`Cno`),
  CONSTRAINT `CK_Course_Ccredit` CHECK (`Ccredit` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='课程表';

-- ----------------------------
-- 表 5-8 SC 表（成绩 / 选课表）
-- ----------------------------
CREATE TABLE `SC` (
  `Sno` char(12) NOT NULL COMMENT '学号',
  `Cno` char(12) NOT NULL COMMENT '课程号',
  `Grade` smallint DEFAULT NULL COMMENT '成绩',
  CONSTRAINT `PK_SC` PRIMARY KEY (`Sno`,`Cno`),
  CONSTRAINT `FK_SC_Student` FOREIGN KEY (`Sno`) REFERENCES `Student` (`Sno`),
  CONSTRAINT `FK_SC_Course` FOREIGN KEY (`Cno`) REFERENCES `Course` (`Cno`),
  CONSTRAINT `CK_SC_Grade` CHECK (`Grade` >= 0 AND `Grade` <= 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='成绩表';
