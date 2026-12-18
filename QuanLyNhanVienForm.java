package quanlysalon;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class QuanLyNhanVienForm extends JFrame {

    // Thành phần Tab Nhân viên
    private JTextField txtMaNV, txtHoTen, txtSDT, txtChuyenMon, txtTimKiem;
    private JComboBox<String> cbTrangThai;
    private JTable tblNhanVien;
    private DefaultTableModel modelNV;

    // Thành phần Tab Ca làm việc
    private JTextField txtMaCa, txtMaNV_Ca, txtNgayLam;
    private JComboBox<String> cbCaLam;
    private JTable tblCaLam;
    private DefaultTableModel modelCa;

    public QuanLyNhanVienForm() {
        setTitle("Quản Lý Nhân Viên & Ca Làm Việc - Salon");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Quản lý Nhân viên", taoPanelNhanVien());
        tabbedPane.addTab("Quản lý Ca làm việc", taoPanelCaLamViec());

        add(tabbedPane);

        // Tải dữ liệu ban đầu từ MySQL
        loadNhanVien("");
        loadCaLamViec();
    }

    // ==================== GIAO DIỆN TAB 1: NHÂN VIÊN ====================
    private JPanel taoPanelNhanVien() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form nhập liệu
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        formPanel.add(new JLabel("Mã nhân viên:"));
        txtMaNV = new JTextField();
        formPanel.add(txtMaNV);

        formPanel.add(new JLabel("Họ và tên:"));
        txtHoTen = new JTextField();
        formPanel.add(txtHoTen);

        formPanel.add(new JLabel("Số điện thoại:"));
        txtSDT = new JTextField();
        formPanel.add(txtSDT);

        formPanel.add(new JLabel("Chuyên môn:"));
        txtChuyenMon = new JTextField();
        formPanel.add(txtChuyenMon);

        formPanel.add(new JLabel("Trạng thái:"));
        cbTrangThai = new JComboBox<>(new String[]{"Đang làm việc", "Đang nghỉ phép", "Đã nghỉ việc"});
        formPanel.add(cbTrangThai);

        formPanel.add(new JLabel("Tìm kiếm (Tên/Mã):"));
        txtTimKiem = new JTextField();
        formPanel.add(txtTimKiem);

        // Hàng nút bấm
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnLamMoi = new JButton("Làm mới");

        btnPanel.add(btnThem);
        btnPanel.add(btnSua);
        btnPanel.add(btnXoa);
        btnPanel.add(btnTim);
        btnPanel.add(btnLamMoi);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnPanel, BorderLayout.SOUTH);

        // Bảng hiển thị
        String[] cols = {"Mã NV", "Họ tên", "Số điện thoại", "Chuyên môn", "Trạng thái"};
        modelNV = new DefaultTableModel(cols, 0);
        tblNhanVien = new JTable(modelNV);
        JScrollPane scrollPane = new JScrollPane(tblNhanVien);

        // Bắt sự kiện click vào dòng trong bảng
        tblNhanVien.getSelectionModel().addListSelectionListener(e -> {
            int row = tblNhanVien.getSelectedRow();
            if (row >= 0) {
                txtMaNV.setText(modelNV.getValueAt(row, 0).toString());
                txtHoTen.setText(modelNV.getValueAt(row, 1).toString());
                txtSDT.setText(modelNV.getValueAt(row, 2).toString());
                txtChuyenMon.setText(modelNV.getValueAt(row, 3).toString());
                cbTrangThai.setSelectedItem(modelNV.getValueAt(row, 4).toString());
            }
        });

        // Sự kiện các nút
        btnThem.addActionListener(e -> themNhanVien());
        btnSua.addActionListener(e -> suaNhanVien());
        btnXoa.addActionListener(e -> xoaNhanVien());
        btnTim.addActionListener(e -> loadNhanVien(txtTimKiem.getText().trim()));
        btnLamMoi.addActionListener(e -> {
            txtMaNV.setText("");
            txtHoTen.setText("");
            txtSDT.setText("");
            txtChuyenMon.setText("");
            txtTimKiem.setText("");
            cbTrangThai.setSelectedIndex(0);
            loadNhanVien("");
        });

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // ==================== GIAO DIỆN TAB 2: CA LÀM VIỆC ====================
    private JPanel taoPanelCaLamViec() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        formPanel.add(new JLabel("Mã ca:"));
        txtMaCa = new JTextField();
        formPanel.add(txtMaCa);

        formPanel.add(new JLabel("Mã nhân viên:"));
        txtMaNV_Ca = new JTextField();
        formPanel.add(txtMaNV_Ca);

        formPanel.add(new JLabel("Ngày làm (YYYY-MM-DD):"));
        txtNgayLam = new JTextField("2026-12-18");
        formPanel.add(txtNgayLam);

        formPanel.add(new JLabel("Ca làm:"));
        cbCaLam = new JComboBox<>(new String[]{"Ca sáng (8h-12h)", "Ca chiều (13h-17h)", "Ca tối (17h-21h)"});
        formPanel.add(cbCaLam);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnThemCa = new JButton("Thêm ca làm");
        JButton btnXoaCa = new JButton("Xóa ca làm");
        JButton btnTaiLaiCa = new JButton("Tải lại");
        btnPanel.add(btnThemCa);
        btnPanel.add(btnXoaCa);
        btnPanel.add(btnTaiLaiCa);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnPanel, BorderLayout.SOUTH);

        String[] cols = {"Mã ca", "Mã NV", "Ngày làm", "Ca làm"};
        modelCa = new DefaultTableModel(cols, 0);
        tblCaLam = new JTable(modelCa);
        JScrollPane scrollPane = new JScrollPane(tblCaLam);

        tblCaLam.getSelectionModel().addListSelectionListener(e -> {
            int row = tblCaLam.getSelectedRow();
            if (row >= 0) {
                txtMaCa.setText(modelCa.getValueAt(row, 0).toString());
                txtMaNV_Ca.setText(modelCa.getValueAt(row, 1).toString());
                txtNgayLam.setText(modelCa.getValueAt(row, 2).toString());
                cbCaLam.setSelectedItem(modelCa.getValueAt(row, 3).toString());
            }
        });

        btnThemCa.addActionListener(e -> themCaLam());
        btnXoaCa.addActionListener(e -> xoaCaLam());
        btnTaiLaiCa.addActionListener(e -> loadCaLamViec());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // ==================== XỬ LÝ MYSQL: NHÂN VIÊN ====================
    private void loadNhanVien(String keyword) {
        modelNV.setRowCount(0);
        String sql = "SELECT * FROM NhanVien WHERE maNV LIKE ? OR hoTen LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelNV.addRow(new Object[]{
                    rs.getString("maNV"),
                    rs.getString("hoTen"),
                    rs.getString("soDienThoai"),
                    rs.getString("chuyenMon"),
                    rs.getString("trangThai")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void themNhanVien() {
        String sql = "INSERT INTO NhanVien (maNV, hoTen, soDienThoai, chuyênMon, trangThai) VALUES (?, ?, ?, ?, ?)"
                .replace("chuyênMon", "chuyenMon");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtMaNV.getText().trim());
            ps.setString(2, txtHoTen.getText().trim());
            ps.setString(3, txtSDT.getText().trim());
            ps.setString(4, txtChuyenMon.getText().trim());
            ps.setString(5, cbTrangThai.getSelectedItem().toString());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!");
            loadNhanVien("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm nhân viên: " + e.getMessage());
        }
    }

    private void suaNhanVien() {
        String sql = "UPDATE NhanVien SET hoTen=?, soDienThoai=?, chuyenMon=?, trangThai=? WHERE maNV=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtHoTen.getText().trim());
            ps.setString(2, txtSDT.getText().trim());
            ps.setString(3, txtChuyenMon.getText().trim());
            ps.setString(4, cbTrangThai.getSelectedItem().toString());
            ps.setString(5, txtMaNV.getText().trim());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                loadNhanVien("");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy Mã NV để sửa!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + e.getMessage());
        }
    }

    private void xoaNhanVien() {
        String maNV = txtMaNV.getText().trim();
        if (maNV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc nhập Mã NV cần xóa!");
            return;
        }
        String sql = "DELETE FROM NhanVien WHERE maNV=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNV);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Xóa nhân viên thành công!");
            loadNhanVien("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Không thể xóa (có thể nhân viên đang có ca làm): " + e.getMessage());
        }
    }

    // ==================== XỬ LÝ MYSQL: CA LÀM VIỆC ====================
    private void loadCaLamViec() {
        modelCa.setRowCount(0);
        String sql = "SELECT * FROM CaLamViec";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelCa.addRow(new Object[]{
                    rs.getString("maCa"),
                    rs.getString("maNV"),
                    rs.getString("ngayLam"),
                    rs.getString("caLam")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải ca làm việc: " + e.getMessage());
        }
    }

    private void themCaLam() {
        String sql = "INSERT INTO CaLamViec (maCa, maNV, ngayLam, caLam) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtMaCa.getText().trim());
            ps.setString(2, txtMaNV_Ca.getText().trim());
            ps.setString(3, txtNgayLam.getText().trim());
            ps.setString(4, cbCaLam.getSelectedItem().toString());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thêm ca làm thành công!");
            loadCaLamViec();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm ca (kiểm tra Mã NV đã tồn tại chưa): " + e.getMessage());
        }
    }

    private void xoaCaLam() {
        String sql = "DELETE FROM CaLamViec WHERE maCa=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtMaCa.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Xóa ca làm thành công!");
            loadCaLamViec();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa ca làm: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QuanLyNhanVienForm().setVisible(true));
    }
}