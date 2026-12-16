package studentinfomanagement.ui;

import studentinfomanagement.Clazz;
import studentinfomanagement.Student;
import studentinfomanagement.User;
import studentinfomanagement.service.StudentService;

import javax.swing.BorderFactory;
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
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 主窗口（界面层）：
 * - 管理员：可以查询、新增、修改、删除任意学生；
 * - 学生：只能查看和修改本人的信息（新增/删除按钮不显示，业务层也会再次校验权限）。
 */
public class StudentFrame extends JFrame {

    private final StudentService service;
    private final User loginUser;
    private final List<Clazz> classes;

    // 管理员查询条件用到的组件
    private final JTextField searchIdField = new JTextField(10);
    private final JTextField searchNameField = new JTextField(8);
    private final JComboBox<String> searchSexBox = new JComboBox<>(new String[]{"全部", "男", "女"});
    private final JComboBox<Object> searchClassBox = new JComboBox<>();

    // 表格
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Student> currentList = new ArrayList<>();

    public StudentFrame(StudentService service, User loginUser) {
        this.service = service;
        this.loginUser = loginUser;
        this.classes = service.listClasses(); // 查询班级列表（同时验证数据库连接正常）

        setTitle("学生信息管理系统");
        setSize(1140, 700);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIUtil.BACKGROUND);
        setContentPane(root);

        // 顶部标题栏
        root.add(buildHeader(), BorderLayout.NORTH);

        // 中间内容区域
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(UIUtil.BACKGROUND);
        body.setBorder(new EmptyBorder(14, 20, 14, 20));

        // 查询区域：管理员显示查询条件，学生只显示一条提示
        if (loginUser.isAdmin()) {
            body.add(buildSearchPanel(), BorderLayout.NORTH);
        } else {
            body.add(buildStudentTipPanel(), BorderLayout.NORTH);
        }

        // 数据表格
        String[] columns = {"学号", "姓名", "性别", "年龄", "出生日期", "所在班级", "电话", "邮箱", "地址"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格内容不允许直接编辑，修改必须通过弹窗表单
            }
        };
        table = new JTable(tableModel);
        styleTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIUtil.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);
        body.add(scrollPane, BorderLayout.CENTER);

        root.add(body, BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);

        // 加载学生数据并填入表格
        loadStudents();
    }

    /** 顶部标题栏：系统名称 + 当前用户 + 退出登录按钮 */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtil.PRIMARY);
        header.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel title = new JLabel("学生信息管理系统");
        title.setFont(UIUtil.FONT_TITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        String currentName = loginUser.isStudent() ? loginUser.getStudentId() : loginUser.getUsername();
        JLabel userLabel = new JLabel("当前用户：" + currentName + "（" + loginUser.getRoleName() + "）");
        userLabel.setFont(UIUtil.FONT);
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = UIUtil.createButton("退出登录", Color.WHITE, UIUtil.PRIMARY);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        logoutButton.addActionListener(e -> logout());

        right.add(userLabel);
        right.add(logoutButton);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    /** 管理员看到的查询条件面板 */
    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panel.setBackground(UIUtil.CARD);
        panel.setBorder(BorderFactory.createLineBorder(UIUtil.BORDER));

        panel.add(createLabel("学号(精确)"));
        panel.add(searchIdField);
        panel.add(createLabel("姓名(模糊)"));
        panel.add(searchNameField);
        panel.add(createLabel("性别"));
        panel.add(searchSexBox);
        panel.add(createLabel("班级"));

        // 班级下拉框的第一项是"全部"，后面是各个班级对象
        searchClassBox.addItem("全部");
        for (Clazz clazz : classes) {
            searchClassBox.addItem(clazz);
        }
        searchClassBox.setPreferredSize(new Dimension(135, 28));
        panel.add(searchClassBox);

        JButton searchButton = UIUtil.primaryButton("查询");
        searchButton.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        searchButton.addActionListener(e -> loadStudents());
        JButton resetButton = UIUtil.plainButton("重置");
        resetButton.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        resetButton.addActionListener(e -> resetSearch());
        panel.add(searchButton);
        panel.add(resetButton);
        return panel;
    }

    /** 学生角色看到的提示条 */
    private JPanel buildStudentTipPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(UIUtil.CARD);
        panel.setBorder(BorderFactory.createLineBorder(UIUtil.BORDER));
        JLabel label = new JLabel("温馨提示：学生账号仅可查看和修改本人的信息，如需调整班级请联系管理员。");
        label.setFont(UIUtil.FONT);
        label.setForeground(UIUtil.MUTED);
        panel.add(label);
        return panel;
    }

    /** 统一设置表格样式：行高、表头颜色、隔行变色、选中颜色等 */
    private void styleTable() {
        table.setRowHeight(32);
        table.setFont(UIUtil.FONT);
        table.setForeground(UIUtil.TEXT);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(0xE5E7EB));
        table.setSelectionBackground(UIUtil.SELECTED_BG);
        table.setSelectionForeground(UIUtil.TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        // 设置各列大致宽度，避免内容挤在一起
        int[] widths = {95, 80, 50, 50, 100, 120, 110, 180, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // 表头样式
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setFont(UIUtil.FONT_BOLD);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBackground(UIUtil.HEADER_BG);
                label.setForeground(UIUtil.HEADER_FG);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
                return label;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // 单元格样式：文字居中，隔行浅色背景
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                c.setFont(UIUtil.FONT);
                if (isSelected) {
                    c.setBackground(UIUtil.SELECTED_BG);
                    c.setForeground(UIUtil.TEXT);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UIUtil.ROW_ALT);
                    c.setForeground(UIUtil.TEXT);
                }
                return c;
            }
        });

        // 双击某一行，直接打开修改窗口
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedStudent();
                }
            }
        });
    }

    /** 底部操作按钮栏：根据角色显示不同按钮 */
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bar.setBackground(UIUtil.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIUtil.BORDER),
                new EmptyBorder(12, 20, 12, 20)));

        JButton refreshButton = UIUtil.plainButton("刷新");
        refreshButton.addActionListener(e -> loadStudents());
        bar.add(refreshButton);

        if (loginUser.isAdmin()) {
            JButton addButton = UIUtil.primaryButton("新增学生");
            addButton.addActionListener(e -> addStudent());
            JButton editButton = UIUtil.primaryButton("修改信息");
            editButton.addActionListener(e -> editSelectedStudent());
            JButton deleteButton = UIUtil.dangerButton("删除学生");
            deleteButton.addActionListener(e -> deleteSelectedStudent());
            bar.add(addButton);
            bar.add(editButton);
            bar.add(deleteButton);
        } else {
            JButton editButton = UIUtil.primaryButton("修改本人信息");
            editButton.addActionListener(e -> editSelectedStudent());
            bar.add(editButton);
        }
        return bar;
    }

    /**
     * 查询并刷新表格数据。
     * 管理员按查询条件查询；学生的查询条件由业务层强制限制为本人，界面不传任何条件。
     */
    private void loadStudents() {
        try {
            if (loginUser.isStudent()) {
                currentList = service.queryStudents(loginUser, null, null, null, null);
            } else {
                String id = searchIdField.getText().trim();
                String name = searchNameField.getText().trim();
                String sex = searchSexBox.getSelectedIndex() == 0 ? null : (String) searchSexBox.getSelectedItem();
                Object classItem = searchClassBox.getSelectedItem();
                String classId = (classItem instanceof Clazz) ? ((Clazz) classItem).getClassId() : null;
                currentList = service.queryStudents(loginUser, id, name, sex, classId);
            }
            tableModel.setRowCount(0); // 清空旧数据
            for (Student s : currentList) {
                tableModel.addRow(new Object[]{
                        s.getStudentId(), s.getStudentName(), s.getSex(), s.getAge(),
                        s.getBirthday(), s.getClassName(), s.getPhone(), s.getEmail(),
                        s.getAddress() == null ? "" : s.getAddress()
                });
            }
        } catch (Exception e) {
            currentList = new ArrayList<>();
            tableModel.setRowCount(0);
            JOptionPane.showMessageDialog(this, e.getMessage(), "查询失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 重置查询条件并重新加载全部学生 */
    private void resetSearch() {
        searchIdField.setText("");
        searchNameField.setText("");
        searchSexBox.setSelectedIndex(0);
        searchClassBox.setSelectedIndex(0);
        loadStudents();
    }

    /** 获取表格中当前选中的学生；没选中时给出提示 */
    private Student getSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在表格中选中一名学生", "提示", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return currentList.get(row);
    }

    /** 新增学生（只有管理员会看到这个按钮） */
    private void addStudent() {
        try {
            StudentDialog dialog = new StudentDialog(this, service, loginUser, null, classes);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadStudents();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "操作失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 修改选中的学生（管理员改任意学生，学生只能改本人） */
    private void editSelectedStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }
        if (loginUser.isStudent() && !loginUser.getStudentId().equals(selected.getStudentId())) {
            JOptionPane.showMessageDialog(this, "无权限：学生只能修改本人的信息", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            StudentDialog dialog = new StudentDialog(this, service, loginUser, selected, classes);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadStudents();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "操作失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 删除选中的学生：删除前必须二次确认 */
    private void deleteSelectedStudent() {
        Student selected = getSelectedStudent();
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "确定要删除学号为 " + selected.getStudentId() + "（" + selected.getStudentName() + "）的学生吗？\n"
                        + "删除后，该学生的登录账号也会一并删除，且无法恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteStudent(loginUser, selected.getStudentId());
            JOptionPane.showMessageDialog(this, "删除成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            loadStudents();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "删除失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 退出登录：退出前二次确认，确认后回到登录窗口 */
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "确定要退出登录吗？", "确认退出",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        dispose();
        new LoginFrame().setVisible(true);
    }

    /** 创建统一字体的标签 */
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIUtil.FONT);
        label.setForeground(UIUtil.TEXT);
        return label;
    }
}
