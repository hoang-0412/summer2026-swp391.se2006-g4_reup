package dao;

import config.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ImportRequestItem;

public class ImportRequestItemDAO extends DBContext {

    public List<ImportRequestItem> getItemsByImportRequestId(int importRequestId) {
        List<ImportRequestItem> list = new ArrayList<>();

        String sql = """
            SELECT
                iri.ID,
                iri.ImportRequestID,
                iri.material_id,
                iri.Quantity,
                m.material_name,
                N'Cái' AS unit
            FROM ImportRequestItems iri
            JOIN Materials m
                ON iri.material_id = m.material_id
            WHERE iri.ImportRequestID = ?
            ORDER BY iri.ID ASC
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, importRequestId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapImportRequestItem(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public ImportRequestItem getImportRequestItemById(int id) {
        String sql = """
            SELECT
                iri.ID,
                iri.ImportRequestID,
                iri.material_id,
                iri.Quantity,
                m.material_name,
                N'Cái' AS unit
            FROM ImportRequestItems iri
            JOIN Materials m
                ON iri.material_id = m.material_id
            WHERE iri.ID = ?
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapImportRequestItem(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private ImportRequestItem mapImportRequestItem(ResultSet rs) throws SQLException {
        ImportRequestItem item = new ImportRequestItem();

        item.setId(rs.getInt("ID"));
        item.setImportRequestId(rs.getInt("ImportRequestID"));
        item.setMaterialId(rs.getInt("material_id"));
        item.setQuantity(rs.getInt("Quantity"));
        item.setMaterialName(rs.getString("material_name"));
        item.setUnit(rs.getString("unit"));

        return item;
    }

    public static void main(String[] args) {
        ImportRequestItemDAO dao = new ImportRequestItemDAO();

        int importRequestId = 1;

        List<ImportRequestItem> items
                = dao.getItemsByImportRequestId(importRequestId);

        System.out.println("Total items: " + items.size());

        for (ImportRequestItem item : items) {
            System.out.println("----------------------");
            System.out.println("Item ID: " + item.getId());
            System.out.println("ImportRequestID: " + item.getImportRequestId());
            System.out.println("Material ID: " + item.getMaterialId());
            System.out.println("Material Name: " + item.getMaterialName());
            System.out.println("Unit: " + item.getUnit());
            System.out.println("Quantity: " + item.getQuantity());
        }
    }
}
