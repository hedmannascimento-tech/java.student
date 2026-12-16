package studentinfomanagement;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * 业务层：登录校验、权限控制、保存前的规则检查都在这里完成。
 * 界面层只负责收集输入和显示结果；就算有人绕过界面直接调用这里的方法，
 * 没有权限的操作也会被拦截并报错。
 */
public class StudentService {

    private final StudentDao dao = new StudentDao();

    /** 登录：用户名和密码都正确才返回 User，否则抛出带中文提示的异常 */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("请输入用户名");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("请输入密码");
        }
        // 数据库中存的是密码的 SHA-256 摘要，所以先算出摘要再拿去比对
        User user = dao.login(username.trim(), sha256(password));
        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return user;
    }

    /** 查询所有班级 */
    public List<Clazz> listClasses() {
        return dao.listClasses();
    }

    /**
     * 查询学生：
     * 管理员可以按条件查所有人；学生不管传什么条件，都只能查到自己那一条。
     */
    public List<Student> queryStudents(User loginUser, String studentId, String name, String sex, String classId) {
        requireLogin(loginUser);
        if (loginUser.isStudent()) {
            List<Student> list = new ArrayList<>();
            Student own = dao.findById(loginUser.getStudentId());
            if (own != null) {
                list.add(own);
            }
            return list;
        }
        return dao.search(trimToNull(studentId), trimToNull(name), trimToNull(sex), trimToNull(classId));
    }

    /** 新增学生：只有管理员可以操作 */
    public void addStudent(User loginUser, Student student) {
        requireAdmin(loginUser, "添加学生");
        trimAll(student);
        Validator.checkStudent(student);
        if (!dao.classExists(student.getClassId())) {
            throw new IllegalArgumentException("所选班级不存在，请重新选择");
        }
        if (dao.existsById(student.getStudentId())) {
            throw new IllegalArgumentException("学号 " + student.getStudentId() + " 已存在，不能重复添加");
        }
        if (!dao.add(student)) {
            throw new RuntimeException("添加学生失败");
        }
    }

    /**
     * 修改学生信息：
     * 管理员可以修改任意学生（包括换班）；
     * 学生只能修改本人信息，且班级强制保持原样。
     */
    public void updateStudent(User loginUser, Student student) {
        requireLogin(loginUser);
        if (student == null) {
            throw new IllegalArgumentException("学生信息不能为空");
        }
        if (loginUser.isStudent() && !loginUser.getStudentId().equals(student.getStudentId())) {
            throw new SecurityException("无权限：学生只能修改本人的信息");
        }
        trimAll(student);
        Student old = dao.findById(student.getStudentId());
        if (old == null) {
            throw new IllegalArgumentException("学号 " + student.getStudentId() + " 不存在，无法修改");
        }
        if (loginUser.isStudent()) {
            student.setClassId(old.getClassId()); // 学生不能自己换班
        } else if (!dao.classExists(student.getClassId())) {
            throw new IllegalArgumentException("所选班级不存在，请重新选择");
        }
        Validator.checkStudent(student);
        if (!dao.update(student)) {
            throw new RuntimeException("修改学生失败");
        }
    }

    /** 删除学生：只有管理员可以操作 */
    public void deleteStudent(User loginUser, String studentId) {
        requireAdmin(loginUser, "删除学生");
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("请先选择要删除的学生");
        }
        String id = studentId.trim();
        if (dao.findById(id) == null) {
            throw new IllegalArgumentException("学号 " + id + " 不存在，无法删除");
        }
        if (!dao.delete(id)) {
            throw new RuntimeException("删除学生失败");
        }
    }

    /** 检查是否已登录 */
    private void requireLogin(User user) {
        if (user == null) {
            throw new SecurityException("请先登录");
        }
    }

    /** 检查当前用户是不是管理员 */
    private void requireAdmin(User user, String action) {
        requireLogin(user);
        if (!user.isAdmin()) {
            throw new SecurityException("无权限：只有管理员可以" + action);
        }
    }

    /** 去掉每个字段前后的多余空格 */
    private void trimAll(Student s) {
        s.setStudentId(trim(s.getStudentId()));
        s.setStudentName(trim(s.getStudentName()));
        s.setEmail(trim(s.getEmail()));
        s.setPhone(trim(s.getPhone()));
        s.setAddress(trim(s.getAddress()));
        s.setSex(trim(s.getSex()));
        s.setAge(trim(s.getAge()));
        s.setBirthday(trim(s.getBirthday()));
        s.setClassId(trim(s.getClassId()));
    }

    private static String trim(String text) {
        return text == null ? "" : text.trim();
    }

    private static String trimToNull(String text) {
        String result = trim(text);
        return result.isEmpty() ? null : result;
    }

    /** 计算字符串的 SHA-256 摘要，返回 64 位十六进制文本 */
    private static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败：" + e.getMessage(), e);
        }
    }
}
