CREATE TABLE `khoa` (
    `ma_khoa` VARCHAR(20) NOT NULL,
    `ten_khoa` VARCHAR(255) NOT NULL,
    `loai_khoa` ENUM('KHOA','PHONG','TRUNG_TAM') NOT NULL,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`ma_khoa`)
) ENGINE=InnoDB;

CREATE TABLE `vai_tro` (
    `ma_vai_tro` VARCHAR(50) NOT NULL,
    `ten_vai_tro` VARCHAR(100) NOT NULL,
    `mo_ta` TEXT,
    PRIMARY KEY (`ma_vai_tro`)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 2. Người dùng và quan hệ vai trò
-- ------------------------------------------------------------
CREATE TABLE `nguoi_dung` (
    `id_nguoi_dung` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `ten_dang_nhap` VARCHAR(50) NOT NULL UNIQUE,
    `mat_khau_hash` VARCHAR(255) NOT NULL,
    `ho_ten` VARCHAR(100) NOT NULL,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `so_dien_thoai` VARCHAR(20),
    `hoc_vi` VARCHAR(50) NULL, `chuc_danh_khoa_hoc` VARCHAR(50) NULL, `nam_sinh` SMALLINT NULL, `don_vi_cong_tac` VARCHAR(255) NULL, `chuyen_mon` VARCHAR(255) NULL, `dia_chi_lien_he` VARCHAR(255) NULL, `la_nguoi_ngoai_truong` BOOLEAN NOT NULL DEFAULT FALSE,
    `loai_nguoi_dung` ENUM('ADMIN','QLKH','BCN_KHOA','HOI_DONG','GIANG_VIEN','CHU_NHIEM','THANH_VIEN','SINH_VIEN') NOT NULL,
    `ma_khoa` VARCHAR(20),
    `chuc_vu_hoc` VARCHAR(50),
    `trang_thai` ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_nguoi_dung`),
    CONSTRAINT `fk_nguoi_dung_khoa` FOREIGN KEY (`ma_khoa`) REFERENCES `khoa`(`ma_khoa`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE `nguoi_dung_vai_tro` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_nguoi_dung` BIGINT UNSIGNED NOT NULL,
    `ma_vai_tro` VARCHAR(50) NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_ndvt_nguoi_dung` FOREIGN KEY (`id_nguoi_dung`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_ndvt_vai_tro`   FOREIGN KEY (`ma_vai_tro`)   REFERENCES `vai_tro`(`ma_vai_tro`)   ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY `uq_ndvt` (`id_nguoi_dung`, `ma_vai_tro`)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 3. Đợt đăng ký
-- ------------------------------------------------------------
CREATE TABLE `dot_dang_ky` (
    `id_dot` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `ten_dot` VARCHAR(255) NOT NULL,
    `nam_hoc` VARCHAR(20) NOT NULL,
    `cap_de_tai` ENUM('CAP_TRUONG','CAP_SINH_VIEN') NOT NULL,
    `ngay_bat_dau` DATE NOT NULL,
    `ngay_ket_thuc` DATE NOT NULL,
    `trang_thai_mo` BOOLEAN DEFAULT TRUE, `mo_ta` TEXT NULL, `quy_kinh_phi` NUMERIC(15,2) NULL, `so_ngay_han_ky_hop_dong` INT NULL,
    `tao_boi` BIGINT UNSIGNED NOT NULL,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_dot`),
    CONSTRAINT `fk_dot_tao_boi` FOREIGN KEY (`tao_boi`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 4. Đề tài
-- ------------------------------------------------------------
CREATE TABLE `de_tai` (
    `id_de_tai` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `ma_de_tai` VARCHAR(50) NOT NULL UNIQUE,
    `tieu_de` VARCHAR(500) NOT NULL,
    `linh_vuc` VARCHAR(100) NOT NULL,
    `loai_nghien_cuu` ENUM('CO_BAN','UNG_DUNG','TRIEN_KHAI') NOT NULL,
    `thoi_gian_thuc_hien` INT NOT NULL COMMENT 'tháng',
    `tong_khoan` NUMERIC(15,2) DEFAULT 0,
    `khoan_duoc_cap` NUMERIC(15,2) DEFAULT 0,
    `id_dot` BIGINT UNSIGNED NOT NULL,
    `ma_khoa` VARCHAR(20) NOT NULL,
    `id_chu_nhiem` BIGINT UNSIGNED NOT NULL,
    `trang_thai` ENUM('DRAFT','PROPOSED','SCREENED','LIST_APPROVED','PRELIMINARY_SUBMITTED','SELECTION_APPROVED','CONTRACT_SIGNED','IN_PROGRESS','MODIFICATION_REQUESTED','ACCEPTANCE_REQUESTED','EVALUATED','REVISION_REQUIRED','LIQUIDATED','COMPLETED','REJECTED','CANCELLATION_REQUESTED','LIQUIDATED_EARLY') NOT NULL DEFAULT 'DRAFT',
    `tinh_cap_thiet` TEXT NULL, `muc_tieu` TEXT NULL, `noi_dung_chinh` TEXT NULL, `hieu_qua_du_kien` TEXT NULL, `ket_qua_du_kien` TEXT NULL, `thuyet_minh` JSON NULL,
    `thoi_gian_bat_dau` DATE NULL, `thoi_gian_ket_thuc` DATE NULL, `so_thang_gia_han` INT NOT NULL DEFAULT 0, `ngay_nop` DATETIME NULL,
    `ly_do_tra_lai` TEXT NULL, `ly_do_loai` TEXT NULL, `diem_tb_tuyen_chon` NUMERIC(5,2) NULL, `diem_tb_nghiem_thu` NUMERIC(5,2) NULL,
    `xep_loai_nghiem_thu` ENUM('EXCELLENT','GOOD','FAIR','AVERAGE','KHONG_DAT') NULL, `ngay_nghiem_thu` DATE NULL,
    `so_xac_nhan_hoan_thanh` VARCHAR(50) NULL, `da_quyet_toan` BOOLEAN NOT NULL DEFAULT FALSE, `ngay_quyet_toan` DATE NULL, `da_dong_ho_so` BOOLEAN NOT NULL DEFAULT FALSE, `ngay_dong_ho_so` DATE NULL,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `ngay_cap_nhat` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_de_tai`),
    CONSTRAINT `fk_de_tai_dot` FOREIGN KEY (`id_dot`) REFERENCES `dot_dang_ky`(`id_dot`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_de_tai_khoa` FOREIGN KEY (`ma_khoa`) REFERENCES `khoa`(`ma_khoa`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_de_tai_chu_nhiem` FOREIGN KEY (`id_chu_nhiem`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT, INDEX `idx_dt_dot` (`id_dot`), INDEX `idx_dt_khoa_tt` (`ma_khoa`,`trang_thai`), INDEX `idx_dt_chu_nhiem` (`id_chu_nhiem`)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 5. Thành viên đề tài (junction table)
-- ------------------------------------------------------------
CREATE TABLE `thanh_vien_de_tai` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `id_nguoi_dung` BIGINT UNSIGNED NOT NULL,
    `vai_tro_thanh_vien` ENUM('CHU_NHIEM','THANH_VIEN_CHINH','THANH_VIEN','THU_KY_KHOA_HOC','GVHD') NOT NULL,
    `nhiem_vu` TEXT,
    `so_ngay_lam_viec` INT DEFAULT 0, `don_vi_cong_tac_tai_thoi_diem` VARCHAR(255) NULL, `he_so` NUMERIC(6,3) NULL, `thanh_tien` NUMERIC(15,2) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_tvdt_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_tvdt_nguoi_dung` FOREIGN KEY (`id_nguoi_dung`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY `uq_tvdt_de_nguoi` (`id_de_tai`,`id_nguoi_dung`)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 6. Hội đồng
-- ------------------------------------------------------------
CREATE TABLE `hoi_dong` (
    `id_hoi_dong` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `ma_hoi_dong` VARCHAR(50) NOT NULL UNIQUE,
    `loai_hoi_dong` ENUM('DANH_MUC','TUYEN_CHON','NGHIEM_THU','THANH_LY','TIEN_DO') NOT NULL,
    `so_quyet_dinh` VARCHAR(100),
    `ngay_quyet_dinh` DATE,
    `ngay_thanh_lap` DATE,
    `id_quyet_dinh` BIGINT UNSIGNED NULL, `ten_hoi_dong` VARCHAR(255) NULL,
    `trang_thai` ENUM('DE_XUAT','DA_CO_QUYET_DINH','DA_HOP','DA_GIAI_THE') NOT NULL DEFAULT 'DE_XUAT',
    `ngay_hop` DATE NULL, `gio_hop` TIME NULL, `dia_diem_hop` VARCHAR(255) NULL, `nhom_nganh` VARCHAR(100) NULL, `ghi_chu` TEXT NULL,
    `ma_khoa` VARCHAR(20) NOT NULL,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_hoi_dong`),
    CONSTRAINT `fk_hoi_dong_khoa` FOREIGN KEY (`ma_khoa`) REFERENCES `khoa`(`ma_khoa`) ON UPDATE CASCADE ON DELETE RESTRICT, INDEX `idx_hd_loai` (`loai_hoi_dong`)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 7. Thành viên hội đồng (junction)
-- ------------------------------------------------------------
CREATE TABLE `thanh_vien_hoi_dong` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_hoi_dong` BIGINT UNSIGNED NOT NULL,
    `id_nguoi_dung` BIGINT UNSIGNED NOT NULL,
    `don_vi_cong_tac` VARCHAR(255) NULL, `co_mat` BOOLEAN NULL,
    `vi_tri_trong_hoi` ENUM('CHU_TICH','PHAN_BIEN_1','PHAN_BIEN_2','UY_VIEN','THU_KY') NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_tvhd_hoi_dong` FOREIGN KEY (`id_hoi_dong`) REFERENCES `hoi_dong`(`id_hoi_dong`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_tvhd_nguoi_dung` FOREIGN KEY (`id_nguoi_dung`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY `uq_tvhd_hoi_nguoi` (`id_hoi_dong`,`id_nguoi_dung`)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 8. Đánh giá hội đồng (kết quả chấm điểm)
-- ------------------------------------------------------------
CREATE TABLE `danh_gia_hoi_dong` (
    `id_danh_gia` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_hoi_dong` BIGINT UNSIGNED NOT NULL,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `id_nguoi_danh_gia` BIGINT UNSIGNED NOT NULL,
    `loai_bieu_mau` ENUM('BM04','BM06','BM14','BM15','BM18') NOT NULL,
    `diem_tong` NUMERIC(5,2),
    `trang_thai_ket_qua` ENUM('DAT','KHONG_DAT','EXCELLENT','GOOD','FAIR','AVERAGE') NULL,
    `chi_tiet_diem` JSON, `hop_le` BOOLEAN NULL, `da_chot` BOOLEAN NOT NULL DEFAULT FALSE, `ngay_chot` DATETIME NULL,
    `ghi_chu` TEXT,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_danh_gia`),
    CONSTRAINT `fk_dg_hoi_dong` FOREIGN KEY (`id_hoi_dong`) REFERENCES `hoi_dong`(`id_hoi_dong`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_dg_de_tai`   FOREIGN KEY (`id_de_tai`)   REFERENCES `de_tai`(`id_de_tai`)   ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_dg_nguoi`    FOREIGN KEY (`id_nguoi_danh_gia`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `chk_dg_diem` CHECK (`diem_tong` IS NULL OR (`diem_tong` >= 0 AND `diem_tong` <= 100)),
    UNIQUE KEY `uq_dg_phieu` (`id_hoi_dong`,`id_de_tai`,`id_nguoi_danh_gia`,`loai_bieu_mau`)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 9. Báo cáo tiến độ
-- ------------------------------------------------------------
CREATE TABLE `bao_cao_tien_do` (
    `id_bao_cao` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `ngay_bao_cao` DATE NOT NULL,
    `loai_bieu_mau` ENUM('BM09','BM10') NOT NULL DEFAULT 'BM09',
    `nguoi_lap` BIGINT UNSIGNED NOT NULL,
    `noi_dung_thuc_hien` TEXT NOT NULL, `chi_tiet` JSON NULL, `id_hoi_dong` BIGINT UNSIGNED NULL, `ngay_hop` DATE NULL, `dia_diem_hop` VARCHAR(255) NULL, `ket_luan` TEXT NULL,
    `san_pham_da_xuat` TEXT,
    `chi_phi_da_dung` NUMERIC(15,2) DEFAULT 0,
    `tu_gia_nhan_danh_gia` TEXT,
    `ghi_chu_hoi_dong` TEXT,
    `trang_thai` ENUM('SUBMITTED','APPROVED','REJECTED') DEFAULT 'SUBMITTED',
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_bao_cao`),
    CONSTRAINT `fk_bc_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_bc_nguoi_lap` FOREIGN KEY (`nguoi_lap`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 10. Yêu cầu điều chỉnh / gia hạn / dừng đề tài (BM.08)
-- ------------------------------------------------------------
CREATE TABLE `yeu_cau_dieu_chinh` (
    `id_yeu_cau` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `id_nguoi_gui` BIGINT UNSIGNED NOT NULL,
    `loai_yeu_cau` ENUM('DIEU_CHINH','GIA_HAN','DUNG_DE_TAI') NOT NULL,
    `noi_dung_de_xuat` TEXT NOT NULL,
    `ly_do` TEXT NOT NULL,
    `so_thang_gia_han` INT UNSIGNED, `chi_tiet_thay_doi` JSON NULL, `id_hoi_dong_danh_gia` BIGINT UNSIGNED NULL,
    `trang_thai` ENUM('SUBMITTED','APPROVED','REJECTED') NOT NULL DEFAULT 'SUBMITTED',
    `id_nguoi_duyet` BIGINT UNSIGNED,
    `ngay_duyet` DATETIME,
    `phan_hoi` TEXT,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_yeu_cau`),
    CONSTRAINT `fk_ycdt_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_ycdt_nguoi_gui` FOREIGN KEY (`id_nguoi_gui`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_ycdt_nguoi_duyet` FOREIGN KEY (`id_nguoi_duyet`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 11. Quyết định hành chính liên quan đề tài (BM.21, BM.13, BM.17...)
-- Một quyết định có thể áp dụng cho nhiều đề tài / thành lập hội đồng.
-- ------------------------------------------------------------
CREATE TABLE `quyet_dinh` (
    `id_quyet_dinh` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `so_quyet_dinh` VARCHAR(100) NOT NULL,
    `loai_quyet_dinh` ENUM('GIAO_NHIEM_VU','THANH_LAP_HOI_DONG','DIEU_CHINH','KHAC') NOT NULL,
    `ngay_ky` DATE,
    `ten_tap_tin` VARCHAR(255),
    `duong_dan_tap_tin` VARCHAR(500),
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_quyet_dinh`),
    UNIQUE KEY `uq_qd_so_loai` (`so_quyet_dinh`,`loai_quyet_dinh`)
) ENGINE=InnoDB;

CREATE TABLE `quyet_dinh_de_tai` (
    `id_quyet_dinh` BIGINT UNSIGNED NOT NULL,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `kinh_phi_duoc_giao` NUMERIC(15,2),
    PRIMARY KEY (`id_quyet_dinh`,`id_de_tai`),
    CONSTRAINT `fk_qddt_qd` FOREIGN KEY (`id_quyet_dinh`) REFERENCES `quyet_dinh`(`id_quyet_dinh`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_qddt_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Gắn quyết định thành lập vào hội đồng khi có quyết định tương ứng.
ALTER TABLE `hoi_dong`
    ADD CONSTRAINT `fk_hoi_dong_quyet_dinh` FOREIGN KEY (`id_quyet_dinh`) REFERENCES `quyet_dinh`(`id_quyet_dinh`) ON UPDATE CASCADE ON DELETE RESTRICT;

-- ------------------------------------------------------------
-- 12. Hợp đồng
-- ------------------------------------------------------------
CREATE TABLE `hop_dong` (
    `id_hop_dong` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `so_hop_dong` VARCHAR(100) NOT NULL UNIQUE,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `ngay_ky` DATE,
    `tien_tam_ung` NUMERIC(15,2),
    `so_tien_con_lai` NUMERIC(15,2),
    `da_thanh_ly` BOOLEAN DEFAULT FALSE,
    `ngay_thanh_ly` DATE,
    `ghi_chu_thanh_ly` TEXT, `han_ky` DATE NULL, `yeu_cau_tam_ung` BOOLEAN NOT NULL DEFAULT FALSE, `ngay_bat_dau` DATE NULL, `ngay_ket_thuc` DATE NULL,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_hop_dong`),
    CONSTRAINT `fk_hd_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE RESTRICT, UNIQUE KEY `uq_hd_de_tai` (`id_de_tai`)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 13. Tài liệu dự án (các biểu mẫu số hoá)
-- ------------------------------------------------------------
CREATE TABLE `tai_lieu_du_an` (
    `id_tai_lieu` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `ma_bieu_mau` VARCHAR(20) NOT NULL,
    `ten_tap_tin` VARCHAR(255) NULL,
    `duong_dan_tap_tin` VARCHAR(500) NULL,
    `noi_dung` JSON NULL,
    `kich_thuoc` BIGINT UNSIGNED,
    `loai_tap_tin` VARCHAR(50),
    `tai_len_boi` BIGINT UNSIGNED NOT NULL,
    `phien_ban` INT DEFAULT 1,
    `trang_thai` ENUM('DRAFT','SUBMITTED','APPROVED','REJECTED','SUPERSEDED') NOT NULL DEFAULT 'SUBMITTED',
    `id_phien_ban_truoc` BIGINT UNSIGNED,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_tai_lieu`),
    CONSTRAINT `fk_tl_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_tl_nguoi_dung` FOREIGN KEY (`tai_len_boi`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY `uq_tl_de_ma` (`id_de_tai`,`ma_bieu_mau`,`phien_ban`),
    CONSTRAINT `fk_tl_phien_ban_truoc` FOREIGN KEY (`id_phien_ban_truoc`) REFERENCES `tai_lieu_du_an`(`id_tai_lieu`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 14. Nhật ký hệ thống
-- ------------------------------------------------------------
CREATE TABLE `nhat_ky_he_thong` (
    `id_nhat_ky` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_nguoi_dung` BIGINT UNSIGNED NOT NULL,
    `hanh_dong` VARCHAR(100) NOT NULL,
    `ten_thuc_the` VARCHAR(100) NOT NULL,
    `id_thuc_the` VARCHAR(50),
    `dia_chi_ip` VARCHAR(45),
    `chi_tiet` JSON,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_nhat_ky`),
    CONSTRAINT `fk_nk_nguoi_dung` FOREIGN KEY (`id_nguoi_dung`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 15. Indexes for performance (example)
-- ------------------------------------------------------------
CREATE INDEX idx_de_tai_trang_thai ON `de_tai`(`trang_thai`);
CREATE INDEX idx_bao_cao_trang_thai ON `bao_cao_tien_do`(`trang_thai`);
CREATE INDEX idx_hop_dong_da_thanh_ly ON `hop_dong`(`da_thanh_ly`);

-- B? sung t? docs/migration_v2.sql

-- ============================================================
-- migration_v2.sql  –  Nâng cấp schema DATN theo QT.01-KHCN
-- Chạy SAU schema gốc, trên MySQL 8.0+. Chạy từng khối, kiểm tra lỗi.
-- Nếu DB ĐÃ CÓ DỮ LIỆU: xem mục 3 (copy thanh_vien_hoi_dong -> hoi_dong_de_tai).
-- ============================================================
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 0. Danh mục biểu mẫu (cần trước khi thêm FK ở tai_lieu_du_an)
-- ------------------------------------------------------------
CREATE TABLE `bieu_mau_danh_muc` (
    `ma_bieu_mau` VARCHAR(20) NOT NULL,
    `ma_day_du` VARCHAR(40) NOT NULL COMMENT 'vd BM.01-QT.01-KHCN',
    `ten_bieu_mau` VARCHAR(255) NOT NULL,
    `buoc_quy_trinh` VARCHAR(20),
    `noi_luu` VARCHAR(255),
    `thoi_gian_luu_nam` INT NULL COMMENT 'NULL = vĩnh viễn / chưa quy định',
    PRIMARY KEY (`ma_bieu_mau`)
) ENGINE=InnoDB;

INSERT INTO `bieu_mau_danh_muc` (`ma_bieu_mau`,`ma_day_du`,`ten_bieu_mau`,`buoc_quy_trinh`,`noi_luu`) VALUES
('BM01','BM.01-QT.01-KHCN','Đề xuất đề tài','1,2','P.QLKH&HTQT'),
('BM02','BM.02-QT.01-KHCN','Giấy xác nhận tiếp nhận và sử dụng sản phẩm đề tài','2','P.QLKH&HTQT'),
('BM03','BM.03-QT.01-KHCN','Danh mục đề tài','2','P.QLKH&HTQT, BCN Khoa'),
('BM04','BM.04-QT.01-KHCN','Phiếu đánh giá đề xuất','4','P.QLKH&HTQT'),
('BM05','BM.05-QT.01-KHCN','Biên bản họp hội đồng xác định danh mục','4','P.QLKH&HTQT'),
('BM06','BM.06-QT.01-KHCN','Phiếu đánh giá thuyết minh','5','P.QLKH&HTQT'),
('BM07','BM.07-QT.01-KHCN','Biên bản họp HĐ tuyển chọn chủ nhiệm đề tài','5','P.QLKH&HTQT'),
('BM08','BM.08-QT.01-KHCN','Đề nghị thay đổi, bổ sung thuyết minh đề tài','8,9','P.QLKH&HTQT'),
('BM09','BM.09-QT.01-KHCN','Báo cáo tình hình thực hiện đề tài','9','P.QLKH&HTQT'),
('BM10','BM.10-QT.01-KHCN','Biên bản kiểm tra tình hình thực hiện đề tài','9','P.QLKH&HTQT'),
('BM11','BM.11-QT.01-KHCN','Đề nghị nghiệm thu đề tài','11','P.QLKH&HTQT'),
('BM12','BM.12-QT.01-KHCN','Biên bản bàn giao sản phẩm','12','P.QLKH&HTQT, VP Khoa'),
('BM13','BM.13-QT.01-KHCN','Quyết định thành lập hội đồng đánh giá nghiệm thu đề tài','11','P.QLKH&HTQT, BGH'),
('BM14','BM.14-QT.01-KHCN','Phiếu đánh giá nghiệm thu','11','P.QLKH&HTQT'),
('BM15','BM.15-QT.01-KHCN','Phiếu nhận xét phản biện','11','P.QLKH&HTQT'),
('BM16','BM.16-QT.01-KHCN','Biên bản họp hội đồng đánh giá nghiệm thu đề tài','11','P.QLKH&HTQT, CNĐT'),
('BM17','BM.17-QT.01-KHCN','Quyết định thành lập hội đồng thanh lý đề tài','12','P.QLKH&HTQT, BGH'),
('BM18','BM.18-QT.01-KHCN','Phiếu nhận xét thanh lý đề tài','12','P.QLKH&HTQT'),
('BM19','BM.19-QT.01-KHCN','Biên bản họp hội đồng thanh lý','12','P.QLKH&HTQT'),
('BM20','BM.20-QT.01-KHCN','Giấy xác nhận hoàn thành đề tài','12','P.QLKH&HTQT, P.KH-TC, CNĐT'),
('BM21','BM.21-QT.01-KHCN','Quyết định giao nhiệm vụ thực hiện đề tài','6','P.QLKH&HTQT, BGH'),
('BM22','BM.22-QT.01-KHCN','Hợp đồng thực hiện đề tài','7','P.QLKH&HTQT, P.KH-TC, CNĐT'),
('BM23','BM.23-QT.01-KHCN','Báo cáo giải trình hoàn thiện hồ sơ nghiệm thu đề tài','12','P.QLKH&HTQT'),
('BM24','BM.24-QT.01-KHCN','Thuyết minh đề tài','5,8','P.QLKH&HTQT, CNĐT'),
('BM25','BM.25-QT.01-KHCN','Báo cáo tổng kết đề tài','11','P.QLKH&HTQT, TTHL&TL'),
('KHAC','KHAC','Tài liệu khác (minh chứng sản phẩm, quyết toán…)',NULL,'P.QLKH&HTQT');

ALTER TABLE `tai_lieu_du_an`
    ADD CONSTRAINT `fk_tl_bieu_mau` FOREIGN KEY (`ma_bieu_mau`) REFERENCES `bieu_mau_danh_muc`(`ma_bieu_mau`) ON UPDATE CASCADE ON DELETE RESTRICT,
    MODIFY `duong_dan_tap_tin` VARCHAR(500) NULL COMMENT 'NULL nếu chỉ có dữ liệu form (noi_dung)',
    MODIFY `ten_tap_tin` VARCHAR(255) NULL;

-- ------------------------------------------------------------
-- 1. Vai trò bổ sung + cấu hình hệ thống
-- ------------------------------------------------------------
INSERT INTO `vai_tro` (`ma_vai_tro`,`ten_vai_tro`,`mo_ta`) VALUES
('BGH','Ban giám hiệu / Hiệu trưởng','Ký quyết định giao nhiệm vụ, thành lập hội đồng, phê duyệt'),
('KH_TC','Phòng Kế hoạch – Tài chính','Tạm ứng, quyết toán kinh phí đề tài')
ON DUPLICATE KEY UPDATE `ten_vai_tro`=VALUES(`ten_vai_tro`);

CREATE TABLE `cau_hinh_he_thong` (
    `khoa_cau_hinh` VARCHAR(100) NOT NULL,
    `gia_tri` VARCHAR(500) NOT NULL,
    `mo_ta` VARCHAR(255),
    PRIMARY KEY (`khoa_cau_hinh`)
) ENGINE=InnoDB;

INSERT INTO `cau_hinh_he_thong` VALUES
('ty_le_tam_ung_phan_tram','50','BM.22 Điều 3: tạm ứng 50% tổng kinh phí'),
('thoi_gian_thuc_hien_mac_dinh_thang','12','BM.22 Điều 2 / BM.24 mục 5'),
('so_ngay_han_ky_hop_dong','30','Quá hạn ký -> hủy đề tài (CẦN XÁC NHẬN)'),
('so_thang_toi_da_de_nghi_gia_han','6','Gửi đề nghị gia hạn trong vòng 6 tháng kể từ khi thực hiện'),
('diem_dat_tuyen_chon','55','BM.06/07'),
('do_lech_diem_khong_hop_le','20','BM.07/16: lệch > 20 so với điểm TB ban đầu'),
('ty_le_dat_danh_muc','0.6667','BM.05: > 2/3 thành viên có mặt'),
('hieu_truong','PGS.TS. Phan Cao Thọ','Hiển thị trên QĐ/thuyết minh – chỉnh khi thay đổi'),
('co_quan_chu_tri','Trường Đại học Sư phạm Kỹ thuật – Đại học Đà Nẵng','BM.24 mục 6'),
('dia_chi_co_quan','48 Cao Thắng, Quận Hải Châu, TP. Đà Nẵng',NULL),
('dien_thoai_co_quan','0236.3822571',NULL),
('email_co_quan','dhspktdn@ute.udn.vn',NULL);

-- ------------------------------------------------------------
-- 2. Mở rộng bảng hiện có
-- ------------------------------------------------------------
-- Lưu ý: "đúng 1 CHU_NHIEM / đề tài" và đồng bộ với de_tai.id_chu_nhiem được đảm bảo ở service
-- (cột sinh STORED không dùng được vì FK fk_tvdt_de_tai có ON UPDATE/DELETE CASCADE).

ADD CONSTRAINT `chk_ycdc_gia_han` CHECK (`loai_yeu_cau`<>'GIA_HAN' OR `so_thang_gia_han` IS NOT NULL);

-- ------------------------------------------------------------
-- 3. Hội đồng: tách thành viên (cấp hội đồng) và đề tài (cấp hội đồng × đề tài)
-- ------------------------------------------------------------
CREATE TABLE `hoi_dong_de_tai` (
    `id_hoi_dong` BIGINT UNSIGNED NOT NULL,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `so_thanh_vien_co_mat` INT NULL,
    `so_thanh_vien_vang_mat` INT NULL,
    `khach_moi` TEXT NULL,
    `so_phieu_dat` INT NULL COMMENT 'BM.05',
    `so_phieu_khong_dat` INT NULL COMMENT 'BM.05',
    `tong_so_diem` NUMERIC(8,2) NULL COMMENT 'BM.07/16 mục 9',
    `tong_so_dau_diem` INT NULL,
    `diem_tb_ban_dau` NUMERIC(5,2) NULL,
    `so_dau_diem_hop_le` INT NULL,
    `so_dau_diem_khong_hop_le` INT NULL,
    `tong_diem_hop_le` NUMERIC(8,2) NULL,
    `diem_tb_cuoi_cung` NUMERIC(5,2) NULL,
    `ket_qua` ENUM('DAT','KHONG_DAT','EXCELLENT','GOOD','FAIR','AVERAGE') NULL,
    `noi_dung_sua_doi` JSON NULL COMMENT 'BM.05 8.2 / BM.16 mục 15',
    `ket_luan_kien_nghi` TEXT NULL,
    `da_chot` BOOLEAN NOT NULL DEFAULT FALSE,
    `ngay_chot` DATETIME NULL,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_hoi_dong`,`id_de_tai`),
    CONSTRAINT `fk_hddt_hd` FOREIGN KEY (`id_hoi_dong`) REFERENCES `hoi_dong`(`id_hoi_dong`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_hddt_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Chuyển dữ liệu cũ (bỏ qua nếu DB trống):
INSERT IGNORE INTO `hoi_dong_de_tai` (`id_hoi_dong`,`id_de_tai`)
    SELECT DISTINCT `id_hoi_dong`,`id_de_tai` FROM `thanh_vien_hoi_dong` WHERE `id_de_tai` IS NOT NULL;
DELETE t1 FROM `thanh_vien_hoi_dong` t1
    JOIN `thanh_vien_hoi_dong` t2
      ON t1.`id_hoi_dong`=t2.`id_hoi_dong` AND t1.`id_nguoi_dung`=t2.`id_nguoi_dung` AND t1.`id`>t2.`id`;
-- (chỉ chạy nếu danh_gia đã có dữ liệu trỏ vào bản ghi bị xoá thì phải kiểm tra thủ công trước)

    ADD CONSTRAINT `fk_dg_tv` FOREIGN KEY (`id_hoi_dong`,`id_nguoi_danh_gia`) REFERENCES `thanh_vien_hoi_dong`(`id_hoi_dong`,`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE RESTRICT,
    ADD CONSTRAINT `fk_dg_hddt` FOREIGN KEY (`id_hoi_dong`,`id_de_tai`) REFERENCES `hoi_dong_de_tai`(`id_hoi_dong`,`id_de_tai`) ON UPDATE CASCADE ON DELETE RESTRICT;

ALTER TABLE `bao_cao_tien_do`
    ADD CONSTRAINT `fk_bc_hoi_dong` FOREIGN KEY (`id_hoi_dong`) REFERENCES `hoi_dong`(`id_hoi_dong`) ON UPDATE CASCADE ON DELETE SET NULL;
ALTER TABLE `yeu_cau_dieu_chinh`
    ADD CONSTRAINT `fk_ycdc_hd` FOREIGN KEY (`id_hoi_dong_danh_gia`) REFERENCES `hoi_dong`(`id_hoi_dong`) ON UPDATE CASCADE ON DELETE SET NULL;

-- ------------------------------------------------------------
-- 4. Bảng mới cho thuyết minh BM.24, bàn giao, quyết toán, thông báo
-- ------------------------------------------------------------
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
    UNIQUE KEY `uq_kpct` (`id_de_tai`,`muc_chi`),
    CONSTRAINT `fk_kpct_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `chk_kpct_muc` CHECK (`muc_chi` BETWEEN 1 AND 10),
    CONSTRAINT `chk_kpct_tong` CHECK (`tong_kinh_phi` = `tu_quy_khcn` + `nguon_khac`)
) ENGINE=InnoDB;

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
    UNIQUE KEY `uq_td` (`id_de_tai`,`stt`),
    CONSTRAINT `fk_td_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `de_tai_san_pham` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_de_tai` BIGINT UNSIGNED NOT NULL,
    `nhom` ENUM('KHOA_HOC','DAO_TAO','UNG_DUNG','KHAC') NOT NULL,
    `loai` VARCHAR(50) NOT NULL COMMENT 'BAI_BAO_QUOC_TE, BAI_BAO_TRONG_NUOC, HOI_THAO, CAO_HOC, NCS, MAU, THIET_BI_MAY_MOC, … (FORMS_CATALOG)',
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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

CREATE TABLE `thong_bao` (
    `id_thong_bao` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `id_nguoi_nhan` BIGINT UNSIGNED NOT NULL,
    `id_de_tai` BIGINT UNSIGNED NULL,
    `loai` VARCHAR(50) NOT NULL COMMENT 'MO_DOT, NOP_DE_XUAT, TRA_LAI, LAP_HOI_DONG, KET_QUA, GIAO_NHIEM_VU, NHAC_HAN…',
    `tieu_de` VARCHAR(255) NOT NULL,
    `noi_dung` TEXT NULL,
    `da_doc` BOOLEAN NOT NULL DEFAULT FALSE,
    `da_gui_email` BOOLEAN NOT NULL DEFAULT FALSE,
    `ngay_tao` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_thong_bao`),
    INDEX `idx_tb_nguoi` (`id_nguoi_nhan`,`da_doc`),
    CONSTRAINT `fk_tb_nd` FOREIGN KEY (`id_nguoi_nhan`) REFERENCES `nguoi_dung`(`id_nguoi_dung`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_tb_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai`(`id_de_tai`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- Kết thúc migration_v2
