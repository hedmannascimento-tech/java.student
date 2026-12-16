package studentinfomanagement.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库工具类：负责读取 db.properties 配置文件并获取数据库连接。
 * 连接信息（url、用户名、密码）没有写死在代码里，而是放在配置文件中，方便修改。
 */
public class DBUtil {

    // 配置文件的类路径位置：src/studentinfomanagement/db.properties
    private static final String CONFIG_PATH = "studentinfomanagement/db.properties";

    // 缓存读取到的配置，避免每次获取连接都重新读文件
    private static Properties config;

    // 工具类不需要创建对象，把构造方法设为私有
    private DBUtil() {
    }

    /**
     * 读取配置文件，并检查必需的配置项是否齐全。
     */
    private static Properties getConfig() {
        if (config == null) {
            try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream(CONFIG_PATH)) {
                if (in == null) {
                    throw new RuntimeException("找不到数据库配置文件 " + CONFIG_PATH
                            + "，请确认 src/studentinfomanagement/db.properties 是否存在");
                }
                Properties props = new Properties();
                props.load(in);
                checkKey(props, "jdbc.driver");
                checkKey(props, "jdbc.url");
                checkKey(props, "jdbc.username");
                checkKey(props, "jdbc.password");
                config = props;
            } catch (IOException e) {
                throw new RuntimeException("读取数据库配置文件失败：" + e.getMessage(), e);
            }
        }
        return config;
    }

    /** 检查配置项是否为空，避免后面报出看不懂的 null 错误 */
    private static void checkKey(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException("数据库配置文件 db.properties 缺少配置项：" + key);
        }
    }

    /**
     * 获取一个数据库连接。
     * 调用方使用 try-with-resources 写法，用完自动关闭连接。
     */
    public static Connection getConnection() throws SQLException {
        Properties props = getConfig();
        String driver = props.getProperty("jdbc.driver").trim();
        try {
            Class.forName(driver); // 加载 MySQL 驱动类
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("找不到数据库驱动类 " + driver
                    + "，请确认 lib 目录下的 mysql-connector-j-8.0.33.jar 已添加到项目依赖", e);
        }
        return DriverManager.getConnection(
                props.getProperty("jdbc.url").trim(),
                props.getProperty("jdbc.username").trim(),
                props.getProperty("jdbc.password"));
    }
}
