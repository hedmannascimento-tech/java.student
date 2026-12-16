package studentinfomanagement;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 学生信息表单窗口：新增学生、修改学生信息都用它。
 * 出生日期用 JSpinner 日期选择器选择，不用手输格式。
 */
public class StudentDialog extends JDialog {

    private final StudentService service;
    private final User loginUser;
    private final boolean editMode; // true 表示修改，false 表示新增

    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JComboBox<String> sexBox = new JComboBox<>(new String[]{"男", "女"});
    private final JTextField ageField = new JTextField();
    private final JSpinner birthdaySpinner;
    private final JComboBox<Clazz> classBox = new JComboBox<>();
    private final JTextField phoneField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField addressField = new JTextField();

    private boolean saved = false; // 是否保存成功，主窗口根据它决定要不要刷新表格

    public StudentDialog(JFrame owner, StudentService service, User loginUser,
                         Student editing, List<Clazz> classes) {
        super(owner, true); // true：模态窗口，不关掉它就不能点主窗口
        this.service = service;
        this.loginUser = loginUser;
        this.editMode = (editing != null);

        setTitle(editMode ? "修改学生信息" : "新增学生");
        setSize(400, 480);
        setLocationRelativeTo(owner);

        // 班级下拉框里放 Clazz 对象，Clazz 重写了 toString()，所以显示的是班级名称
        for (Clazz clazz : classes) {
            classBox.addItem(clazz);
        }
        birthdaySpinner = new JSpinner(
                new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        birthdaySpinner.setEditor(new JSpinner.DateEditor(birthdaySpinner, "yyyy-MM-dd"));

        // 表单：9 行 2 列，左边标签，右边输入组件
        JPanel form = new JPanel(new GridLayout(9, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        form.add(new JLabel("学号 *"));
        form.add(idField);
        form.add(new JLabel("姓名 *"));
        form.add(nameField);
        form.add(new JLabel("性别 *"));
        form.add(sexBox);
        form.add(new JLabel("年龄 *"));
        form.add(ageField);
        form.add(new JLabel("出生日期 *"));
        form.add(birthdaySpinner);
        form.add(new JLabel("所在班级 *"));
        form.add(classBox);
        form.add(new JLabel("电话 *"));
        form.add(phoneField);
        form.add(new JLabel("邮箱 *"));
        form.add(emailField);
        form.add(new JLabel("地址"));
        form.add(addressField);

        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        saveButton.addActionListener(e -> saveStudent());
        cancelButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        buttons.add(cancelButton);
        buttons.add(saveButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);

        if (editMode) {
            fillForm(editing);
            idField.setEditable(false); // 学号是主键，修改时不能改
            if (loginUser.isStudent()) {
                classBox.setEnabled(false); // 学生不能换班
            }
        }
    }

    /** 修改时把原来的学生信息填回表单 */
    private void fillForm(Student student) {
        idField.setText(student.getStudentId());
        nameField.setText(student.getStudentName());
        sexBox.setSelectedItem("女".equals(student.getSex()) ? "女" : "男");
        ageField.setText(student.getAge());
        phoneField.setText(student.getPhone());
        emailField.setText(student.getEmail());
        addressField.setText(student.getAddress());
        try {
            birthdaySpinner.setValue(new SimpleDateFormat("yyyy-MM-dd").parse(student.getBirthday()));
        } catch (Exception e) {
            throw new RuntimeException("出生日期数据异常：" + student.getBirthday(), e);
        }
        for (int i = 0; i < classBox.getItemCount(); i++) {
            if (classBox.getItemAt(i).getClassId().equals(student.getClassId())) {
                classBox.setSelectedIndex(i);
                break;
            }
        }
    }

    /** 点击"保存"：把表单内容组装成 Student，交给业务层新增或修改 */
    private void saveStudent() {
        try {
            Clazz clazz = (Clazz) classBox.getSelectedItem();
            String birthday = new SimpleDateFormat("yyyy-MM-dd")
                    .format((Date) birthdaySpinner.getValue());

            Student student = new Student(
                    idField.getText(),
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    (String) sexBox.getSelectedItem(),
                    ageField.getText(),
                    birthday,
                    clazz == null ? "" : clazz.getClassId(),
                    clazz == null ? "" : clazz.getClassName());

            if (editMode) {
                service.updateStudent(loginUser, student);
            } else {
                service.addStudent(loginUser, student);
            }
            saved = true;
            JOptionPane.showMessageDialog(this, editMode ? "修改成功！" : "添加成功！");
            dispose();
        } catch (Exception e) {
            // 格式错误、没权限、数据库出错都会到这里，直接显示中文提示
            JOptionPane.showMessageDialog(this, e.getMessage(), "保存失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 主窗口通过这个方法判断有没有保存成功 */
    public boolean isSaved() {
        return saved;
    }
}
