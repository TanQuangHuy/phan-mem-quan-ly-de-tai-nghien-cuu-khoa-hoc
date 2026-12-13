package vn.edu.ute.nckh.hopdong.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.ute.nckh.detai.entity.DeTai;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "hop_dong")
@Getter
@Setter
@NoArgsConstructor
public class HopDong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hop_dong", nullable = false)
    private Long idHopDong;

    @Column(name = "so_hop_dong", nullable = false, unique = true, length = 100)
    private String soHopDong;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false, unique = true)
    private DeTai deTai;

    @Column(name = "ngay_ky")
    private LocalDate ngayKy;

    @Column(name = "tien_tam_ung", precision = 15, scale = 2)
    private BigDecimal tienTamUng;

    @Column(name = "so_tien_con_lai", precision = 15, scale = 2)
    private BigDecimal soTienConLai;

    @Column(name = "da_thanh_ly")
    private Boolean daThanhLy = Boolean.FALSE;

    @Column(name = "ngay_thanh_ly")
    private LocalDate ngayThanhLy;

    @Column(name = "ghi_chu_thanh_ly", columnDefinition = "TEXT")
    private String ghiChuThanhLy;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Column(name = "han_ky")
    private LocalDate hanKy;

    @Column(name = "yeu_cau_tam_ung", nullable = false)
    private Boolean yeuCauTamUng = Boolean.FALSE;

    @Column(name = "ngay_bat_dau")
    private LocalDate ngayBatDau;

    @Column(name = "ngay_ket_thuc")
    private LocalDate ngayKetThuc;
}
