package vn.edu.ute.nckh.detai;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.detai.entity.DeTaiTienDo;

import java.util.List;

public interface DeTaiTienDoRepository extends JpaRepository<DeTaiTienDo, Long> {

    List<DeTaiTienDo> findByDeTai_IdDeTaiOrderBySttAsc(Long idDeTai);

    @Modifying
    @Query("DELETE FROM DeTaiTienDo t WHERE t.deTai.idDeTai = :idDeTai")
    void deleteAllByDeTaiId(@Param("idDeTai") Long idDeTai);
}
