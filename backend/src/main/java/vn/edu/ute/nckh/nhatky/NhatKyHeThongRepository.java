package vn.edu.ute.nckh.nhatky;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ute.nckh.nhatky.entity.NhatKyHeThong;

import java.util.List;

public interface NhatKyHeThongRepository extends JpaRepository<NhatKyHeThong, Long>, JpaSpecificationExecutor<NhatKyHeThong> {

    List<NhatKyHeThong> findByTenThucTheAndIdThucTheOrderByNgayTaoDesc(String tenThucThe, String idThucThe);
}
