package studentinfomanagement.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * 程序入口：整个系统的 main 方法只负责设置界面风格并打开登录窗口，
 * 不会把所有逻辑都写在这里。
 */
public class Main {

    public static void main(String[] args) {
        try {
            // 使用当前操作系统的界面风格，看起来更自然
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("未能加载系统界面风格，将使用默认风格：" + e.getMessage());
        }

        // 统一设置各组件默认字体为微软雅黑，让界面字体保持一致
        String[] fontKeys = {
                "Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "ComboBox.font", "Table.font", "Spinner.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "ToolTip.font"
        };
        for (String key : fontKeys) {
            UIManager.put(key, UIUtil.FONT);
        }
        UIManager.put("TableHeader.font", UIUtil.FONT_BOLD);

        // Swing 界面需要在事件调度线程中启动
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
