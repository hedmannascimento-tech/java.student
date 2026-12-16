-- ============================================================
-- 学生信息管理系统 数据库脚本（MySQL 8.0）
-- 共 3 张表：t_class（班级表）、t_student（学生表）、t_user（用户表）
--
-- 主外键关系：
--   1. t_student.class_id  ->  t_class.class_id
--      一个班级可以有多名学生（1 : N）
--   2. t_user.student_id   ->  t_student.student_id（ON DELETE CASCADE）
--      一个学生账号绑定一名学生，管理员账号该字段为 NULL（1 : 1，可选）
--
-- 初始密码统一为 123456，数据库保存的是密码的 SHA-256 摘要，不存明文。
-- 执行方式：mysql -u root -p < sql/schema.sql
-- ============================================================

DROP DATABASE IF EXISTS student_info_db;
CREATE DATABASE student_info_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE student_info_db;

DROP TABLE IF EXISTS t_user;
DROP TABLE IF EXISTS t_student;
DROP TABLE IF EXISTS t_class;

-- 1. 班级表
CREATE TABLE t_class (
    class_id   VARCHAR(20) NOT NULL COMMENT '班级编号',
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    major      VARCHAR(50) NOT NULL COMMENT '专业',
    PRIMARY KEY (class_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '班级表';

-- 2. 学生表（class_id 为外键，关联班级表）
CREATE TABLE t_student (
    student_id   VARCHAR(20)  NOT NULL COMMENT '学号（主键，唯一）',
    student_name VARCHAR(50)  NOT NULL COMMENT '姓名',
    sex          VARCHAR(2)   NOT NULL COMMENT '性别（男/女）',
    age          INT          NOT NULL COMMENT '年龄',
    birthday     DATE         NOT NULL COMMENT '出生年月',
    address      VARCHAR(100) NOT NULL DEFAULT '' COMMENT '地址',
    phone        VARCHAR(11)  NOT NULL COMMENT '手机号',
    email        VARCHAR(100) NOT NULL COMMENT '邮箱',
    class_id     VARCHAR(20)  NOT NULL COMMENT '所在班级（外键）',
    PRIMARY KEY (student_id),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES t_class (class_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生表';

-- 3. 用户表（role 区分角色；student_id 为外键，学生账号绑定学生表）
CREATE TABLE t_user (
    username   VARCHAR(50) NOT NULL COMMENT '用户名',
    password   VARCHAR(64) NOT NULL COMMENT '密码（SHA-256 摘要）',
    role       VARCHAR(20) NOT NULL COMMENT '角色：ADMIN 管理员 / STUDENT 学生',
    student_id VARCHAR(20)     NULL COMMENT '学生账号绑定的学号（外键，管理员为 NULL）',
    PRIMARY KEY (username),
    CONSTRAINT fk_user_student FOREIGN KEY (student_id)
        REFERENCES t_student (student_id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- ===================== 初始数据 =====================

INSERT INTO t_class (class_id, class_name, major) VALUES
('C2401', '计算机2401班', '计算机科学与技术'),
('C2402', '软件2401班', '软件工程'),
('C2403', '网络2401班', '网络工程');

INSERT INTO t_student (student_id, student_name, sex, age, birthday, address, phone, email, class_id) VALUES
('2024001', '张三', '男', 20, '2006-05-12', '北京市海淀区', '13800138001', 'zhangsan@example.com', 'C2401'),
('2024002', '李四', '女', 19, '2007-03-08', '上海市浦东新区', '13900139002', 'lisi@example.com', 'C2402'),
('2024003', '王五', '男', 21, '2005-11-30', '广州市天河区', '13700137003', 'wangwu@example.com', 'C2401'),
('2024004', '赵六', '女', 20, '2006-08-21', '成都市武侯区', '13600136004', 'zhaoliu@example.com', 'C2403');

-- 密码 123456 的 SHA-256 摘要：
-- 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
INSERT INTO t_user (username, password, role, student_id) VALUES
('admin',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'ADMIN',   NULL),
('2024001', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'STUDENT', '2024001'),
('2024002', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'STUDENT', '2024002');
