package vn.edu.ute.nckh.danhgia.rules;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RulesTest {

    private static List<BigDecimal> bd(int... v) {
        return java.util.Arrays.stream(v).mapToObj(BigDecimal::valueOf).toList();
    }

    @Test
    void bm07ExampleFromBusinessRules() {
        ScoreAggregator.Result r = ScoreAggregator.aggregate(bd(70, 72, 40, 68, 71));
        assertThat(r.diemTbBanDau()).isEqualByComparingTo("64.20");
        assertThat(r.hopLe()).containsExactly(true, true, false, true, true);
        assertThat(r.soDauDiemKhongHopLe()).isEqualTo(1);
        assertThat(r.diemTbCuoiCung()).isEqualByComparingTo("70.25");
    }

    @Test
    void bm14GradeBoundaries() {
        assertThat(Bm14Rules.grade(new BigDecimal("49.99"))).isEqualTo(Bm14Rules.Grade.KHONG_DAT);
        assertThat(Bm14Rules.grade(new BigDecimal("50"))).isEqualTo(Bm14Rules.Grade.AVERAGE);
        assertThat(Bm14Rules.grade(new BigDecimal("69.99"))).isEqualTo(Bm14Rules.Grade.AVERAGE);
        assertThat(Bm14Rules.grade(new BigDecimal("70"))).isEqualTo(Bm14Rules.Grade.FAIR);
        assertThat(Bm14Rules.grade(new BigDecimal("84.99"))).isEqualTo(Bm14Rules.Grade.FAIR);
        assertThat(Bm14Rules.grade(new BigDecimal("85"))).isEqualTo(Bm14Rules.Grade.GOOD);
        assertThat(Bm14Rules.grade(new BigDecimal("94.99"))).isEqualTo(Bm14Rules.Grade.GOOD);
        assertThat(Bm14Rules.grade(new BigDecimal("95"))).isEqualTo(Bm14Rules.Grade.EXCELLENT);
    }

    @Test
    void bm05MoreThanTwoThirds() {
        assertThat(Bm05Rules.isPass(4, 6)).isFalse(); // đúng 2/3 -> không đạt
        assertThat(Bm05Rules.isPass(5, 6)).isTrue();
        assertThat(Bm05Rules.isPass(3, 4)).isTrue();
        assertThat(Bm05Rules.isPass(0, 0)).isFalse();
    }

    @Test
    void bm06ApproveAndBelowMin() {
        Map<String, BigDecimal> s = new HashMap<>();
        int[] good = {8, 8, 8, 4, 15, 15, 8, 4, 4, 5};
        for (int i = 0; i < 10; i++) s.put(String.valueOf(i + 1), BigDecimal.valueOf(good[i]));
        assertThat(Bm06Rules.evaluate(s).approved()).isTrue();

        s.put("3", BigDecimal.valueOf(6)); // dưới min 7
        Bm06Rules.Evaluation e = Bm06Rules.evaluate(s);
        assertThat(e.approved()).isFalse();
        assertThat(e.belowMin()).containsExactly("3");

        s.put("3", BigDecimal.valueOf(11));
        assertThatThrownBy(() -> Bm06Rules.evaluate(s)).isInstanceOf(IllegalArgumentException.class);
    }
}
