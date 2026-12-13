package vn.edu.ute.nckh.yeucaudieuchinh.entity;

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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "yeu_cau_dieu_chinh")
@Getter
@Setter
@NoArgsConstructor
public class YeuCauDieuChinh {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_yeu_cau", nullable = false)
    private Long idYeuCau;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_nguoi_gui", nullable = false)
    private NguoiDung nguoiGui;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_yeu_cau", nullable = false, columnDefinition = "ENUM('DIEU_CHINH','GIA_HAN','DUNG_DE_TAI')")
    private LoaiYeuCauDieuChinh loaiYeuCau;

    @Column(name = "noi_dung_de_xuat", nullable = false, columnDefinition = "TEXT")
    private String noiDungDeXuat;

    @Column(name = "ly_do", nullable = false, columnDefinition = "TEXT")
    private String lyDo;

    @Column(name = "so_thang_gia_han")
    private Integer soThangGiaHan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, columnDefinition = "ENUM('SUBMITTED','APPROVED','REJECTED')")
    private TrangThaiYeuCau trangThai = TrangThaiYeuCau.SUBMITTED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguoi_duyet")
    private NguoiDung nguoiDuyet;

    @Column(name = "ngay_duyet")
    private LocalDateTime ngayDuyet;

    @Column(name = "phan_hoi", columnDefinition = "TEXT")
    private String phanHoi;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "chi_tiet_thay_doi", columnDefinition = "JSON")
    private Map<String, Object> chiTietThayDoi;

    @Column(name = "id_hoi_dong_danh_gia")
    private Long idHoiDongDanhGia;
}
