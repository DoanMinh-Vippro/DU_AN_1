package entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HoaDon {
    private int maHD;
    private int maNV;
    private int maKH;
    private int maPhieu;
    private LocalDate ngayTao;
    private BigDecimal tongTienTamTinh;
    private BigDecimal tongTienGiam;
    private BigDecimal tongTien;
    private String trangThaiHoaDon;
}