# 学生信息管理系统（Java + Swing + MySQL + JDBC）

一个适合 Java 初学者阅读和答辩的学生信息管理系统课程设计：
采用 **界面层 / 业务层 / 数据访问层** 分层结构，支持登录、角色权限控制、学生信息增删改查、组合查询和输入校验。

## 一、功能对照（作业要求）

| 要求 | 实现位置 |
| --- | --- |
| 至少 3 张表，含用户/角色表，有主外键关联 | `sql/schema.sql`：`t_class`（班级表）、`t_student`（学生表）、`t_user`（用户表） |
| ER 图说明表间关系 | `docs/ER图.svg`（用浏览器打开即可查看/截图） |
| 登录与不同角色权限控制，权限校验在业务层完成 | `service/StudentService.java`：管理员可增删改查；学生只能查/改本人，且不能改班级；越权会抛异常 |
| Java + MySQL + JDBC，参数化 SQL 用 PreparedStatement | `dao/*.java` 全部使用 `PreparedStatement` + `?` 占位符 |
| 连接信息外置到配置文件 | `src/studentinfomanagement/db.properties`（模板见 `db.properties.example`） |
| 面向对象：继承、接口、多态、集合框架 | `Student extends Studnet implements Person`；`Validator.checkBasicInfo(Person)` 多态调用；`List<Student>` 等 |
| 界面美观、表格展示、删除/退出二次确认 | `ui/LoginFrame`、`ui/StudentFrame`、`ui/StudentDialog`、`ui/UIUtil` |
| 输入校验与明确异常提示 | `util/Validator.java` + 各层异常提示弹窗，不静默吞异常 |

## 二、运行步骤

1. **初始化数据库**（只需一次，会重置数据）：
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
   数据库名：`student_info_db`，初始数据：3 个班级、4 名学生、3 个账号。
2. **确认数据库密码**：打开 `src/studentinfomanagement/db.properties`，如果本机 MySQL 密码不是 `123456`，改 `jdbc.password`。
3. **在 IDEA 中打开项目 `JingYu`**：如果之前已经打开，执行 `File → Reload All from Disk`（或重启 IDEA），
   让 IDEA 识别新增的源码目录和 `lib/mysql-connector-j-8.0.33.jar` 依赖。
4. **运行入口**：展开 `src/studentinfomanagement/ui/Main.java`，右键 → `Run 'Main.main()'`。

### 测试账号（密码统一为 `123456`）

| 角色 | 用户名 | 能做什么 |
| --- | --- | --- |
| 管理员 | `admin` | 查询、新增、修改、删除所有学生 |
| 学生 | `2024001`（张三） | 只能查看和修改本人信息（不能改班级） |
| 学生 | `2024002`（李四） | 同上 |

> 登录窗口也直接显示了测试账号提示；密码在数据库中以 SHA-256 摘要保存。

## 三、项目结构（每个文件干什么）

```
JingYu/
├─ lib/mysql-connector-j-8.0.33.jar        MySQL 8 JDBC 驱动
├─ sql/schema.sql                          建库建表 + 初始数据
├─ docs/ER图.svg                           ER 图（表间关系）
└─ src/studentinfomanagement/
   ├─ Studnet.java                        你写的学生实体类（保持原样）
   ├─ Student.java                         继承 Studnet，补充 classId/className，实现 Person
   ├─ Person.java                          接口：getName/getSex/getPhone/getEmail
   ├─ User.java                            登录用户（角色 ADMIN/STUDENT）
   ├─ Clazz.java                           班级实体
   ├─ db.properties                        数据库连接配置（含密码，不提交）
   ├─ db.properties.example                配置模板
   ├─ util/
   │  ├─ DBUtil.java                       读取配置、获取连接
   │  ├─ PasswordUtil.java                 SHA-256 密码摘要
   │  └─ Validator.java                    所有字段校验（非空/格式/范围）
   ├─ dao/
   │  ├─ BaseDao.java                      抽象基类：统一获取连接
   │  ├─ UserDao.java                      查用户（登录用）
   │  ├─ ClassDao.java                     查班级
   │  └─ StudentDao.java                   学生增删改查、组合查询
   ├─ service/StudentService.java          业务层：登录、权限、校验、规则
   └─ ui/
      ├─ Main.java                         入口：设置字体风格，打开登录窗
      ├─ UIUtil.java                       统一颜色/字体/按钮样式
      ├─ LoginFrame.java                   登录窗口
      ├─ StudentFrame.java                 主窗口（查询栏 + 表格 + 按钮栏）
      └─ StudentDialog.java                新增/修改表单（含日期选择器）
```

## 四、数据库设计（ER 关系）

- `t_class.class_id`（主键） ← `t_student.class_id`（外键）：**一个班级有多名学生（1:N）**
- `t_student.student_id`（主键） ← `t_user.student_id`（外键，可为空，`ON DELETE CASCADE`）：**一个学生账号绑定一名学生（1:1）**；管理员账号该字段为 `NULL`
- 删除学生时，其绑定的登录账号会随外键级联删除（界面删除前有二次确认）。

详细的 ER 图见 `docs/ER图.svg`。

## 五、校验规则

- 必填项：学号、姓名、性别、年龄、出生日期、所在班级、电话、邮箱（地址选填）
- 学号：4~20 位字母或数字，且不能与已有学号重复
- 姓名：非空，不超过 20 个字
- 性别：只能是 `男` 或 `女`
- 年龄：整数，1~120
- 出生日期：通过日期选择器选择（yyyy-MM-dd），必须是真实日期且不能晚于今天
- 电话：11 位手机号（`1[3-9]` 开头）
- 邮箱：必须符合 `xxx@xxx.xx` 格式
- 密码校验：登录时把输入密码做 SHA-256 后与数据库摘要比对

## 六、常见问题

- **Unknown database 'student_info_db'**：还没执行 `sql/schema.sql`，执行一次即可。
- **Access denied for user 'root'**：`db.properties` 里的密码和本机 MySQL 不一致，改成你自己的密码。
- **找不到 MySQL 驱动类**：执行 `File → Reload All from Disk` 或重启 IDEA，确认 `JingYu.iml` 中的 `lib/mysql-connector-j-8.0.33.jar` 依赖已加载。
- **中文乱码**：确保 IDEA 编码为 UTF-8（`.idea/encoding.xml` 已配置），命令行运行加 `-Dfile.encoding=UTF-8`。
- **想恢复初始数据**：重新执行 `mysql -u root -p < sql/schema.sql` 即可。
