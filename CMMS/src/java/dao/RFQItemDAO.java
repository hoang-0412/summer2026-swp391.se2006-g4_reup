package dao;

import config.DBContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ImportRequestItem;
import model.RequestForQuotation;
import model.RequestForQuotationItem;

public class RFQItemDAO extends DBContext {

    public boolean createRFQItem(int rfqId, int importRequestItemId, String note) {
        String sql = """
            INSERT INTO RequestForQuotationItems
            (
                rfq_id,
                import_request_item_id,
                note
            )
            VALUES (?, ?, ?)
        """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, rfqId);
            ps.setInt(2, importRequestItemId);
            ps.setString(3, note);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<RequestForQuotationItem> getItemsByRFQId(int rfqId) {
        List<RequestForQuotationItem> list = new ArrayList<>();

        String sql = """
        SELECT
            rqi.rfq_item_id,
            rqi.rfq_id,
            rqi.note AS rfq_item_note,

            iri.ID AS import_request_item_id,
            iri.ImportRequestID,
            iri.material_id,
            iri.Quantity,

            m.material_name,
            N'Cái' AS unit

        FROM RequestForQuotationItems rqi
        JOIN ImportRequestItems iri
            ON rqi.import_request_item_id = iri.ID
        JOIN Materials m
            ON iri.material_id = m.material_id
        WHERE rqi.rfq_id = ?
        ORDER BY rqi.rfq_item_id ASC
    """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, rfqId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RequestForQuotation rfq = new RequestForQuotation();
                    rfq.setRfqId(rs.getInt("rfq_id"));

                    ImportRequestItem iri = new ImportRequestItem();
                    iri.setId(rs.getInt("import_request_item_id"));
                    iri.setImportRequestId(rs.getInt("ImportRequestID"));
                    iri.setMaterialId(rs.getInt("material_id"));
                    iri.setMaterialName(rs.getString("material_name"));
                    iri.setUnit(rs.getString("unit"));
                    iri.setQuantity(rs.getInt("Quantity"));

                    RequestForQuotationItem item = new RequestForQuotationItem();
                    item.setRfqItemId(rs.getInt("rfq_item_id"));
                    item.setRequestForQuotation(rfq);
                    item.setImportRequestItem(iri);
                    item.setNote(rs.getString("rfq_item_note"));

                    list.add(item);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
