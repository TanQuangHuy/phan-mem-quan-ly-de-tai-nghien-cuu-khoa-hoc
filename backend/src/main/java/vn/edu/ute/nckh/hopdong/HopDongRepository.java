package vn.edu.ute.nckh.hopdong;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.hopdong.entity.HopDong;

import java.util.Optional;

public interface HopDongRepository extends JpaRepository<HopDong, Long> {

    @EntityGraph(attributePaths = {"deTai", "deTai.chuNhiem", "deTai.khoa"})
    Optional<HopDong> findByDeTai_IdDeTai(Long idDeTai);

    boolean existsBySoHopDong(String soHopDong);
}
