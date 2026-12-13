package vn.edu.ute.nckh.yeucaudieuchinh;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.yeucaudieuchinh.entity.YeuCauDieuChinh;

import java.util.List;

public interface YeuCauDieuChinhRepository extends JpaRepository<YeuCauDieuChinh, Long> {

    @EntityGraph(attributePaths = {"nguoiGui", "nguoiDuyet"})
    List<YeuCauDieuChinh> findByDeTai_IdDeTaiOrderByNgayTaoDesc(Long idDeTai);
}
