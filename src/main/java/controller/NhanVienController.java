package controller;

import dao.NhanVienDao;
import entity.NhanVien;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;

public class NhanVienController {

    private final NhanVienDao dao = new NhanVienDao();

    private String validateNhanVien(NhanVien nv) {
        if (nv.getTenNV() == null || nv.getTenNV().trim().isEmpty()) {
            return "Tên nhân viên không được để trống";
        }
        if (!nv.getTenNV().matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Tên nhân viên chỉ được chứa chữ, không được có số hoặc ký tự đặc biệt";
        }
        if (nv.getSdt() == null || !nv.getSdt().matches("^0\\d{9}$")) {
            return "Số điện thoại phải gồm 10 số và bắt đầu bằng 0";
        }
        if (nv.getEmail() == null || !Pattern.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$", nv.getEmail())) {
            return "Email không hợp lệ";
        }
        if (nv.getChucVu() == null || nv.getChucVu().trim().isEmpty()) {
            return "Chức vụ không được để trống";
        }
        return null; // hợp lệ
    }

    private String generateUsername(NhanVien nv) {
        String base;
        if (nv.getEmail() != null && nv.getEmail().contains("@")) {
            base = nv.getEmail().split("@")[0];
        } else {
            base = nv.getTenNV().replaceAll("\\s+", "").toLowerCase();
            if (base.isEmpty()) {
                base = "user";
            }
        }
        base = base.replaceAll("[^a-zA-Z0-9]", "");
        if (base.length() > 12) {
            base = base.substring(0, 12);
        }

        Random rnd = new Random();
        String username = base + (100 + rnd.nextInt(900));
        return username.toLowerCase();
    }

    private String generateDefaultPassword() {
        return "123456";
    }

    public boolean addNhanVien(NhanVien nv) {
        nv.setTrangThai(true);
        String error = validateNhanVien(nv);
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return false;
        }

        List<NhanVien> all = dao.getAll();
        for (NhanVien ex : all) {
            if (ex.getSdt() != null && ex.getSdt().equalsIgnoreCase(nv.getSdt())) {
                JOptionPane.showMessageDialog(null, "Số điện thoại đã tồn tại");
                return false;
            }
            if (ex.getEmail() != null && ex.getEmail().equalsIgnoreCase(nv.getEmail())) {
                JOptionPane.showMessageDialog(null, "Email đã tồn tại");
                return false;
            }
        }

        String username = generateUsername(nv);
        String password = generateDefaultPassword();

        int tries = 0;
        boolean inserted = false;
        while (tries < 5 && !inserted) {
            try {
                inserted = dao.insert(nv, username, password);
                if (!inserted) {
                    username = username + (tries + 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                username = generateUsername(nv) + (tries + 1);
            }
            tries++;
        }
        if (!inserted) {
            JOptionPane.showMessageDialog(null, "Thêm nhân viên thất bại (vui lòng kiểm tra log).");
        }
        return inserted;
    }

    public boolean updateNhanVien(NhanVien nv) {
        String error = validateNhanVien(nv);
        if (error != null) {
            JOptionPane.showMessageDialog(null, error);
            return false;
        }

        // ** Kiểm tra username đã tồn tại chưa, trừ bản thân nhân viên này **
        if (dao.isUsernameExists(nv.getTenDangNhap(), nv.getMaNV())) {
            JOptionPane.showMessageDialog(null, "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác.");
            return false;
        }

        boolean success = dao.updateWithAccount(nv);
        if (!success) {
            JOptionPane.showMessageDialog(null, "Cập nhật nhân viên thất bại!");
        }
        return success;
    }

    public boolean deleteNhanVien(int maNV) {
        boolean success = dao.setNghiLam(maNV); // set nghỉ làm
        if (!success) {
            JOptionPane.showMessageDialog(null, "Đặt trạng thái nghỉ làm thất bại!");
        }
        return success;
    }

    public List<NhanVien> getAllNhanVien() {
        return dao.getAll();
    }

    public List<NhanVien> searchNhanVien(String keyword) {
        return dao.search(keyword);
    }

    public NhanVien getNhanVienWithAccount(int maNV) {
        return dao.getWithAccount(maNV);
    }

    public List<NhanVien> getAllNhanVienWithAccount() {
        return dao.getWithAccount();
    }

    public List<NhanVien> searchNhanVienWithAccount(String keyword) {
        return dao.searchWithAccount(keyword);
    }
    // Lọc theo trạng thái, vẫn trả về danh sách có kèm tài khoản

    public java.util.List<NhanVien> getNhanVienByStatus(boolean status) {
        return dao.getWithAccountByStatus(status);
    }
}
