package vn.edu.ute.nckh.baocao;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.baocao.entity.BaoCaoTienDo;
import vn.edu.ute.nckh.baocao.entity.LoaiBieuMauBaoCao;

import java.util.List;

public interface BaoCaoTienDoRepository extends JpaRepository<BaoCaoTienDo, Long> {

    @EntityGraph(attributePaths = {"nguoiLap"})
    List<BaoCaoTienDo> findByDeTai_IdDeTaiOrderByNgayBaoCaoDesc(Long idDeTai);

    boolean existsByDeTai_IdDeTaiAndLoaiBieuMau(Long idDeTai, LoaiBieuMauBaoCao loaiBieuMau);
}
