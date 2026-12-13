-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: datn
-- ------------------------------------------------------
-- Server version	8.0.44

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `bao_cao_tien_do`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bao_cao_tien_do` (
  `id_bao_cao` bigint unsigned NOT NULL AUTO_INCREMENT,
  `id_de_tai` bigint unsigned NOT NULL,
  `ngay_bao_cao` date NOT NULL,
  `loai_bieu_mau` enum('BM09','BM10') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'BM09',
  `nguoi_lap` bigint unsigned NOT NULL,
  `noi_dung_thuc_hien` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `san_pham_da_xuat` text COLLATE utf8mb4_unicode_ci,
  `chi_phi_da_dung` decimal(15,2) DEFAULT '0.00',
  `tu_gia_nhan_danh_gia` text COLLATE utf8mb4_unicode_ci,
  `ghi_chu_hoi_dong` text COLLATE utf8mb4_unicode_ci,
  `trang_thai` enum('SUBMITTED','APPROVED','REJECTED') COLLATE utf8mb4_unicode_ci DEFAULT 'SUBMITTED',
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `chi_tiet` json DEFAULT NULL COMMENT 'BM.09: bảng nội dung/sản phẩm/kinh phí/kế hoạch tiếp/kiến nghị',
  `id_hoi_dong` bigint unsigned DEFAULT NULL COMMENT 'BM.10: hội đồng/đoàn kiểm tra',
  `ngay_hop` date DEFAULT NULL,
  `dia_diem_hop` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ket_luan` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`id_bao_cao`),
  KEY `fk_bc_de_tai` (`id_de_tai`),
  KEY `fk_bc_nguoi_lap` (`nguoi_lap`),
  KEY `idx_bao_cao_trang_thai` (`trang_thai`),
  CONSTRAINT `fk_bc_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_bc_nguoi_lap` FOREIGN KEY (`nguoi_lap`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bao_cao_tien_do`
--

/*!40000 ALTER TABLE `bao_cao_tien_do` DISABLE KEYS */;
/*!40000 ALTER TABLE `bao_cao_tien_do` ENABLE KEYS */;

--
-- Table structure for table `bieu_mau_danh_muc`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bieu_mau_danh_muc` (
  `ma_bieu_mau` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_day_du` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'vd BM.01-QT.01-KHCN',
  `ten_bieu_mau` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `buoc_quy_trinh` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `noi_luu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `thoi_gian_luu_nam` int DEFAULT NULL COMMENT 'NULL = vĩnh viễn / chưa quy định',
  PRIMARY KEY (`ma_bieu_mau`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bieu_mau_danh_muc`
--

/*!40000 ALTER TABLE `bieu_mau_danh_muc` DISABLE KEYS */;
INSERT INTO `bieu_mau_danh_muc` VALUES ('BM01','BM.01-QT.01-KHCN','Đề xuất đề tài','1,2','P.QLKH&HTQT',NULL),('BM02','BM.02-QT.01-KHCN','Giấy xác nhận tiếp nhận và sử dụng sản phẩm đề tài','2','P.QLKH&HTQT',NULL),('BM03','BM.03-QT.01-KHCN','Danh mục đề tài','2','P.QLKH&HTQT, BCN Khoa',NULL),('BM04','BM.04-QT.01-KHCN','Phiếu đánh giá đề xuất','4','P.QLKH&HTQT',NULL),('BM05','BM.05-QT.01-KHCN','Biên bản họp hội đồng xác định danh mục','4','P.QLKH&HTQT',NULL),('BM06','BM.06-QT.01-KHCN','Phiếu đánh giá thuyết minh','5','P.QLKH&HTQT',NULL),('BM07','BM.07-QT.01-KHCN','Biên bản họp HĐ tuyển chọn chủ nhiệm đề tài','5','P.QLKH&HTQT',NULL),('BM08','BM.08-QT.01-KHCN','Đề nghị thay đổi, bổ sung thuyết minh đề tài','8,9','P.QLKH&HTQT',NULL),('BM09','BM.09-QT.01-KHCN','Báo cáo tình hình thực hiện đề tài','9','P.QLKH&HTQT',NULL),('BM10','BM.10-QT.01-KHCN','Biên bản kiểm tra tình hình thực hiện đề tài','9','P.QLKH&HTQT',NULL),('BM11','BM.11-QT.01-KHCN','Đề nghị nghiệm thu đề tài','11','P.QLKH&HTQT',NULL),('BM12','BM.12-QT.01-KHCN','Biên bản bàn giao sản phẩm','12','P.QLKH&HTQT, VP Khoa',NULL),('BM13','BM.13-QT.01-KHCN','Quyết định thành lập hội đồng đánh giá nghiệm thu đề tài','11','P.QLKH&HTQT, BGH',NULL),('BM14','BM.14-QT.01-KHCN','Phiếu đánh giá nghiệm thu','11','P.QLKH&HTQT',NULL),('BM15','BM.15-QT.01-KHCN','Phiếu nhận xét phản biện','11','P.QLKH&HTQT',NULL),('BM16','BM.16-QT.01-KHCN','Biên bản họp hội đồng đánh giá nghiệm thu đề tài','11','P.QLKH&HTQT, CNĐT',NULL),('BM17','BM.17-QT.01-KHCN','Quyết định thành lập hội đồng thanh lý đề tài','12','P.QLKH&HTQT, BGH',NULL),('BM18','BM.18-QT.01-KHCN','Phiếu nhận xét thanh lý đề tài','12','P.QLKH&HTQT',NULL),('BM19','BM.19-QT.01-KHCN','Biên bản họp hội đồng thanh lý','12','P.QLKH&HTQT',NULL),('BM20','BM.20-QT.01-KHCN','Giấy xác nhận hoàn thành đề tài','12','P.QLKH&HTQT, P.KH-TC, CNĐT',NULL),('BM21','BM.21-QT.01-KHCN','Quyết định giao nhiệm vụ thực hiện đề tài','6','P.QLKH&HTQT, BGH',NULL),('BM22','BM.22-QT.01-KHCN','Hợp đồng thực hiện đề tài','7','P.QLKH&HTQT, P.KH-TC, CNĐT',NULL),('BM23','BM.23-QT.01-KHCN','Báo cáo giải trình hoàn thiện hồ sơ nghiệm thu đề tài','12','P.QLKH&HTQT',NULL),('BM24','BM.24-QT.01-KHCN','Thuyết minh đề tài','5,8','P.QLKH&HTQT, CNĐT',NULL),('BM25','BM.25-QT.01-KHCN','Báo cáo tổng kết đề tài','11','P.QLKH&HTQT, TTHL&TL',NULL),('KHAC','KHAC','Tài liệu khác (minh chứng sản phẩm, quyết toán…)',NULL,'P.QLKH&HTQT',NULL);
/*!40000 ALTER TABLE `bieu_mau_danh_muc` ENABLE KEYS */;

--
-- Table structure for table `cau_hinh_he_thong`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cau_hinh_he_thong` (
  `khoa_cau_hinh` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `gia_tri` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `mo_ta` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`khoa_cau_hinh`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cau_hinh_he_thong`
--

/*!40000 ALTER TABLE `cau_hinh_he_thong` DISABLE KEYS */;
INSERT INTO `cau_hinh_he_thong` VALUES ('co_quan_chu_tri','Trường Đại học Sư phạm Kỹ thuật – Đại học Đà Nẵng','BM.24 mục 6'),('dia_chi_co_quan','48 Cao Thắng, Quận Hải Châu, TP. Đà Nẵng',NULL),('diem_dat_tuyen_chon','55','BM.06/07'),('dien_thoai_co_quan','0236.3822571',NULL),('do_lech_diem_khong_hop_le','20','BM.07/16: lệch > 20 so với điểm TB ban đầu'),('email_co_quan','dhspktdn@ute.udn.vn',NULL),('hieu_truong','PGS.TS. Phan Cao Thọ','Hiển thị trên QĐ/thuyết minh – chỉnh khi thay đổi'),('so_ngay_han_ky_hop_dong','30','Quá hạn ký -> hủy đề tài (CẦN XÁC NHẬN)'),('so_thang_toi_da_de_nghi_gia_han','6','Gửi đề nghị gia hạn trong vòng 6 tháng kể từ khi thực hiện'),('thoi_gian_thuc_hien_mac_dinh_thang','12','BM.22 Điều 2 / BM.24 mục 5'),('ty_le_dat_danh_muc','0.6667','BM.05: > 2/3 thành viên có mặt'),('ty_le_tam_ung_phan_tram','50','BM.22 Điều 3: tạm ứng 50% tổng kinh phí');
/*!40000 ALTER TABLE `cau_hinh_he_thong` ENABLE KEYS */;

--
-- Table structure for table `danh_gia_hoi_dong`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `danh_gia_hoi_dong` (
  `id_danh_gia` bigint unsigned NOT NULL AUTO_INCREMENT,
  `id_hoi_dong` bigint unsigned NOT NULL,
  `id_de_tai` bigint unsigned NOT NULL,
  `id_nguoi_danh_gia` bigint unsigned NOT NULL,
  `loai_bieu_mau` enum('BM04','BM06','BM14','BM18') COLLATE utf8mb4_unicode_ci NOT NULL,
  `diem_tong` decimal(5,2) DEFAULT NULL,
  `trang_thai_ket_qua` enum('DAT','KHONG_DAT','EXCELLENT','GOOD','FAIR','AVERAGE') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `chi_tiet_diem` json DEFAULT NULL,
  `ghi_chu` text COLLATE utf8mb4_unicode_ci,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_danh_gia`),
  UNIQUE KEY `uq_dg_phieu` (`id_hoi_dong`,`id_de_tai`,`id_nguoi_danh_gia`,`loai_bieu_mau`),
  KEY `fk_dg_de_tai` (`id_de_tai`),
  KEY `fk_dg_nguoi` (`id_nguoi_danh_gia`),
  KEY `fk_dg_thanh_vien_hd` (`id_hoi_dong`,`id_nguoi_danh_gia`,`id_de_tai`),
  CONSTRAINT `fk_dg_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_dg_hoi_dong` FOREIGN KEY (`id_hoi_dong`) REFERENCES `hoi_dong` (`id_hoi_dong`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_dg_nguoi` FOREIGN KEY (`id_nguoi_danh_gia`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_dg_thanh_vien_hd` FOREIGN KEY (`id_hoi_dong`, `id_nguoi_danh_gia`, `id_de_tai`) REFERENCES `thanh_vien_hoi_dong` (`id_hoi_dong`, `id_nguoi_dung`, `id_de_tai`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_dg_diem` CHECK (((`diem_tong` is null) or ((`diem_tong` >= 0) and (`diem_tong` <= 100))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `danh_gia_hoi_dong`
--

/*!40000 ALTER TABLE `danh_gia_hoi_dong` DISABLE KEYS */;
/*!40000 ALTER TABLE `danh_gia_hoi_dong` ENABLE KEYS */;

--
-- Table structure for table `de_tai`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `de_tai` (
  `id_de_tai` bigint unsigned NOT NULL AUTO_INCREMENT,
  `ma_de_tai` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tieu_de` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `linh_vuc` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loai_nghien_cuu` enum('CO_BAN','UNG_DUNG','TRIEN_KHAI') COLLATE utf8mb4_unicode_ci NOT NULL,
  `thoi_gian_thuc_hien` int NOT NULL COMMENT 'tháng',
  `tong_khoan` decimal(15,2) DEFAULT '0.00',
  `khoan_duoc_cap` decimal(15,2) DEFAULT '0.00',
  `id_dot` bigint unsigned NOT NULL,
  `ma_khoa` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_chu_nhiem` bigint unsigned NOT NULL,
  `trang_thai` enum('DRAFT','PROPOSED','SCREENED','LIST_APPROVED','PRELIMINARY_SUBMITTED','SELECTION_APPROVED','CONTRACT_SIGNED','IN_PROGRESS','MODIFICATION_REQUESTED','ACCEPTANCE_REQUESTED','EVALUATED','REVISION_REQUIRED','LIQUIDATED','COMPLETED','REJECTED','CANCELLATION_REQUESTED','LIQUIDATED_EARLY') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT',
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `ngay_cap_nhat` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `tinh_cap_thiet` text COLLATE utf8mb4_unicode_ci,
  `muc_tieu` text COLLATE utf8mb4_unicode_ci,
  `noi_dung_chinh` text COLLATE utf8mb4_unicode_ci,
  `hieu_qua_du_kien` text COLLATE utf8mb4_unicode_ci,
  `ket_qua_du_kien` text COLLATE utf8mb4_unicode_ci,
  `thuyet_minh` json DEFAULT NULL COMMENT 'phần BM.24 dạng văn bản dài: tổng quan, đối tượng/phạm vi, phương pháp, chuyển giao…',
  `thoi_gian_bat_dau` date DEFAULT NULL,
  `thoi_gian_ket_thuc` date DEFAULT NULL,
  `so_thang_gia_han` int NOT NULL DEFAULT '0',
  `ngay_nop` datetime DEFAULT NULL COMMENT 'ngày nộp đề xuất',
  `ly_do_tra_lai` text COLLATE utf8mb4_unicode_ci,
  `ly_do_loai` text COLLATE utf8mb4_unicode_ci,
  `diem_tb_tuyen_chon` decimal(5,2) DEFAULT NULL,
  `diem_tb_nghiem_thu` decimal(5,2) DEFAULT NULL,
  `xep_loai_nghiem_thu` enum('EXCELLENT','GOOD','FAIR','AVERAGE','KHONG_DAT') COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'EXCELLENT=Xuất sắc, GOOD=Tốt, FAIR=Khá, AVERAGE=Đạt',
  `ngay_nghiem_thu` date DEFAULT NULL,
  `so_xac_nhan_hoan_thanh` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'BM.20: KH-20xx-xxx',
  `da_quyet_toan` tinyint(1) NOT NULL DEFAULT '0',
  `ngay_quyet_toan` date DEFAULT NULL,
  `da_dong_ho_so` tinyint(1) NOT NULL DEFAULT '0',
  `ngay_dong_ho_so` date DEFAULT NULL,
  PRIMARY KEY (`id_de_tai`),
  UNIQUE KEY `ma_de_tai` (`ma_de_tai`),
  KEY `idx_de_tai_trang_thai` (`trang_thai`),
  KEY `idx_dt_dot` (`id_dot`),
  KEY `idx_dt_khoa_tt` (`ma_khoa`,`trang_thai`),
  KEY `idx_dt_chu_nhiem` (`id_chu_nhiem`),
  CONSTRAINT `fk_de_tai_chu_nhiem` FOREIGN KEY (`id_chu_nhiem`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_de_tai_dot` FOREIGN KEY (`id_dot`) REFERENCES `dot_dang_ky` (`id_dot`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_de_tai_khoa` FOREIGN KEY (`ma_khoa`) REFERENCES `khoa` (`ma_khoa`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `de_tai`
--

/*!40000 ALTER TABLE `de_tai` DISABLE KEYS */;
/*!40000 ALTER TABLE `de_tai` ENABLE KEYS */;

--
-- Table structure for table `dot_dang_ky`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dot_dang_ky` (
  `id_dot` bigint unsigned NOT NULL AUTO_INCREMENT,
  `ten_dot` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nam_hoc` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `cap_de_tai` enum('CAP_TRUONG','CAP_SINH_VIEN') COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_bat_dau` date NOT NULL,
  `ngay_ket_thuc` date NOT NULL,
  `trang_thai_mo` tinyint(1) DEFAULT '1',
  `tao_boi` bigint unsigned NOT NULL,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `mo_ta` text COLLATE utf8mb4_unicode_ci,
  `quy_kinh_phi` decimal(15,2) DEFAULT NULL COMMENT 'quỹ KHCN được phân bổ cho đợt (bước 3: cân đối kinh phí)',
  `so_ngay_han_ky_hop_dong` int DEFAULT NULL COMMENT 'NULL = dùng cau_hinh_he_thong',
  PRIMARY KEY (`id_dot`),
  KEY `fk_dot_tao_boi` (`tao_boi`),
  CONSTRAINT `fk_dot_tao_boi` FOREIGN KEY (`tao_boi`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dot_dang_ky`
--

/*!40000 ALTER TABLE `dot_dang_ky` DISABLE KEYS */;
/*!40000 ALTER TABLE `dot_dang_ky` ENABLE KEYS */;

--
-- Table structure for table `hoi_dong`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hoi_dong` (
  `id_hoi_dong` bigint unsigned NOT NULL AUTO_INCREMENT,
  `ma_hoi_dong` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loai_hoi_dong` enum('DANH_MUC','TUYEN_CHON','NGHIEM_THU','THANH_LY','TIEN_DO') COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_quyet_dinh` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ngay_quyet_dinh` date DEFAULT NULL,
  `ngay_thanh_lap` date DEFAULT NULL,
  `ma_khoa` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `id_quyet_dinh` bigint unsigned DEFAULT NULL,
  `ten_hoi_dong` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `trang_thai` enum('DE_XUAT','DA_CO_QUYET_DINH','DA_HOP','DA_GIAI_THE') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DE_XUAT' COMMENT 'DE_XUAT = BM.11 đề nghị từ Khoa',
  `ngay_hop` date DEFAULT NULL,
  `gio_hop` time DEFAULT NULL,
  `dia_diem_hop` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nhom_nganh` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'BM.04 (Nhóm ngành)',
  `ghi_chu` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`id_hoi_dong`),
  UNIQUE KEY `ma_hoi_dong` (`ma_hoi_dong`),
  KEY `fk_hoi_dong_khoa` (`ma_khoa`),
  KEY `fk_hoi_dong_quyet_dinh` (`id_quyet_dinh`),
  KEY `idx_hd_loai` (`loai_hoi_dong`),
  CONSTRAINT `fk_hoi_dong_khoa` FOREIGN KEY (`ma_khoa`) REFERENCES `khoa` (`ma_khoa`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_hoi_dong_quyet_dinh` FOREIGN KEY (`id_quyet_dinh`) REFERENCES `quyet_dinh` (`id_quyet_dinh`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hoi_dong`
--

/*!40000 ALTER TABLE `hoi_dong` DISABLE KEYS */;
/*!40000 ALTER TABLE `hoi_dong` ENABLE KEYS */;

--
-- Table structure for table `hoi_dong_de_tai`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hoi_dong_de_tai` (
  `id_hoi_dong` bigint unsigned NOT NULL,
  `id_de_tai` bigint unsigned NOT NULL,
  `so_thanh_vien_co_mat` int DEFAULT NULL,
  `so_thanh_vien_vang_mat` int DEFAULT NULL,
  `khach_moi` text COLLATE utf8mb4_unicode_ci,
  `so_phieu_dat` int DEFAULT NULL COMMENT 'BM.05',
  `so_phieu_khong_dat` int DEFAULT NULL COMMENT 'BM.05',
  `tong_so_diem` decimal(8,2) DEFAULT NULL COMMENT 'BM.07/16 mục 9',
  `tong_so_dau_diem` int DEFAULT NULL,
  `diem_tb_ban_dau` decimal(5,2) DEFAULT NULL,
  `so_dau_diem_hop_le` int DEFAULT NULL,
  `so_dau_diem_khong_hop_le` int DEFAULT NULL,
  `tong_diem_hop_le` decimal(8,2) DEFAULT NULL,
  `diem_tb_cuoi_cung` decimal(5,2) DEFAULT NULL,
  `ket_qua` enum('DAT','KHONG_DAT','EXCELLENT','GOOD','FAIR','AVERAGE') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `noi_dung_sua_doi` json DEFAULT NULL COMMENT 'BM.05 8.2 / BM.16 mục 15',
  `ket_luan_kien_nghi` text COLLATE utf8mb4_unicode_ci,
  `da_chot` tinyint(1) NOT NULL DEFAULT '0',
  `ngay_chot` datetime DEFAULT NULL,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_hoi_dong`,`id_de_tai`),
  KEY `fk_hddt_dt` (`id_de_tai`),
  CONSTRAINT `fk_hddt_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_hddt_hd` FOREIGN KEY (`id_hoi_dong`) REFERENCES `hoi_dong` (`id_hoi_dong`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hoi_dong_de_tai`
--

/*!40000 ALTER TABLE `hoi_dong_de_tai` DISABLE KEYS */;
/*!40000 ALTER TABLE `hoi_dong_de_tai` ENABLE KEYS */;

--
-- Table structure for table `hop_dong`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hop_dong` (
  `id_hop_dong` bigint unsigned NOT NULL AUTO_INCREMENT,
  `so_hop_dong` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_de_tai` bigint unsigned NOT NULL,
  `ngay_ky` date DEFAULT NULL,
  `tien_tam_ung` decimal(15,2) DEFAULT NULL,
  `so_tien_con_lai` decimal(15,2) DEFAULT NULL,
  `da_thanh_ly` tinyint(1) DEFAULT '0',
  `ngay_thanh_ly` date DEFAULT NULL,
  `ghi_chu_thanh_ly` text COLLATE utf8mb4_unicode_ci,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `han_ky` date DEFAULT NULL,
  `yeu_cau_tam_ung` tinyint(1) NOT NULL DEFAULT '0',
  `ngay_bat_dau` date DEFAULT NULL,
  `ngay_ket_thuc` date DEFAULT NULL,
  PRIMARY KEY (`id_hop_dong`),
  UNIQUE KEY `so_hop_dong` (`so_hop_dong`),
  UNIQUE KEY `uq_hd_de_tai` (`id_de_tai`),
  KEY `idx_hop_dong_da_thanh_ly` (`da_thanh_ly`),
  CONSTRAINT `fk_hd_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hop_dong`
--

/*!40000 ALTER TABLE `hop_dong` DISABLE KEYS */;
/*!40000 ALTER TABLE `hop_dong` ENABLE KEYS */;

--
-- Table structure for table `khoa`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `khoa` (
  `ma_khoa` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_khoa` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loai_khoa` enum('KHOA','PHONG','TRUNG_TAM') COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_khoa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khoa`
--

/*!40000 ALTER TABLE `khoa` DISABLE KEYS */;
INSERT INTO `khoa` VALUES ('BGH','Ban Giám hiệu','PHONG','2026-12-13 03:08:27'),('CK','Khoa Cơ khí','KHOA','2026-12-13 03:08:27'),('CNTT','Khoa Công nghệ Thông tin','KHOA','2026-12-13 03:08:27'),('DIEN','Khoa Điện','KHOA','2026-12-13 03:08:27'),('DTVT','Khoa Điện tử – Viễn thông','KHOA','2026-12-13 03:08:27'),('KHTC','Phòng Kế hoạch – Tài chính','PHONG','2026-12-13 03:08:27'),('KT','Khoa Kinh tế','KHOA','2026-12-13 03:08:27'),('NN','Khoa Ngoại ngữ','KHOA','2026-12-13 03:08:27'),('QLKH','Phòng Quản lý Khoa học và Hợp tác Quốc tế','PHONG','2026-12-13 03:08:27'),('TTHL','Trung tâm Học liệu và Truyền thông','TRUNG_TAM','2026-12-13 03:08:27'),('XD','Khoa Xây dựng','KHOA','2026-12-13 03:08:27');
/*!40000 ALTER TABLE `khoa` ENABLE KEYS */;

--
-- Table structure for table `nguoi_dung`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nguoi_dung` (
  `id_nguoi_dung` bigint unsigned NOT NULL AUTO_INCREMENT,
  `ten_dang_nhap` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `mat_khau_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ho_ten` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_dien_thoai` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `loai_nguoi_dung` enum('ADMIN','QLKH','BCN_KHOA','HOI_DONG','GIANG_VIEN','CHU_NHIEM','THANH_VIEN','SINH_VIEN') COLLATE utf8mb4_unicode_ci NOT NULL,
  `ma_khoa` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `chuc_vu_hoc` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `trang_thai` enum('ACTIVE','INACTIVE') COLLATE utf8mb4_unicode_ci DEFAULT 'ACTIVE',
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `hoc_vi` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `chuc_danh_khoa_hoc` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nam_sinh` smallint DEFAULT NULL,
  `don_vi_cong_tac` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'người ngoài trường: tên cơ quan',
  `chuyen_mon` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dia_chi_lien_he` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `la_nguoi_ngoai_truong` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id_nguoi_dung`),
  UNIQUE KEY `ten_dang_nhap` (`ten_dang_nhap`),
  UNIQUE KEY `email` (`email`),
  KEY `idx_nd_khoa_loai` (`ma_khoa`,`loai_nguoi_dung`),
  CONSTRAINT `fk_nguoi_dung_khoa` FOREIGN KEY (`ma_khoa`) REFERENCES `khoa` (`ma_khoa`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nguoi_dung`
--

/*!40000 ALTER TABLE `nguoi_dung` DISABLE KEYS */;
/*!40000 ALTER TABLE `nguoi_dung` ENABLE KEYS */;

--
-- Table structure for table `nguoi_dung_vai_tro`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nguoi_dung_vai_tro` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `id_nguoi_dung` bigint unsigned NOT NULL,
  `ma_vai_tro` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_ndvt` (`id_nguoi_dung`,`ma_vai_tro`),
  KEY `fk_ndvt_vai_tro` (`ma_vai_tro`),
  CONSTRAINT `fk_ndvt_nguoi_dung` FOREIGN KEY (`id_nguoi_dung`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_ndvt_vai_tro` FOREIGN KEY (`ma_vai_tro`) REFERENCES `vai_tro` (`ma_vai_tro`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nguoi_dung_vai_tro`
--

/*!40000 ALTER TABLE `nguoi_dung_vai_tro` DISABLE KEYS */;
/*!40000 ALTER TABLE `nguoi_dung_vai_tro` ENABLE KEYS */;

--
-- Table structure for table `nhat_ky_he_thong`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nhat_ky_he_thong` (
  `id_nhat_ky` bigint unsigned NOT NULL AUTO_INCREMENT,
  `id_nguoi_dung` bigint unsigned DEFAULT NULL COMMENT 'NULL = hệ thống/đăng nhập thất bại',
  `hanh_dong` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_thuc_the` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_thuc_the` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dia_chi_ip` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `chi_tiet` json DEFAULT NULL,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_nhat_ky`),
  KEY `fk_nk_nguoi_dung` (`id_nguoi_dung`),
  KEY `idx_nk_thuc_the` (`ten_thuc_the`,`id_thuc_the`),
  KEY `idx_nk_ngay` (`ngay_tao`),
  CONSTRAINT `fk_nk_nguoi_dung` FOREIGN KEY (`id_nguoi_dung`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nhat_ky_he_thong`
--

/*!40000 ALTER TABLE `nhat_ky_he_thong` DISABLE KEYS */;
/*!40000 ALTER TABLE `nhat_ky_he_thong` ENABLE KEYS */;

--
-- Table structure for table `quyet_dinh`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quyet_dinh` (
  `id_quyet_dinh` bigint unsigned NOT NULL AUTO_INCREMENT,
  `so_quyet_dinh` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loai_quyet_dinh` enum('GIAO_NHIEM_VU','THANH_LAP_HOI_DONG','DIEU_CHINH','KHAC') COLLATE utf8mb4_unicode_ci NOT NULL,
  `ngay_ky` date DEFAULT NULL,
  `ten_tap_tin` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `duong_dan_tap_tin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_quyet_dinh`),
  UNIQUE KEY `uq_qd_so_loai` (`so_quyet_dinh`,`loai_quyet_dinh`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quyet_dinh`
--

/*!40000 ALTER TABLE `quyet_dinh` DISABLE KEYS */;
/*!40000 ALTER TABLE `quyet_dinh` ENABLE KEYS */;

--
-- Table structure for table `quyet_dinh_de_tai`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quyet_dinh_de_tai` (
  `id_quyet_dinh` bigint unsigned NOT NULL,
  `id_de_tai` bigint unsigned NOT NULL,
  `kinh_phi_duoc_giao` decimal(15,2) DEFAULT NULL,
  PRIMARY KEY (`id_quyet_dinh`,`id_de_tai`),
  KEY `fk_qddt_dt` (`id_de_tai`),
  CONSTRAINT `fk_qddt_dt` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_qddt_qd` FOREIGN KEY (`id_quyet_dinh`) REFERENCES `quyet_dinh` (`id_quyet_dinh`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quyet_dinh_de_tai`
--

/*!40000 ALTER TABLE `quyet_dinh_de_tai` DISABLE KEYS */;
/*!40000 ALTER TABLE `quyet_dinh_de_tai` ENABLE KEYS */;

--
-- Table structure for table `tai_lieu_du_an`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tai_lieu_du_an` (
  `id_tai_lieu` bigint unsigned NOT NULL AUTO_INCREMENT,
  `id_de_tai` bigint unsigned NOT NULL,
  `ma_bieu_mau` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_tap_tin` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `duong_dan_tap_tin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'NULL nếu chỉ có dữ liệu form (noi_dung)',
  `kich_thuoc` bigint unsigned DEFAULT NULL,
  `loai_tap_tin` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tai_len_boi` bigint unsigned NOT NULL,
  `phien_ban` int DEFAULT '1',
  `trang_thai` enum('DRAFT','SUBMITTED','APPROVED','REJECTED','SUPERSEDED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'SUBMITTED',
  `id_phien_ban_truoc` bigint unsigned DEFAULT NULL,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `noi_dung` json DEFAULT NULL COMMENT 'dữ liệu form khi biểu mẫu nhập trực tiếp (vd BM23, BM25-Mẫu3/4)',
  PRIMARY KEY (`id_tai_lieu`),
  UNIQUE KEY `uq_tl_de_ma` (`id_de_tai`,`ma_bieu_mau`,`phien_ban`),
  KEY `fk_tl_nguoi_dung` (`tai_len_boi`),
  KEY `fk_tl_phien_ban_truoc` (`id_phien_ban_truoc`),
  KEY `fk_tl_bieu_mau` (`ma_bieu_mau`),
  CONSTRAINT `fk_tl_bieu_mau` FOREIGN KEY (`ma_bieu_mau`) REFERENCES `bieu_mau_danh_muc` (`ma_bieu_mau`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_tl_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_tl_nguoi_dung` FOREIGN KEY (`tai_len_boi`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_tl_phien_ban_truoc` FOREIGN KEY (`id_phien_ban_truoc`) REFERENCES `tai_lieu_du_an` (`id_tai_lieu`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tai_lieu_du_an`
--

/*!40000 ALTER TABLE `tai_lieu_du_an` DISABLE KEYS */;
/*!40000 ALTER TABLE `tai_lieu_du_an` ENABLE KEYS */;

--
-- Table structure for table `thanh_vien_de_tai`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `thanh_vien_de_tai` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `id_de_tai` bigint unsigned NOT NULL,
  `id_nguoi_dung` bigint unsigned NOT NULL,
  `vai_tro_thanh_vien` enum('CHU_NHIEM','THANH_VIEN_CHINH','THANH_VIEN','THU_KY_KHOA_HOC','GVHD') COLLATE utf8mb4_unicode_ci NOT NULL,
  `nhiem_vu` text COLLATE utf8mb4_unicode_ci,
  `so_ngay_lam_viec` int DEFAULT '0',
  `don_vi_cong_tac_tai_thoi_diem` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `he_so` decimal(6,3) DEFAULT NULL COMMENT 'hệ số tiền công (BM.24 bảng công thực hiện)',
  `thanh_tien` decimal(15,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_tvdt_de_nguoi` (`id_de_tai`,`id_nguoi_dung`),
  KEY `fk_tvdt_nguoi_dung` (`id_nguoi_dung`),
  CONSTRAINT `fk_tvdt_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_tvdt_nguoi_dung` FOREIGN KEY (`id_nguoi_dung`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `thanh_vien_de_tai`
--

/*!40000 ALTER TABLE `thanh_vien_de_tai` DISABLE KEYS */;
/*!40000 ALTER TABLE `thanh_vien_de_tai` ENABLE KEYS */;

--
-- Table structure for table `thanh_vien_hoi_dong`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `thanh_vien_hoi_dong` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `id_hoi_dong` bigint unsigned NOT NULL,
  `id_nguoi_dung` bigint unsigned NOT NULL,
  `id_de_tai` bigint unsigned NOT NULL COMMENT 'NULL neu phan cong toan hoi dong; co gia tri neu phan cong de tai cu the',
  `vi_tri_trong_hoi` enum('CHU_TICH','PHAN_BIEN_1','PHAN_BIEN_2','UY_VIEN','THU_KY') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_tvhd_hoi_nguoi_de` (`id_hoi_dong`,`id_nguoi_dung`,`id_de_tai`),
  KEY `fk_tvhd_nguoi_dung` (`id_nguoi_dung`),
  KEY `fk_tvhd_de_tai` (`id_de_tai`),
  CONSTRAINT `fk_tvhd_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_tvhd_hoi_dong` FOREIGN KEY (`id_hoi_dong`) REFERENCES `hoi_dong` (`id_hoi_dong`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_tvhd_nguoi_dung` FOREIGN KEY (`id_nguoi_dung`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `thanh_vien_hoi_dong`
--

/*!40000 ALTER TABLE `thanh_vien_hoi_dong` DISABLE KEYS */;
/*!40000 ALTER TABLE `thanh_vien_hoi_dong` ENABLE KEYS */;

--
-- Table structure for table `vai_tro`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vai_tro` (
  `ma_vai_tro` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ten_vai_tro` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `mo_ta` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`ma_vai_tro`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vai_tro`
--

/*!40000 ALTER TABLE `vai_tro` DISABLE KEYS */;
INSERT INTO `vai_tro` VALUES ('ADMIN','Quản trị hệ thống','Quản lý người dùng, danh mục, cấu hình, nhật ký'),('BCN_KHOA','Ban chủ nhiệm Khoa','Tiếp nhận, tổng hợp đề xuất của đơn vị'),('BGH','Ban giám hiệu / Hiệu trưởng','Ký quyết định giao nhiệm vụ, thành lập hội đồng, phê duyệt'),('CHU_NHIEM','Chủ nhiệm đề tài','Thực hiện, báo cáo, nghiệm thu'),('GIANG_VIEN','Cán bộ giảng viên','Đề xuất đề tài'),('HOI_DONG','Thành viên hội đồng','Chấm điểm, nhận xét'),('KH_TC','Phòng Kế hoạch – Tài chính','Tạm ứng, quyết toán kinh phí đề tài'),('QLKH','Phòng QLKH&HTQT','Chuyên viên/Trưởng phòng: điều phối toàn bộ quy trình'),('SINH_VIEN','Sinh viên','Đề tài cấp sinh viên (phase 2)'),('THANH_VIEN','Thành viên đề tài','Tham gia đề tài');
/*!40000 ALTER TABLE `vai_tro` ENABLE KEYS */;

--
-- Table structure for table `yeu_cau_dieu_chinh`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `yeu_cau_dieu_chinh` (
  `id_yeu_cau` bigint unsigned NOT NULL AUTO_INCREMENT,
  `id_de_tai` bigint unsigned NOT NULL,
  `id_nguoi_gui` bigint unsigned NOT NULL,
  `loai_yeu_cau` enum('DIEU_CHINH','GIA_HAN','DUNG_DE_TAI') COLLATE utf8mb4_unicode_ci NOT NULL,
  `noi_dung_de_xuat` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `ly_do` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `so_thang_gia_han` int unsigned DEFAULT NULL,
  `trang_thai` enum('SUBMITTED','APPROVED','REJECTED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'SUBMITTED',
  `id_nguoi_duyet` bigint unsigned DEFAULT NULL,
  `ngay_duyet` datetime DEFAULT NULL,
  `phan_hoi` text COLLATE utf8mb4_unicode_ci,
  `ngay_tao` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `chi_tiet_thay_doi` json DEFAULT NULL COMMENT 'BM.08: theo từng nhóm thay đổi',
  `id_hoi_dong_danh_gia` bigint unsigned DEFAULT NULL,
  PRIMARY KEY (`id_yeu_cau`),
  KEY `fk_ycdt_de_tai` (`id_de_tai`),
  KEY `fk_ycdt_nguoi_gui` (`id_nguoi_gui`),
  KEY `fk_ycdt_nguoi_duyet` (`id_nguoi_duyet`),
  CONSTRAINT `fk_ycdt_de_tai` FOREIGN KEY (`id_de_tai`) REFERENCES `de_tai` (`id_de_tai`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_ycdt_nguoi_duyet` FOREIGN KEY (`id_nguoi_duyet`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_ycdt_nguoi_gui` FOREIGN KEY (`id_nguoi_gui`) REFERENCES `nguoi_dung` (`id_nguoi_dung`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_ycdc_gia_han` CHECK (((`loai_yeu_cau` <> _utf8mb4'GIA_HAN') or (`so_thang_gia_han` is not null)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `yeu_cau_dieu_chinh`
--

/*!40000 ALTER TABLE `yeu_cau_dieu_chinh` DISABLE KEYS */;
/*!40000 ALTER TABLE `yeu_cau_dieu_chinh` ENABLE KEYS */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13 10:14:46
