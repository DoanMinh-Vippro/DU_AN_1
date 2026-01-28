package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GioHangChiTiet {
    private int maHD;           // Mã hóa đơn
    private String maSPCT;      // Mã sản phẩm chi tiết (String để khớp với DB)
    private String tenSanPham;  // Tên sản phẩm
    private String maMAUSAC;    // Mã màu sắc (String)
    private String kichThuoc;   // Kích thước (String)
    private int soLuong;        // Số lượng
    private double donGia;      // Đơn giá
}
