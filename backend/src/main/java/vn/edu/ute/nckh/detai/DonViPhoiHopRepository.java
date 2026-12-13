package vn.edu.ute.nckh.detai;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.detai.entity.DonViPhoiHop;

import java.util.List;

public interface DonViPhoiHopRepository extends JpaRepository<DonViPhoiHop, Long> {

    List<DonViPhoiHop> findByDeTai_IdDeTaiOrderByIdAsc(Long idDeTai);

    @Modifying
    @Query("DELETE FROM DonViPhoiHop d WHERE d.deTai.idDeTai = :idDeTai")
    void deleteAllByDeTaiId(@Param("idDeTai") Long idDeTai);
}
