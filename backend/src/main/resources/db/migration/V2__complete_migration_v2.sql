-- ============================================================
-- V2__complete_migration_v2.sql
-- Hoàn tất các phần còn lại của migration_v2.sql trên nền Database.txt (V1)
-- và đồng bộ ENUM loai_nguoi_dung với vai_tro (BGH, KH_TC).
-- ============================================================

SET FOREIGN_KEY_CHECKS = 1;

-- 1. Mở rộng ENUM loai_nguoi_dung để đồng bộ với vai_tro BGH, KH_TC
ALTER TABLE `nguoi_dung`
    MODIFY `loai_nguoi_dung` ENUM('ADMIN','QLKH','BCN_KHOA','HOI_DONG','GIANG_VIEN','CHU_NHIEM','THANH_VIEN','SINH_VIEN','BGH','KH_TC') COLLATE utf8mb4_unicode_ci NOT NULL;

-- 2. Tách thành viên hội đồng (cấp hội đồng) và đề tài (hoi_dong_de_tai)
INSERT IGNORE INTO `hoi_dong_de_tai` (`id_hoi_dong`, `id_de_tai`)
    SELECT DISTINCT `id_hoi_dong`, `id_de_tai`
    FROM `thanh_vien_hoi_dong`
    WHERE `id_de_tai` IS NOT NULL;

DELETE FROM `thanh_vien_hoi_dong`
WHERE `id` IN (
    SELECT `id` FROM (
        SELECT t1.`id`
        FROM `thanh_vien_hoi_dong` t1
        JOIN `thanh_vien_hoi_dong` t2
          ON t1.`id_hoi_dong` = t2.`id_hoi_dong`
         AND t1.`id_nguoi_dung` = t2.`id_nguoi_dung`
         AND t1.`id` > t2.`id`
    ) AS dup_ids
);

ALTER TABLE `danh_gia_hoi_dong` DROP FOREIGN KEY `fk_dg_thanh_vien_hd`;
ALTER TABLE `danh_gia_hoi_dong` DROP INDEX `fk_dg_thanh_vien_hd`;

ALTER TABLE `thanh_vien_hoi_dong` DROP FOREIGN KEY `fk_tvhd_de_tai`;
ALTER TABLE `thanh_vien_hoi_dong` ADD UNIQUE KEY `uq_tvhd_hoi_nguoi` (`id_hoi_dong`, `id_nguoi_dung`);
ALTER TABLE `thanh_vien_hoi_dong` DROP INDEX `uq_tvhd_hoi_nguoi_de`;
ALTER TABLE `thanh_vien_hoi_dong` DROP COLUMN `id_de_tai`;
ALTER TABLE `thanh_vien_hoi_dong`
    ADD COLUMN `don_vi_cong_tac` VARCHAR(255) COLLATE utf8mb4_unicode_ci NULL COMMENT 'snapshot tại thời điểm lập hội đồng',
    ADD COLUMN `co_mat` BOOLEAN NULL COMMENT 'điểm danh khi họp';

ALTER TABLE `danh_gia_hoi_dong`
    MODIFY `loai_bieu_mau` ENUM('BM04','BM06','BM14','BM15','BM18') COLLATE utf8mb4_unicode_ci NOT NULL,
    ADD COLUMN `hop_le` BOOLEAN NULL COMMENT 'điểm hợp lệ theo quy tắc lệch > 20 (BM.07/16)',
    ADD COLUMN `da_chot` BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN `ngay_chot` DATETIME NULL,
    ADD CONSTRAINT `fk_dg_tv` FOREIGN KEY (`id_hoi_dong`, `id_nguoi_danh_gia`) REFERENCES `thanh_vien_hoi_dong`(`id_hoi_dong`, `id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT,
    ADD CONSTRAINT `fk_dg_hddt` FOREIGN KEY (`id_hoi_dong`, `id_de_tai`) REFERENCES `hoi_dong_de_tai`(`id_hoi_dong`, `id_de_tai`) ON UPDATE CASCADE ON DELETE RESTRICT;

-- 3. Khóa ngoại bổ sung cho bao_cao_tien_do và yeu_cau_dieu_chinh
ALTER TABLE `bao_cao_tien_do`
    ADD CONSTRAINT `fk_bc_hoi_dong` FOREIGN KEY (`id_hoi_dong`) REFERENCES `hoi_dong`(`id_hoi_dong`) ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE `yeu_cau_dieu_chinh`
    ADD CONSTRAINT `fk_ycdc_hd` FOREIGN KEY (`id_hoi_dong_danh_gia`) REFERENCES `hoi_dong`(`id_hoi_dong`) ON UPDATE CASCADE ON DELETE SET NULL;

-- 4. Các bảng mới cho thuyết minh BM.24, bàn giao, quyết toán, thông báo
CREATE TABLE `de_tai_kinh_phi_chi_tiet` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `muc_chi` TINYINT UNSIGNED NOT NULL COMMENT '1..10 theo BM.24 mục 19',
    `ten_muc_chi` VARCHAR(255) NOT NULL,
    `so_ngay_cong` NUMERIC(8,2) NULL,
    `tong_kinh_phi` NUMERIC(15,2) NOT NULL DEFAULT 0,
    `tu_quy_khcn` NUMERIC(15,2) NOT NULL DEFAULT 0,
    `nguon_khac` NUMERIC(15,2) NOT NULL DEFAULT 0,
    `ghi_chu` VARCHAR(500) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uq_kpct` (`id_de_tai`, `muc_chi`),
    CONSTRAINT `fk_kpct_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `chk_kpct_muc` CHECK (`muc_chi` BETWEEN 1 AND 10),
    CONSTRAINT `chk_kpct_tong` CHECK (`tong_kinh_phi` = `tu_quy_khcn` + `nguon_khac`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `de_tai_tien_do` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `stt` INT NOT NULL,
    `noi_dung_cong_viec` TEXT NOT NULL,
    `san_pham` TEXT NULL,
    `tu_ngay` DATE NULL,
    `den_ngay` DATE NULL,
    `nguoi_thuc_hien` VARCHAR(255) NULL,
    `so_ngay_thuc_hien` INT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uq_td` (`id_de_tai`, `stt`),
    CONSTRAINT `fk_td_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `de_tai_san_pham` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `nhom` ENUM('KHOA_HOC','DAO_TAO','UNG_DUNG','KHAC') NOT NULL,
    `loai` VARCHAR(50) NOT NULL,
    `ten_san_pham` VARCHAR(500) NOT NULL,
    `so_luong` INT NOT NULL DEFAULT 1,
    `yeu_cau_khoa_hoc` TEXT NULL,
    `da_hoan_thanh` BOOLEAN NOT NULL DEFAULT FALSE,
    `ket_qua_dat_duoc` TEXT NULL,
    `id_tai_lieu_minh_chung` BIGINT UNSIGNED NULL,
    PRIMARY KEY (`id`),
    INDEX `idx_sp_dt` (`id_de_tai`),
    CONSTRAINT `fk_sp_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_sp_tl` FOREIGN KEY (`id_tai_lieu_minh_chung`) REFERENCES `tai_lieu_du_an`(`id_tai_lieu`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `don_vi_phoi_hop` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `ten_don_vi` VARCHAR(255) NOT NULL,
    `dia_chi` VARCHAR(255) NULL,
    `dien_thoai` VARCHAR(30) NULL,
    `noi_dung_phoi_hop` TEXT NULL,
    `nguoi_dai_dien` VARCHAR(100) NULL,
    `cam_ket_su_dung_san_pham` BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'BM.02',
    `id_tai_lieu_bm02` BIGINT UNSIGNED NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_dvph_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_dvph_tl` FOREIGN KEY (`id_tai_lieu_bm02`) REFERENCES `tai_lieu_du_an`(`id_tai_lieu`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `bien_ban_ban_giao` (
    `id_ban_giao` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `ngay_ban_giao` DATE NOT NULL,
    `don_vi_nhan` VARCHAR(255) NOT NULL,
    `nguoi_nhan_ho_ten_chuc_vu` VARCHAR(255) NULL,
    `mo_ta_san_pham` TEXT NULL,
    `gia_tri_kinh_phi` NUMERIC(15,2) NULL,
    `canh_bao_bao_quan` TEXT NULL,
    `id_tai_lieu` BIGINT UNSIGNED NULL,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_ban_giao`),
    UNIQUE KEY `uq_bg_dt` (`id_de_tai`),
    CONSTRAINT `fk_bg_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_bg_tl` FOREIGN KEY (`id_tai_lieu`) REFERENCES `tai_lieu_du_an`(`id_tai_lieu`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `quyet_toan` (
    `id_quyet_toan` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `so_tien_quyet_toan` NUMERIC(15,2) NOT NULL,
    `ngay_quyet_toan` DATE NOT NULL,
    `nguoi_xac_nhan` BIGINT UNSIGNED NOT NULL COMMENT 'P.KH-TC',
    `ghi_chu` TEXT NULL,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_quyet_toan`),
    UNIQUE KEY `uq_qt_dt` (`id_de_tai`),
    CONSTRAINT `fk_qt_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_qt_nd` FOREIGN KEY (`nguoi_xac_nhan`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `thong_bao` (
    `id_thong_bao` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_nguoi_nhan` BIGINT UNSIGNED NOT NULL,
    `id_de_tai` BIGINT UNSIGNED NULL,
    `loai` VARCHAR(50) NOT NULL,
    `tieu_de` VARCHAR(255) NOT NULL,
    `noi_dung` TEXT NULL,
    `da_doc` BOOLEAN NOT NULL DEFAULT FALSE,
    `da_gui_email` BOOLEAN NOT NULL DEFAULT FALSE,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_thong_bao`),
    INDEX `idx_tb_nguoi` (`id_nguoi_nhan`, `da_doc`),
    CONSTRAINT `fk_tb_nd` FOREIGN KEY (`id_nguoi_nhan`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_tb_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
