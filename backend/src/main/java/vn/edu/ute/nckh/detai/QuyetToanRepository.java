package vn.edu.ute.nckh.detai;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.detai.entity.QuyetToan;

import java.util.Optional;

public interface QuyetToanRepository extends JpaRepository<QuyetToan, Long> {

    Optional<QuyetToan> findByDeTai_IdDeTai(Long idDeTai);
}
