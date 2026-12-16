package studentinfomanagement;

import javax.swing.UIManager;
import java.awt.Font;

/**
 * 程序入口：main 方法只负责设置字体并打开登录窗口。
 * 在 IDEA 里右键这个文件 -> Run 'Main.main()' 就能启动整个系统。
 */
public class Main {

    public static void main(String[] args) {
        // 把常见组件的默认字体改为微软雅黑，界面中文显示更清楚
        Font font = new Font("Microsoft YaHei", Font.PLAIN, 14);
        String[] keys = {"Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "ComboBox.font", "Table.font", "OptionPane.messageFont", "OptionPane.buttonFont"};
        for (String key : keys) {
            UIManager.put(key, font);
        }
        // 打开登录窗口
        new LoginFrame().setVisible(true);
    }
}
