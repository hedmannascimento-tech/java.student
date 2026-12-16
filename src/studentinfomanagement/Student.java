package studentinfomanagement;

/**
 * 学生类：继承你自己写的 Studnet 类，并补充"所在班级"信息。
 *
 * 为什么这样做？
 * 1. 你写的 Studnet 已经封好了学号、姓名、电话、邮箱等属性，直接继承就能复用（继承）；
 * 2. 题目还要求记录"所在班级"，所以在子类里补充 classId（班级编号）和 className（班级名称）；
 * 3. 实现 Person 接口，让 Student 对象可以当作 Person 使用（接口 + 多态）。
 */
public class Student extends Studnet implements Person {

    private String classId;    // 班级编号，对应数据库 t_class.class_id
    private String className;  // 班级名称，查询时从班级表关联得到，方便在表格里直接显示

    public Student(String studentId, String studentName, String email, String phone,
                   String address, String sex, String age, String birthday,
                   String classId, String className) {
        // 调用父类 Studnet 的构造方法，把前 8 个属性交给父类保存
        super(studentId, studentName, email, phone, address, sex, age, birthday);
        this.classId = classId;
        this.className = className;
    }

    /** 实现 Person 接口的方法： getName() 直接返回父类的学生姓名 */
    @Override
    public String getName() {
        return getStudentName();
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }
}
