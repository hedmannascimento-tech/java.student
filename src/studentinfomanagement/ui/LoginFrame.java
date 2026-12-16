package studentinfomanagement.ui;

import studentinfomanagement.User;
import studentinfomanagement.service.StudentService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * 登录窗口：输入用户名和密码，登录成功后进入主界面。
 */
public class LoginFrame extends JFrame {

    private final StudentService service = new StudentService();
    private final JTextField usernameField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);

    public LoginFrame() {
        setTitle("学生信息管理系统 - 登录");
        setSize(480, 470);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 根面板：浅灰蓝背景，用网格袋布局让登录卡片居中显示
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UIUtil.BACKGROUND);
        setContentPane(root);

        // 白色登录卡片，内部用 GridBagLayout 排版，输入框会自动撑满整行
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UIUtil.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtil.BORDER),
                BorderFactory.createEmptyBorder(26, 36, 22, 36)));
        card.setPreferredSize(new Dimension(390, 375));

        JLabel title = new JLabel("学生信息管理系统");
        title.setFont(UIUtil.FONT_TITLE);
        title.setForeground(UIUtil.PRIMARY);

        JLabel subtitle = new JLabel("Student Information Management System");
        subtitle.setFont(new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 11));
        subtitle.setForeground(UIUtil.MUTED);

        JLabel usernameLabel = new JLabel("用户名");
        usernameLabel.setFont(UIUtil.FONT);
        usernameLabel.setForeground(UIUtil.TEXT);
        usernameField.setFont(UIUtil.FONT);

        JLabel passwordLabel = new JLabel("密码");
        passwordLabel.setFont(UIUtil.FONT);
        passwordLabel.setForeground(UIUtil.TEXT);
        passwordField.setFont(UIUtil.FONT);

        JButton loginButton = UIUtil.primaryButton("登  录");
        loginButton.addActionListener(e -> doLogin());

        JLabel hint1 = new JLabel("测试账号（密码均为 123456）");
        hint1.setFont(UIUtil.FONT_SMALL);
        hint1.setForeground(UIUtil.MUTED);
        JLabel hint2 = new JLabel("管理员：admin    学生：2024001");
        hint2.setFont(UIUtil.FONT_SMALL);
        hint2.setForeground(UIUtil.MUTED);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(title, gbc);
        // 副标题
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(subtitle, gbc);
        // 用户名标签
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(usernameLabel, gbc);
        // 用户名输入框
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        usernameField.setPreferredSize(new Dimension(280, 34));
        card.add(usernameField, gbc);
        // 密码标签
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(passwordLabel, gbc);
        // 密码输入框
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 22, 0);
        passwordField.setPreferredSize(new Dimension(280, 34));
        card.add(passwordField, gbc);
        // 登录按钮
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 14, 0);
        loginButton.setPreferredSize(new Dimension(280, 38));
        card.add(loginButton, gbc);
        // 测试账号提示
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 2, 0);
        card.add(hint1, gbc);
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(hint2, gbc);

        root.add(card);

        // 在用户名或密码框里按回车，相当于点击"登录"按钮
        getRootPane().setDefaultButton(loginButton);
    }

    /**
     * 点击登录按钮后执行：调用业务层校验用户名和密码。
     */
    private void doLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        User user;
        try {
            user = service.login(username, password);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "登录失败", JOptionPane.WARNING_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            return;
        }

        try {
            // 登录成功，打开主界面并关闭登录窗口
            StudentFrame frame = new StudentFrame(service, user);
            frame.setVisible(true);
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "进入系统失败", JOptionPane.WARNING_MESSAGE);
        }
    }
}
