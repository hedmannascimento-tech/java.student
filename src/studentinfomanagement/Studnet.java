package studentinfomanagement;

public class Studnet {
    private String StudentId;//学号
    private String StudentName;//学生名字
    private String Email;
    private String Phone;//手机号
    private String Address;//地址
    private String sex;
    private String Age;
    private String Birthday;

    public Studnet(String studentId, String studentName, String email, String phone, String address, String sex, String age, String birthday) {
        StudentId = studentId;
        StudentName = studentName;
        Email = email;
        Phone = phone;
        Address = address;
        this.sex = sex;
        Age = age;
        Birthday = birthday;
    }

    public String getStudentId() {
        return StudentId;
    }

    public void setStudentId(String studentId) {
        StudentId = studentId;
    }

    public String getStudentName() {
        return StudentName;
    }

    public void setStudentName(String studentName) {
        StudentName = studentName;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public String getPhone() {
        return Phone;
    }

    public void setPhone(String phone) {
        Phone = phone;
    }

    public String getAddress() {
        return Address;
    }

    public void setAddress(String address) {
        Address = address;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getAge() {
        return Age;
    }

    public void setAge(String age) {
        Age = age;
    }

    public String getBirthday() {
        return Birthday;
    }

    public void setBirthday(String birthday) {
        Birthday = birthday;
    }
}
