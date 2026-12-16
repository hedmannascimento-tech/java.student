package studentinfomanagement;

/**
 * 登录用户：对应数据库 t_user 表。
 * role 只有两种值：ADMIN（管理员）、STUDENT（学生）。
 * 注意：密码只用于登录时的数据库查询，这里不保存密码。
 */
public class User {

    private final String username;   // 用户名
    private final String role;       // 角色：ADMIN 或 STUDENT
    private final String studentId;  // 学生账号绑定的学号；管理员账号为 null

    public User(String username, String role, String studentId) {
        this.username = username;
        this.role = role;
        this.studentId = studentId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getStudentId() {
        return studentId;
    }

    /** 是不是管理员 */
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    /** 是不是学生 */
    public boolean isStudent() {
        return "STUDENT".equals(role);
    }
}
