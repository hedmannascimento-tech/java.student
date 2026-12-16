package studentinfomanagement.dao;

import studentinfomanagement.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生表（t_student）的数据访问类。
 * 所有带参数的 SQL 都使用 PreparedStatement，参数用 ? 占位，再通过 setString/setInt 设置。
 */
public class StudentDao extends BaseDao {

    // 查询学生时顺便把班级名称关联出来（LEFT JOIN 班级表）
    private static final String BASE_SQL =
            "SELECT s.student_id, s.student_name, s.sex, s.age, s.birthday, s.address, "
                    + "s.phone, s.email, s.class_id, c.class_name "
                    + "FROM t_student s LEFT JOIN t_class c ON s.class_id = c.class_id ";

    /**
     * 组合条件查询学生。
     * 每个条件都可以为空（为空表示不限制该条件）：
     *   studentId 学号精确查询；name 姓名模糊查询；sex 性别筛选；classId 班级筛选。
     */
    public List<Student> search(String studentId, String name, String sex, String classId) {
        // SQL 只拼接固定的条件片段，具体的值全部用 ? 占位，仍然由 PreparedStatement 设置参数
        StringBuilder sql = new StringBuilder(BASE_SQL);
        sql.append("WHERE 1 = 1 ");
        List<String> params = new ArrayList<>();

        if (studentId != null && !studentId.isEmpty()) {
            sql.append("AND s.student_id = ? ");
            params.add(studentId);
        }
        if (name != null && !name.isEmpty()) {
            sql.append("AND s.student_name LIKE ? ");
            params.add("%" + name + "%"); // 模糊查询：前后加 %
        }
        if (sex != null && !sex.isEmpty()) {
            sql.append("AND s.sex = ? ");
            params.add(sex);
        }
        if (classId != null && !classId.isEmpty()) {
            sql.append("AND s.class_id = ? ");
            params.add(classId);
        }
        sql.append("ORDER BY s.student_id");

        List<Student> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i)); // 第 i+1 个 ? 赋值
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询学生信息失败：" + e.getMessage(), e);
        }
    }

    /**
     * 根据学号查询单个学生，找不到返回 null。
     */
    public Student findById(String studentId) {
        String sql = BASE_SQL + "WHERE s.student_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询学生信息失败：" + e.getMessage(), e);
        }
    }

    /**
     * 判断学号是否已经存在，用于新增时校验学号唯一性。
     */
    public boolean existsById(String studentId) {
        String sql = "SELECT 1 FROM t_student WHERE student_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("校验学号是否存在失败：" + e.getMessage(), e);
        }
    }

    /**
     * 新增一名学生。插入成功返回 true。
     */
    public boolean add(Student student) {
        String sql = "INSERT INTO t_student "
                + "(student_id, student_name, sex, age, birthday, address, phone, email, class_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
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
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("添加学生失败：" + e.getMessage(), e);
        }
    }

    /**
     * 根据学号修改学生信息（学号本身不能修改）。修改成功返回 true。
     */
    public boolean update(Student student) {
        String sql = "UPDATE t_student SET student_name = ?, sex = ?, age = ?, birthday = ?, "
                + "address = ?, phone = ?, email = ?, class_id = ? WHERE student_id = ?";
        try (Connection conn = getConnection();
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
            throw new RuntimeException("修改学生信息失败：" + e.getMessage(), e);
        }
    }

    /**
     * 根据学号删除学生。删除成功返回 true。
     */
    public boolean delete(String studentId) {
        String sql = "DELETE FROM t_student WHERE student_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("删除学生失败：" + e.getMessage(), e);
        }
    }

    /**
     * 把结果集中的一行数据封装成 Student 对象。
     */
    private Student mapRow(ResultSet rs) throws SQLException {
        Date birthday = rs.getDate("birthday");
        String birthdayText = (birthday == null) ? "" : birthday.toString(); // yyyy-MM-dd
        return new Student(
                rs.getString("student_id"),
                rs.getString("student_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("sex"),
                String.valueOf(rs.getInt("age")),
                birthdayText,
                rs.getString("class_id"),
                rs.getString("class_name"));
    }
}
