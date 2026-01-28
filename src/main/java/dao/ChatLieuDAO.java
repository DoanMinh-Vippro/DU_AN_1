package dao;

import entity.ChatLieu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import util.XJdbc;
import util.XQuery;

public class ChatLieuDAO {

    // Lấy tất cả
    private final String getAll = """
        SELECT ChatLieu, TenChatLieu
        FROM CHATLIEU
    """;
    
    private final String findByID ="""
                          SELECT ChatLieu, TenChatLieu
                                  FROM CHATLIEU
                                  WHERE ChatLieu = ?
                          """;

    // Insert
    private final String insert = """
        INSERT INTO CHATLIEU (TenChatLieu)
        VALUES (?)
    """;

    // Update
    private final String update = """
        UPDATE CHATLIEU
        SET TenChatLieu = ?
        WHERE ChatLieu = ?
    """;

    // Delete
    private final String delete = """
        DELETE FROM CHATLIEU
        WHERE ChatLieu = ?
    """;
    private final String getIdByName = """
                                       SELECT ChatLieu, TenChatLieu
                                                                         FROM CHATLIEU
                                                                         WHERE TenChatLieu = ?""";
    // ========================= Các hàm DAO =========================
    public  ChatLieu findByID(int macl){
        return XQuery.getSingleBean(ChatLieu.class, findByID, macl);
    }
    
    public  ChatLieu getIdByName(String tencl){
        return XQuery.getSingleBean(ChatLieu.class, getIdByName, tencl);
    }
    
    public List<ChatLieu> getAll() {
        return XQuery.getBeanList(ChatLieu.class, getAll);
    }

    public ChatLieu insert(ChatLieu c) {
        Object[] values = { c.getTenChatLieu() };
        XJdbc.executeUpdate(insert, values);
        return c;
    }

    public ChatLieu update(ChatLieu c) {
        Object[] values = { c.getTenChatLieu(), c.getChatLieu() };
        XJdbc.executeUpdate(update, values);
        return c;
    }

    public ChatLieu delete(ChatLieu c) {
        Object[] values = { c.getChatLieu() };
        XJdbc.executeUpdate(delete, values);
        return c;
    }
    public ChatLieu getByName(String tenChatLieu) {
    String sql = "SELECT * FROM CHATLIEU WHERE TenChatLieu = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, tenChatLieu);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            ChatLieu c = new ChatLieu();
            c.setChatLieu(rs.getInt("ChatLieu"));
            c.setTenChatLieu(rs.getString("TenChatLieu"));
            return c;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

public void delete(String maCL) {
    String sql = "DELETE FROM CHATLIEU WHERE ChatLieu = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, maCL);
        ps.executeUpdate();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
// Tìm ChatLieu theo tên không phân biệt hoa thường
public ChatLieu getByNameIgnoreCase(String tenChatLieu) {
    String sql = "SELECT * FROM CHATLIEU WHERE LOWER(TenChatLieu) = LOWER(?)";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, tenChatLieu);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            ChatLieu c = new ChatLieu();
            c.setChatLieu(rs.getInt("ChatLieu"));
            c.setTenChatLieu(rs.getString("TenChatLieu"));
            return c;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

// Kiểm tra chất liệu có đang được sử dụng trong bảng SanPhamChiTiet hay không
public boolean isChatLieuInUse(int maChatLieu) {
    String sql = "SELECT COUNT(*) FROM SanPhamChiTiet WHERE ChatLieu = ?";
    try (Connection con = XJdbc.openConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, maChatLieu);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0; // true nếu đang được dùng
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return false;
}

}
