package studentinfomanagement;

/**
 * 人员接口：定义"人"应该具备的基本信息。
 * Student 类实现了这个接口，校验工具类通过 Person 接口处理学生对象，
 * 这样就能在不关心具体子类的情况下统一处理，体现"接口 + 多态"。
 */
public interface Person {

    /** 姓名 */
    String getName();

    /** 性别 */
    String getSex();

    /** 电话 */
    String getPhone();

    /** 邮箱 */
    String getEmail();
}
