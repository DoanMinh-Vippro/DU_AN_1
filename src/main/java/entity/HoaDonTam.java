package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HoaDonTam {
    private int maHD; // Sẽ được gán từ DB sau khi lưu, tạm thời để trống
    private int maNV; // Lấy từ nhân viên đang bán hàng
    private Integer maKH; // Để trống ban đầu, gán khi chọn khách
    private double tienTamTinh = 0.0; // Tổng tiền tạm tính từ sản phẩm
    private double tongTien = 0.0; // Tổng tiền sau khi thanh toán (có thể giảm giá)
    private Date ngayTao = new Date(); // Tự động lấy thời gian hiện tại (01:21 PM, 13/08/2025)
    private String trangThai = "Chưa thanh toán"; // Trạng thái mặc định
    private Integer maPhieu = null; // Để trống nếu không dùng phiếu giảm giá
    private ArrayList<ChiTietTam> chiTiet = new ArrayList<>(); // Danh sách sản phẩm tạm

    // Constructor đơn giản để khởi tạo khi tạo hóa đơn
    public HoaDonTam(int maNV) {
        this.maNV = maNV;
    }
}