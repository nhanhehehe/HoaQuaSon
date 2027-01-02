# Biên bản Họp tuần (W-Meeting) — Chốt Sprint 02 & Kế hoạch Sprint 03 (`02/01/2027`)

## Thông tin buổi họp

- **Dự án / Môn học:** Hoa Quả Sơn — Kiểm chứng Phần mềm (`KCPM`)
- **Tuần / Sprint:** Chốt `Sprint 02` (`KCPM Sprint 2`) → Khởi động `Sprint 03`
- **Thời gian:** Sáng `02/01/2027` *(kết thúc lúc `10:05`)*
- **Hình thức:** Họp trực tuyến qua **Google Meet** (`tcn-cwqb-env`) · **Chủ trì:** TV1 · Nhân *(Nhóm trưởng)* · **Thư ký:** TV1 · Nhân
- **Điểm danh (`5 / 5` thành viên):**
  - **Có mặt (`5`):** TV1 · Nhân, TV2 · Trần Thị Thanh Thơ, TV3 · Phan Văn Tiến, TV4 · Bùi Đình Hải, TV5 · Phan Quang Huy *(xác nhận chốt nội dung trên khung chat Google Meet lúc `10:02–10:03`)*
  - **Vắng (`0`):** Không
- **Minh chứng buổi họp:**
  - Ảnh chụp màn hình Google Meet (`w-meeting-sprint02-20270102.jpg`, thời điểm `10:05 · 02/01/2027`) được đính kèm trực tiếp tại [Confluence — W-Meeting Sprint 02](https://bengame2006.atlassian.net/wiki/spaces/K/pages/28213320) *(lưu nội bộ trong Space `K` để bảo đảm quyền riêng tư thành viên)*.
- **Tài liệu & Kênh đối chiếu:**
  - **GitHub:** [HoaQuaSon](https://github.com/nhanhehehe/HoaQuaSon) (`develop @ 814b388` → `main @ 789bf42` · [Release PR #31](https://github.com/nhanhehehe/HoaQuaSon/pull/31))
  - **Jira:** Project `KCPM` · Sprint `KCPM Sprint 2` · Epic `KCPM-10`
  - **Confluence:** [Page 02 SRS v1.1](https://bengame2006.atlassian.net/wiki/spaces/K/pages/21430460) · [Page 05](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22609951) · [Page 06](https://bengame2006.atlassian.net/wiki/spaces/K/pages/22675460) · [Page 06.1 SonarQube](https://bengame2006.atlassian.net/wiki/spaces/K/pages/26640524) · [Báo cáo Sprint 01](https://bengame2006.atlassian.net/wiki/spaces/K/pages/26640440) · [Báo cáo Sprint 02](https://bengame2006.atlassian.net/wiki/spaces/K/pages/28114990)

---

## 1. Đầu vào buổi họp (*Inputs & Agenda*)

- **Mục tiêu buổi họp (*Agenda*):**
  1. Tổng kết kết quả Sprint 02, đối chiếu tỉ lệ hoàn thành toàn team và từng thành viên trên Jira/GitHub/SonarQube.
  2. Chốt phương án xử lý 2 ticket tồn đọng (`KCPM-20`, `KCPM-21`) và thống nhất kịch bản trình bày/vấn đáp trước giảng viên.
  3. Phân công mục tiêu, đầu việc và tiêu chí hoàn thành (DoD) cho tuần kế tiếp (Sprint 03 — Unit Test & Coverage).
- **Dữ liệu đầu vào rà soát:**
  - Mốc mã nguồn: `develop @ 814b388` (`20` PR merged gồm `18` PR ticket + `2` PR chore), đã phát hành `main @ 789bf42` qua [PR #31](https://github.com/nhanhehehe/HoaQuaSon/pull/31).
  - Trạng thái Jira `KCPM Sprint 2`: **`18 / 20` ticket Done (`90,0%`)**, `2` ticket chưa nộp PR chuyển Backlog (`KCPM-20`, `KCPM-21`).
  - Chất lượng & Kiểm thử: **`27 / 29` lỗi API Sprint 01 đã sửa & PASS (`93,1%`)**; **`5 / 5` ticket SonarQube Done (`100%`)** đưa nhánh `develop` đạt **Triple `A`** (`0` Bugs `E→A`, `0` Vulnerabilities `E→A`, `201` Code Smells `A`, Duplications `4,0% → 3,4%`); **`22/22` JUnit/MockMvc PASS**; DB rollback sạch `5|12|4`.

---

## 2. Tiến độ tuần vừa qua (Toàn team & Từng thành viên)

- **Tổng quan tiến độ Sprint 02:** **`18 / 20` ticket Done (`90,0%`)** · **Đánh giá:** **Đạt cơ bản** — vượt mục tiêu SonarQube (Reliability đạt `A` thay vì `C`), hoàn tất `93,1%` lỗi API Sprint 01 và mở chặn `API-TRACE-06, 07`, `API-PAY-09`; còn `2` ticket của TV4 chuyển tiếp đầu Sprint 03.

| Thành viên | Kế hoạch / Đầu việc được giao (Sprint 02) | Thực tế hoàn thành (Ticket & PR) | Tỉ lệ / Trạng thái | Chưa xong / Blocker |
| :--- | :--- | :--- | :---: | :--- |
| **TV1 · Nhân** *(Nhóm trưởng)* | Cài SonarCloud CI (`KCPM-11`), sửa `4` lỗi API (`KCPM-12..14`), `9` lỗi Sonar (`KCPM-25`), review 5 đợt & release | `KCPM-11` (#10, #11), `KCPM-12` (#21), `KCPM-13` (#23), `KCPM-14` (#24), `KCPM-25` (#25), chore Newman (#22), Release (#31) | **5 / 5 (100%)** | Không |
| **TV2 · Trần Thị Thanh Thơ** | Sửa `7` lỗi API Product/Interaction gồm Critical IDOR (`KCPM-15..17`) & `3` lỗi Sonar (`KCPM-26`) | `KCPM-15` (#17), `KCPM-16` (#18), `KCPM-17` (#19), `KCPM-26` (#20) | **4 / 4 (100%)** | Không |
| **TV3 · Phan Văn Tiến** | Sửa `10` lỗi API + trục `SecurityConfig` (`KCPM-9, 18, 19`) & `10` lỗi Sonar (`KCPM-27`) | `KCPM-9` (#28), `KCPM-18` (#29), `KCPM-19` (#30), `KCPM-27` (#27) + `22/22` JUnit/MockMvc test | **4 / 4 (100%)** | Không |
| **TV4 · Bùi Đình Hải** | Sửa `4` lỗi API Order/Payment/Voucher (`KCPM-20..22`) & `2` lỗi Sonar (`KCPM-28`) | `KCPM-22` (#12 — mở chặn `API-PAY-09`), `KCPM-28` (#13) | **2 / 4 (50%)** | **`KCPM-20`** (`BUG-027`), **`KCPM-21`** (`BUG-029`) chưa kịp nộp PR → Backlog S3 |
| **TV5 · Phan Quang Huy** | Sửa `4` lỗi API Trace/Live/Upload (`KCPM-23, 24`) & `6` lỗi Sonar Java/Node/Python (`KCPM-29`) | `KCPM-23` (#15 — mở chặn `API-TRACE-06, 07`), `KCPM-24` (#16), `KCPM-29` (#14) | **3 / 3 (100%)** | Không |

---

## 3. Vấn đề phát sinh, Rủi ro & Quyết định đã chốt (*Issues, Risks & Decisions*)

| Vấn đề / Blocker | Mức ảnh hưởng | Quyết định thống nhất của nhóm | Phụ trách |
| :--- | :---: | :--- | :---: |
| `KCPM-20` (MoMo `permitAll`) và `KCPM-21` (chặn Buyer tạo voucher) chưa có PR khi hết timebox Sprint 02 | `High` | Đóng `KCPM Sprint 2` đúng mốc `02/01/2027` (`18/20` Done), chuyển `KCPM-20, 21` về Backlog và yêu cầu TV4 hoàn tất trong **2 ngày đầu Sprint 03**. | TV4 · Hải *(TV1 review)* |
| SonarCloud PR báo cảnh báo `new_coverage = 0,0% < 80%` | `Medium` | Nguyên nhân do CI Sprint 02 chưa tích hợp xuất báo cáo coverage; thống nhất **Sprint 03** tập trung gắn `JaCoCo / Jest LCOV / pytest-cov` và viết Unit Test cho cả 3 service. | TV1 · Nhân & Cả nhóm |
| Báo cáo PR, comment Jira và tài liệu giữa các Sprint chưa đồng nhất tuyệt đối | `Medium` | Áp dụng **bộ Template chuẩn cố định** (Sprint Report, Weekly Meeting, Task/Bug Jira, GitHub PR) xuyên suốt từ Sprint 03; duy trì đồng bộ 2 bản trên Confluence & GitHub. | TV1 · Nhân & Cả nhóm |
| Xung đột file dùng chung (`SecurityConfig`, `ProductServiceImpl`, `FarmingJournalController`) khi nhiều PR mở song song | `Low` | Tiếp tục duy trì cơ chế review/merge theo **đợt (Wave)** kèm chạy `mvnw test` + rollback DB sau mỗi đợt. | TV1 · Nhân |

---

## 4. Kế hoạch tuần tới & Action Items (*Sprint 03 — Unit Test, Coverage & Hoàn tất tồn đọng*)

- **Mục tiêu tuần kế tiếp:** Đóng dứt điểm `29/29` lỗi API Sprint 01 (`KCPM-20, 21`), tích hợp báo cáo **Code Coverage** (`JaCoCo / Jest LCOV / pytest-cov`) vào SonarQube CI và viết bộ **Unit Test / MockMvc** cho các module nghiệp vụ cốt lõi để Quality Gate PR đạt xanh (`new_coverage >= 80%`).

| Thành viên | Đầu việc cụ thể (kèm mã Jira nếu có) | Hạn hoàn thành (Due) | Kết quả mong muốn (*Definition of Done — DoD*) |
| :--- | :--- | :---: | :--- |
| **TV4 · Hải** | 1. Hoàn tất `KCPM-20` (MoMo callback `permitAll`) và `KCPM-21` (chặn Buyer tạo voucher `403`).<br>2. Viết Unit Test cho `OrderServiceImpl`, `VoucherServiceImpl`, `InvoiceServiceImpl`. | `04/01/2027` *(2 bug)*<br>`Cuối Sprint 03` *(UT)* | Đóng trọn `29/29` lỗi API Sprint 01; PR pass CI/Sonar `0` lỗi mới; Unit Test PASS & đóng góp coverage. |
| **TV1 · Nhân** | 1. Gắn **JaCoCo** (Java), **Jest/LCOV** (Gateway), **pytest-cov** (FastAPI) vào `.github/workflows/sonar.yml`.<br>2. Viết Unit Test cho `UserServiceImpl`, `JwtService`, `MessageServiceImpl`.<br>3. Cập nhật assertion Newman cũ (`API-PAY-08 → 409`, token refresh sau logout). | `Cuối Sprint 03` | SonarCloud hiển thị `% Coverage` thực tế cả 3 service; Quality Gate PR đạt xanh (`>= 80%`); bộ Newman hồi quy sạch. |
| **TV2 · Thơ** | Viết Unit / MockMvc Test cho `ProductServiceImpl` (IDOR, validation, `saveUploadedImage`) và `UserInteractionController`. | `Cuối Sprint 03` | Bao phủ đủ nhánh `200/400/403` đã sửa; toàn bộ test xanh trên CI; coverage module Product/Interaction `>= 80%`. |
| **TV3 · Tiến** | Mở rộng `22` JUnit/MockMvc test hiện có sang `SellerApplicationServiceImpl` (`KCPM-19`), `AdminAnalyticsController` và `SecurityConfig` (`KCPM-9`). | `Cuối Sprint 03` | Toàn bộ luồng Seller/Admin/Return chạy test tự động xanh trên CI; coverage module phụ trách `>= 80%`. |
| **TV5 · Huy** | Viết Unit Test cho `FarmingJournalController` (JUnit), `livestream.js` & `upload.js` (Jest), `models.py` & routers (pytest). | `Cuối Sprint 03` | Cả 3 service Java/Node/Python xuất báo cáo coverage về SonarCloud thành công, `0` lỗi mới. |

---

## 5. Retrospective nhanh (*Cải tiến quy trình*)

- **Làm tốt (*Keep*):** Quy trình merge theo 5 đợt + kiểm chứng live Docker/Newman & rollback DB (`5|12|4`) giúp kiểm soát xung đột hiệu quả, đưa SonarCloud `develop` đạt **Triple `A` (`0` Bugs / `0` Vulnerabilities)**; TV3 chủ động viết `22` JUnit/MockMvc test làm nền tảng tốt cho Sprint 03.
- **Cần cải thiện (*Improve*):** Còn `2` ticket trễ hạn cuối Sprint (`KCPM-20, 21`); mô tả Pull Request trên GitHub và comment hoàn thành trên Jira giữa các thành viên còn chênh lệch độ chi tiết.
- **Hành động áp dụng ngay (*Action*):** Kiểm tra tiến độ giữa tuần cho các task còn `In Progress`; áp dụng thống nhất bộ Template báo cáo (Sprint Report, Weekly Meeting, Jira Task/Comment, GitHub PR) ngay từ đầu Sprint 03.

---

## 6. Xác nhận biên bản & Đồng bộ tài liệu

- **Xác nhận nội dung:** `5/5` thành viên tham dự Google Meet đã xác nhận thống nhất nội dung biên bản trên khung chat lúc `10:02–10:03` ngày `02/01/2027`.
- **Kiểm soát phiên bản tài liệu & Git:**
  - [Page 02 (SRS)](https://bengame2006.atlassian.net/wiki/spaces/K/pages/21430460): cập nhật `HQS-SRS-1.0` (`27/12/2026`) → **`HQS-SRS-1.1`** (`02/01/2027`), bổ sung trạng thái khắc phục mục `4.5` & lịch sử thay đổi mục `4.6`.
  - Git Flow: toàn bộ sửa lỗi đi theo nhánh `fix/KCPM-*` → `develop @ 814b388` → `main @ 789bf42` ([PR #31](https://github.com/nhanhehehe/HoaQuaSon/pull/31)).
