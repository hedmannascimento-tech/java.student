package studentinfomanagement.dao;

import studentinfomanagement.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 数据访问层（DAO）的基类：统一提供数据库连接。
 * StudentDao、UserDao、ClassDao 都继承它，所以不用在每个类里重复写获取连接的代码。
 */
public abstract class BaseDao {

    /** 获取数据库连接，子类可以直接调用 */
    protected Connection getConnection() throws SQLException {
        return DBUtil.getConnection();
    }
}
