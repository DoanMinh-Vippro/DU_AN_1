package controller;

import dao.SanPhamDAO;
import entity.SanPham;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTextPane;

public class SanPhamController {

    private final SanPhamDAO spDAO = new SanPhamDAO();
    private final JTable tblSanPham;
    private final JTextField txtMasp, txtTensp, txtSearchSP;
    private final JTextPane txtMota;
    private final JButton btnThem, btnSua, btnXoa, btnLammoi;
    private final JComboBox<String> cboThuongHieu, cboXuatXu;

    public SanPhamController(
            JTable tblSanPham,
            JTextField txtMasp,
            JTextField txtTensp,
            JTextPane txtMota,
            JTextField txtSearchSP,
            JButton btnThem,
            JButton btnSua,
            JButton btnXoa,
            JButton btnLammoi,
            JComboBox<String> cboThuongHieu,
            JComboBox<String> cboXuatXu
    ) {
        this.tblSanPham = tblSanPham;
        this.txtMasp = txtMasp;
        this.txtTensp = txtTensp;
        this.txtMota = txtMota;
        this.txtSearchSP = txtSearchSP;
        this.btnThem = btnThem;
        this.btnSua = btnSua;
        this.btnXoa = btnXoa;
        this.btnLammoi = btnLammoi;
        this.cboThuongHieu = cboThuongHieu;
        this.cboXuatXu = cboXuatXu;
    }

    // ================== VALIDATE MÃ SP ==================
    private boolean isValidMaSP(String maSP) {
        return maSP != null && maSP.matches("^SP\\d{2,}$"); // SP + ít nhất 2 số
    }

    // Sinh mã SP tiếp theo dựa trên mã cuối cùng trong DB
    private String generateNextMaSP() {
        String lastMaSP = spDAO.getLastMaSP(); // cần viết trong DAO: SELECT TOP 1 MaSP ORDER BY MaSP DESC
        if (lastMaSP == null || !isValidMaSP(lastMaSP)) {
            return "SP01";
        }
        String numberPart = lastMaSP.substring(2);
        int number = Integer.parseInt(numberPart) + 1;
        return String.format("SP%02d", number);
    }

    // Lấy dữ liệu từ form
    private SanPham getValue() {
        String masp = txtMasp.getText().trim();
        String tensp = txtTensp.getText().trim();
        String mota = txtMota.getText().trim();
        int maTH = cboThuongHieu.getSelectedIndex() + 1;
        int maXX = cboXuatXu.getSelectedIndex() + 1;
        return new SanPham(masp, tensp, mota, maTH, maXX);
    }

    // Clear form
    private void clear() {
        txtMasp.setText("");
        txtTensp.setText("");
        txtMota.setText("");
        txtSearchSP.setText("");
        cboThuongHieu.setSelectedIndex(0);
        cboXuatXu.setSelectedIndex(0);
    }

    // ================== CHỨC NĂNG CRUD ==================

    // btn Them
public boolean btnThem() {
    String maSP = txtMasp.getText().trim();
    if (!isValidMaSP(maSP)) {
        JOptionPane.showMessageDialog(null,
                "Mã sản phẩm phải theo định dạng SPxx (VD: SP01, SP02...)");
        return false;
    }

    try {
        spDAO.insert(getValue());
        clear();
        return true; // thành công
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Lỗi khi thêm sản phẩm: " + e.getMessage());
        return false; // thất bại
    }
}


    // Sửa sản phẩm
    public void btnSua() {
        String maSP = txtMasp.getText().trim();
        if (!isValidMaSP(maSP)) {
            JOptionPane.showMessageDialog(null,
                    "Mã sản phẩm phải theo định dạng SPxx (VD: SP01, SP02...)");
            return;
        }

        try {
            spDAO.update(getValue());
            JOptionPane.showMessageDialog(null, "Cập nhật sản phẩm thành công!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi cập nhật: " + e.getMessage());
        }
    }

    // Xóa sản phẩm
    public void btnXoa() {
        String maSP = txtMasp.getText().trim();
        if (!isValidMaSP(maSP)) {
            JOptionPane.showMessageDialog(null,
                    "Mã sản phẩm phải theo định dạng SPxx (VD: SP01, SP02...)");
            return;
        }

        try {
            spDAO.delete(maSP);
            JOptionPane.showMessageDialog(null, "Xóa sản phẩm thành công!");
            clear();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi xóa: " + e.getMessage());
        }
    }

    // Làm mới form (tự sinh mã SP tiếp theo)
    public void btnLammoi() {
        clear();
        txtMasp.setText(generateNextMaSP());
    }
}
