package controller;


import config.DBContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Servlet dùng để phục vụ ảnh động từ CSDL dạng BLOB.
 * URL pattern: /image-serve?id=X hoặc /supplier-material-image?id=X
 */
@WebServlet(name = "ImageServlet", urlPatterns = {"/image-serve", "/supplier-material-image"})
public class ImageServlet extends HttpServlet {

    private final DBContext dbContext = new DBContext();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {

            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing image ID");
            return;
        }

        int imageId;
        try {
            imageId = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid image ID");
            return;
        }

        String sql = "SELECT image_data, content_type FROM SupplierMaterialImages WHERE image_id = ?";
        try (Connection conn = dbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, imageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    byte[] imageData = rs.getBytes("image_data");
                    String contentType = rs.getString("content_type");

                    if (imageData == null || imageData.length == 0) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Image data is empty");
                        return;
                    }

                    if (contentType == null || contentType.trim().isEmpty()) {
                        contentType = "image/jpeg"; // Mặc định
                    }

                    response.setContentType(contentType);
                    response.setContentLength(imageData.length);
                    // Thiết lập cache ảnh trong trình duyệt 7 ngày để tải trang nhanh hơn
                    response.setHeader("Cache-Control", "max-age=604800, public");

                    try (OutputStream out = response.getOutputStream()) {
                        out.write(imageData);
                        out.flush();
                    }
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Image not found in database");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        }
    }
}
