# Báo cáo Tiến độ Sprint 01 — Kiểm chứng Backend API (Dự án Hoa Quả Sơn)

## Thông tin chung

- **Dự án / Môn học:** Hoa Quả Sơn — Kiểm chứng Phần mềm (`KCPM`)
- **Nhóm thực hiện:** 5 thành viên (TV1 · Nhân, TV2 · Trần Thị Thanh Thơ, TV3 · Phan Văn Tiến, TV4 · Bùi Đình Hải, TV5 · Phan Quang Huy)
- **Thời gian Sprint:** `16/12/2026` – `28/12/2026` *(kiểm chứng Newman hoàn tất `27/12/2026`, đóng Sprint & phát hành `main` ngày `28/12/2026`)* · **Ngày chốt báo cáo:** `28/12/2026`
- **Mục tiêu Sprint (*Sprint Goal*):** Dựng môi trường kiểm thử cục bộ đồng nhất bằng Docker, kiểm chứng toàn bộ **`158` API Backend** thuộc `11` nhóm chức năng SRS v0.4 bằng Postman/Newman; xác định rõ các API hoạt động đúng, lỗi phần mềm thật và giới hạn tích hợp ngoài làm đầu vào cho Sprint 02 (Sửa lỗi & Kiểm thử hồi quy).
- **Môi trường & Công cụ:** Docker Compose (`docker-compose.testing.yml` với Spring Boot, API Gateway, PostgreSQL, MongoDB, Redis, SeaweedFS, Mailpit + 2 profile `ai` và `livestream`); dữ liệu seed sạch (`5` tài khoản · `12` sản phẩm · `4` voucher); **GHN Staging**; công cụ **Postman / Newman**.
- **Kho mã nguồn & Tài liệu liên kết:**
  - **GitHub:** [HoaQuaSon](https://github.com/nhanhehehe/HoaQuaSon) — baseline `9bd478e` ([PR #1](https://github.com/nhanhehehe/HoaQuaSon/pull/1)) → `develop @ 5566243` → `main @ fdacbe8` ([Release PR #9](https://github.com/nhanhehehe/HoaQuaSon/pull/9))
  - **Jira:** Project `KCPM` · Epic `KCPM-3` · Sprint `KCPM Sprint 1`
  - **Confluence:** [Page 02 SRS](https://bengame2006.atlassian.net/wiki/spaces/K/pages/21430460) · [Page 03 API Inventory](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22183948) · [Page 04 Test Env Setup](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22609926) · [Page 05 API Test Report](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22609951) · [Page 06 Defect Report](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22675460)

---

## 1. Đầu vào Sprint (*Inputs / Entry Criteria*)

- **Tài liệu & Mốc nguồn đầu vào:**
  - Đặc tả yêu cầu phần mềm **SRS v0.4** (Page `02`) và danh mục **`158` API Backend** phân theo `11` nhóm chức năng (Page `03`).
  - Mốc mã nguồn khởi đầu: commit `9bd478e` (`16/12/2026`, [PR #1](https://github.com/nhanhehehe/HoaQuaSon/pull/1) `testing/setup`) đã hoàn thiện cụm Docker kiểm thử, script `hqs.py` seed dữ liệu và khung `13` Postman Collection.
- **Môi trường & Dữ liệu kiểm thử đầu vào:**
  - Toàn bộ 5 thành viên cài đặt và chạy độc lập cụm `docker-compose.testing.yml` theo hướng dẫn tại Page `04`, sử dụng bộ dữ liệu mẫu chuẩn (`5` tài khoản `ADMIN`/`BUYER`/`SELLER`, `4` địa chỉ GHN, `2` cửa hàng, `8` lô hàng, `12` sản phẩm kèm ảnh, `4` voucher).
- **Phạm vi & Backlog cam kết đầu Sprint:**
  - **`5` Task kiểm thử (`KCPM-4..8`)** trên `KCPM Sprint 1` (Epic `KCPM-3`), phủ trọn `13` Postman Collection / `158` API, chia đều cho 5 thành viên theo cụm nghiệp vụ (`29–35` API/người).

---

## 2. Kết quả mong muốn & Tiêu chí nghiệm thu (*DoD / Exit Criteria*)

### 2.1. Tiêu chí chung bắt buộc
- [x] **Git Flow & Bảo mật:** 100% thành viên làm việc trên nhánh riêng (`test/KCPM-*`), mở PR vào `develop`; đã rà soát sạch secret/JWT và dọn sạch `10` đường dẫn ảnh máy cá nhân qua [PR #7](https://github.com/nhanhehehe/HoaQuaSon/pull/7) trước khi phát hành `main`.
- [x] **Review chéo:** Nhóm trưởng review đủ 5/5 PR theo khung 5 lớp (Git & Bảo mật · Độ phủ kịch bản · Chạy Newman thực tế · Đối chiếu 3 nơi · Chốt kết quả).
- [x] **Kiểm chứng thực tế:** Chạy lại toàn bộ `13` collection bằng **Newman** trên dữ liệu seed sạch và rollback PostgreSQL/MongoDB/Redis/Mailpit về mốc chuẩn (`5|12|4`) sau từng thành viên.
- [x] **Đồng bộ 3 kênh:** Kết quả khớp 100% giữa `13` Postman Collection trên GitHub ↔ Jira `KCPM-4..8` ↔ Confluence Page `05` & Page `06`.

### 2.2. Tiêu chí đặc thù của Sprint 01
- [x] **Đóng băng mã nguồn nghiệp vụ gốc (`0` dòng sửa code Backend/Frontend)** để phản ánh trung thực toàn bộ hiện trạng lỗi của hệ thống ban đầu.
- [x] **Đạt độ phủ `158 / 158` API (`0` Not Run)**, phân tách rạch ròi giữa `Fail` (lỗi phần mềm thật) và `Blocked` (chặn dây chuyền / thiếu khóa dịch vụ bên thứ ba).
- [x] **Chuyển hóa toàn bộ lỗi đã xác minh thành đầu vào cho Sprint 02** (`29` lỗi `BUG-001..029` → đề xuất `14` Bug ticket Jira phân bổ cho 5 thành viên).

---

## 3. Bảng phân công & Tỉ lệ hoàn thành theo thành viên

- **Tổng kết tiến độ toàn team:** **`5 / 5` Task Done (`100%`)** · **`6` PR đã merge vào `develop`** (`5` PR task `#2..#6` + `1` PR dọn đường dẫn ảnh `#7`, chốt [Release PR #9](https://github.com/nhanhehehe/HoaQuaSon/pull/9) lên `main`) · **`0` Carry-over** *(toàn bộ `29` lỗi phát hiện được chuyển thành backlog sửa lỗi Sprint 02)* · **Đánh giá Sprint Goal:** **Đạt 100%**.

| Thành viên | Công việc & Ticket được giao | Done / Giao | Tỉ lệ (%) | PR đã merge | Tồn đọng (Carry-over) |
| :--- | :--- | :---: | :---: | :--- | :--- |
| **TV1 · Nhân** *(Nhóm trưởng)* | `KCPM-4` (`S1-API01`): Dựng hạ tầng Docker/seed/13 collection, kiểm thử `01, 03, 04, 13` (`30` API) & review Newman toàn nhóm | **1 / 1** | **100%** | [#1](https://github.com/nhanhehehe/HoaQuaSon/pull/1), [#2](https://github.com/nhanhehehe/HoaQuaSon/pull/2), [#7](https://github.com/nhanhehehe/HoaQuaSon/pull/7) | Không |
| **TV2 · Trần Thị Thanh Thơ** | `KCPM-5` (`S1-API02`): Kiểm thử Sản phẩm, Quản lý cửa hàng & Tích hợp Facebook — `02, 09, 12` (`30` API) | **1 / 1** | **100%** | [#4](https://github.com/nhanhehehe/HoaQuaSon/pull/4) | Không |
| **TV3 · Phan Văn Tiến** | `KCPM-6` (`S1-API03`): Kiểm thử Đánh giá, Đổi trả & Quản trị hệ thống — `08, 10` (`34` API) | **1 / 1** | **100%** | [#3](https://github.com/nhanhehehe/HoaQuaSon/pull/3) | Không *(tạo sẵn `KCPM-9` chuyển sang S2)* |
| **TV4 · Bùi Đình Hải** | `KCPM-7` (`S1-API04`): Kiểm thử Đơn hàng, Thanh toán, Hóa đơn, Voucher & Vận chuyển — `05, 06, 07` (`29` API) | **1 / 1** | **100%** | [#6](https://github.com/nhanhehehe/HoaQuaSon/pull/6) | Không |
| **TV5 · Phan Quang Huy** | `KCPM-8` (`S1-API05`): Kiểm thử Truy xuất nguồn gốc, Tin ngắn, Xu/Uy tín, Upload, Livestream & AI — `11` (`35` API) | **1 / 1** | **100%** | [#5](https://github.com/nhanhehehe/HoaQuaSon/pull/5) | Không |
| **Tổng cộng** | **`5` Task kiểm thử · `13` collections · `158` API** | **5 / 5** | **100%** | **6 PR (+ #1 setup, #9 release)** | **0 Task Carry-over** |

---

## 4. Chỉ số & Kết quả trọng tâm của Sprint

### 4.1. Hạ tầng kiểm thử & Quy trình thực hiện
- **Môi trường kiểm thử đồng nhất:** Triển khai `docker-compose.testing.yml` kèm SeaweedFS (thay thế Cloudflare R2 cục bộ), Mailpit (nhận OTP cục bộ), GHN Staging (kiểm chứng địa giới & phí ship thật) và 2 profile mở rộng `ai` (FastAPI + Qdrant), `livestream` (MediaMTX).
- **Cô lập dữ liệu kiểm chứng:** Chụp snapshot PostgreSQL/MongoDB tại mốc seed chuẩn `5|12|4`, chạy Newman độc lập từng thành viên và rollback sạch giữa các lần chạy để đảm bảo khả năng tái lập 100% trên mọi máy.

### 4.2. Kết quả kiểm chứng `158` API theo thành viên (*Test Execution Summary*)

| Thành viên | Collection phụ trách | Tổng API | Pass | Fail | Blocked | Not Run | Tỉ lệ Pass (%) | Số lỗi phát hiện |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **TV1 · Nhân** | `01, 03, 04, 13` (Auth, Danh mục, Giỏ hàng, Tin nhắn) | `30` | `26` | `4` | `0` | `0` | `86,7%` | `4` (`BUG-005..008`) |
| **TV2 · Thơ** | `02, 09, 12` (Sản phẩm, Cửa hàng, Facebook) | `30` | `27` | `3` | `0`* | `0` | `90,0%` | `7` (`BUG-009..015`) |
| **TV3 · Tiến** | `08, 10` (Đánh giá, Đổi trả, Quản trị Admin) | `34` | `23` | `11` | `0` | `0` | `67,6%` | `10` (`BUG-016..025`) |
| **TV4 · Hải** | `05, 06, 07` (Đơn hàng, Thanh toán, Voucher, Ship) | `29` | `21` | `6` | `2` | `0` | `72,4%` | `4` (`BUG-026..029`) |
| **TV5 · Huy** | `11` (Truy xuất QR, Story, Upload, Livestream, AI) | `35` | `27` | `4` | `4` | `0` | `77,1%` | `4` (`BUG-001..004`) |
| **Tổng cộng** | **`13` collections · `11` nhóm SRS** | **`158`** | **`124`** | **`28`** | **`6`** | **`0`** | **`78,5%`** | **`29` lỗi (`BUG-001..029`)** |

*\*Ghi chú phân loại:*
- *`28` endpoint Fail tương ứng `29` lỗi độc lập vì 1 endpoint có thể chứa nhiều lỗi (`API-PROD-09` có `BUG-009..012`), ngược lại 1 lỗi gốc `SecurityConfig` làm fail nhiều endpoint (`BUG-016` → 4 API), cộng thêm `BUG-004` (Low — format lỗi Multer) ghi nhận trên `API-UPL-01/02` giữ Pass.*
- *Các API tích hợp đối tác ngoài (`API-FB-01, 02, 05, 06`; `API-ADM-16`; `API-PAY-01, 04, 05`) đã Pass phần xử lý lỗi/mô phỏng cục bộ và được ghi chú tách riêng phần sandbox thật ở Mục 6.*

### 4.3. Tổng hợp lỗi phát hiện theo mức độ (*Defect Summary — Page 06*)

| Mức độ (Severity) | Tồn đầu Sprint | Phát hiện mới | Đã sửa trong S1 | Chuyển sang Sprint 02 | Các lỗi tiêu biểu |
| :--- | :---: | :---: | :---: | :---: | :--- |
| **Critical** | `0` | `1` | `0` | **`1`** | `BUG-013` (IDOR: Seller khác sửa được sản phẩm của `seller01`) |
| **High** | `0` | `16` | `0` | **`16`** | `BUG-001..003, 005, 006, 008, 010, 012, 015, 016, 018, 020, 022, 025, 027, 029` |
| **Medium** | `0` | `9` | `0` | **`9`** | `BUG-007, 009, 011, 014, 017, 019, 021, 026, 028` |
| **Low** | `0` | `3` | `0` | **`3`** | `BUG-004, 023, 024` |
| **Tổng cộng** | **`0`** | **`29`** | **`0`** *(đóng băng code)* | **`29`** | **Gom thành `14` Bug ticket cho Sprint 02** |

---

## 5. Chi tiết đóng góp & Kết quả kiểm chứng theo từng thành viên

### TV1 · Nhân *(Nhóm trưởng — `KCPM-4` · 1/1 Done)*
- **Phạm vi & PR:** Chủ trì dựng hạ tầng Docker/seed/khung `13` collection ([PR #1](https://github.com/nhanhehehe/HoaQuaSon/pull/1)), kiểm thử `30` API thuộc `01, 03, 04, 13` ([PR #2](https://github.com/nhanhehehe/HoaQuaSon/pull/2)), dọn đường dẫn ảnh máy cá nhân ([PR #7](https://github.com/nhanhehehe/HoaQuaSon/pull/7)) và chạy review Newman toàn nhóm.
- **Kết quả đạt được / Lỗi phát hiện:** `26 Pass / 4 Fail / 0 Blocked` (`79` kịch bản) — phát hiện `4` lỗi (`BUG-005..008`): logout không thu hồi `accessToken` (`BUG-005`), cập nhật địa chỉ gắn sai `ward_code` khác quận cha (`BUG-006`), `GET /api/shop/{id}` lộ thông tin Buyer (`BUG-007`), tạo hội thoại với `avatar = null` crash `500` (`BUG-008`).
- **Kiểm chứng / Tồn đọng:** Đạt Newman trên seed sạch; chuyển `4` lỗi sang `3` Bug ticket Sprint 02 (`KCPM-12, 13, 14`).

### TV2 · Trần Thị Thanh Thơ *(`KCPM-5` · 1/1 Done)*
- **Phạm vi & PR:** Kiểm thử `30` API thuộc `02, 09, 12` (Sản phẩm, Cửa hàng, Facebook — `42` request) tại [PR #4](https://github.com/nhanhehehe/HoaQuaSon/pull/4).
- **Kết quả đạt được / Lỗi phát hiện:** `27 Pass / 3 Fail / 0 Blocked` — phát hiện `7` lỗi (`BUG-009..015`), nổi bật là lỗ hổng **Critical IDOR** (`BUG-013` — Seller khác sửa được sản phẩm ở `PUT /api/user/products/{id}`), thiếu validate giá/lô hàng (`BUG-009..012`) và phân quyền + lỗi serialize Hibernate ở `GET /api/interactions/product/{id}` (`BUG-014..015`).
- **Kiểm chứng / Tồn đọng:** Đã dọn `10` đường dẫn ảnh local ở [PR #7](https://github.com/nhanhehehe/HoaQuaSon/pull/7); OAuth/đăng bài Facebook thật ghi nhận giới hạn thiếu App key; chuyển `7` lỗi sang `3` Bug ticket Sprint 02 (`KCPM-15, 16, 17`).

### TV3 · Phan Văn Tiến *(`KCPM-6` · 1/1 Done)*
- **Phạm vi & PR:** Kiểm thử `34` API thuộc `08, 10` (Đánh giá, Đổi trả, Quản trị Admin — `125` kịch bản + `46` request dựng đơn hàng COD hoàn tất) tại [PR #3](https://github.com/nhanhehehe/HoaQuaSon/pull/3).
- **Kết quả đạt được / Lỗi phát hiện:** `23 Pass / 11 Fail / 0 Blocked` — phát hiện `10` lỗi (`BUG-016..025`): lỗi chuỗi `"GET"` trong `SecurityConfig` khiến 4 API Review thiếu JWT trả `400` thay `401` (`BUG-016`), `refundAmount` âm (`BUG-018`), Seller tự `FINISHED` đơn (`BUG-020`), duyệt/nộp đè hồ sơ Seller sai quy trình (`BUG-022, 025`) và sai lệch contract Admin (`BUG-017, 019, 021, 023, 024`).
- **Kiểm chứng / Tồn đọng:** Đạt Newman trên seed sạch; chuyển `10` lỗi sang `3` Bug ticket Sprint 02 (`KCPM-9, 18, 19`).

### TV4 · Bùi Đình Hải *(`KCPM-7` · 1/1 Done)*
- **Phạm vi & PR:** Kiểm thử `29` API thuộc `05, 06, 07` (Đơn hàng, Thanh toán COD/VNPay/MoMo, Hóa đơn, Voucher, Vận chuyển GHN Staging — `151` assertions) tại [PR #6](https://github.com/nhanhehehe/HoaQuaSon/pull/6).
- **Kết quả đạt được / Lỗi phát hiện:** `21 Pass / 6 Fail / 2 Blocked` — phát hiện `4` lỗi (`BUG-026..029`): Buyer tạo được voucher (`BUG-029` · High Security), callback/IPN MoMo bị chặn `401` (`BUG-027`), đọc đơn trả `orderNumber: null` (`BUG-026`), và tạo trùng hóa đơn COD lộ lỗi SQL PostgreSQL (`BUG-028`).
- **Kiểm chứng / Tồn đọng:** `2` API Blocked (`API-PAY-02` thiếu key MoMo Sandbox, `API-PAY-09` bị chặn dây chuyền do `BUG-028`); chuyển `4` lỗi sang `3` Bug ticket Sprint 02 (`KCPM-20, 21, 22`).

### TV5 · Phan Quang Huy *(`KCPM-8` · 1/1 Done)*
- **Phạm vi & PR:** Kiểm thử `35` API thuộc `11-extensions` (`97` kịch bản) kèm 2 profile Docker `ai` và `livestream` tại [PR #5](https://github.com/nhanhehehe/HoaQuaSon/pull/5).
- **Kết quả đạt được / Lỗi phát hiện:** `27 Pass / 4 Fail / 4 Blocked` — phát hiện `4` lỗi (`BUG-001..004`): nhật ký canh tác trả `imageUrl: null` (`BUG-001`), lọt xác thực sinh QR & sai mã lỗi TrustScore do `SecurityConfig` (`BUG-002`), đặt hàng livestream chỉ thêm giỏ không tạo đơn (`BUG-003`), và `MulterError` trả HTML `500` (`BUG-004`).
- **Kiểm chứng / Tồn đọng:** `4` API Blocked (`API-TRACE-06, 07` chặn dây chuyền do `BUG-001`; `API-AI-05, 06` thiếu key Groq/OpenRouter); chuyển `4` lỗi sang `2` Bug ticket Sprint 02 (`KCPM-23, 24`).

---

## 6. Sai lệch, Rủi ro & Tồn đọng chuyển tiếp (*Variances, Risks & Carry-over*)

| Mã / Vấn đề | Phân loại | Mô tả & Nguyên nhân | Mức ảnh hưởng | Phương án xử lý ở Sprint 02 |
| :--- | :---: | :--- | :---: | :--- |
| `BUG-001..029` (`29` lỗi) | `Defect` | Lỗi bảo mật (IDOR, `SecurityConfig`, phân quyền Buyer/Admin) và nghiệp vụ phát hiện trên code gốc đóng băng. | `High` | Chuyển toàn bộ thành **`14` Bug ticket** trên `KCPM Sprint 2`, ưu tiên vá Critical/High trước rồi hồi quy Newman. |
| `API-TRACE-06, 07` & `API-PAY-09` (`3` API) | `Blocked (Nội bộ)` | Bị chặn dây chuyền bởi `BUG-001` (không lưu được ảnh nhật ký) và `BUG-028` (lỗi trùng hóa đơn COD). | `Medium` | Tự động mở chặn và kiểm chứng lại ngay sau khi sửa `KCPM-23` và `KCPM-22` ở Sprint 02. |
| `API-PAY-02`, `API-AI-05, 06` (`3` API) & tích hợp FB/OCOP/VNPay | `Env Limit` | Thiếu khóa Sandbox/API key thương mại bên thứ ba (`MoMo`, `Groq`, `OpenRouter`, `Facebook Graph API`) hoặc phụ thuộc trang `ocop.gov.vn`. | `Low` | Tách riêng khỏi lỗi phần mềm; duy trì kiểm thử luồng xử lý lỗi/mô phỏng cục bộ. |
| Thiếu đồng nhất báo cáo cá nhân Confluence | `Process` | Tạo trang `TEST:`/`BUG:` riêng lẻ gây thiếu trang (TV4) và lỗi gõ nhầm tiêu đề (`KCMP-8`). | `Low` | Từ Sprint 02 chuyển sang báo cáo tập trung qua **comment Jira ticket**; Nhóm trưởng tổng hợp 1 đầu mối lên Confluence. |

---

## 7. Minh chứng (*Evidence*) & Kế hoạch Sprint tiếp theo (`Sprint 02`)

### 7.1. Danh mục minh chứng đối chiếu
- **GitHub Release & PR:** [Release PR #9](https://github.com/nhanhehehe/HoaQuaSon/pull/9) (`develop @ 5566243` → `main @ fdacbe8`) · 5 PR kiểm thử [#2](https://github.com/nhanhehehe/HoaQuaSon/pull/2), [#3](https://github.com/nhanhehehe/HoaQuaSon/pull/3), [#4](https://github.com/nhanhehehe/HoaQuaSon/pull/4), [#5](https://github.com/nhanhehehe/HoaQuaSon/pull/5), [#6](https://github.com/nhanhehehe/HoaQuaSon/pull/6) · PR dọn path [#7](https://github.com/nhanhehehe/HoaQuaSon/pull/7).
- **Jira:** `KCPM Sprint 1` (Epic `KCPM-3`) — `5/5` Task `KCPM-4..8` trạng thái `Done`.
- **Confluence:** [Page 05 — Báo cáo kiểm thử API](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22609951) · [Page 06 — Báo cáo lỗi phần mềm](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22675460) · [Page 04 — Hướng dẫn môi trường kiểm thử](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22609926).

### 7.2. Kế hoạch & Phân công dự kiến cho Sprint 02 (Sửa lỗi Backend, SonarQube CI & Hồi quy)

| Thành viên | Mục tiêu & Đầu việc dự kiến | Tiêu chí hoàn thành (DoD) |
| :--- | :--- | :--- |
| **TV1 · Nhân** | Tích hợp **SonarQube Cloud + GitHub Actions** (`KCPM-11`); sửa `BUG-005..008` (`KCPM-12, 13, 14`) và nhóm lỗi bảo mật SonarQube tương ứng; điều phối review & hồi quy toàn nhóm. | CI quét tự động cả 3 service; `4/4` lỗi API Pass; hồi quy sạch trên Docker/Newman. |
| **TV2 · Thơ** | Sửa `BUG-009..015` (`KCPM-15, 16, 17` — ưu tiên chặn Critical IDOR) và nhóm lỗi SonarQube module Product. | Chặn triệt để IDOR (`403`); `7/7` lỗi API Pass; `0` lỗi mới SonarQube PR. |
| **TV3 · Tiến** | Sửa `BUG-016..025` & `BUG-002` (`KCPM-9, 18, 19` — ưu tiên vá gốc `SecurityConfig`) và nhóm lỗi SonarQube module Admin/Storage. | Vá sạch trục `SecurityConfig` (`401` chuẩn); `10/10` lỗi API Pass; có kiểm thử tự động/hồi quy. |
| **TV4 · Hải** | Sửa `BUG-026..029` (`KCPM-20, 21, 22` — MoMo `permitAll`, chặn Buyer tạo voucher, `orderNumber` & trùng hóa đơn) và nhóm lỗi SonarQube module Order/Trust. | `4/4` lỗi API Pass; mở chặn `API-PAY-09`; `0` lỗi mới SonarQube PR. |
| **TV5 · Huy** | Sửa `BUG-001, 003, 004` (`KCPM-23, 24` — ảnh nhật ký canh tác, đơn livestream thật, `MulterError` JSON) và nhóm lỗi SonarQube Gateway/FastAPI. | Mở chặn `API-TRACE-06, 07`; tạo đơn livestream thật trong DB; `0` lỗi mới SonarQube PR. |
