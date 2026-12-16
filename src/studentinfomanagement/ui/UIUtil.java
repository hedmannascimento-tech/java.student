package studentinfomanagement.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 界面公共工具类：统一管理颜色、字体和按钮样式，让整个软件风格保持一致。
 */
public class UIUtil {

    // ===== 主色调与常用颜色 =====
    public static final Color PRIMARY = new Color(0x2563EB);      // 主色：蓝色
    public static final Color DANGER = new Color(0xDC2626);       // 危险操作：红色（删除）
    public static final Color BACKGROUND = new Color(0xF3F6FB);   // 窗口背景：浅灰蓝
    public static final Color CARD = Color.WHITE;                 // 卡片背景：白色
    public static final Color BORDER = new Color(0xDCE3EE);       // 边框颜色
    public static final Color TEXT = new Color(0x1F2937);         // 正文文字颜色
    public static final Color MUTED = new Color(0x6B7280);        // 次要文字颜色
    public static final Color PLAIN_BG = new Color(0xE5E7EB);     // 普通按钮背景
    public static final Color HEADER_BG = new Color(0xE8F0FE);    // 表头背景
    public static final Color HEADER_FG = new Color(0x1E3A8A);    // 表头文字
    public static final Color ROW_ALT = new Color(0xF7F9FC);      // 表格隔行变色
    public static final Color SELECTED_BG = new Color(0xDBEAFE);  // 表格选中行背景

    // ===== 统一字体：微软雅黑 =====
    public static final Font FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Microsoft YaHei", Font.BOLD, 14);
    public static final Font FONT_TITLE = new Font("Microsoft YaHei", Font.BOLD, 20);
    public static final Font FONT_SMALL = new Font("Microsoft YaHei", Font.PLAIN, 12);

    private UIUtil() {
    }

    /**
     * 创建一个统一风格的按钮。
     * 使用 BasicButtonUI 去掉系统默认的立体边框，背景色才能稳定显示成我们设置的颜色。
     */
    public static JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(FONT_BOLD);
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        // 鼠标移上去时颜色稍微变深，移开恢复，交互更自然
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(background.darker());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(background);
            }
        });
        return button;
    }

    public static JButton primaryButton(String text) {
        return createButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return createButton(text, DANGER, Color.WHITE);
    }

    public static JButton plainButton(String text) {
        return createButton(text, PLAIN_BG, TEXT);
    }

    /** 创建白色背景、带浅色边框的内容卡片 */
    public static JPanel createCard(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createLineBorder(BORDER));
        return panel;
    }
}
