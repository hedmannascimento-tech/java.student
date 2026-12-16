package studentinfomanagement.util;

import studentinfomanagement.Person;
import studentinfomanagement.Student;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * 输入校验工具类：所有字段的格式校验集中写在这里。
 * 校验不通过时抛出 IllegalArgumentException，异常信息就是给用户看的提示文字。
 */
public class Validator {

    // 手机号：1 开头，第二位 3~9，共 11 位数字
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    // 邮箱：简单但够用的格式，例如 zhangsan@example.com
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    // 学号：4~20 位字母或数字
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^[A-Za-z0-9]{4,20}$");
    // 出生日期格式：yyyy-MM-dd
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    private Validator() {
    }

    /**
     * 校验学生全部字段。
     */
    public static void checkStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("学生信息不能为空");
        }
        checkStudentId(student.getStudentId());

        // 多态：把 Student 对象当作 Person 接口来用，基础字段的校验统一在 checkBasicInfo 里完成
        Person person = student;
        checkBasicInfo(person);

        // 年龄：必须是整数，并且范围合理
        requireText(student.getAge(), "年龄");
        int age;
        try {
            age = Integer.parseInt(student.getAge());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("年龄必须是整数，例如 20");
        }
        if (age < 1 || age > 120) {
            throw new IllegalArgumentException("年龄必须在 1~120 之间");
        }

        // 出生日期：格式 yyyy-MM-dd，必须是真实存在的日期，且不能晚于今天
        requireText(student.getBirthday(), "出生日期");
        if (!DATE_PATTERN.matcher(student.getBirthday()).matches()) {
            throw new IllegalArgumentException("出生日期格式不正确，应为 yyyy-MM-dd（例如 2006-05-12）");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); // 禁止自动把 2006-13-45 这样的非法日期"修正"成别的日期
        Date birthday;
        try {
            birthday = sdf.parse(student.getBirthday());
        } catch (ParseException e) {
            throw new IllegalArgumentException("出生日期不是有效日期，请重新选择");
        }
        if (birthday.after(new Date())) {
            throw new IllegalArgumentException("出生日期不能晚于今天");
        }

        // 所在班级
        requireText(student.getClassId(), "所在班级");

        // 地址为选填，若填写则限制长度
        if (student.getAddress() != null && student.getAddress().length() > 100) {
            throw new IllegalArgumentException("地址不能超过 100 个字");
        }
    }

    /** 校验学号格式 */
    public static void checkStudentId(String studentId) {
        requireText(studentId, "学号");
        if (!STUDENT_ID_PATTERN.matcher(studentId).matches()) {
            throw new IllegalArgumentException("学号必须是 4~20 位字母或数字");
        }
    }

    /**
     * 校验所有"人"共有的基础字段。
     * 参数是 Person 接口类型，实际传入的是 Student 对象（多态）。
     */
    public static void checkBasicInfo(Person person) {
        if (person == null) {
            throw new IllegalArgumentException("人员信息不能为空");
        }
        // 姓名
        requireText(person.getName(), "姓名");
        if (person.getName().length() > 20) {
            throw new IllegalArgumentException("姓名不能超过 20 个字");
        }
        // 性别
        requireText(person.getSex(), "性别");
        if (!"男".equals(person.getSex()) && !"女".equals(person.getSex())) {
            throw new IllegalArgumentException("性别只能是“男”或“女”");
        }
        // 电话
        requireText(person.getPhone(), "电话");
        if (!PHONE_PATTERN.matcher(person.getPhone()).matches()) {
            throw new IllegalArgumentException("电话号码格式不正确，应为 11 位手机号（例如 13800138000）");
        }
        // 邮箱
        requireText(person.getEmail(), "邮箱");
        if (person.getEmail().length() > 100) {
            throw new IllegalArgumentException("邮箱不能超过 100 个字符");
        }
        if (!EMAIL_PATTERN.matcher(person.getEmail()).matches()) {
            throw new IllegalArgumentException("邮箱格式不正确（例如 zhangsan@example.com）");
        }
    }

    /** 通用非空校验：value 为 null 或全是空格时给出提示 */
    private static void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
    }
}
