package vn.edu.ute.nckh.detai;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ute.nckh.common.audit.Audited;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.common.scope.ScopeService;
import vn.edu.ute.nckh.detai.entity.*;
import vn.edu.ute.nckh.security.SecurityUser;
import vn.edu.ute.nckh.user.NguoiDungRepository;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class Bm24Service {

    private final DeTaiRepository deTaiRepository;
    private final DeTaiKinhPhiChiTietRepository kinhPhiRepository;
    private final DeTaiSanPhamRepository sanPhamRepository;
    private final DeTaiTienDoRepository tienDoRepository;
    private final DonViPhoiHopRepository phoiHopRepository;
    private final ThanhVienDeTaiRepository thanhVienRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final ScopeService scopeService;

    public record KinhPhiLine(Integer mucChi, String tenMucChi, BigDecimal soNgayCong,
                              BigDecimal tongKinhPhi, BigDecimal tuQuyKhcn,
                              BigDecimal nguonKhac, String ghiChu) {}
    public record MemberLine(Long idNguoiDung, VaiTroThanhVien vaiTroThanhVien,
                             String nhiemVu, Integer soNgayLamViec,
                             String donViCongTacTaiThoiDiem, BigDecimal heSo, BigDecimal thanhTien) {}
    public record TimelineLine(Integer stt, String noiDungCongViec, String sanPham,
                               java.time.LocalDate tuNgay, java.time.LocalDate denNgay,
                               String nguoiThucHien, Integer soNgayThucHien) {}
    public record ProductLine(NhomSanPham nhom, String loai, String tenSanPham,
                              Integer soLuong, String yeuCauKhoaHoc) {}
    public record PartnerLine(String tenDonVi, String diaChi, String dienThoai,
                              String noiDungPhoiHop, String nguoiDaiDien,
                              Boolean camKetSuDungSanPham) {}

    @Transactional(readOnly = true)
    public Map<String, Object> getThuyetMinh(Long id, SecurityUser actor) {
        Map<String, Object> content = findScoped(id, actor).getThuyetMinh();
        return content == null ? Map.of() : content;
    }

    @Transactional
    @Audited(action = "UPDATE_BM24_CONTENT", entity = "de_tai")
    public Map<String, Object> putThuyetMinh(Long id, Map<String, Object> content, SecurityUser actor) {
        DeTai deTai = findEditable(id, actor);
        if (content == null) invalid("Nội dung thuyết minh không hợp lệ");
        deTai.setThuyetMinh(new java.util.LinkedHashMap<>(content));
        deTaiRepository.save(deTai);
        return deTai.getThuyetMinh();
    }

    @Transactional(readOnly = true)
    public List<KinhPhiLine> getKinhPhi(Long id, SecurityUser actor) {
        findScoped(id, actor);
        return kinhPhiRepository.findByDeTai_IdDeTaiOrderByMucChiAsc(id).stream()
                .map(line -> new KinhPhiLine(line.getMucChi(), line.getTenMucChi(), line.getSoNgayCong(),
                        line.getTongKinhPhi(), line.getTuQuyKhcn(), line.getNguonKhac(), line.getGhiChu())).toList();
    }

    @Transactional
    @Audited(action = "UPDATE_DE_TAI_KINH_PHI", entity = "de_tai_kinh_phi_chi_tiet")
    public List<KinhPhiLine> putKinhPhi(Long id, List<KinhPhiLine> lines, SecurityUser actor) {
        DeTai deTai = findEditable(id, actor);
        if (lines == null || lines.size() > 10) invalid("Danh sách kinh phí phải có tối đa 10 mục");
        Set<Integer> numbers = new java.util.HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (KinhPhiLine line : lines) {
            if (line.mucChi() == null || line.mucChi() < 1 || line.mucChi() > 10 || !numbers.add(line.mucChi())) invalid("Mục chi phải duy nhất và nằm trong khoảng 1–10");
            if (line.tenMucChi() == null || line.tenMucChi().isBlank()) invalid("Thiếu tên mục chi");
            BigDecimal tong = zero(line.tongKinhPhi()), tuQuy = zero(line.tuQuyKhcn()), khac = zero(line.nguonKhac());
            if (tong.signum() < 0 || tuQuy.signum() < 0 || khac.signum() < 0 || tong.compareTo(tuQuy.add(khac)) != 0) invalid("Tổng từng mục phải bằng Quỹ KHCN + nguồn khác và không âm");
            total = total.add(tong);
        }
        kinhPhiRepository.deleteAllByDeTaiId(id);
        for (KinhPhiLine line : lines) {
            DeTaiKinhPhiChiTiet entity = new DeTaiKinhPhiChiTiet();
            entity.setDeTai(deTai); entity.setMucChi(line.mucChi()); entity.setTenMucChi(line.tenMucChi().trim());
            entity.setSoNgayCong(line.soNgayCong()); entity.setTongKinhPhi(zero(line.tongKinhPhi()));
            entity.setTuQuyKhcn(zero(line.tuQuyKhcn())); entity.setNguonKhac(zero(line.nguonKhac())); entity.setGhiChu(line.ghiChu());
            kinhPhiRepository.save(entity);
        }
        deTai.setTongKhoan(total);
        deTaiRepository.save(deTai);
        return getKinhPhi(id, actor);
    }

    @Transactional(readOnly = true)
    public List<MemberLine> getThanhVien(Long id, SecurityUser actor) {
        findScoped(id, actor);
        return thanhVienRepository.findByDeTai_IdDeTaiOrderByIdAsc(id).stream().map(member -> new MemberLine(
                member.getNguoiDung().getIdNguoiDung(), member.getVaiTroThanhVien(), member.getNhiemVu(),
                member.getSoNgayLamViec(), member.getDonViCongTacTaiThoiDiem(), member.getHeSo(), member.getThanhTien())).toList();
    }

    @Transactional
    @Audited(action = "UPDATE_DE_TAI_MEMBERS", entity = "thanh_vien_de_tai")
    public List<MemberLine> putThanhVien(Long id, List<MemberLine> members, SecurityUser actor) {
        DeTai deTai = findEditable(id, actor);
        if (members == null || members.isEmpty()) invalid("Danh sách thành viên không được để trống");
        long leaders = members.stream().filter(m -> m.vaiTroThanhVien() == VaiTroThanhVien.CHU_NHIEM).count();
        if (leaders != 1) invalid("Danh sách phải có đúng một Chủ nhiệm");
        Set<Long> ids = new java.util.HashSet<>();
        List<ThanhVienDeTai> entities = new java.util.ArrayList<>();
        for (MemberLine member : members) {
            if (member.idNguoiDung() == null || !ids.add(member.idNguoiDung()) || member.vaiTroThanhVien() == null) invalid("Thành viên bị trùng hoặc thiếu vai trò");
            NguoiDung user = nguoiDungRepository.findById(member.idNguoiDung()).orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy thành viên " + member.idNguoiDung(), HttpStatus.NOT_FOUND));
            ThanhVienDeTai entity = new ThanhVienDeTai(); entity.setDeTai(deTai); entity.setNguoiDung(user);
            entity.setVaiTroThanhVien(member.vaiTroThanhVien()); entity.setNhiemVu(member.nhiemVu());
            entity.setSoNgayLamViec(member.soNgayLamViec() == null ? 0 : member.soNgayLamViec());
            entity.setDonViCongTacTaiThoiDiem(member.donViCongTacTaiThoiDiem()); entity.setHeSo(member.heSo()); entity.setThanhTien(member.thanhTien());
            entities.add(entity);
        }
        NguoiDung owner = entities.stream().filter(m -> m.getVaiTroThanhVien() == VaiTroThanhVien.CHU_NHIEM).findFirst().orElseThrow().getNguoiDung();
        if (!owner.getIdNguoiDung().equals(deTai.getChuNhiem().getIdNguoiDung())) {
            invalid("Không thể chuyển Chủ nhiệm qua biểu mẫu thành viên; hãy thực hiện quy trình thay đổi Chủ nhiệm");
        }
        thanhVienRepository.deleteAllByDeTaiId(id);
        thanhVienRepository.saveAll(entities);
        deTai.setChuNhiem(owner);
        deTaiRepository.save(deTai);
        return getThanhVien(id, actor);
    }

    @Transactional(readOnly = true)
    public List<TimelineLine> getTienDo(Long id, SecurityUser actor) {
        findScoped(id, actor);
        return tienDoRepository.findByDeTai_IdDeTaiOrderBySttAsc(id).stream().map(t -> new TimelineLine(
                t.getStt(), t.getNoiDungCongViec(), t.getSanPham(), t.getTuNgay(), t.getDenNgay(), t.getNguoiThucHien(), t.getSoNgayThucHien())).toList();
    }

    @Transactional
    @Audited(action = "UPDATE_DE_TAI_TIMELINE", entity = "de_tai_tien_do")
    public List<TimelineLine> putTienDo(Long id, List<TimelineLine> lines, SecurityUser actor) {
        DeTai deTai = findEditable(id, actor);
        if (lines == null) invalid("Danh sách tiến độ không hợp lệ");
        Set<Integer> numbers = new java.util.HashSet<>();
        tienDoRepository.deleteAllByDeTaiId(id);
        for (TimelineLine line : lines) {
            if (line.stt() == null || line.stt() < 1 || !numbers.add(line.stt()) || line.noiDungCongViec() == null || line.noiDungCongViec().isBlank()) invalid("Tiến độ cần STT duy nhất và nội dung công việc");
            if (line.tuNgay() != null && line.denNgay() != null && line.denNgay().isBefore(line.tuNgay())) invalid("Ngày kết thúc tiến độ trước ngày bắt đầu");
            DeTaiTienDo entity = new DeTaiTienDo(); entity.setDeTai(deTai); entity.setStt(line.stt()); entity.setNoiDungCongViec(line.noiDungCongViec());
            entity.setSanPham(line.sanPham()); entity.setTuNgay(line.tuNgay()); entity.setDenNgay(line.denNgay()); entity.setNguoiThucHien(line.nguoiThucHien()); entity.setSoNgayThucHien(line.soNgayThucHien());
            tienDoRepository.save(entity);
        }
        return getTienDo(id, actor);
    }

    @Transactional(readOnly = true)
    public List<ProductLine> getSanPham(Long id, SecurityUser actor) {
        findScoped(id, actor);
        return sanPhamRepository.findByDeTai_IdDeTaiOrderByIdAsc(id).stream().map(p -> new ProductLine(p.getNhom(), p.getLoai(), p.getTenSanPham(), p.getSoLuong(), p.getYeuCauKhoaHoc())).toList();
    }

    @Transactional
    @Audited(action = "UPDATE_DE_TAI_PRODUCTS", entity = "de_tai_san_pham")
    public List<ProductLine> putSanPham(Long id, List<ProductLine> products, SecurityUser actor) {
        DeTai deTai = findEditable(id, actor);
        if (products == null) invalid("Danh sách sản phẩm không hợp lệ");
        sanPhamRepository.deleteAllByDeTaiId(id);
        for (ProductLine product : products) {
            if (product.nhom() == null || product.loai() == null || product.loai().isBlank() || product.tenSanPham() == null || product.tenSanPham().isBlank() || product.soLuong() == null || product.soLuong() < 1) invalid("Sản phẩm cần nhóm, loại, tên và số lượng hợp lệ");
            DeTaiSanPham entity = new DeTaiSanPham(); entity.setDeTai(deTai); entity.setNhom(product.nhom()); entity.setLoai(product.loai().trim());
            entity.setTenSanPham(product.tenSanPham().trim()); entity.setSoLuong(product.soLuong()); entity.setYeuCauKhoaHoc(product.yeuCauKhoaHoc()); sanPhamRepository.save(entity);
        }
        return getSanPham(id, actor);
    }

    @Transactional(readOnly = true)
    public List<PartnerLine> getDoiTac(Long id, SecurityUser actor) {
        findScoped(id, actor);
        return phoiHopRepository.findByDeTai_IdDeTaiOrderByIdAsc(id).stream().map(p -> new PartnerLine(p.getTenDonVi(), p.getDiaChi(), p.getDienThoai(), p.getNoiDungPhoiHop(), p.getNguoiDaiDien(), p.getCamKetSuDungSanPham())).toList();
    }

    @Transactional
    @Audited(action = "UPDATE_DE_TAI_PARTNERS", entity = "don_vi_phoi_hop")
    public List<PartnerLine> putDoiTac(Long id, List<PartnerLine> partners, SecurityUser actor) {
        DeTai deTai = findEditable(id, actor);
        if (partners == null) invalid("Danh sách đơn vị phối hợp không hợp lệ");
        phoiHopRepository.deleteAllByDeTaiId(id);
        for (PartnerLine partner : partners) {
            if (partner.tenDonVi() == null || partner.tenDonVi().isBlank()) invalid("Tên đơn vị phối hợp không được để trống");
            DonViPhoiHop entity = new DonViPhoiHop(); entity.setDeTai(deTai); entity.setTenDonVi(partner.tenDonVi().trim());
            entity.setDiaChi(partner.diaChi()); entity.setDienThoai(partner.dienThoai()); entity.setNoiDungPhoiHop(partner.noiDungPhoiHop());
            entity.setNguoiDaiDien(partner.nguoiDaiDien()); entity.setCamKetSuDungSanPham(Boolean.TRUE.equals(partner.camKetSuDungSanPham())); phoiHopRepository.save(entity);
        }
        return getDoiTac(id, actor);
    }

    private DeTai findScoped(Long id, SecurityUser actor) {
        DeTai deTai = deTaiRepository.findWithDetailsByIdDeTai(id).orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy đề tài", HttpStatus.NOT_FOUND));
        scopeService.assertCanViewDeTai(deTai, actor);
        return deTai;
    }

    private DeTai findEditable(Long id, SecurityUser actor) {
        DeTai deTai = findScoped(id, actor);
        scopeService.assertIsChuNhiem(deTai, actor);
        if (deTai.getDaDongHoSo() || !(deTai.getTrangThai() == TrangThaiDeTai.DRAFT || deTai.getTrangThai() == TrangThaiDeTai.LIST_APPROVED || deTai.getTrangThai() == TrangThaiDeTai.IN_PROGRESS)) {
            throw new BusinessException("LOCKED_409", "Đề tài hiện không cho phép cập nhật thuyết minh", HttpStatus.CONFLICT);
        }
        return deTai;
    }

    private static BigDecimal zero(BigDecimal number) { return number == null ? BigDecimal.ZERO : number; }
    private static void invalid(String message) { throw new BusinessException("VALIDATION_422", message, HttpStatus.UNPROCESSABLE_ENTITY); }
}
