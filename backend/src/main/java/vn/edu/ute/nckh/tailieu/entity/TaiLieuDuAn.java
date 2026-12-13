package vn.edu.ute.nckh.tailieu.entity;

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
import jakarta.persistence.UniqueConstraint;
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
@Table(
        name = "tai_lieu_du_an",
        uniqueConstraints = @UniqueConstraint(name = "uq_tl_de_ma", columnNames = {"id_de_tai", "ma_bieu_mau", "phien_ban"})
)
@Getter
@Setter
@NoArgsConstructor
public class TaiLieuDuAn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tai_lieu", nullable = false)
    private Long idTaiLieu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_bieu_mau", nullable = false)
    private BieuMauDanhMuc bieuMauDanhMuc;

    @Column(name = "ten_tap_tin", length = 255)
    private String tenTapTin;

    @Column(name = "duong_dan_tap_tin", length = 500)
    private String duongDanTapTin;

    @Column(name = "kich_thuoc")
    private Long kichThuoc;

    @Column(name = "loai_tap_tin", length = 50)
    private String loaiTapTin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tai_len_boi", nullable = false)
    private NguoiDung taiLenBoi;

    @Column(name = "phien_ban")
    private Integer phienBan = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, columnDefinition = "ENUM('DRAFT','SUBMITTED','APPROVED','REJECTED','SUPERSEDED')")
    private TrangThaiTaiLieu trangThai = TrangThaiTaiLieu.SUBMITTED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_phien_ban_truoc")
    private TaiLieuDuAn phienBanTruoc;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "noi_dung", columnDefinition = "JSON")
    private Map<String, Object> noiDung;
}
