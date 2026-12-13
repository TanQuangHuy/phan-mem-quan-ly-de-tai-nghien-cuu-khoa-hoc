package vn.edu.ute.nckh.hoidong.entity;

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
import vn.edu.ute.nckh.quyetdinh.entity.QuyetDinh;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "hoi_dong")
@Getter
@Setter
@NoArgsConstructor
public class HoiDong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hoi_dong", nullable = false)
    private Long idHoiDong;

    @Column(name = "ma_hoi_dong", nullable = false, unique = true, length = 50)
    private String maHoiDong;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_hoi_dong", nullable = false, columnDefinition = "ENUM('DANH_MUC','TUYEN_CHON','NGHIEM_THU','THANH_LY','TIEN_DO')")
    private LoaiHoiDong loaiHoiDong;

    @Deprecated
    @Column(name = "so_quyet_dinh", length = 100)
    private String soQuyetDinh;

    @Deprecated
    @Column(name = "ngay_quyet_dinh")
    private LocalDate ngayQuyetDinh;

    @Column(name = "ngay_thanh_lap")
    private LocalDate ngayThanhLap;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_khoa", nullable = false)
    private Khoa khoa;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_quyet_dinh")
    private QuyetDinh quyetDinh;

    @Column(name = "ten_hoi_dong", length = 255)
    private String tenHoiDong;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, columnDefinition = "ENUM('DE_XUAT','DA_CO_QUYET_DINH','DA_HOP','DA_GIAI_THE')")
    private TrangThaiHoiDong trangThai = TrangThaiHoiDong.DE_XUAT;

    @Column(name = "ngay_hop")
    private LocalDate ngayHop;

    @Column(name = "gio_hop")
    private LocalTime gioHop;

    @Column(name = "dia_diem_hop", length = 255)
    private String diaDiemHop;

    @Column(name = "nhom_nganh", length = 100)
    private String nhomNganh;

    @Column(name = "ghi_chu", columnDefinition = "TEXT")
    private String ghiChu;
}
