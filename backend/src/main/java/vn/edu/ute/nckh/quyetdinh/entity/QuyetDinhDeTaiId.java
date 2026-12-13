package vn.edu.ute.nckh.quyetdinh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class QuyetDinhDeTaiId implements Serializable {

    @Column(name = "id_quyet_dinh", nullable = false)
    private Long idQuyetDinh;

    @Column(name = "id_de_tai", nullable = false)
    private Long idDeTai;
}
