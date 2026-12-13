package vn.edu.ute.nckh.quyetdinh;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ute.nckh.quyetdinh.entity.LoaiQuyetDinh;
import vn.edu.ute.nckh.quyetdinh.entity.QuyetDinh;

public interface QuyetDinhRepository extends JpaRepository<QuyetDinh, Long> {

    boolean existsBySoQuyetDinhAndLoaiQuyetDinh(String soQuyetDinh, LoaiQuyetDinh loaiQuyetDinh);
}
