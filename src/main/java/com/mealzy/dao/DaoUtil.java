package com.mealzy.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.mealzy.DBConnection;

// Small JDBC helper. Every query uses PreparedStatement parameters (?)
// so user input is never added into the SQL text (prevents SQL injection).
public final class DaoUtil {

    private DaoUtil() {
    }

    // Work done inside one database transaction
    public interface TxWork {
        // return true to COMMIT, false to ROLLBACK
        boolean run(Connection c) throws SQLException;
    }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    public static List<Row> query(String sql, Object... params) {
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) {
                return new ArrayList<>();
            }
            return query(c, sql, params);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static List<Row> query(Connection c, String sql, Object... params) throws SQLException {

        List<Row> rows = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            bind(ps, params);

            try (ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData md = rs.getMetaData();
                int columns = md.getColumnCount();

                while (rs.next()) {
                    Row row = new Row();
                    for (int i = 1; i <= columns; i++) {
                        row.put(md.getColumnLabel(i), rs.getObject(i));
                    }
                    rows.add(row);
                }
            }
        }

        return rows;
    }

    public static Row one(String sql, Object... params) {
        List<Row> rows = query(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    // Returns number of rows changed, or -1 on error
    public static int update(String sql, Object... params) {
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) {
                return -1;
            }
            return update(c, sql, params);
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public static int update(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    // INSERT and return the new AUTO_INCREMENT id (0 if none)
    public static int insert(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    // Runs work in a transaction. Any error = rollback.
    public static boolean tx(TxWork work) {
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) {
                return false;
            }
            c.setAutoCommit(false);
            try {
                boolean ok = work.run(c);
                if (ok) {
                    c.commit();
                } else {
                    c.rollback();
                }
                return ok;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
