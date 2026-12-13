package vn.edu.ute.nckh.hoidong;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ute.nckh.hoidong.entity.HoiDong;

import java.util.Optional;

public interface HoiDongRepository extends JpaRepository<HoiDong, Long>, JpaSpecificationExecutor<HoiDong> {

    @Override
    @EntityGraph(attributePaths = {"khoa", "quyetDinh"})
    Page<HoiDong> findAll(Specification<HoiDong> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"khoa", "quyetDinh"})
    Optional<HoiDong> findWithDetailsByIdHoiDong(Long idHoiDong);

    boolean existsByMaHoiDong(String maHoiDong);
}
