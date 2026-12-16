package studentinfomanagement;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库工具类：读取 src/studentinfomanagement/db.properties 里的连接配置，
 * 并提供一个获取数据库连接的方法。所有数据库操作都用它来拿连接。
 */
public class DBUtil {

    private static final Properties PROPS = new Properties();

    // 静态代码块：第一次使用 DBUtil 时执行一次，读取配置文件并加载驱动
    static {
        // try-with-resources 写法：括号里的输入流用完会自动关闭
        try (InputStream in = DBUtil.class.getClassLoader()
                .getResourceAsStream("studentinfomanagement/db.properties")) {
            if (in == null) {
                throw new RuntimeException("找不到数据库配置文件 db.properties");
            }
            PROPS.load(in); // 把配置文件里的 键=值 读进 PROPS
            // 加载 MySQL 驱动类（jar 包放在 lib 目录下）
            Class.forName(PROPS.getProperty("jdbc.driver"));
        } catch (Exception e) {
            throw new RuntimeException("读取数据库配置失败：" + e.getMessage(), e);
        }
    }

    /** 获取一个数据库连接，用完会自动关闭（调用方用 try-with-resources） */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("jdbc.url"),
                PROPS.getProperty("jdbc.username"),
                PROPS.getProperty("jdbc.password"));
    }
}
