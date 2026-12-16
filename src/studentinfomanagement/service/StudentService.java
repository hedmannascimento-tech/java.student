package studentinfomanagement.service;

import studentinfomanagement.Clazz;
import studentinfomanagement.Student;
import studentinfomanagement.User;
import studentinfomanagement.dao.ClassDao;
import studentinfomanagement.dao.StudentDao;
import studentinfomanagement.dao.UserDao;
import studentinfomanagement.util.PasswordUtil;
import studentinfomanagement.util.Validator;

import java.util.ArrayList;
import java.util.List;

/**
 * 业务层（Service）：负责登录校验、权限控制和业务规则检查。
 *
 * 重要：权限校验必须在这里完成（不能只靠界面隐藏按钮）。
 * 即使有人绕过界面直接调用这里的方法，没有权限的操作也会被拦截并抛出异常。
 */
public class StudentService {

    private final UserDao userDao = new UserDao();
    private final StudentDao studentDao = new StudentDao();
    private final ClassDao classDao = new ClassDao();

    /**
     * 登录：校验用户名和密码。
     * 密码经 SHA-256 加密后与数据库中的摘要比对；成功后清空 User 中的密码字段。
     */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("请输入用户名");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("请输入密码");
        }
        User user = userDao.findByUsername(username.trim());
        // 用户名不存在和密码错误给同一个提示，避免别人猜测哪些用户名存在
        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!PasswordUtil.sha256(password).equalsIgnoreCase(user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (user.isStudent() && (user.getStudentId() == null || user.getStudentId().trim().isEmpty())) {
            throw new IllegalArgumentException("该学生账号没有绑定学生信息，请联系管理员");
        }
        user.setPassword(null); // 登录成功后不再保留密码摘要
        return user;
    }

    /** 查询所有班级（新增/修改学生时下拉框要用） */
    public List<Clazz> listClasses() {
        return classDao.findAll();
    }

    /**
     * 查询学生列表。
     * 管理员：可以按 学号(精确)、姓名(模糊)、性别、班级 组合查询；
     * 学生：无论传入什么条件，都只能查到自己绑定学号的那一条记录（业务层强制限制）。
     */
    public List<Student> queryStudents(User loginUser, String studentId, String name, String sex, String classId) {
        requireLogin(loginUser);
        if (loginUser.isStudent()) {
            List<Student> result = new ArrayList<>();
            Student own = studentDao.findById(loginUser.getStudentId());
            if (own != null) {
                result.add(own);
            }
            return result;
        }
        return studentDao.search(trimToNull(studentId), trimToNull(name), trimToNull(sex), trimToNull(classId));
    }

    /**
     * 新增学生：只有管理员可以操作。
     */
    public void addStudent(User loginUser, Student student) {
        requireLogin(loginUser);
        requireAdmin(loginUser, "添加学生");
        normalize(student);
        Validator.checkStudent(student);
        checkClassExists(student.getClassId());
        // 学号唯一性校验
        if (studentDao.existsById(student.getStudentId())) {
            throw new IllegalArgumentException("学号 " + student.getStudentId() + " 已存在，不能重复添加");
        }
        if (!studentDao.add(student)) {
            throw new RuntimeException("添加学生失败，请稍后重试");
        }
    }

    /**
     * 修改学生信息：
     * 管理员：可以修改任意学生的信息（包括调整班级）；
     * 学生：只能修改本人的信息，并且不能修改自己的班级（业务层强制保留原班级）。
     */
    public void updateStudent(User loginUser, Student student) {
        requireLogin(loginUser);
        if (student == null) {
            throw new IllegalArgumentException("学生信息不能为空");
        }
        normalize(student);

        if (loginUser.isStudent()) {
            if (!loginUser.getStudentId().equals(student.getStudentId())) {
                throw new SecurityException("无权限：学生只能修改本人的信息");
            }
        } else if (!loginUser.isAdmin()) {
            throw new SecurityException("无权限：未知的角色，无法修改学生信息");
        }

        Student old = studentDao.findById(student.getStudentId());
        if (old == null) {
            throw new IllegalArgumentException("学号 " + student.getStudentId() + " 不存在，无法修改");
        }

        if (loginUser.isStudent()) {
            // 学生不能改班级，强制使用数据库里原来的班级编号
            student.setClassId(old.getClassId());
        } else {
            checkClassExists(student.getClassId());
        }

        Validator.checkStudent(student);
        if (!studentDao.update(student)) {
            throw new RuntimeException("修改学生信息失败，请稍后重试");
        }
    }

    /**
     * 删除学生：只有管理员可以操作。
     * 如果该学生绑定了登录账号，数据库外键设置了级联删除，账号会一起被删除。
     */
    public void deleteStudent(User loginUser, String studentId) {
        requireLogin(loginUser);
        requireAdmin(loginUser, "删除学生");
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("请选择要删除的学生");
        }
        String id = studentId.trim();
        if (studentDao.findById(id) == null) {
            throw new IllegalArgumentException("学号 " + id + " 不存在，无法删除");
        }
        if (!studentDao.delete(id)) {
            throw new RuntimeException("删除学生失败，请稍后重试");
        }
    }

    /** 检查是否已经登录 */
    private void requireLogin(User user) {
        if (user == null) {
            throw new SecurityException("请先登录");
        }
    }

    /** 检查当前用户是不是管理员，不是就拦截 */
    private void requireAdmin(User user, String action) {
        if (!user.isAdmin()) {
            throw new SecurityException("无权限：只有管理员可以" + action);
        }
    }

    /** 检查班级是否存在 */
    private void checkClassExists(String classId) {
        if (!classDao.existsById(classId)) {
            throw new IllegalArgumentException("所选班级不存在，请重新选择班级");
        }
    }

    /** 去掉学生各字段前后的空格，避免用户不小心多打了空格 */
    private void normalize(Student s) {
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

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String trimToNull(String value) {
        String text = trim(value);
        return text.isEmpty() ? null : text;
    }
}
