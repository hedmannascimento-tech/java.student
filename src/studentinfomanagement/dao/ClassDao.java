package studentinfomanagement.dao;

import studentinfomanagement.Clazz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 班级表（t_class）的数据访问类。
 */
public class ClassDao extends BaseDao {

    /**
     * 查询所有班级，按班级编号排序。
     */
    public List<Clazz> findAll() {
        String sql = "SELECT class_id, class_name, major FROM t_class ORDER BY class_id";
        List<Clazz> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Clazz(
                        rs.getString("class_id"),
                        rs.getString("class_name"),
                        rs.getString("major")));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询班级列表失败：" + e.getMessage(), e);
        }
    }

    /**
     * 判断某个班级编号是否存在，用于保存学生前检查班级是否合法。
     */
    public boolean existsById(String classId) {
        String sql = "SELECT 1 FROM t_class WHERE class_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("校验班级是否存在失败：" + e.getMessage(), e);
        }
    }
}
