package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SanPham {
    private String maSP;  // Dùng String để lưu mã SP dạng SP01
    private String tenSP;
    private String moTa;
    private int maTH;     // Tham chiếu đến ThuongHieu
    private int maXX;     // Tham chiếu đến XuatXu
}
