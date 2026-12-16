package studentinfomanagement;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 主窗口：
 * 管理员可以查询、新增、修改、删除任意学生；
 * 学生只能查看和修改本人的信息（按钮不显示，业务层里也会再校验一次权限）。
 */
public class StudentFrame extends JFrame {

    private final StudentService service;
    private final User loginUser;
    private final List<Clazz> classes; // 所有班级，新增/修改时下拉框要用

    // 管理员查询条件
    private final JTextField searchIdField = new JTextField(9);
    private final JTextField searchNameField = new JTextField(6);
    private final JComboBox<String> searchSexBox = new JComboBox<>(new String[]{"全部", "男", "女"});
    private final JComboBox<Object> searchClassBox = new JComboBox<>();

    // 表格：tableModel 管数据，table 负责显示
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Student> currentList = new ArrayList<>(); // 表格当前显示的学生对象

    public StudentFrame(StudentService service, User loginUser) {
        this.service = service;
        this.loginUser = loginUser;
        this.classes = service.listClasses(); // 查询班级列表

        setTitle("学生信息管理系统 - 当前用户：" + loginUser.getUsername()
                + "（" + (loginUser.isAdmin() ? "管理员" : "学生") + "）");
        setSize(1000, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 顶部：管理员显示查询条件，学生只显示一行提示
        if (loginUser.isAdmin()) {
            add(buildSearchPanel(), BorderLayout.NORTH);
        } else {
            JLabel tip = new JLabel("当前是学生账号，只能查看和修改本人的信息");
            tip.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
            add(tip, BorderLayout.NORTH);
        }

        // 中间：数据表格
        String[] columns = {"学号", "姓名", "性别", "年龄", "出生日期", "所在班级", "电话", "邮箱", "地址"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格不能直接改，修改要通过表单窗口
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // 每次只能选一行
        // 双击某一行，直接打开修改窗口
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedStudent();
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 底部：操作按钮
        add(buildButtonPanel(), BorderLayout.SOUTH);

        loadStudents(); // 窗口打开时先加载学生数据
    }

    /** 管理员的查询条件栏 */
    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        panel.add(new JLabel("学号"));
        panel.add(searchIdField);
        panel.add(new JLabel("姓名"));
        panel.add(searchNameField);
        panel.add(new JLabel("性别"));
        panel.add(searchSexBox);
        panel.add(new JLabel("班级"));

        searchClassBox.addItem("全部"); // 第一项"全部"表示不限班级
        for (Clazz clazz : classes) {
            searchClassBox.addItem(clazz);
        }
        panel.add(searchClassBox);

        JButton searchButton = new JButton("查询");
        searchButton.addActionListener(e -> loadStudents());
        JButton resetButton = new JButton("重置");
        resetButton.addActionListener(e -> resetSearch());
        panel.add(searchButton);
        panel.add(resetButton);
        return panel;
    }

    /** 底部按钮栏：按角色显示不同按钮 */
    private JPanel buildButtonPanel() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(e -> loadStudents());
        bar.add(refreshButton);

        if (loginUser.isAdmin()) {
            JButton addButton = new JButton("新增学生");
            addButton.addActionListener(e -> addStudent());
            JButton editButton = new JButton("修改信息");
            editButton.addActionListener(e -> editSelectedStudent());
            JButton deleteButton = new JButton("删除学生");
            deleteButton.addActionListener(e -> deleteSelectedStudent());
            bar.add(addButton);
            bar.add(editButton);
            bar.add(deleteButton);
        } else {
            JButton editButton = new JButton("修改本人信息");
            editButton.addActionListener(e -> editSelectedStudent());
            bar.add(editButton);
        }

        JButton logoutButton = new JButton("退出登录");
        logoutButton.addActionListener(e -> logout());
        bar.add(logoutButton);
        return bar;
    }

    /** 按当前查询条件刷新表格 */
    private void loadStudents() {
        try {
            if (loginUser.isAdmin()) {
                String id = searchIdField.getText().trim();
                String name = searchNameField.getText().trim();
                String sex = searchSexBox.getSelectedIndex() == 0 ? null : (String) searchSexBox.getSelectedItem();
                Object classItem = searchClassBox.getSelectedItem();
                String classId = classItem instanceof Clazz ? ((Clazz) classItem).getClassId() : null;
                currentList = service.queryStudents(loginUser, id, name, sex, classId);
            } else {
                currentList = service.queryStudents(loginUser, null, null, null, null);
            }

            tableModel.setRowCount(0); // 先清空表格旧数据
            for (Student s : currentList) {
                tableModel.addRow(new Object[]{
                        s.getStudentId(), s.getStudentName(), s.getSex(), s.getAge(),
                        s.getBirthday(), s.getClassName(), s.getPhone(), s.getEmail(), s.getAddress()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "查询失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 清空查询条件，重新显示所有学生 */
    private void resetSearch() {
        searchIdField.setText("");
        searchNameField.setText("");
        searchSexBox.setSelectedIndex(0);
        searchClassBox.setSelectedIndex(0);
        loadStudents();
    }

    /** 取出表格里选中的学生；没选中时提示并返回 null */
    private Student getSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在表格中选中一名学生");
            return null;
        }
        return currentList.get(row);
    }

    /** 新增学生 */
    private void addStudent() {
        StudentDialog dialog = new StudentDialog(this, service, loginUser, null, classes);
        dialog.setVisible(true); // 模态窗口，关闭后才会执行下一行
        if (dialog.isSaved()) {
            loadStudents();
        }
    }

    /** 修改选中的学生 */
    private void editSelectedStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }
        StudentDialog dialog = new StudentDialog(this, service, loginUser, selected, classes);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadStudents();
        }
    }

    /** 删除选中的学生（删除前先确认） */
    private void deleteSelectedStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "确定删除学号 " + selected.getStudentId() + "（" + selected.getStudentName() + "）吗？\n"
                        + "该学生的登录账号也会一起删除，删除后不能恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteStudent(loginUser, selected.getStudentId());
            JOptionPane.showMessageDialog(this, "删除成功！");
            loadStudents();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "删除失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 退出登录：关闭当前窗口，回到登录窗口 */
    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}
