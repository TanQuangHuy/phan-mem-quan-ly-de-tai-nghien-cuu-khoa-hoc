package vn.edu.ute.nckh.danhgia.rules;

import java.math.BigDecimal;

/** R2 (BM.05): Đạt ⇔ số phiếu Đạt > 2/3 số thành viên có mặt. */
public final class Bm05Rules {

    private Bm05Rules() {
    }

    public static boolean isPass(int soPhieuDat, int soThanhVienCoMat) {
        if (soThanhVienCoMat <= 0) {
            return false;
        }
        // so sánh nguyên tránh sai số: dat * 3 > coMat * 2
        return BigDecimal.valueOf(soPhieuDat).multiply(BigDecimal.valueOf(3))
                .compareTo(BigDecimal.valueOf(soThanhVienCoMat).multiply(BigDecimal.valueOf(2))) > 0;
    }
}
