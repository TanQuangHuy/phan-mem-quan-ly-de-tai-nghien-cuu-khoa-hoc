package vn.edu.ute.nckh.nhatky.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "nhat_ky_he_thong")
@Getter
@Setter
@NoArgsConstructor
public class NhatKyHeThong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nhat_ky", nullable = false)
    private Long idNhatKy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguoi_dung")
    private NguoiDung nguoiDung;

    @Column(name = "hanh_dong", nullable = false, length = 100)
    private String hanhDong;

    @Column(name = "ten_thuc_the", nullable = false, length = 100)
    private String tenThucThe;

    @Column(name = "id_thuc_the", length = 50)
    private String idThucThe;

    @Column(name = "dia_chi_ip", length = 45)
    private String diaChiIp;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "chi_tiet", columnDefinition = "JSON")
    private Map<String, Object> chiTiet;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;
}
