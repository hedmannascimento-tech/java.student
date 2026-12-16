package studentinfomanagement;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * 校验工具类：集中检查学生各个字段是否填写正确。
 * 校验不通过就抛出 IllegalArgumentException，异常里的文字会直接弹窗提示给用户。
 */
public class Validator {

    // 学号：4~20 位字母或数字
    private static final Pattern STUDENT_ID = Pattern.compile("^[A-Za-z0-9]{4,20}$");
    // 手机号：1 开头、第二位 3~9、共 11 位数字
    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");
    // 邮箱：简单的格式校验，例如 zhangsan@example.com
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    // 出生日期：必须是 yyyy-MM-dd 格式
    private static final Pattern DATE = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    /** 校验一名学生的全部字段 */
    public static void checkStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("学生信息不能为空");
        }
        requireText(student.getStudentId(), "学号");
        if (!STUDENT_ID.matcher(student.getStudentId()).matches()) {
            throw new IllegalArgumentException("学号必须是 4~20 位字母或数字");
        }

        // 多态：把 Student 当作 Person 接口来用，公共字段交给下面的方法检查
        checkBasicInfo(student);

        // 年龄：必须是 1~120 的整数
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

        // 出生日期：格式正确、是真实存在的日期，并且不能晚于今天
        requireText(student.getBirthday(), "出生日期");
        if (!DATE.matcher(student.getBirthday()).matches()) {
            throw new IllegalArgumentException("出生日期格式应为 yyyy-MM-dd，例如 2006-05-12");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); // 不允许把 2006-13-45 这种不存在的日期自动改写
        Date birthday;
        try {
            birthday = sdf.parse(student.getBirthday());
        } catch (Exception e) {
            throw new IllegalArgumentException("出生日期不是有效日期");
        }
        if (birthday.after(new Date())) {
            throw new IllegalArgumentException("出生日期不能晚于今天");
        }

        // 班级和地址
        requireText(student.getClassId(), "所在班级");
        if (student.getAddress().length() > 100) {
            throw new IllegalArgumentException("地址不能超过 100 个字");
        }
    }

    /** 校验"人"的公共字段（参数是接口类型 Person，传入 Student 对象） */
    public static void checkBasicInfo(Person person) {
        requireText(person.getName(), "姓名");
        if (person.getName().length() > 20) {
            throw new IllegalArgumentException("姓名不能超过 20 个字");
        }
        requireText(person.getSex(), "性别");
        if (!"男".equals(person.getSex()) && !"女".equals(person.getSex())) {
            throw new IllegalArgumentException("性别只能是“男”或“女”");
        }
        requireText(person.getPhone(), "电话");
        if (!PHONE.matcher(person.getPhone()).matches()) {
            throw new IllegalArgumentException("电话号码格式不正确，应为 11 位手机号");
        }
        requireText(person.getEmail(), "邮箱");
        if (!EMAIL.matcher(person.getEmail()).matches()) {
            throw new IllegalArgumentException("邮箱格式不正确，例如 zhangsan@example.com");
        }
    }

    /** 内容为空时给出提示 */
    private static void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
    }
}
