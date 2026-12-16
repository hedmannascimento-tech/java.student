package studentinfomanagement.dao;

import studentinfomanagement.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 用户表（t_user）的数据访问类：只负责和数据库打交道。
 */
public class UserDao extends BaseDao {

    /**
     * 根据用户名查询用户。
     * 使用 PreparedStatement 的 ? 占位符传参，防止 SQL 注入。
     *
     * @return 找到返回 User 对象，找不到返回 null
     */
    public User findByUsername(String username) {
        String sql = "SELECT username, password, role, student_id FROM t_user WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role"),
                            rs.getString("student_id"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败：" + e.getMessage(), e);
        }
    }
}
