package dao;

import config.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Menu;

public class MenuDAO extends DBContext {

    public List<Menu> getMenusByRole(int roleId) {

        List<Menu> list = new ArrayList<>();

        String sql = """
            SELECT m.menu_id, m.menu_name, m.menu_url, m.icon_class, m.parent_id, m.display_order
            FROM Menus m
            LEFT JOIN RolePermissions rp 
                ON m.permission_id = rp.permission_id AND rp.role_id = ?
            WHERE m.is_active = 1
              AND (
                  (? = 1 AND (m.menu_url LIKE '/admin-%' OR m.menu_id = 1))
               OR (? = 2 AND (m.menu_url LIKE '/manager-%' OR m.menu_id = 7))
               OR (? = 3 AND (m.menu_url LIKE '/staff-%' OR m.menu_id = 14))
               OR (? = 4 AND (m.menu_url LIKE '/supplier-%' OR m.menu_id = 19))
              )
              AND (m.permission_id IS NULL OR rp.granted = 1)
            ORDER BY m.display_order
            """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roleId);
            ps.setInt(2, roleId);
            ps.setInt(3, roleId);
            ps.setInt(4, roleId);
            ps.setInt(5, roleId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Menu menu = new Menu();
                    menu.setMenuId(rs.getInt("menu_id"));
                    String menuName = rs.getString("menu_name");
                    if (menuName != null && (menuName.equalsIgnoreCase("Quản lý kho") || menuName.equalsIgnoreCase("Quản lý tồn kho"))) {
                        menuName = "Tồn kho";
                    }
                    menu.setMenuName(menuName);
                    menu.setMenuUrl(rs.getString("menu_url"));
                    menu.setIconClass(rs.getString("icon_class"));
                    menu.setParentId(rs.getObject("parent_id") != null ? rs.getInt("parent_id") : null);
                    menu.setDisplayOrder(rs.getInt("display_order"));
                    list.add(menu);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    
    /**
     * Map: menu_url -> code quyền (chỉ menu có gắn permission_id). Dùng cho
     * Filter.
     */
    public Map<String, String> getUrlPermissionMap() {
        Map<String, String> map = new HashMap<>();
        String sql = """
        SELECT m.menu_url, p.code
        FROM Menus m
        JOIN Permissions p ON m.permission_id = p.id
        WHERE m.permission_id IS NOT NULL
        """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("menu_url"), rs.getString("code"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }
}
