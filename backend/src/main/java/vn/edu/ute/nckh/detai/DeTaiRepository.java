package vn.edu.ute.nckh.detai;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.detai.entity.TrangThaiDeTai;

import java.util.List;
import java.util.Optional;

public interface DeTaiRepository extends JpaRepository<DeTai, Long>, JpaSpecificationExecutor<DeTai> {

    @Override
    @EntityGraph(attributePaths = {"dotDangKy", "khoa", "chuNhiem"})
    Page<DeTai> findAll(Specification<DeTai> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"dotDangKy", "khoa", "chuNhiem"})
    Optional<DeTai> findWithDetailsByIdDeTai(Long idDeTai);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DeTai d WHERE d.idDeTai = :id")
    Optional<DeTai> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT d.maDeTai FROM DeTai d WHERE d.maDeTai LIKE CONCAT(:prefix, '%') ORDER BY d.maDeTai DESC")
    List<String> findCodesByPrefixOrderByDesc(@Param("prefix") String prefix);

    boolean existsByMaDeTai(String maDeTai);

    List<DeTai> findByTrangThai(TrangThaiDeTai trangThai);
}
