# LTM Đề Lẻ Platform (1 Project • Web + TCP/UDP/RMI • SQL Server SSMS)

Đồ án cuối kỳ môn **Lập Trình Mạng (Đề lẻ)** gom cả **6 bài demo** vào **1 project Maven Spring Boot** mở được trực tiếp trên **Apache NetBeans**, dùng **SQL Server (SSMS)** và sẵn sàng đóng gói Docker để deploy lên Internet.

## 1. Mở & chạy trên máy (Local Test)
1. **Database (SSMS):**
   - Mở `database/01_schema_sqlserver.sql` trong **SSMS** và chạy (`F5`) để tạo database `LTM_DeLe_DB` (6 bảng + cấu hình mẫu `APP_SETTINGS`).
   - *(Tuỳ chọn)* Chạy thêm `database/02_seed_sample_data.sql` nếu muốn nạp sẵn dữ liệu mẫu kết quả kiểm thử cả 6 bài.
   - Tạo login SQL Server (hoặc dùng tài khoản sẵn có) và đặt biến môi trường `DB_USER`, `DB_PASS` (xem `.env.example`).
2. **Apache NetBeans:** `File → Open Project... → chọn thư mục ltm-dele-platform` → cấu hình biến môi trường `DB_USER`, `DB_PASS` (hoặc truyền `-DDB_PASS=...`) → bấm **Run** (hoặc `mvn spring-boot:run`).
3. **Truy cập giao diện Web:** `http://localhost:8080`

## 2. Các cổng dịch vụ chạy đồng thời
| Bài | Dịch vụ | Giao thức / Port |
|---|---|---|
| Web UI | Dashboard + 6 bài + Lịch sử DB | TCP `8080` |
| Bài 3 | TCP Server đa luồng (`ThreadPool`) đảo ngược chuỗi | TCP `5001` |
| Bài 4 | TCP Socket cơ bản (`"Received OK"`) | TCP `5000` |
| Bài 5 | UDP DatagramSocket (`"Ping"` → `"Pong"`) | UDP `6000` |
| Bài 6 | Java RMI (`rmiregistry` / fixed `exportPort`) | TCP `1099` / `1100` |

## 3. Chạy console rời (khi giảng viên chấm trực tiếp)
Thư mục `scripts/` có sẵn file `.bat`:
- **Bài 4 (2 cửa sổ console):** `run_b4_server.bat` và `run_b4_client.bat` *(nếu web đang chiếm port 5000 thì đặt `NETWORK_AUTO_START=false` trước khi chạy rời)*.
- **Bài 5 (UDP + netstat):** `run_b5_udp_server.bat` và `run_b5_netstat.bat`.
- **Bài 6 (RMI 3 phần):** `run_b6_rmiregistry.bat` → `run_b6_server.bat` → `run_b6_client.bat`.

## 4. Deploy lên Internet (VPS + Docker)
1. Sao chép `.env.example` thành `.env`, đổi mật khẩu DB và đặt `PUBLIC_HOST`, `RMI_HOSTNAME` = IP/domain VPS.
2. Mở Firewall trên VPS: `8080/tcp` (hoặc `80/443` qua Nginx), `5000/tcp`, `5001/tcp`, `6000/udp`, `1099/tcp`, `1100/tcp`.
3. Chạy `docker compose up -d --build`.
4. Chạy `database/01_schema_sqlserver.sql` 1 lần vào container SQL Server (bằng SSMS hoặc `sqlcmd`).
