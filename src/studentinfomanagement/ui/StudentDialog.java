package studentinfomanagement.ui;

import studentinfomanagement.Clazz;
import studentinfomanagement.Student;
import studentinfomanagement.User;
import studentinfomanagement.service.StudentService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 学生信息表单窗口：用于"新增学生"和"修改学生信息"。
 * 其中出生日期使用 JSpinner 日期选择器选择（格式 yyyy-MM-dd），不需要手动输入格式。
 */
public class StudentDialog extends JDialog {

    private final StudentService service;
    private final User loginUser;
    private final boolean editMode;

    private final JTextField studentIdField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JComboBox<String> sexBox = new JComboBox<>(new String[]{"男", "女"});
    private final JTextField ageField = new JTextField(18);
    private final JSpinner birthdaySpinner;
    private final JComboBox<Clazz> classBox = new JComboBox<>();
    private final JTextField phoneField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JTextField addressField = new JTextField(18);

    private boolean saved = false; // 是否保存成功，主窗口根据它决定要不要刷新表格

    /**
     * @param owner    所属主窗口
     * @param service  业务层对象
     * @param loginUser 当前登录用户（业务层用它做权限校验）
     * @param editing  修改时传入要修改的学生；新增时传 null
     * @param classes  所有班级，用于填充"所在班级"下拉框
     */
    public StudentDialog(JFrame owner, StudentService service, User loginUser,
                         Student editing, List<Clazz> classes) {
        super(owner, true); // true 表示模态窗口：这个窗口不关闭，主窗口就点不动
        this.service = service;
        this.loginUser = loginUser;
        this.editMode = (editing != null);

        if (editMode) {
            setTitle(loginUser.isStudent() ? "修改本人信息" : "修改学生信息");
        } else {
            setTitle("新增学生");
        }
        setSize(460, 570);
        setResizable(false);
        setLocationRelativeTo(owner);

        // 班级下拉框：Clazz 重写了 toString()，所以下拉框显示的是班级名称
        for (Clazz clazz : classes) {
            classBox.addItem(clazz);
        }

        // 出生日期选择器：以"天"为步长，显示格式为 yyyy-MM-dd
        birthdaySpinner = new JSpinner(
                new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        birthdaySpinner.setEditor(new JSpinner.DateEditor(birthdaySpinner, "yyyy-MM-dd"));

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UIUtil.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(18, 26, 16, 26));
        setContentPane(root);

        JLabel hint = new JLabel("* 为必填项，地址为选填项");
        hint.setFont(UIUtil.FONT_SMALL);
        hint.setForeground(UIUtil.DANGER);
        root.add(hint, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIUtil.CARD);
        int row = 0;
        addRow(form, row++, "学号 *", studentIdField);
        addRow(form, row++, "姓名 *", nameField);
        addRow(form, row++, "性别 *", sexBox);
        addRow(form, row++, "年龄 *", ageField);
        addRow(form, row++, "出生日期 *", birthdaySpinner);
        addRow(form, row++, "所在班级 *", classBox);
        addRow(form, row++, "电话 *", phoneField);
        addRow(form, row++, "邮箱 *", emailField);
        addRow(form, row++, "地址", addressField);
        root.add(form, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(UIUtil.CARD);
        JButton cancelButton = UIUtil.plainButton("取消");
        cancelButton.addActionListener(e -> dispose());
        JButton saveButton = UIUtil.primaryButton("保存");
        saveButton.addActionListener(e -> saveStudent());
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        root.add(buttonPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);

        if (editMode) {
            fillForm(editing);
            // 学号是主键，修改时不允许改学号
            studentIdField.setEditable(false);
            studentIdField.setBackground(new Color(0xF3F4F6));
            if (loginUser.isStudent()) {
                // 学生不能修改自己的班级（业务层也会再强制检查一次）
                classBox.setEnabled(false);
            }
        }
    }

    /** 向表单中添加一行：左边是标签，右边是输入组件 */
    private void addRow(JPanel form, int row, String labelText, JComponent field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(6, 4, 6, 4);

        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel label = new JLabel(labelText);
        label.setFont(UIUtil.FONT);
        label.setForeground(UIUtil.TEXT);
        label.setPreferredSize(new Dimension(86, 28));
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        field.setFont(UIUtil.FONT);
        field.setPreferredSize(new Dimension(250, 30));
        form.add(field, gbc);
    }

    /** 修改模式下，把原来的学生信息填回表单 */
    private void fillForm(Student student) {
        studentIdField.setText(student.getStudentId());
        nameField.setText(student.getStudentName());
        if ("女".equals(student.getSex())) {
            sexBox.setSelectedItem("女");
        } else {
            sexBox.setSelectedItem("男");
        }
        ageField.setText(student.getAge());
        phoneField.setText(student.getPhone());
        emailField.setText(student.getEmail());
        addressField.setText(student.getAddress() == null ? "" : student.getAddress());

        // 回填出生日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        try {
            birthdaySpinner.setValue(sdf.parse(student.getBirthday()));
        } catch (ParseException e) {
            throw new RuntimeException("该学生的出生日期数据异常：" + student.getBirthday(), e);
        }

        // 回填所在班级
        for (int i = 0; i < classBox.getItemCount(); i++) {
            Clazz clazz = classBox.getItemAt(i);
            if (clazz.getClassId().equals(student.getClassId())) {
                classBox.setSelectedIndex(i);
                break;
            }
        }
    }

    /** 点击"保存"：从表单收集数据，调用业务层完成新增或修改 */
    private void saveStudent() {
        try {
            Clazz selectedClass = (Clazz) classBox.getSelectedItem();
            String classId = selectedClass == null ? "" : selectedClass.getClassId();
            String className = selectedClass == null ? "" : selectedClass.getClassName();
            String birthday = new SimpleDateFormat("yyyy-MM-dd")
                    .format((Date) birthdaySpinner.getValue());

            // 构造学生对象（没有做校验，校验和权限检查都交给业务层）
            Student student = new Student(
                    studentIdField.getText(),
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    (String) sexBox.getSelectedItem(),
                    ageField.getText(),
                    birthday,
                    classId,
                    className);

            if (editMode) {
                service.updateStudent(loginUser, student);
            } else {
                service.addStudent(loginUser, student);
            }

            saved = true;
            JOptionPane.showMessageDialog(this,
                    editMode ? "修改成功！" : "添加成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception e) {
            // 校验失败、权限不足、数据库出错都会走到这里，把明确的提示显示给用户
            JOptionPane.showMessageDialog(this, e.getMessage(), "保存失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 主窗口通过这个方法判断用户是否点了保存成功 */
    public boolean isSaved() {
        return saved;
    }
}
