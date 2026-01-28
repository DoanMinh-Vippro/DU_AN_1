package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NhanVien {
    private int maNV;
    private String tenNV;
    private String chucVu;
    private String sdt;
    private String email;
    private boolean gioiTinh;
    private boolean trangThai;
    private String tenDangNhap;
    private String matKhau;
}
