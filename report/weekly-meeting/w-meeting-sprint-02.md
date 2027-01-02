# Biên bản Họp tuần (W-Meeting) — Chốt Sprint 02 & Khởi động Sprint 03 (`02/01/2027`)

## Thông tin buổi họp

- **Tuần / Sprint:** Chốt `Sprint 02` (`KCPM Sprint 2`) → Khởi động `Sprint 03` · **Thời gian:** Sáng `02/01/2027` *(kết thúc `10:05`)*
- **Hình thức:** Google Meet (`tcn-cwqb-env`) · **Chủ trì / Thư ký:** TV1 · Nhân *(Nhóm trưởng)*
- **Điểm danh (`5 / 5`):** Có mặt đủ TV1 · Nhân, TV2 · Trần Thị Thanh Thơ, TV3 · Phan Văn Tiến, TV4 · Bùi Đình Hải, TV5 · Phan Quang Huy · **Vắng:** Không
- **Minh chứng buổi họp:** Đính kèm ảnh `w-meeting-sprint02-20270102.jpg` (`10:05 · 02/01/2027`) tại [Confluence — W-Meeting Sprint 02](https://bengame2006.atlassian.net/wiki/spaces/K/pages/28213320) *(lưu nội bộ Space `K` để bảo đảm quyền riêng tư thành viên)*.
- **Đối chiếu chi tiết:** [Báo cáo Sprint 02](https://bengame2006.atlassian.net/wiki/spaces/K/pages/28114990) · [Page 02 SRS v1.1](https://bengame2006.atlassian.net/wiki/spaces/K/pages/21430460) · [Page 06.1 SonarQube](https://bengame2006.atlassian.net/wiki/spaces/K/pages/26640524) · Jira `KCPM Sprint 2` · GitHub `main @ 789bf42` ([PR #31](https://github.com/nhanhehehe/HoaQuaSon/pull/31))

---

## 1. Agenda & Đầu vào buổi họp

- **Mục tiêu họp:**
  1. Chốt kết quả Sprint 02 và phương án xử lý 2 ticket chưa kịp nộp PR (`KCPM-20`, `KCPM-21`).
  2. Thống nhất phân vai trình bày & vấn đáp trước giảng viên.
  3. Chốt việc ưu tiên, hạn hoàn thành (`Due`) và `DoD` cho tuần đầu Sprint 03.
- **Đầu vào đối chiếu:** Jira đạt **`18 / 20` ticket Done (`90,0%`)**, `27/29` lỗi API Sprint 01 đã sửa, SonarQube `develop` đạt **Triple `A`** *(chi tiết PR, kiểm thử & bảng chỉ số xem tại [Báo cáo Sprint 02](https://bengame2006.atlassian.net/wiki/spaces/K/pages/28114990))*.

---

## 2. Check-in nhanh theo thành viên

| Thành viên | Trạng thái tuần qua (Sprint 02) | Tỉ lệ | Vướng mắc (Blocker) |
| :--- | :--- | :---: | :--- |
| **TV1 · Nhân** *(Lead)* | Xong SonarCloud CI, toàn bộ bug/Sonar phần mình, review 5 đợt & release `main` | **5 / 5** | Không |
| **TV2 · Thơ** | Xong toàn bộ bug Product/Interaction (gồm Critical IDOR) & Sonar Path Traversal | **4 / 4** | Không |
| **TV3 · Tiến** | Xong trục `SecurityConfig`, bug Review/Return/Admin, Sonar & `22` JUnit/MockMvc test | **4 / 4** | Không |
| **TV4 · Hải** | Xong bug `orderNumber`/hóa đơn (mở chặn `API-PAY-09`) & Sonar Trust/Story | **2 / 4** | Chưa kịp nộp PR cho `KCPM-20`, `KCPM-21` |
| **TV5 · Huy** | Xong ảnh nhật ký (mở chặn `API-TRACE-06, 07`), đơn livestream thật & Sonar 3 service | **3 / 3** | Không |

---

## 3. Quyết định đã chốt (*Decisions*)

| Vấn đề | Quyết định thống nhất của nhóm | Phụ trách |
| :--- | :--- | :---: |
| `KCPM-20`, `KCPM-21` chưa có PR khi hết hạn Sprint 02 | Đóng `KCPM Sprint 2` đúng mốc `02/01/2027`, chuyển 2 ticket về Backlog và xử lý dứt điểm trong **2 ngày đầu Sprint 03**. | TV4 · Hải *(TV1 review)* |
| SonarCloud PR báo `new_coverage = 0% < 80%` | Sprint 03 tập trung gắn báo cáo coverage (`JaCoCo / Jest / pytest-cov`) vào CI và viết Unit Test cho cả 3 service. | TV1 · Nhân & Cả nhóm |
| Mẫu PR, comment Jira & biên bản chưa đồng nhất | Chuẩn hóa bộ template cố định (Sprint Report, W-Meeting, Jira Task/Comment, GitHub PR) và lưu song song Confluence + GitHub từ Sprint 03. | TV1 · Nhân & Cả nhóm |
| Đồng bộ tài liệu SRS sau đợt sửa lỗi | Chốt nâng cấp [Page 02 SRS](https://bengame2006.atlassian.net/wiki/spaces/K/pages/21430460) từ `v1.0` lên **`HQS-SRS-1.1`** (`02/01/2027`). | TV1 · Nhân |

---

## 4. Action Items tuần tới (*Sprint 03 — Due & DoD*)

| Thành viên | Việc ưu tiên tuần tới | Hạn (Due) | Kết quả mong muốn (DoD) |
| :--- | :--- | :---: | :--- |
| **TV4 · Hải** | Nộp PR `KCPM-20`, `KCPM-21`; khởi tạo Unit Test Order/Voucher/Invoice | `04/01/2027` *(2 bug)* | Đóng `29/29` lỗi API Sprint 01; PR xanh CI/Sonar `0` lỗi mới |
| **TV1 · Nhân** | Gắn `JaCoCo / LCOV / pytest-cov` vào `sonar.yml`; sửa fixture Newman; UT Auth/JWT | `Tuần 1 · S3` | SonarCloud hiện `% Coverage` thực tế cả 3 service |
| **TV2 · Thơ** | Viết Unit/MockMvc Test cho `ProductServiceImpl` & `UserInteractionController` | `Tuần 1 · S3` | Phủ đủ nhánh `200/400/403`, coverage module `>= 80%` |
| **TV3 · Tiến** | Mở rộng `22` JUnit/MockMvc test sang `SellerApplication`, `AdminAnalytics`, `SecurityConfig` | `Tuần 1 · S3` | Luồng Seller/Admin/Return chạy xanh tự động trên CI |
| **TV5 · Huy** | Viết Unit Test `FarmingJournal` (JUnit), `livestream/upload` (Jest), `models` (pytest) | `Tuần 1 · S3` | Cả 3 ngôn ngữ xuất báo cáo coverage về SonarCloud |

---

## 5. Retro nhanh & Xác nhận biên bản

- **Làm tốt (*Keep*):** Merge theo 5 đợt kèm kiểm chứng Docker/Newman & rollback DB giúp tránh vỡ code và đạt SonarCloud Triple `A`; TV3 chủ động viết `22` JUnit test.
- **Cần cải thiện (*Improve*):** Còn 2 ticket trễ hạn cuối Sprint; mô tả PR và comment Jira giữa các thành viên chưa đồng đều.
- **Hành động ngay (*Action*):** Kiểm tra tiến độ giữa tuần với các ticket còn `In Progress` và áp dụng template cố định ngay từ đầu Sprint 03.
- **Xác nhận:** `5/5` thành viên tham dự Google Meet thống nhất nội dung biên bản trên khung chat lúc `10:02–10:03` ngày `02/01/2027`.
