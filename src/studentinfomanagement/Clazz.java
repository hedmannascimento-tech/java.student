package studentinfomanagement;

/**
 * 班级类：对应数据库中的 t_class 表。
 * 类名没有用 Class，是因为 Class 是 Java 自带的类名，避免重名。
 */
public class Clazz {

    private String classId;    // 班级编号
    private String className;  // 班级名称
    private String major;      // 专业

    public Clazz(String classId, String className, String major) {
        this.classId = classId;
        this.className = className;
        this.major = major;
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

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    /**
     * toString() 方法：JComboBox 下拉框显示对象时会自动调用它。
     * 返回班级名称，所以下拉框里直接显示"计算机2401班"这样的文字。
     */
    @Override
    public String toString() {
        return className;
    }
}
