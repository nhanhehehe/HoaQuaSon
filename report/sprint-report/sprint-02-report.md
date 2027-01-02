# Báo cáo Tiến độ Sprint 02 — Sửa lỗi Backend, Tích hợp SonarQube & Kiểm thử Hồi quy (Dự án Hoa Quả Sơn)

## Thông tin chung

- **Dự án / Môn học:** Hoa Quả Sơn — Kiểm chứng Phần mềm (`KCPM`)
- **Nhóm thực hiện:** 5 thành viên (TV1 · Nhân, TV2 · Trần Thị Thanh Thơ, TV3 · Phan Văn Tiến, TV4 · Bùi Đình Hải, TV5 · Phan Quang Huy)
- **Thời gian Sprint:** `29/12/2026` – `02/01/2027` *(tạo backlog `28/12/2026`, chốt & phát hành `main` ngày `02/01/2027`)* · **Ngày chốt báo cáo:** `02/01/2027`
- **Mục tiêu Sprint (*Sprint Goal*):** Tích hợp phân tích tĩnh **SonarQube Cloud + GitHub Actions** cho toàn bộ Backend, khắc phục `29` lỗi API đã phát hiện ở Sprint 01 (`BUG-001..029`) cùng các lỗi bảo mật/độ tin cậy nghiêm trọng từ SonarQube (`KCPM-25..29`), vượt qua kiểm thử hồi quy JUnit + Docker/Newman và chốt phát hành `develop → main`.
- **Môi trường & Công cụ:** Docker Compose (`docker-compose.testing.yml` với 3 service `spring-service`, `gateway`, `fastapi-service`); dữ liệu seed sạch (`5|12|4`); **JUnit 5 / MockMvc (`22` tests)**; **Postman / Newman (`13` collections)**; **SonarQube Cloud + GitHub Actions**.
- **Kho mã nguồn & Tài liệu liên kết:**
  - **GitHub:** [HoaQuaSon](https://github.com/nhanhehehe/HoaQuaSon) — baseline `fdacbe8` / Sonar baseline `05d663d` → `develop @ 814b388` → `main @ 789bf42` ([Release PR #31](https://github.com/nhanhehehe/HoaQuaSon/pull/31))
  - **Jira:** Project `KCPM` · Epic `KCPM-10` · Sprint `KCPM Sprint 2`
  - **Confluence:** [Page 02 SRS v1.1](https://bengame2006.atlassian.net/wiki/spaces/K/pages/21430460) · [Page 05 API Test](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22609951) · [Page 06 Defect Report](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22675460) · [Page 06.1 SonarQube](https://bengame2006.atlassian.net/wiki/spaces/K/pages/26640524) · [W-Meeting Sprint 02](https://bengame2006.atlassian.net/wiki/spaces/K/pages/28213320)

---

## 1. Đầu vào Sprint (*Inputs / Entry Criteria*)

- **Tài liệu & Mốc nguồn đầu vào:**
  - Đầu ra Sprint 01: `29` lỗi Backend API đã xác minh (`BUG-001..029` tại Page `06`), nhánh `main @ fdacbe8` (`28/12/2026`).
  - Baseline phân tích tĩnh **SonarQube Cloud** thiết lập đầu Sprint 02 tại commit `05d663d` ([PR #10](https://github.com/nhanhehehe/HoaQuaSon/pull/10) · `28/12/2026`): **`238` open issues** (`7` Bugs thật — Reliability **`E`**, `25` Vulnerabilities — Security **`E`**, `206` Code Smells — Maintainability **`A`**, Duplications `4,0%`).
- **Môi trường & Dữ liệu kiểm thử đầu vào:**
  - Cụm Docker kiểm thử `hqs-testing` hoạt động đầy đủ 3 service Backend và hạ tầng phụ trợ, dữ liệu seed sạch `5|12|4` kèm quy trình snapshot/rollback.
- **Phạm vi & Backlog cam kết đầu Sprint:**
  - Tổng **`20` ticket** trên `KCPM Sprint 2` (Epic `KCPM-10`): **`1` Task CI SonarQube** (`KCPM-11`) + **`14` Bug ticket** gom `29` lỗi API Sprint 01 (`KCPM-9, KCPM-12..24`) + **`5` Bug ticket** xử lý `30` lỗi bảo mật/độ tin cậy SonarQube (`KCPM-25..29`).

---

## 2. Kết quả mong muốn & Tiêu chí nghiệm thu (*DoD / Exit Criteria*)

### 2.1. Tiêu chí chung bắt buộc
- [x] **Git Flow & Bảo mật:** 100% sửa lỗi trên nhánh riêng (`fix/KCPM-*`, `chore/*`), không commit trực tiếp lên `develop`/`main`, không lọt secret hay dữ liệu local vào Git.
- [x] **Review chéo & CI:** Toàn bộ `20` PR merged vào `develop` đều qua review code theo **5 đợt (Wave 1–5)** tránh xung đột file dùng chung (`SecurityConfig.java`, `ProductServiceImpl.java`, `FarmingJournalController.java`, `livestream.js`) và đạt xanh `Build & Scan Backend` (`0` new Bugs / `0` new Vulnerabilities trên SonarCloud PR).
- [x] **Kiểm chứng thực tế:** Chạy `mvnw test` (**22/22 PASS**), rebuild Docker cả 3 service, kiểm thử trực tiếp + hồi quy Newman `13` collections trên dữ liệu sạch và rollback DB về `5|12|4` sau từng đợt.
- [x] **Đồng bộ 3 kênh:** Đã đồng bộ số liệu khớp giữa GitHub (`develop @ 814b388` → `main @ 789bf42`), Jira (`18/20` Done, `2` chuyển Backlog) và Confluence (`Page 05`, `Page 06`, `Page 06.1`, `W-Meeting Sprint 02`).

### 2.2. Tiêu chí đặc thù của Sprint 02
- [x] **SonarQube Cloud `develop` đạt Triple `A`:** Security **`E → A`** (`0` Vulnerabilities), Reliability **`E → A`** (`0` Bugs — vượt mục tiêu ban đầu hạng `C`), Maintainability giữ **`A`**.
- [ ] **Khắc phục trọn `29/29` lỗi API Sprint 01:** Đạt **`27 / 29` (`93,1%`)** và mở chặn thành công `API-TRACE-06, 07` và `API-PAY-09`; còn `2` ticket của TV4 (`KCPM-20`, `KCPM-21`) chưa kịp nộp PR trong timebox Sprint 02 nên chuyển tiếp sang Backlog Sprint 03.

---

## 3. Bảng phân công & Tỉ lệ hoàn thành theo thành viên

- **Tổng kết tiến độ toàn team:** **`18 / 20` ticket Done (`90,0%`)** · **`20` PR đã merge vào `develop`** (`18` PR ticket + `2` PR chore `#11`, `#22`; chốt [Release PR #31](https://github.com/nhanhehehe/HoaQuaSon/pull/31) lên `main`) · **`2` ticket chuyển Backlog** (`KCPM-20`, `KCPM-21`) · **Đánh giá Sprint Goal:** **Đạt cơ bản (vượt mục tiêu SonarQube Triple `A`, đạt `93,1%` lỗi API Sprint 01)**.

| Thành viên | Công việc & Ticket được giao | Done / Giao | Tỉ lệ (%) | PR đã merge | Tồn đọng (Carry-over) |
| :--- | :--- | :---: | :---: | :--- | :--- |
| **TV1 · Nhân** *(Nhóm trưởng)* | `KCPM-11` (CI Sonar), `KCPM-12, 13, 14` (`4` lỗi API), `KCPM-25` (`9` lỗi Sonar) + review/verify 5 đợt & release | **5 / 5** | **100%** | [#10](https://github.com/nhanhehehe/HoaQuaSon/pull/10), [#21](https://github.com/nhanhehehe/HoaQuaSon/pull/21), [#23](https://github.com/nhanhehehe/HoaQuaSon/pull/23), [#24](https://github.com/nhanhehehe/HoaQuaSon/pull/24), [#25](https://github.com/nhanhehehe/HoaQuaSon/pull/25) *(+ chore [#11](https://github.com/nhanhehehe/HoaQuaSon/pull/11), [#22](https://github.com/nhanhehehe/HoaQuaSon/pull/22))* | Không |
| **TV2 · Trần Thị Thanh Thơ** | `KCPM-15, 16, 17` (`7` lỗi API gồm Critical IDOR), `KCPM-26` (`3` lỗi Sonar Path Traversal/OTP) | **4 / 4** | **100%** | [#17](https://github.com/nhanhehehe/HoaQuaSon/pull/17), [#18](https://github.com/nhanhehehe/HoaQuaSon/pull/18), [#19](https://github.com/nhanhehehe/HoaQuaSon/pull/19), [#20](https://github.com/nhanhehehe/HoaQuaSon/pull/20) | Không |
| **TV3 · Phan Văn Tiến** | `KCPM-9, 18, 19` (`10` lỗi API + trục `SecurityConfig`), `KCPM-27` (`10` lỗi Sonar) + `22` JUnit/MockMvc test | **4 / 4** | **100%** | [#27](https://github.com/nhanhehehe/HoaQuaSon/pull/27), [#28](https://github.com/nhanhehehe/HoaQuaSon/pull/28), [#29](https://github.com/nhanhehehe/HoaQuaSon/pull/29), [#30](https://github.com/nhanhehehe/HoaQuaSon/pull/30) | Không |
| **TV4 · Bùi Đình Hải** | `KCPM-20, 21, 22` (`4` lỗi API), `KCPM-28` (`2` lỗi Sonar) | **2 / 4** | **50%** | [#12](https://github.com/nhanhehehe/HoaQuaSon/pull/12), [#13](https://github.com/nhanhehehe/HoaQuaSon/pull/13) | **`KCPM-20`** (`BUG-027`), **`KCPM-21`** (`BUG-029`) |
| **TV5 · Phan Quang Huy** | `KCPM-23, 24` (`4` lỗi API), `KCPM-29` (`6` lỗi Sonar trên Java/Node/Python) | **3 / 3** | **100%** | [#14](https://github.com/nhanhehehe/HoaQuaSon/pull/14), [#15](https://github.com/nhanhehehe/HoaQuaSon/pull/15), [#16](https://github.com/nhanhehehe/HoaQuaSon/pull/16) | Không |
| **Tổng cộng** | **`20` ticket (`1` CI + `14` Bug API + `5` Bug Sonar)** | **18 / 20** | **90,0%** | **18 PR ticket + 2 PR chore (+ #31 release)** | **2 ticket (`KCPM-20, 21`)** |

---

## 4. Chỉ số & Kết quả trọng tâm của Sprint

### 4.1. Hạ tầng CI/CD & Quy trình kiểm soát chất lượng
- **Tích hợp SonarQube Cloud + GitHub Actions (`KCPM-11` · [PR #10](https://github.com/nhanhehehe/HoaQuaSon/pull/10)):** Quét tự động trên mọi PR và push vào `develop`/`main` cho cả 3 service Backend (`17.091` LOC: `Ecommerce` Java 17 kèm bytecode cho Taint Analysis, `services/gateway` Node.js, `services/fastapi-service` Python 3.10 + Dockerfile); loại trừ 26 file prototype không chạy runtime trong `ai-service/`.
- **Merge theo 5 đợt & Kiểm chứng hồi quy:** Gom PR theo bản đồ file trùng để giảm xung đột, xác nhận **0 issue mới** trên từng PR trước khi merge, sau mỗi đợt chạy `mvnw test` + rebuild Docker + live/Newman verification + rollback DB sạch (`5|12|4`).

### 4.2. Tổng hợp thực thi kiểm thử & hồi quy (*Test Execution Summary*)

| Hạng mục kiểm thử | Phạm vi & Công cụ | Tổng số | Pass | Fail | Blocked | Tỉ lệ Pass (%) | Ghi chú |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Sửa lỗi API Sprint 01** | `29` lỗi `BUG-001..029` (Live Docker + Newman `13` collections) | `29` | **`27`** | `2`* | `0` | **`93,1%`** | Mở chặn `API-TRACE-06, 07` và `API-PAY-09`; còn `BUG-027, 029` chuyển S3 |
| **Xử lý lỗi SonarQube** | `5` ticket `KCPM-25..29` (`30` target issues trên 3 service) | `30` | **`30`** | `0` | `0` | **`100%`** | Xác nhận sạch trên `develop @ 814b388` (Triple `A`) |
| **Unit / MockMvc Test (Java)** | `mvnw test` (`KCPM18*Test`, `KCPM27*Test` trong `Ecommerce`) | `22` | **`22`** | `0` | `0` | **`100%`** | Chạy tự động sau mỗi đợt merge (`0` failure, `0` error) |
| **Kiểm thử trực tiếp theo đợt** | Live API verification Đợt 2 (`11`), Đợt 3 (`14`), Đợt 4 (`13`), Đợt 5 (`11`) | `49` | **`49`** | `0` | `0` | **`100%`** | Đã đối chiếu DB thực tế & rollback sạch `5|12|4` |

*\*2 lỗi API chưa sửa trong thời gian Sprint 02 tương ứng đúng 2 ticket Carry-over `KCPM-20` (`BUG-027`) và `KCPM-21` (`BUG-029`).*

### 4.3. Tổng hợp lỗi API Sprint 01 theo mức độ (*Defect Summary — Page 06*)

| Mức độ (Severity) | Tồn đầu Sprint 02 | Phát hiện mới | Đã sửa & xác minh | Chuyển Sprint 03 |
| :--- | :---: | :---: | :---: | :---: |
| **Critical** | `1` | `0` | **`1`** (`100%`) | `0` |
| **High** | `16` | `0` | **`14`** (`87,5%`) | **`2`** (`BUG-027`, `BUG-029`) |
| **Medium** | `9` | `0` | **`9`** (`100%`) | `0` |
| **Low** | `3` | `0` | **`3`** (`100%`) | `0` |
| **Tổng cộng** | **`29`** | **`0`** | **`27` (`93,1%`)** | **`2` (`6,9%`)** |

### 4.4. Đối chiếu chất lượng SonarQube Cloud (*Trước / Sau Sprint 02*)

| Chỉ số SonarQube Cloud (`develop`) | Baseline (`05d663d` · 28/12/2026) | Cuối Sprint 02 (`814b388` · 02/01/2027) | Thay đổi |
| :--- | :---: | :---: | :---: |
| **Quality Gate (`develop`)** | `Passed` | **`Passed`** | Ổn định (`0` issue mới) |
| **Tổng Open Issues** | `238` | **`201`** | **`-37` (`-15,5%`)** |
| **Security Rating / Vulnerabilities** | **E** · `25` | **A** · **`0`** | **`-100%` (`E → A`)** |
| **Reliability Rating / Bugs** | **E** · `7` Bugs thật | **A** · **`0`** | **`-100%` (`E → A`, vượt mục tiêu `C`)** |
| **Maintainability Rating / Code Smells** | **A** · `206` | **A** · **`201`** | **`-5`** (`0` Blocker · `0` Critical · `0` Minor) |
| **Phân bố theo 3 Service** | `Ecommerce: 224` · `fastapi: 11` · `gateway: 3` | `Ecommerce: 200` · `fastapi: 1` · `gateway: 0` | Giảm đều cả 3 service |
| **Coverage (%)** | `0,0%` | `0,0%` | Chưa gắn JaCoCo/Jest/Pytest (kế hoạch Sprint 03) |
| **Duplications (%)** | `4,0%` | **`3,4%`** | **`-0,6%`** |

*(Chi tiết từng rule, `4` mục đánh dấu Accepted theo thiết kế SRS và ảnh chụp Before/After lưu tại [Page 06.1](https://bengame2006.atlassian.net/wiki/spaces/K/pages/26640524).)*

---

## 5. Chi tiết đóng góp & Kết quả kiểm chứng theo từng thành viên

### TV1 · Nhân *(Nhóm trưởng — `KCPM-11, 12, 13, 14, 25` · 5/5 Done)*
- **Phạm vi & PR:** Dựng CI SonarQube Cloud ([PR #10](https://github.com/nhanhehehe/HoaQuaSon/pull/10), [#11](https://github.com/nhanhehehe/HoaQuaSon/pull/11)), sửa `4` lỗi API & `9` lỗi SonarQube ([PR #21](https://github.com/nhanhehehe/HoaQuaSon/pull/21), [#23](https://github.com/nhanhehehe/HoaQuaSon/pull/23), [#24](https://github.com/nhanhehehe/HoaQuaSon/pull/24), [#25](https://github.com/nhanhehehe/HoaQuaSon/pull/25)), chuẩn hóa Newman ([PR #22](https://github.com/nhanhehehe/HoaQuaSon/pull/22)), điều phối review/merge 5 đợt và phát hành [PR #31](https://github.com/nhanhehehe/HoaQuaSon/pull/31).
- **Kết quả đạt được / Lỗi xử lý:** Thu hồi `accessToken` qua Redis blacklist khi logout (`KCPM-12`); ràng buộc cấp cha địa giới + mã GHN và chặn lộ Buyer ở `/api/shop/{id}` (`KCPM-13`); sửa `NullPointerException` khi `avatar = null` (`KCPM-14`); chuyển OTP sang `SecureRandom` và gia cố Dockerfile FastAPI non-root/read-only + `requirements.lock.txt` (`KCPM-25`).
- **Kiểm chứng / Tồn đọng:** `4/4` lỗi API và `9/9` lỗi SonarQube PASS, hồi quy `4` collection TV1 + Docker FastAPI uid `app` đạt yêu cầu; không có tồn đọng.

### TV2 · Trần Thị Thanh Thơ *(`KCPM-15, 16, 17, 26` · 4/4 Done)*
- **Phạm vi & PR:** Sửa `7` lỗi API và `3` lỗi SonarQube module Product/Interaction qua [PR #17](https://github.com/nhanhehehe/HoaQuaSon/pull/17), [#18](https://github.com/nhanhehehe/HoaQuaSon/pull/18), [#19](https://github.com/nhanhehehe/HoaQuaSon/pull/19), [#20](https://github.com/nhanhehehe/HoaQuaSon/pull/20).
- **Kết quả đạt được / Lỗi xử lý:** Chặn triệt để lỗ hổng **Critical IDOR** khi sửa sản phẩm (`KCPM-15`); validate giá `> 0`, tồn kho không âm, `batchId` hợp lệ và trả `403` cho Buyer (`KCPM-16`); giới hạn quyền `ADMIN` & trả DTO sạch cho `/api/interactions/product/{id}` (`KCPM-17`); vá 2 lỗ hổng Blocker Path Traversal upload ảnh sản phẩm và tái sử dụng `SecureRandom` (`KCPM-26`).
- **Kiểm chứng / Tồn đọng:** Live Docker verification Đợt 2–3 đạt `100%` (`14/14` case Đợt 3 PASS), SonarCloud `develop` về **`0` Bugs (`Reliability = A`)**; không có tồn đọng.

### TV3 · Phan Văn Tiến *(`KCPM-9, 18, 19, 27` · 4/4 Done)*
- **Phạm vi & PR:** Sửa `10` lỗi API (gồm trục `SecurityConfig`) và `10` lỗi SonarQube qua [PR #27](https://github.com/nhanhehehe/HoaQuaSon/pull/27), [#28](https://github.com/nhanhehehe/HoaQuaSon/pull/28), [#29](https://github.com/nhanhehehe/HoaQuaSon/pull/29), [#30](https://github.com/nhanhehehe/HoaQuaSon/pull/30).
- **Kết quả đạt được / Lỗi xử lý:** Sửa chuỗi `"GET"` → `HttpMethod.GET` trong `SecurityConfig.java` (`KCPM-9`); chặn `refundAmount` âm/vượt đơn, mở quyền `ADMIN` xem Return và chặn Seller tự `FINISHED` (`KCPM-18`); siết state-machine duyệt/nộp lại hồ sơ Seller (`409`), validate `limit` `[1..100]` và trả `404` cho OCOP (`KCPM-19`); vá trọn `10/10` lỗi SonarQube trên `R2StorageServiceImpl`, `StorageService`, `OcopRegistryService` (`KCPM-27`).
- **Kiểm chứng / Tồn đọng:** Đóng góp **`22` JUnit/MockMvc test (`22/22 PASS`)** + live verification Đợt 1, 2, 5 đạt `100%`; không có tồn đọng.

### TV4 · Bùi Đình Hải *(`KCPM-22, 28` Done · `KCPM-20, 21` Carry-over · 2/4 Done)*
- **Phạm vi & PR:** Sửa `2` lỗi API (`BUG-026, 028`) và `2` lỗi SonarQube qua [PR #12](https://github.com/nhanhehehe/HoaQuaSon/pull/12), [#13](https://github.com/nhanhehehe/HoaQuaSon/pull/13).
- **Kết quả đạt được / Lỗi xử lý:** Ánh xạ đủ `orderNumber` trong `OrderMapper` khi đọc đơn, bắt trùng hóa đơn COD trả `409 Conflict` sạch không lộ lỗi SQL và mở chặn `API-PAY-09` (`KCPM-22`); sửa lỗi Blocker `@Transactional` self-invocation ở `TrustScoreServiceImpl` và file tạm an toàn ở `StoryMediaMetadataService` (`KCPM-28`).
- **Kiểm chứng / Tồn đọng:** Đợt 1 xác minh đạt `100%`; **`2` ticket `KCPM-20` (`BUG-027`) và `KCPM-21` (`BUG-029`)** chưa kịp nộp PR trước mốc đóng Sprint 02 nên chuyển tiếp sang Backlog ưu tiên đầu Sprint 03.

### TV5 · Phan Quang Huy *(`KCPM-23, 24, 29` · 3/3 Done)*
- **Phạm vi & PR:** Sửa `4` lỗi API và `6` lỗi SonarQube trên cả 3 service Java/Node/Python qua [PR #14](https://github.com/nhanhehehe/HoaQuaSon/pull/14), [#15](https://github.com/nhanhehehe/HoaQuaSon/pull/15), [#16](https://github.com/nhanhehehe/HoaQuaSon/pull/16).
- **Kết quả đạt được / Lỗi xử lý:** Lưu ảnh nhật ký canh tác theo `UPLOAD_DIR` tuyệt đối có whitelist định dạng — mở chặn `API-TRACE-06, 07` (`KCPM-23`); sửa checkout livestream tạo đơn hàng thật (`createBuyNowOrder`, trả `orderId`, `409` khi hết hàng) và chuẩn hóa JSON error handler cho `MulterError` ở Gateway (`KCPM-24`); vá Path Traversal, API Traversal & Log Injection (`livestream.js`) và default `= None` Pydantic (`models.py`) (`KCPM-29`).
- **Kiểm chứng / Tồn đọng:** Rebuild đủ 3 Docker service & kiểm chứng live Đợt 4 đạt `13/13 PASS`, đưa SonarCloud `develop` đạt **Triple `A` (`0` Bugs / `0` Vulns)**; không có tồn đọng.

---

## 6. Sai lệch, Rủi ro & Tồn đọng chuyển tiếp (*Variances, Risks & Carry-over*)

| Mã Ticket / Vấn đề | Phân loại | Mô tả & Nguyên nhân | Mức ảnh hưởng | Phương án xử lý ở Sprint 03 |
| :--- | :---: | :--- | :---: | :--- |
| `KCPM-20` (`BUG-027`) & `KCPM-21` (`BUG-029`) | `Carry-over` | TV4 chưa kịp nộp PR trước giờ chốt Sprint 02 (`02/01/2027`); 2 lỗi MoMo `permitAll` và chặn Buyer tạo voucher được chuyển về Backlog. | `High` | TV4 nộp PR và ưu tiên review/merge dứt điểm trong **2 ngày đầu Sprint 03** để đóng trọn `29/29` bug API Sprint 01. |
| `new_coverage = 0,0% < 80%` trên SonarCloud PR | `Quality Gate` | Workflow CI Sprint 02 mới chạy biên dịch + phân tích tĩnh, chưa tích hợp chạy test và đẩy báo cáo coverage (`JaCoCo / LCOV / pytest-cov`). | `Medium` | Tích hợp xuất báo cáo coverage vào `.github/workflows/sonar.yml` và mở rộng Unit Test cả 3 service ở Sprint 03. |
| `API-PAY-08` assertion cũ & JWT blacklist khi chạy chuỗi Newman | `Test Suite` | Collection `06` còn assertion cũ đòi `200` (code mới trả `409` đúng SRS); chạy `01-auth` logout trước `02..12` làm thu hồi `buyer01Token` dùng chung. | `Low` | TV1 cập nhật assertion `API-PAY-08 → 409` và tách làm mới token trong runner Newman đầu Sprint 03. |
| `200` Code Smell `java:S6813` (`@Autowired`) | `Tech Debt` | Nợ kỹ thuật sẵn có từ codebase gốc (mức Major, không chặn chức năng hay bảo mật; Maintainability vẫn hạng `A`). | `Low` | Giữ theo dõi; refactor dần sang constructor injection sau khi có lưới an toàn Unit Test. |

---

## 7. Minh chứng (*Evidence*) & Kế hoạch Sprint tiếp theo (`Sprint 03`)

### 7.1. Danh mục minh chứng đối chiếu
- **GitHub Release & PR:** [Release PR #31](https://github.com/nhanhehehe/HoaQuaSon/pull/31) (`develop @ 814b388` → `main @ 789bf42`) · `20` PR đã merge vào `develop` (`#10..#25`, `#27..#30`).
- **Jira:** `KCPM Sprint 2` (Epic `KCPM-10`) — `18/20` Done (`90%`), `2` Carry-over (`KCPM-20, 21`).
- **Confluence & Ảnh chụp:** [Page 06.1 — Báo cáo SonarQube (ảnh Before / After Triple A)](https://bengame2006.atlassian.net/wiki/spaces/K/pages/26640524) · [W-Meeting Sprint 02 (ảnh họp Google Meet 02/01/2027)](https://bengame2006.atlassian.net/wiki/spaces/K/pages/28213320) · [Page 05](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22609951) · [Page 06](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22675460).

### 7.2. Kế hoạch & Phân công dự kiến cho Sprint 03 (Unit Test, Coverage & Hoàn tất tồn đọng)

| Thành viên | Mục tiêu & Đầu việc dự kiến | Tiêu chí hoàn thành (DoD) |
| :--- | :--- | :--- |
| **TV4 · Hải** | Hoàn tất `KCPM-20` (MoMo `permitAll`) & `KCPM-21` (chặn Buyer tạo voucher `403`) trong 2 ngày đầu; viết Unit Test cho Order/Voucher/Invoice. | Đóng trọn `29/29` lỗi API Sprint 01; PR pass CI/Sonar `0` lỗi mới & coverage đạt chuẩn. |
| **TV1 · Nhân** | Gắn **JaCoCo / Jest LCOV / pytest-cov** vào `.github/workflows/sonar.yml`; viết Unit Test Auth/JWT/Message; chuẩn hóa assertion Newman (`API-PAY-08 → 409`, token refresh). | SonarCloud hiển thị `% Coverage` thực tế cả 3 service; Quality Gate PR đạt xanh (`>= 80%`). |
| **TV2 · Thơ** | Viết Unit / MockMvc Test cho `ProductServiceImpl` (IDOR, validation, upload) và `UserInteractionController`. | Toàn bộ test pass trên CI; coverage module Product/Interaction `>= 80%`. |
| **TV3 · Tiến** | Mở rộng `22` JUnit/MockMvc test sang `SellerApplicationServiceImpl`, `AdminAnalyticsController`, `SecurityConfig`. | Toàn bộ luồng Seller/Admin/Return chạy xanh tự động trên CI, coverage `>= 80%`. |
| **TV5 · Huy** | Viết Unit Test cho `FarmingJournalController` (JUnit), `livestream.js`/`upload.js` (Jest), `models.py`/routers (pytest). | Cả 3 ngôn ngữ Java/Node/Python xuất coverage về SonarCloud, `0` lỗi mới. |
