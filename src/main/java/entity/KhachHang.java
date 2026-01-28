package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KhachHang {
    private int maKH;
    private String tenKH;
    private String sdt;
    private String email;
    private String diaChi;
    private boolean gioiTinh;
}
