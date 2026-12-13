package vn.edu.ute.nckh.dotdangky.entity;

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
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "dot_dang_ky")
@Getter
@Setter
@NoArgsConstructor
public class DotDangKy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dot", nullable = false)
    private Long idDot;

    @Column(name = "ten_dot", nullable = false, length = 255)
    private String tenDot;

    @Column(name = "nam_hoc", nullable = false, length = 20)
    private String namHoc;

    @Enumerated(EnumType.STRING)
    @Column(name = "cap_de_tai", nullable = false, columnDefinition = "ENUM('CAP_TRUONG','CAP_SINH_VIEN')")
    private CapDeTai capDeTai;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "ngay_ket_thuc", nullable = false)
    private LocalDate ngayKetThuc;

    @Column(name = "trang_thai_mo")
    private Boolean trangThaiMo = Boolean.TRUE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tao_boi", nullable = false)
    private NguoiDung taoBoi;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Column(name = "mo_ta", columnDefinition = "TEXT")
    private String moTa;

    @Column(name = "quy_kinh_phi", precision = 15, scale = 2)
    private BigDecimal quyKinhPhi;

    @Column(name = "so_ngay_han_ky_hop_dong")
    private Integer soNgayHanKyHopDong;
}
