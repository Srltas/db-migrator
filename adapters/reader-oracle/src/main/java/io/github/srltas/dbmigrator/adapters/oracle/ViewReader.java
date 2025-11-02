package io.github.srltas.dbmigrator.adapters.oracle;

import io.github.srltas.dbmigrator.core.model.Column;
import io.github.srltas.dbmigrator.core.model.View;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ViewReader implements ObjectReader {

    @Override
    public List<View> read(Connection connection, String schema) throws SQLException {
        String sql = "SELECT view_name FROM all_views WHERE owner = ?";
        List<View> views = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, schema);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String viewName = rs.getString("view_name");
                // In a real scenario, you would also read columns for the view.
                List<Column> columns = new ArrayList<>();
                views.add(new View(schema, viewName, columns));
            }
        }
        return views;
    }
}
