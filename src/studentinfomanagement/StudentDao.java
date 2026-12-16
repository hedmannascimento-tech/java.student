package studentinfomanagement;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据访问类：所有和数据库打交道的 SQL 都集中写在这里。
 * 每个方法都是固定套路：拿到连接 -> 写 SQL（参数用 ? 占位）-> 执行 -> 处理结果。
 */
public class StudentDao {

    // 查询学生时顺便把班级名称也查出来（关联 t_class 表）
    private static final String BASE_SQL =
            "SELECT s.student_id, s.student_name, s.sex, s.age, s.birthday, s.address, "
                    + "s.phone, s.email, s.class_id, c.class_name "
                    + "FROM t_student s LEFT JOIN t_class c ON s.class_id = c.class_id ";

    /** 登录：按用户名和密码摘要查询，查不到返回 null */
    public User login(String username, String passwordHash) {
        String sql = "SELECT username, role, student_id FROM t_user WHERE username = ? AND password = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getString("username"),
                            rs.getString("role"),
                            rs.getString("student_id"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("登录查询失败：" + e.getMessage(), e);
        }
    }

    /** 查询所有班级（下拉框选择班级时要用） */
    public List<Clazz> listClasses() {
        String sql = "SELECT class_id, class_name, major FROM t_class ORDER BY class_id";
        List<Clazz> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Clazz(rs.getString("class_id"),
                        rs.getString("class_name"),
                        rs.getString("major")));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询班级失败：" + e.getMessage(), e);
        }
    }

    /** 判断某个班级编号是否存在 */
    public boolean classExists(String classId) {
        String sql = "SELECT 1 FROM t_class WHERE class_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // 查到一行就说明存在
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询班级失败：" + e.getMessage(), e);
        }
    }

    /**
     * 组合条件查询学生。四个条件都可以为 null（为 null 表示这个条件不限制）：
     * 学号精确匹配、姓名模糊匹配、性别筛选、班级筛选。
     */
    public List<Student> search(String studentId, String name, String sex, String classId) {
        StringBuilder sql = new StringBuilder(BASE_SQL + "WHERE 1 = 1 ");
        List<String> params = new ArrayList<>(); // 按顺序保存每个 ? 要设置的值

        if (studentId != null) {
            sql.append("AND s.student_id = ? ");
            params.add(studentId);
        }
        if (name != null) {
            sql.append("AND s.student_name LIKE ? ");
            params.add("%" + name + "%"); // 模糊查询：前后加 %
        }
        if (sex != null) {
            sql.append("AND s.sex = ? ");
            params.add(sex);
        }
        if (classId != null) {
            sql.append("AND s.class_id = ? ");
            params.add(classId);
        }
        sql.append("ORDER BY s.student_id");

        List<Student> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i)); // 第 i+1 个 ? 填入对应的值
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询学生失败：" + e.getMessage(), e);
        }
    }

    /** 按学号查询一名学生，找不到返回 null */
    public Student findById(String studentId) {
        String sql = BASE_SQL + "WHERE s.student_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询学生失败：" + e.getMessage(), e);
        }
    }

    /** 判断学号是否已存在（新增时防止重复） */
    public boolean existsById(String studentId) {
        String sql = "SELECT 1 FROM t_student WHERE student_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询学号失败：" + e.getMessage(), e);
        }
    }

    /** 新增一名学生，成功返回 true */
    public boolean add(Student student) {
        String sql = "INSERT INTO t_student "
                + "(student_id, student_name, sex, age, birthday, address, phone, email, class_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getStudentName());
            ps.setString(3, student.getSex());
            ps.setInt(4, Integer.parseInt(student.getAge()));
            ps.setDate(5, Date.valueOf(student.getBirthday()));
            ps.setString(6, student.getAddress());
            ps.setString(7, student.getPhone());
            ps.setString(8, student.getEmail());
            ps.setString(9, student.getClassId());
            return ps.executeUpdate() > 0; // 影响行数大于 0 表示成功
        } catch (SQLException e) {
            throw new RuntimeException("添加学生失败：" + e.getMessage(), e);
        }
    }

    /** 按学号修改学生信息（学号本身不能改），成功返回 true */
    public boolean update(Student student) {
        String sql = "UPDATE t_student SET student_name = ?, sex = ?, age = ?, birthday = ?, "
                + "address = ?, phone = ?, email = ?, class_id = ? WHERE student_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentName());
            ps.setString(2, student.getSex());
            ps.setInt(3, Integer.parseInt(student.getAge()));
            ps.setDate(4, Date.valueOf(student.getBirthday()));
            ps.setString(5, student.getAddress());
            ps.setString(6, student.getPhone());
            ps.setString(7, student.getEmail());
            ps.setString(8, student.getClassId());
            ps.setString(9, student.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("修改学生失败：" + e.getMessage(), e);
        }
    }

    /** 按学号删除学生，成功返回 true */
    public boolean delete(String studentId) {
        String sql = "DELETE FROM t_student WHERE student_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("删除学生失败：" + e.getMessage(), e);
        }
    }

    /** 把查询结果中的一行数据，封装成一个 Student 对象 */
    private Student mapRow(ResultSet rs) throws SQLException {
        Date birthday = rs.getDate("birthday"); // 数据库日期转为 yyyy-MM-dd 文本
        return new Student(
                rs.getString("student_id"),
                rs.getString("student_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("sex"),
                String.valueOf(rs.getInt("age")),
                birthday == null ? "" : birthday.toString(),
                rs.getString("class_id"),
                rs.getString("class_name"));
    }
}
