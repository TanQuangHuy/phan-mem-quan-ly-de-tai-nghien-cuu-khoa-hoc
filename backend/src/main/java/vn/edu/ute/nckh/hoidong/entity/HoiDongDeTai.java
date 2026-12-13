package vn.edu.ute.nckh.hoidong.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.edu.ute.nckh.detai.entity.DeTai;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "hoi_dong_de_tai")
@Getter
@Setter
@NoArgsConstructor
public class HoiDongDeTai {

    @EmbeddedId
    private HoiDongDeTaiId id;

    @MapsId("idHoiDong")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hoi_dong", nullable = false)
    private HoiDong hoiDong;

    @MapsId("idDeTai")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @Column(name = "so_thanh_vien_co_mat")
    private Integer soThanhVienCoMat;

    @Column(name = "so_thanh_vien_vang_mat")
    private Integer soThanhVienVangMat;

    @Column(name = "khach_moi", columnDefinition = "TEXT")
    private String khachMoi;

    @Column(name = "so_phieu_dat")
    private Integer soPhieuDat;

    @Column(name = "so_phieu_khong_dat")
    private Integer soPhieuKhongDat;

    @Column(name = "tong_so_diem", precision = 8, scale = 2)
    private BigDecimal tongSoDiem;

    @Column(name = "tong_so_dau_diem")
    private Integer tongSoDauDiem;

    @Column(name = "diem_tb_ban_dau", precision = 5, scale = 2)
    private BigDecimal diemTbBanDau;

    @Column(name = "so_dau_diem_hop_le")
    private Integer soDauDiemHopLe;

    @Column(name = "so_dau_diem_khong_hop_le")
    private Integer soDauDiemKhongHopLe;

    @Column(name = "tong_diem_hop_le", precision = 8, scale = 2)
    private BigDecimal tongDiemHopLe;

    @Column(name = "diem_tb_cuoi_cung", precision = 5, scale = 2)
    private BigDecimal diemTbCuoiCung;

    @Enumerated(EnumType.STRING)
    @Column(name = "ket_qua", columnDefinition = "ENUM('DAT','KHONG_DAT','EXCELLENT','GOOD','FAIR','AVERAGE')")
    private KetQuaHoiDong ketQua;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "noi_dung_sua_doi", columnDefinition = "JSON")
    private Map<String, Object> noiDungSuaDoi;

    @Column(name = "ket_luan_kien_nghi", columnDefinition = "TEXT")
    private String ketLuanKienNghi;

    @Column(name = "da_chot", nullable = false)
    private Boolean daChot = Boolean.FALSE;

    @Column(name = "ngay_chot")
    private LocalDateTime ngayChot;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;
}
