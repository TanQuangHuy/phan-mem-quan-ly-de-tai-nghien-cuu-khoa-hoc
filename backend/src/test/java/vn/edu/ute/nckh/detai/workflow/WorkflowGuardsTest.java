package vn.edu.ute.nckh.detai.workflow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.edu.ute.nckh.baocao.BaoCaoTienDoRepository;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.config.CauHinhService;
import vn.edu.ute.nckh.detai.BienBanBanGiaoRepository;
import vn.edu.ute.nckh.detai.DeTaiSanPhamRepository;
import vn.edu.ute.nckh.detai.DonViPhoiHopRepository;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.hoidong.HoiDongDeTaiRepository;
import vn.edu.ute.nckh.hopdong.HopDongRepository;
import vn.edu.ute.nckh.hopdong.entity.HopDong;
import vn.edu.ute.nckh.quyetdinh.QuyetDinhDeTaiRepository;
import vn.edu.ute.nckh.tailieu.TaiLieuDuAnRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class WorkflowGuardsTest {

    private TaiLieuDuAnRepository taiLieuRepo;
    private HopDongRepository hopDongRepo;
    private WorkflowGuards guards;

    @BeforeEach
    void setUp() {
        taiLieuRepo = mock(TaiLieuDuAnRepository.class);
        hopDongRepo = mock(HopDongRepository.class);
        guards = new WorkflowGuards(
                taiLieuRepo,
                mock(DeTaiSanPhamRepository.class),
                mock(DonViPhoiHopRepository.class),
                mock(HoiDongDeTaiRepository.class),
                mock(QuyetDinhDeTaiRepository.class),
                hopDongRepo,
                mock(BaoCaoTienDoRepository.class),
                mock(BienBanBanGiaoRepository.class),
                mock(CauHinhService.class)
        );
    }

    @Test
    void contractTimeoutRequiresAnExistingContract() {
        DeTai deTai = deTai(42L);
        when(hopDongRepo.findByDeTai_IdDeTai(42L)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> WorkflowGuards.throwIfAny(guards.check(deTai, "contract_timeout", java.util.Map.of())))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Chưa lập hợp đồng");
    }

    @Test
    void contractTimeoutRequiresDeadlineToHavePassed() {
        DeTai deTai = deTai(42L);
        HopDong contract = new HopDong();
        contract.setHanKy(LocalDate.now().minusDays(1));
        when(hopDongRepo.findByDeTai_IdDeTai(42L)).thenReturn(java.util.Optional.of(contract));

        guards.check(deTai, "contract_timeout", java.util.Map.of());
        verify(hopDongRepo).findByDeTai_IdDeTai(42L);
    }

    @Test
    void contractTimeoutRejectsContractWithoutDeadline() {
        DeTai deTai = deTai(42L);
        when(hopDongRepo.findByDeTai_IdDeTai(42L)).thenReturn(java.util.Optional.of(new HopDong()));

        assertThatThrownBy(() -> WorkflowGuards.throwIfAny(guards.check(deTai, "contract_timeout", java.util.Map.of())))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("chưa có hạn ký");
    }

    @Test
    void contractTimeoutRejectsDeadlineThatHasNotPassed() {
        DeTai deTai = deTai(42L);
        HopDong contract = new HopDong();
        contract.setHanKy(LocalDate.now());
        when(hopDongRepo.findByDeTai_IdDeTai(42L)).thenReturn(java.util.Optional.of(contract));

        assertThatThrownBy(() -> WorkflowGuards.throwIfAny(guards.check(deTai, "contract_timeout", java.util.Map.of())))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Chưa quá hạn ký");
    }

    private static DeTai deTai(Long id) {
        DeTai deTai = new DeTai();
        deTai.setIdDeTai(id);
        return deTai;
    }
}
