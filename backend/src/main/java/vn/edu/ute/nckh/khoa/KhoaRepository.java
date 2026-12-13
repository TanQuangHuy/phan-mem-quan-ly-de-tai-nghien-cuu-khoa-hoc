package vn.edu.ute.nckh.khoa;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.khoa.entity.Khoa;

public interface KhoaRepository extends JpaRepository<Khoa, String> {
}
