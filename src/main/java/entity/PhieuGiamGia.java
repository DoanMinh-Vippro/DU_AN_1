package entity;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PhieuGiamGia {
    private int maPhieu;
    private String loaiGiamGia;
    private LocalDate ngayTao;
    private LocalDate ngayHetHan;
    private float giaTriGiam;
    private float mucGiamToiDa;
    private String dieuKien;
    private boolean trangThai;
}
