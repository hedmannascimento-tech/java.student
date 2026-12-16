package studentinfomanagement;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * 登录窗口：输入用户名和密码，登录成功后打开主窗口。
 */
public class LoginFrame extends JFrame {

    private final StudentService service = new StudentService();
    private final JTextField usernameField = new JTextField(12);
    private final JPasswordField passwordField = new JPasswordField(12);

    public LoginFrame() {
        setTitle("学生信息管理系统 - 登录");
        setSize(400, 250);
        setLocationRelativeTo(null); // 窗口居中
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 上方提示文字
        JLabel hint = new JLabel("测试账号：管理员 admin、学生 2024001，密码都是 123456", SwingConstants.CENTER);
        hint.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));

        // 中间表单：2 列，左边是文字，右边是输入框
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 16));
        form.setBorder(BorderFactory.createEmptyBorder(22, 40, 8, 40));
        form.add(new JLabel("用户名："));
        form.add(usernameField);
        form.add(new JLabel("密码："));
        form.add(passwordField);

        // 下方按钮
        JButton loginButton = new JButton("登录");
        JButton exitButton = new JButton("退出");
        loginButton.addActionListener(e -> login());
        exitButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttons.add(loginButton);
        buttons.add(exitButton);

        setLayout(new BorderLayout());
        add(hint, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // 在输入框里按回车也能触发登录
        getRootPane().setDefaultButton(loginButton);
    }

    /** 点击"登录"按钮：交给业务层校验，成功后打开主窗口 */
    private void login() {
        try {
            String password = new String(passwordField.getPassword());
            User user = service.login(usernameField.getText(), password);
            new StudentFrame(service, user).setVisible(true);
            dispose(); // 关闭登录窗口
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "登录失败", JOptionPane.WARNING_MESSAGE);
        }
    }
}
