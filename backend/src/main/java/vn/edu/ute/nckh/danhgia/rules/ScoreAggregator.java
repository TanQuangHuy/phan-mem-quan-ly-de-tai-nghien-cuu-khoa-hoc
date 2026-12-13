package vn.edu.ute.nckh.danhgia.rules;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * R4 (BM.07) & R6 (BM.16): tổng hợp điểm, loại điểm lệch > ngưỡng so với TB ban đầu.
 * Class thuần, không phụ thuộc Spring.
 */
public final class ScoreAggregator {

    public static final BigDecimal DEFAULT_DEVIATION = new BigDecimal("20");

    private ScoreAggregator() {
    }

    public record Result(
            BigDecimal tongSoDiem,
            int tongSoDauDiem,
            BigDecimal diemTbBanDau,
            List<Boolean> hopLe,
            int soDauDiemHopLe,
            int soDauDiemKhongHopLe,
            BigDecimal tongDiemHopLe,
            BigDecimal diemTbCuoiCung
    ) {
    }

    public static Result aggregate(List<BigDecimal> scores) {
        return aggregate(scores, DEFAULT_DEVIATION);
    }

    public static Result aggregate(List<BigDecimal> scores, BigDecimal maxDeviation) {
        if (scores == null || scores.isEmpty()) {
            throw new IllegalArgumentException("Không có phiếu điểm để tổng hợp");
        }
        BigDecimal total = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        int n = scores.size();
        BigDecimal avgRaw = total.divide(BigDecimal.valueOf(n), 10, RoundingMode.HALF_UP);

        List<Boolean> valid = new ArrayList<>(n);
        BigDecimal validTotal = BigDecimal.ZERO;
        int validCount = 0;
        for (BigDecimal s : scores) {
            boolean ok = s.subtract(avgRaw).abs().compareTo(maxDeviation) <= 0;
            valid.add(ok);
            if (ok) {
                validTotal = validTotal.add(s);
                validCount++;
            }
        }
        BigDecimal finalAvg = validCount == 0
                ? BigDecimal.ZERO.setScale(2)
                : validTotal.divide(BigDecimal.valueOf(validCount), 2, RoundingMode.HALF_UP);

        return new Result(
                total.setScale(2, RoundingMode.HALF_UP),
                n,
                avgRaw.setScale(2, RoundingMode.HALF_UP),
                valid,
                validCount,
                n - validCount,
                validTotal.setScale(2, RoundingMode.HALF_UP),
                finalAvg
        );
    }
}
