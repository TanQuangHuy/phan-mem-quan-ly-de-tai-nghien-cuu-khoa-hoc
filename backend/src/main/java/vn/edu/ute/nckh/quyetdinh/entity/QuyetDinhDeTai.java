package vn.edu.ute.nckh.quyetdinh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.ute.nckh.detai.entity.DeTai;

import java.math.BigDecimal;

@Entity
@Table(name = "quyet_dinh_de_tai")
@Getter
@Setter
@NoArgsConstructor
public class QuyetDinhDeTai {

    @EmbeddedId
    private QuyetDinhDeTaiId id;

    @MapsId("idQuyetDinh")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_quyet_dinh", nullable = false)
    private QuyetDinh quyetDinh;

    @MapsId("idDeTai")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_de_tai", nullable = false)
    private DeTai deTai;

    @Column(name = "kinh_phi_duoc_giao", precision = 15, scale = 2)
    private BigDecimal kinhPhiDuocGiao;
}
