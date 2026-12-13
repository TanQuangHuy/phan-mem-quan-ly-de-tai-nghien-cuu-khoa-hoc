package vn.edu.ute.nckh.hoidong.entity;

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
public class HoiDongDeTaiId implements Serializable {

    @Column(name = "id_hoi_dong", nullable = false)
    private Long idHoiDong;

    @Column(name = "id_de_tai", nullable = false)
    private Long idDeTai;
}
