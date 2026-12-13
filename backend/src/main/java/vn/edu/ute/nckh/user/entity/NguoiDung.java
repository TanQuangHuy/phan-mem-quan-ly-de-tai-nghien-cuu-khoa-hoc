package vn.edu.ute.nckh.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.ute.nckh.khoa.entity.Khoa;

import java.time.LocalDateTime;

@Entity
@Table(name = "nguoi_dung")
@Getter
@Setter
@NoArgsConstructor
public class NguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nguoi_dung", nullable = false)
    private Long idNguoiDung;

    @Column(name = "ten_dang_nhap", nullable = false, unique = true, length = 50)
    private String tenDangNhap;

    @Column(name = "mat_khau_hash", nullable = false, length = 255)
    private String matKhauHash;

    @Column(name = "ho_ten", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_nguoi_dung", nullable = false, columnDefinition = "ENUM('ADMIN','QLKH','BCN_KHOA','HOI_DONG','GIANG_VIEN','CHU_NHIEM','THANH_VIEN','SINH_VIEN','BGH','KH_TC')")
    private LoaiNguoiDung loaiNguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_khoa")
    private Khoa khoa;

    @Column(name = "chuc_vu_hoc", length = 50)
    private String chucVuHoc;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", columnDefinition = "ENUM('ACTIVE','INACTIVE')")
    private TrangThaiNguoiDung trangThai = TrangThaiNguoiDung.ACTIVE;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Column(name = "hoc_vi", length = 50)
    private String hocVi;

    @Column(name = "chuc_danh_khoa_hoc", length = 50)
    private String chucDanhKhoaHoc;

    @Column(name = "nam_sinh")
    private Short namSinh;

    @Column(name = "don_vi_cong_tac", length = 255)
    private String donViCongTac;

    @Column(name = "chuyen_mon", length = 255)
    private String chuyenMon;

    @Column(name = "dia_chi_lien_he", length = 255)
    private String diaChiLienHe;

    @Column(name = "la_nguoi_ngoai_truong", nullable = false)
    private Boolean laNguoiNgoaiTruong = Boolean.FALSE;
}
