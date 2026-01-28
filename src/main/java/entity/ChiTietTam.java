package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChiTietTam {
    private String maSPCT; // Mã chi tiết sản phẩm (liên kết với SanPhamCT)
    private int soLuong; // Số lượng khách mua
    private double donGia; // Giá tiền của sản phẩm
}