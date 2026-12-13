package vn.edu.ute.nckh.quyetdinh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "quyet_dinh",
        uniqueConstraints = @UniqueConstraint(name = "uq_qd_so_loai", columnNames = {"so_quyet_dinh", "loai_quyet_dinh"})
)
@Getter
@Setter
@NoArgsConstructor
public class QuyetDinh {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_quyet_dinh", nullable = false)
    private Long idQuyetDinh;

    @Column(name = "so_quyet_dinh", nullable = false, length = 100)
    private String soQuyetDinh;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_quyet_dinh", nullable = false, columnDefinition = "ENUM('GIAO_NHIEM_VU','THANH_LAP_HOI_DONG','DIEU_CHINH','KHAC')")
    private LoaiQuyetDinh loaiQuyetDinh;

    @Column(name = "ngay_ky")
    private LocalDate ngayKy;

    @Column(name = "ten_tap_tin", length = 255)
    private String tenTapTin;

    @Column(name = "duong_dan_tap_tin", length = 500)
    private String duongDanTapTin;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;
}
