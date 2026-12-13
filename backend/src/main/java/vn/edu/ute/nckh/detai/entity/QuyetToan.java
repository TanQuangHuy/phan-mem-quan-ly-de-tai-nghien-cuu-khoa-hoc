package vn.edu.ute.nckh.detai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "quyet_toan")
@Getter
@Setter
@NoArgsConstructor
public class QuyetToan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_quyet_toan", nullable = false)
    private Long idQuyetToan;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false, unique = true)
    private DeTai deTai;

    @Column(name = "so_tien_quyet_toan", nullable = false, precision = 15, scale = 2)
    private BigDecimal soTienQuyetToan;

    @Column(name = "ngay_quyet_toan", nullable = false)
    private LocalDate ngayQuyetToan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoi_xac_nhan", nullable = false)
    private NguoiDung nguoiXacNhan;

    @Column(name = "ghi_chu", columnDefinition = "TEXT")
    private String ghiChu;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;
}
