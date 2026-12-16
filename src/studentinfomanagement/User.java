package studentinfomanagement;

/**
 * 登录用户类：对应数据库中的 t_user 表。
 * role 只有两种取值：ADMIN（管理员）和 STUDENT（学生）。
 */
public class User {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT";

    private String username;   // 用户名
    private String password;   // 密码（数据库里存的是 SHA-256 摘要，登录成功后会被清空）
    private String role;       // 角色
    private String studentId;  // 学生账号绑定的学号，管理员为 null

    public User(String username, String password, String role, String studentId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.studentId = studentId;
    }

    /** 判断是不是管理员 */
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    /** 判断是不是学生 */
    public boolean isStudent() {
        return ROLE_STUDENT.equals(role);
    }

    /** 角色的中文名称，用于界面显示 */
    public String getRoleName() {
        if (isAdmin()) {
            return "管理员";
        }
        if (isStudent()) {
            return "学生";
        }
        return "未知角色";
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
}
