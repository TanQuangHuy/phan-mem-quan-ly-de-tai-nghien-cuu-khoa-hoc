package vn.edu.ute.nckh.detai;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.detai.entity.BienBanBanGiao;

import java.util.Optional;

public interface BienBanBanGiaoRepository extends JpaRepository<BienBanBanGiao, Long> {

    Optional<BienBanBanGiao> findByDeTai_IdDeTai(Long idDeTai);

    boolean existsByDeTai_IdDeTai(Long idDeTai);
}
