# Wi-Fi Location Optimizer (WLO) — Behance Product Design Case Study (Bilingual EN / VI)

> **Hướng dẫn đăng lên Behance:** Copy từng phần văn bản bên dưới vào các Text Block của Behance, xen kẽ với 5 ảnh bảng trình bày (1400px) xuất từ file `behance-slides.html` (mở bằng Chrome → phóng 100% → chụp từng artboard) và nhúng link **Figma Interactive Prototype** ở cuối bài.

---

## 01. Cover & Product Overview / Tổng quan sản phẩm

**Title (Tiêu đề Behance):**
`Wi-Fi Location Optimizer (WLO) — Mobile UX/UI Case Study | Find Your Best Wi-Fi Spot in 3 Seconds`

**Subtitle / Tagline:**
*Zero Friction · Use-Case Aware Scoring · Real-Time Mobile Wi-Fi Map*
*Tìm góc Wi-Fi mạnh nhất chỉ trong 3 giây — Không cần hiểu chỉ số dBm phức tạp.*

**Project Metadata:**
- **Course / Môn học:** Mobile Application Development (CO3043) — HCMUT
- **Role / Đội ngũ:**
  - Nguyễn Song Minh Luân (`2311987`) — Team Lead / Android Dev
  - Nguyễn Hoàng Nhật Thiên (`2313217`) — Android Dev / Scoring Engine
  - Nguyễn Hà Viết Thống (`2313339`) — UI/UX Design
  - Nguyễn Thị Kim Loan (`2311883`) — Testing & Documentation
  - Võ Đức Cao Thượng (`2313405`) — Research & Presentation
- **Tools / Công cụ:** Figma, Android Jetpack Compose (Material 3), OpenStreetMap (OSMdroid)
- **Interactive Prototype:** [Open Figma Prototype](https://www.figma.com/design/5bB0Rt6H2FeSDv4tS7e3zo/WIFI-OP?node-id=0-1&t=iTfzMC0iQ5XsePek-1)

---

## 02. Problem Statement & Target Users / Bài toán & Người dùng mục tiêu

### English
University students living in dormitories or shared rentals frequently suffer from unstable Wi-Fi that varies dramatically within the same room or study space. When a video call freezes or a game spikes to 200ms ping, users have no accessible way to know **which seat actually has a better connection**. Existing analyzers (WiFi Analyzer, NetSpot) expose raw dBm graphs meant for network engineers rather than actionable answers for everyday users.

### Tiếng Việt
Sinh viên ở ký túc xá, nhà trọ và người làm việc từ xa (WFH) thường xuyên gặp tình trạng mạng Wi-Fi chập chờn ngay trong cùng một căn phòng hoặc quán cà phê. Khi họp Google Meet bị mờ hay chơi game bị tăng ping đột ngột, người dùng chỉ biết **đổi chỗ ngồi theo cảm tính** vì các ứng dụng đo sóng hiện có quá nặng về kỹ thuật (chỉ hiển thị dBm, biểu đồ kênh) mà không đưa ra kết luận dễ hiểu.

**Survey Highlights (N = 30+ students / Khảo sát 30+ sinh viên):**
- **87%** frequently experience Wi-Fi instability during online classes or gaming.
- **73%** relocate by guesswork instead of measurement.
- **61%** do not know which corner of their room has the strongest signal.
- **83%** want a simple app that scores Wi-Fi quality automatically by use case.

---

## 03. Unique Value Proposition (UVP) / Giá trị khác biệt

> **EN:** WLO transforms raw mobile hardware telemetry (RSSI, Wi-Fi LinkSpeed, TCP Latency) into an instant **0–100 score** tailored to 4 real-life scenarios: **Work, Video Meeting, Gaming, and Relax** — all in one tap (3 seconds).
>
> **VI:** WLO biến các thông số phần cứng phức tạp thành **thang điểm 0–100 trực quan** gắn liền với đúng 4 nhu cầu thực tế (**Làm việc, Họp video, Chơi game, Thư giãn**) chỉ với **1 chạm trong 3 giây**.

---

## 04. Key Design Decisions / Các quyết định thiết kế trọng yếu

1. **Light Emerald Green Identity (Tăng độ tin cậy & khả năng đọc ngoài trời):**
   - Pivoted from a technical dark dashboard to a calm, high-contrast **Light Emerald Green** palette (`#0E6C50` primary on `#F6F9F7` canvas) so users can read scores effortlessly in bright libraries and cafés.
2. **Zero-Friction 5-Tab Bottom Navigation (Điều hướng trong tầm ngón cái):**
   - Structured around 5 clear mental models: *Home (Trang chủ), Wi-Fi Map (Bản đồ), Measure (Đo mạng), Saved (Đã lưu), Profile (Cá nhân)* plus a floating *"Đo Wi-Fi tại đây"* CTA on Home.
3. **Use-Case Aware Scoring instead of Raw dBm:**
   - Users choose *what they want to do* (Work / Video Call / Gaming / Relax) rather than interpreting `-68 dBm`.
4. **Honest Telemetry & Explicit States (Minh bạch trạng thái phần cứng):**
   - Designed explicit Permission/GPS banners, Measuring progress with pulsing radar feedback, Empty States, Offline/Disconnected warnings, and Demo vs. Real measurement labels.

---

## 05. Core User Flows / Luồng tương tác cốt lõi

1. **Discover & Measure Flow:** Open App → Check GPS/Permission Banner → Pick Use Case (Work / Video / Gaming / Relax) → Tap *"Đo Wi-Fi tại đây"* → Live 3s Benchmark Gauge → View 0–100 Score + Actionable Recommendation.
2. **Map Exploration Flow:** Open *Bản đồ Wi-Fi* → Filter by *Tất cả / Rất tốt / Làm việc / Miễn phí* → Tap color-coded teardrop pin (`94`, `89`, `86`, `78`) → Inspect floating preview card → Open full connection details.
3. **Save & Compare Flow:** Bookmark strong spots → Open *Đã lưu* → Launch *Lịch sử đo mạng* Bottom Sheet → Automatically highlight the **"TỐT NHẤT" (BEST)** spot in the session.

---

## 06. Design System / Hệ thống thiết kế

- **Color Tokens (WCAG AA >= 4.5:1):**
  - Primary Emerald: `#0E6C50` | Deep Emerald: `#084B37` | Accent Mint: `#28C78E`
  - Canvas Background: `#F6F9F7` | Card Surface: `#FFFFFF` | Soft Mint Tint: `#E5F4EE`
  - Text Primary: `#111C18` (16.8:1) | Text Secondary: `#4A5852` (7.2:1) | Text Muted: `#5D6B65` (5.4:1)
  - Warning Amber Pin: `#DF9A3B` | Error Red: `#DC2626`
- **Typography:** `Outfit` (Display/Headings) + `Work Sans` / Android Sans-Serif (Body & Metrics).
- **Spacing & Ergonomics:** 4/8dp spacing rhythm, rounded cards (`20–26dp`), minimum **48dp × 48dp** Android touch targets, Android 15 Edge-to-Edge Safe Area insets.
- **Reusable Components:** `AppTopHeader`, `WloSearchBar`, `WloBottomNavigationBar`, `NeedCategoryCard`, `RankedPlaceCard`, `MapTeardropPin`, `PermissionBanner`, `NotificationsBottomSheet`.

---

## 07. Selected Application Screens & Interaction States / 5 Màn hình chính

*(Chèn 5 ảnh màn hình từ `assets/anh1.png` đến `assets/anh5.png` hoặc bảng `Slide 4` từ `behance-slides.html`)*

1. **Trang chủ (`anh1.png`):** Hero area score (`92/100`), search bar, 4 selectable use-case cards, ranked spots (`#1–#3`), and thumb-zone floating *"Đo Wi-Fi tại đây"* button.
2. **Bản đồ Wi-Fi (`anh2.png`):** Real OpenStreetMap vector/tile canvas, filter chips, real GPS blue dot, score teardrop pins, and floating location preview card.
3. **Đo chất lượng mạng (`anh3.png`):** High-contrast emerald gauge card with live SSID pill, pulsing radar animation while measuring, Wi-Fi LinkSpeed & TCP Latency cards, and connection metadata.
4. **Địa điểm đã lưu (`anh4.png`):** Collection summary (Saved spots / Total benchmarks / Areas), saved cards with score badges, and *Lịch sử đo mạng* comparison banner.
5. **Cá nhân (`anh5.png`):** Profile card, contribution level card (*Nhà khám phá Wi-Fi — Level 04*), 3-column stats, and interactive settings (Location Permission, Notifications, Default Use Case, Privacy).

---

## 08. Usability Testing Findings / Kết quả kiểm thử khả dụng

**Setup:** Conducted moderated task-based usability testing with **3+ external student participants** (outside the project group) using the interactive prototype without prior instruction.

| Task / Tác vụ | Completion | Observed Friction / Vấn đề phát hiện |
|---|:---:|---|
| 1. Identify current Wi-Fi status & start 1-tap measurement | 3/3 (100%) | Clear entry via floating CTA; 1 user wanted immediate visual feedback during the 3s scan. |
| 2. Switch use case (Work → Gaming) & read score advice | 3/3 (100%) | Muted gray captions (`#9AA5A0`) felt faint under bright lighting. |
| 3. Find a spot on the Wi-Fi Map & inspect details | 2/3 (67%) | Lower map pins (e.g., `78`) were partially overlapped by the bottom preview card; small bookmark/recenter icons (`32–42dp`) caused occasional mis-taps. |
| 4. Review saved spots & compare session history | 3/3 (100%) | Users tapped the notification bell & privacy row expecting feedback. |

---

## 09. Design Improvements & Iterations (Before → After) / Cải tiến sau kiểm thử

1. **WCAG Contrast Upgrade:** Darkened muted labels from `#9AA5A0` (2.56:1) to `#5D6B65` (5.4:1) and boosted white subtitle opacity on dark emerald cards from `0.65` to `0.86`.
2. **Android 48dp Touch Target Compliance:** Expanded Bookmark buttons (`32dp → 48dp`), Map Recenter button (`42dp → 48dp`), Notification Bell (`46dp → 48dp`), and primary CTAs (`44dp → 48dp`).
3. **Unobstructed Map Camera Framing:** Applied a vertical latitude offset (`-0.0014°`) when focusing pins so the selected marker always sits cleanly above the floating bottom card.
4. **Live Feedback & Zero Dead Controls:** Added a pulsing radar halo during measurement, animated active pills on the Bottom Navigation Bar, and interactive sheets/dialogs for Notifications, Account, and Privacy.

---

## 10. Interactive Prototype & Generative AI Disclosure / Prototype & Minh bạch AI

- **Figma Interactive Prototype:** https://www.figma.com/design/5bB0Rt6H2FeSDv4tS7e3zo/WIFI-OP?node-id=0-1&t=iTfzMC0iQ5XsePek-1
- **Behance Case Study:** https://www.behance.net/gallery/258860921/WIFI-OPTIMIZER
- **GitHub Repository & Full Wiki:** https://github.com/RuMeoDiNhau/Mobile_Wifi_Optimizer/wiki
- **Product Landing Page:** *(Dán link GitHub Pages / Netlify / Vercel sau khi publish)*

**Disclosure of Generative AI Usage (Mục 6 — Academic Integrity):**
> Generative AI tools were used strictly as a design and engineering assistant for design-system accessibility auditing (WCAG contrast & 48dp touch target checks), bilingual copy refinement, and boilerplate scaffolding. All product concepts, user research surveys, usability testing observations, Figma design decisions, and final reviews were authored and verified by the 5 group members.
