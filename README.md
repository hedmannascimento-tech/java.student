# 学生信息管理系统（Java + Swing + MySQL）

一个适合初学者阅读的学生信息管理系统：登录、角色权限、学生信息增删改查、条件查询、输入校验。
全部源码在 `src/studentinfomanagement/` 一个包里，共 13 个 Java 文件、约 1200 行。

## 一、怎么运行

1. 初始化数据库（只需一次，会重置数据；本机已经执行过）：
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
2. 核对数据库密码：打开 `src/studentinfomanagement/db.properties`，如本机 MySQL 密码不是 `123456`，改 `jdbc.password`。
3. 在 IDEA 中打开项目 `JingYu`，展开 `src/studentinfomanagement/Main.java`，右键 → `Run 'Main.main()'`。

### 测试账号（密码都是 `123456`）

| 角色 | 用户名 | 能做什么 |
| --- | --- | --- |
| 管理员 | `admin` | 查询、新增、修改、删除所有学生 |
| 学生 | `2024001`（张三） | 只能查看、修改本人信息，不能改班级 |
| 学生 | `2024002`（李四） | 同上 |

## 二、文件清单（按调用顺序看最省力）

```
JingYu/
├─ lib/mysql-connector-j-8.0.33.jar   MySQL 8 驱动
├─ sql/schema.sql                     建库建表 + 初始数据
└─ src/studentinfomanagement/
   ├─ Studnet.java      你写的实体类（原样保留，字段：学号/姓名/邮箱/电话/地址/性别/年龄/生日）
   ├─ Person.java        接口：getName / getSex / getPhone / getEmail
   ├─ Student.java       继承 Studnet，增加 classId、className，实现 Person（继承 + 接口）
   ├─ Clazz.java         班级实体（下拉框显示班级名称）
   ├─ User.java          登录用户（ADMIN 管理员 / STUDENT 学生）
   ├─ DBUtil.java        读取 db.properties，获取数据库连接
   ├─ StudentDao.java    所有 SQL：登录查询、班级查询、学生增删改查、条件查询
   ├─ Validator.java     字段校验（非空、学号/手机号/邮箱格式、年龄、日期）
   ├─ StudentService.java 业务层：登录、权限判断、保存前检查（多态：把 Student 当 Person 校验）
   ├─ Main.java          程序入口：设置字体，打开登录窗口
   ├─ LoginFrame.java    登录窗口
   ├─ StudentFrame.java  主窗口：查询栏 + 表格 + 按钮（按角色显示不同按钮）
   ├─ StudentDialog.java 新增/修改表单（出生日期用日期选择器）
   ├─ db.properties      数据库连接配置（含密码，已忽略，不进 Git）
   └─ db.properties.example  配置模板
```

## 三、数据流向（答辩时按这条线讲）

`界面(LoginFrame/StudentFrame/StudentDialog)` → `StudentService（权限、校验）` → `StudentDao（SQL）` → `DBUtil（连接）` → `MySQL（student_info_db）`

- 权限在 `StudentService` 里判断，不只靠界面隐藏按钮：学生查别人、改别人、增删学生都会被拦截并报错。
- 所有 SQL 都用 `PreparedStatement` 和 `?` 占位，防止 SQL 注入。
- 数据库连接配置在 `db.properties` 里，不写死在代码中。

## 四、数据库（3 张表）

- `t_class`（班级表）：class_id 主键
- `t_student`（学生表）：student_id 主键，class_id 外键关联 t_class（一个班级多名学生）
- `t_user`（用户表）：username 主键，student_id 外键关联 t_student（`ON DELETE CASCADE`，删学生时账号一起删）；管理员该字段为 NULL
- 数据库里存的是密码的 SHA-256 摘要，不是明文

## 五、常见问题

- **Unknown database 'student_info_db'**：执行一次 `sql/schema.sql`。
- **Access denied for user 'root'**：`db.properties` 里密码改成你本机 MySQL 的密码。
- **想恢复初始数据**：重新执行 `mysql -u root -p < sql/schema.sql`。
