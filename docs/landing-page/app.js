/**
 * Cấu hình đường link công khai cho Assignment 2 & 3.
 * Chỉ cần dán link Behance sau khi publish vào BEHANCE_URL bên dưới!
 */
const CONFIG = {
  FIGMA_URL: "https://www.figma.com/design/5bB0Rt6H2FeSDv4tS7e3zo/WIFI-OP?node-id=0-1&t=iTfzMC0iQ5XsePek-1",
  BEHANCE_URL: "https://www.behance.net/gallery/258860921/WIFI-OPTIMIZER",
  GITHUB_URL: "https://github.com/RuMeoDiNhau/Mobile_Wifi_Optimizer",
  WIKI_URL: "https://github.com/RuMeoDiNhau/Mobile_Wifi_Optimizer/wiki"
};

const TRANSLATIONS = {
  vi: {
    skip: "Chuyển đến nội dung chính",
    nav_problem: "Vấn đề",
    nav_features: "Tính năng",
    nav_screens: "Giao diện",
    nav_roadmap: "Tiến độ",
    nav_team: "Nhóm",
    nav_cta: "Xem Prototype",
    hero_status: "Trạng thái: Assignment 2 — Interactive Prototype & Android MVP",
    hero_title: "Tìm góc Wi-Fi mạnh nhất chỉ trong 3 giây.",
    hero_slogan: "Zero Friction · Chấm điểm theo nhu cầu thực tế · Bản đồ GPS thực tế",
    hero_desc: "Wi-Fi Location Optimizer (WLO) giúp sinh viên và người làm việc từ xa tìm ra vị trí kết nối ổn định nhất cho Làm việc, Họp video, Chơi game hay Thư giãn — không cần hiểu chỉ số dBm phức tạp.",
    cta_figma: "Trải nghiệm Figma Prototype",
    cta_behance: "Xem Behance Case Study",
    meta_github: "GitHub Repository & Wiki",
    meta_course: "CO3043 · Phát triển Ứng dụng Di động (HCMUT)",
    badge_excellent: "Kết nối rất tốt",
    badge_latency: "Độ trễ TCP thấp",
    prob_overline: "VẤN ĐỀ & NGƯỜI DÙNG MỤC TIÊU",
    prob_title: "Cùng một căn phòng, chỉ lệch vài mét là mất kết nối.",
    prob_desc: "Khảo sát thực tế với sinh viên ký túc xá và người làm việc tại nhà cho thấy phần lớn người dùng phải di chuyển theo cảm tính khi mạng lag vì các ứng dụng đo sóng hiện tại quá phức tạp.",
    stat1_title: "Thường xuyên gặp lỗi mạng",
    stat1_desc: "Video bị mờ, rớt cuộc họp online hoặc tăng ping đột ngột trong KTX và phòng trọ.",
    stat2_title: "Đổi chỗ ngồi theo bản năng",
    stat2_desc: "Không có dữ liệu định lượng để biết vị trí nào thực sự ổn định hơn cho tác vụ đang làm.",
    stat3_title: "Không hiểu chỉ số dBm thô",
    stat3_desc: "Các công cụ kỹ thuật như WiFi Analyzer hiển thị đồ thị phức tạp nhưng không đưa ra khuyến nghị.",
    aud1_title: "Sinh viên đại học (18–24)",
    aud1_desc: "Học online, làm đồ án nhóm, chơi game tại KTX, thư viện và quán cà phê.",
    aud2_title: "Người làm việc từ xa (WFH)",
    aud2_desc: "Cần đường truyền ổn định cho Google Meet/Zoom và tìm quán cà phê làm việc hiệu quả.",
    aud3_title: "Game thủ di động",
    aud3_desc: "Ưu tiên độ trễ TCP thấp và kết nối không rớt gói để tránh giật lag khi leo rank.",
    feat_overline: "GIÁ TRỊ KHÁC BIỆT & TÍNH NĂNG CỐT LÕI",
    feat_title: "Đo phần cứng thật. Chấm điểm thông minh. Dễ dùng ngay lần đầu.",
    feat_desc: "WLO biến các thông số mạng phức tạp (RSSI, LinkSpeed, TCP Latency) thành thang điểm 0–100 trực quan gắn liền với đúng mục đích sử dụng của bạn.",
    f1_title: "Đo kiểm định 1 chạm trong 3 giây",
    f1_desc: "Đọc đồng thời cường độ sóng (RSSI), tốc độ liên kết Wi-Fi và độ trễ TCP socket trên luồng nền, trả kết quả tức thì.",
    f2_title: "Chấm điểm theo 4 nhu cầu sử dụng",
    f2_desc: "Bộ trọng số riêng biệt cho Làm việc, Họp video, Chơi game và Thư giãn — kèm nhận xét và lời khuyên hành động rõ ràng.",
    f3_title: "Bản đồ Wi-Fi OpenStreetMap & GPS thật",
    f3_desc: "Khám phá các điểm đã đo xung quanh bạn theo tọa độ GPS thực tế, lọc nhanh theo điểm chất lượng và nhu cầu làm việc.",
    f4_title: "Lưu & so sánh vị trí trong phiên",
    f4_desc: "Lưu nhanh các góc ngồi đã đo, xếp hạng tự động và làm nổi bật vị trí tốt nhất; dữ liệu xử lý cục bộ tôn trọng quyền riêng tư.",
    scr_overline: "XEM TRƯỚC GIAO DIỆN ỨNG DỤNG",
    scr_title: "Trải nghiệm 5 màn hình cốt lõi trên nền thiết kế Light Emerald",
    scr_desc: "Chọn từng tab bên dưới để xem chi tiết luồng tương tác và các quyết định thiết kế di động đạt chuẩn WCAG AA & vùng chạm 48dp.",
    tab1_title: "01. Trang chủ",
    tab1_sub: "Tìm điểm Wi-Fi, chọn 4 nhu cầu & đo nhanh 1 chạm",
    tab2_title: "02. Bản đồ Wi-Fi",
    tab2_sub: "OpenStreetMap thực tế, ghim điểm số & lọc thông minh",
    tab3_title: "03. Đo chất lượng mạng",
    tab3_sub: "Đồng hồ Gauge bán nguyệt, độ trễ TCP & chi tiết kết nối",
    tab4_title: "04. Địa điểm đã lưu",
    tab4_sub: "Bộ sưu tập điểm yêu thích & lịch sử so sánh trong phiên",
    tab5_title: "05. Cá nhân & Cài đặt",
    tab5_sub: "Cấp độ đóng góp, quản lý quyền vị trí & quyền riêng tư",
    road_overline: "TRẠNG THÁI PHÁT TRIỂN SẢN PHẨM",
    road_title: "Lộ trình xuyên suốt học phần CO3043",
    road_desc: "Trang web này là cổng thông tin chính thức của WLO và sẽ được tiếp tục cập nhật ở Assignment 3 để phân phối bản cài đặt APK chính thức.",
    rm1_badge: "Hoàn thành · Assignment 1",
    rm1_title: "Nghiên cứu & Xác định MVP",
    rm1_desc: "Khảo sát 30+ sinh viên, xác định bài toán Zero Friction, thiết lập GitHub Wiki và kiến trúc Android Clean Architecture.",
    rm2_badge: "Hiện tại · Assignment 2",
    rm2_title: "Thiết kế, Prototype & Kiểm chứng",
    rm2_desc: "Hoàn thiện Design System Light Emerald trên Figma, Interactive Prototype, Usability Testing (3+ người dùng), Behance Case Study và Landing Page.",
    rm3_badge: "Sắp tới · Assignment 3",
    rm3_title: "Hoàn thiện & Phát hành APK",
    rm3_desc: "Tối ưu hiệu năng cảm biến thực tế trên đa thiết bị Android, phát hành bản Release APK công khai và thu thập phản hồi người dùng cuối.",
    team_overline: "ĐỘI NGŨ THỰC HIỆN",
    team_title: "Nhóm phát triển Wi-Fi Location Optimizer",
    final_title: "Khám phá toàn bộ quy trình thiết kế & tương tác",
    final_desc: "Xem trực tiếp Interactive Prototype trên Figma hoặc đọc câu chuyện thiết kế đầy đủ trên Behance.",
    footer_copy: "© 2026 Wi-Fi Location Optimizer (WLO) · Môn Phát triển Ứng dụng Di động (CO3043) — ĐH Bách Khoa TP.HCM."
  },
  en: {
    skip: "Skip to main content",
    nav_problem: "Problem",
    nav_features: "Features",
    nav_screens: "Screens",
    nav_roadmap: "Status",
    nav_team: "Team",
    nav_cta: "Open Prototype",
    hero_status: "Status: Assignment 2 — Interactive Prototype & Android MVP",
    hero_title: "Find your strongest Wi-Fi spot in 3 seconds.",
    hero_slogan: "Zero Friction · Use-Case Aware Scoring · Real GPS Map",
    hero_desc: "Wi-Fi Location Optimizer (WLO) helps university students and remote workers pinpoint the most stable Wi-Fi location for Work, Video Calls, Gaming, or Relax — without decoding raw dBm graphs.",
    cta_figma: "Try Figma Prototype",
    cta_behance: "Read Behance Case Study",
    meta_github: "GitHub Repository & Wiki",
    meta_course: "CO3043 · Mobile Application Development (HCMUT)",
    badge_excellent: "Excellent connection",
    badge_latency: "Low TCP latency",
    prob_overline: "PROBLEM STATEMENT & TARGET USERS",
    prob_title: "Same room, just a few meters apart — yet your call drops.",
    prob_desc: "Our survey with dormitory students and WFH users revealed that most people move around blindly when Wi-Fi lags because existing network tools are built for engineers, not everyday users.",
    stat1_title: "Experience frequent Wi-Fi drops",
    stat1_desc: "Blurry video calls, unstable online classes, and sudden ping spikes in dorms and shared rentals.",
    stat2_title: "Relocate by guesswork",
    stat2_desc: "No quantitative score to know which desk or corner actually delivers a better connection.",
    stat3_title: "Don't understand raw dBm",
    stat3_desc: "Technical analyzers show dense channel charts without actionable guidance for specific tasks.",
    aud1_title: "University Students (18–24)",
    aud1_desc: "Attending online classes, team meetings, and gaming in dorms, libraries, and study cafes.",
    aud2_title: "Remote Workers (WFH)",
    aud2_desc: "Need dependable Zoom/Meet quality and fast discovery of work-ready coffee shops.",
    aud3_title: "Mobile Gamers",
    aud3_desc: "Prioritize low TCP latency and zero packet loss for smooth competitive sessions.",
    feat_overline: "UNIQUE VALUE PROPOSITION & KEY FEATURES",
    feat_title: "Real hardware metrics. Smart scoring. Effortless UX.",
    feat_desc: "WLO translates raw RSSI, Wi-Fi LinkSpeed, and TCP socket latency into a clear 0–100 score tailored to what you are doing right now.",
    f1_title: "One-Tap 3-Second Benchmark",
    f1_desc: "Simultaneously samples RSSI, Wi-Fi LinkSpeed, and TCP latency on background I/O threads with instant visual feedback.",
    f2_title: "4 Use-Case Scoring Profiles",
    f2_desc: "Dedicated weighted scoring for Work, Video Call, Gaming, and Relax — complete with clear recommendations.",
    f3_title: "Real OpenStreetMap & GPS Map",
    f3_desc: "Browse measured Wi-Fi spots around your real GPS coordinates with color-coded score pins and quick filters.",
    f4_title: "Session Save & Comparison",
    f4_desc: "Bookmark tested spots, automatically rank the best corner in your session, and keep all data local for privacy.",
    scr_overline: "APPLICATION DESIGN PREVIEW",
    scr_title: "Explore the 5 core screens built on our Light Emerald Design System",
    scr_desc: "Select each tab below to inspect the mobile interaction flow, WCAG AA contrast, and 48dp Android touch targets.",
    tab1_title: "01. Home",
    tab1_sub: "Area quality summary, 4 usage profiles & one-tap measure CTA",
    tab2_title: "02. Wi-Fi Map",
    tab2_sub: "Interactive OpenStreetMap, score teardrop pins & smart filters",
    tab3_title: "03. Network Measure",
    tab3_sub: "Semi-circular gauge, TCP latency & connection breakdown",
    tab4_title: "04. Saved Places",
    tab4_sub: "Bookmarked spots collection & session comparison history",
    tab5_title: "05. Profile & Settings",
    tab5_sub: "Contribution level, location permission & local privacy controls",
    road_overline: "DEVELOPMENT STATUS & ROADMAP",
    road_title: "Product progression across CO3043",
    road_desc: "This landing page is the official product website for WLO and will be progressively updated in Assignment 3 for public APK distribution and user feedback.",
    rm1_badge: "Completed · Assignment 1",
    rm1_title: "Research & MVP Alignment",
    rm1_desc: "Surveyed 30+ students, validated Zero Friction concept, established GitHub Wiki and Clean Architecture foundation.",
    rm2_badge: "Current · Assignment 2",
    rm2_title: "Design, Prototype & Validation",
    rm2_desc: "Completed Light Emerald Figma Design System, Interactive Prototype, Usability Testing (3+ participants), Behance Case Study, and Landing Page.",
    rm3_badge: "Upcoming · Assignment 3",
    rm3_title: "Full Implementation & Release",
    rm3_desc: "Optimize real-device hardware telemetry, publish public Android APK release, and collect real-world feedback.",
    team_overline: "PROJECT TEAM",
    team_title: "Meet the Wi-Fi Location Optimizer Team",
    final_title: "Explore the full design journey & interactive prototype",
    final_desc: "Test the interactive flows directly in Figma or read the complete product design case study on Behance.",
    footer_copy: "© 2026 Wi-Fi Location Optimizer (WLO) · Mobile Application Development (CO3043) — HCMUT."
  }
};

const SCREENS = [
  {
    img: "assets/anh1.png",
    vi: {
      title: "Trang chủ — Khám phá & Đo 1 chạm",
      desc: "Hiển thị tổng quan điểm chất lượng khu vực, bộ chọn 4 nhu cầu sử dụng và nút nổi \"Đo Wi-Fi tại đây\" luôn sẵn sàng trong tầm ngón cái."
    },
    en: {
      title: "Home — Discover & One-Tap Measure",
      desc: "Displays area quality summary, 4 selectable use-case profiles, ranked spots, and a thumb-friendly floating \"Measure Wi-Fi Here\" CTA."
    }
  },
  {
    img: "assets/anh2.png",
    vi: {
      title: "Bản đồ Wi-Fi — OpenStreetMap & GPS thực tế",
      desc: "Bản đồ tương tác hiển thị các ghim điểm số (Xanh/Vàng cam), định vị GPS người dùng và thẻ xem trước địa điểm không che khuất ghim."
    },
    en: {
      title: "Wi-Fi Map — Real OpenStreetMap & GPS",
      desc: "Interactive street map with color-coded teardrop score pins, live GPS dot, filter chips, and an unobstructed floating location preview card."
    }
  },
  {
    img: "assets/anh3.png",
    vi: {
      title: "Đo chất lượng mạng — Đồng hồ thời gian thực",
      desc: "Thẻ đồng hồ vòng cung trên nền xanh đậm hiển thị điểm 0–100, hiệu ứng nhịp sóng khi đo, tốc độ liên kết Wi-Fi, độ trễ TCP và chi tiết kết nối."
    },
    en: {
      title: "Network Measure — Real-Time Gauge",
      desc: "High-contrast dark emerald gauge card displaying the 0–100 score, pulsing radar feedback while measuring, Wi-Fi link speed, TCP latency, and connection details."
    }
  },
  {
    img: "assets/anh4.png",
    vi: {
      title: "Địa điểm đã lưu — Bộ sưu tập & So sánh phiên",
      desc: "Thống kê số địa điểm đã lưu, tổng lượt đo và nút mở nhanh BottomSheet Lịch sử đo mạng để so sánh và chọn vị trí tốt nhất."
    },
    en: {
      title: "Saved Places — Collection & Session History",
      desc: "Summarizes saved spots and total benchmarks with instant access to the Session History comparison bottom sheet."
    }
  },
  {
    img: "assets/anh5.png",
    vi: {
      title: "Cá nhân & Cài đặt — Quyền vị trí & Quyền riêng tư",
      desc: "Hiển thị cấp độ đóng góp (Nhà khám phá Wi-Fi), cho phép quản lý quyền vị trí GPS, chọn nhu cầu mặc định và xem cam kết bảo mật cục bộ."
    },
    en: {
      title: "Profile & Settings — Permissions & Privacy",
      desc: "Tracks contributor progress, provides one-tap access to Android location settings, default use-case cycling, and local-only privacy transparency."
    }
  }
];

let currentLang = "vi";
let currentScreen = 0;

function applyLinks() {
  document.querySelectorAll(".js-figma-link").forEach((el) => (el.href = CONFIG.FIGMA_URL));
  document.querySelectorAll(".js-behance-link").forEach((el) => (el.href = CONFIG.BEHANCE_URL));
  document.querySelectorAll(".js-github-link").forEach((el) => (el.href = CONFIG.GITHUB_URL));
  document.querySelectorAll(".js-wiki-link").forEach((el) => (el.href = CONFIG.WIKI_URL));
}

function updateShowcase() {
  const item = SCREENS[currentScreen];
  const img = document.getElementById("showcase-img");
  const title = document.getElementById("showcase-title");
  const desc = document.getElementById("showcase-desc");
  if (img) {
    img.src = item.img;
    img.alt = item[currentLang].title;
  }
  if (title) title.textContent = item[currentLang].title;
  if (desc) desc.textContent = item[currentLang].desc;

  document.querySelectorAll(".screen-tab").forEach((btn) => {
    const idx = Number(btn.dataset.screen);
    const active = idx === currentScreen;
    btn.classList.toggle("active", active);
    btn.setAttribute("aria-selected", String(active));
  });
}

function setLanguage(lang) {
  currentLang = lang;
  document.documentElement.lang = lang;
  const dict = TRANSLATIONS[lang];
  document.querySelectorAll("[data-i18n]").forEach((el) => {
    const key = el.getAttribute("data-i18n");
    if (dict[key]) el.textContent = dict[key];
  });
  document.querySelectorAll(".lang-btn").forEach((btn) => {
    const active = btn.dataset.lang === lang;
    btn.classList.toggle("active", active);
    btn.setAttribute("aria-pressed", String(active));
  });
  updateShowcase();
}

document.addEventListener("DOMContentLoaded", () => {
  applyLinks();

  document.querySelectorAll(".lang-btn").forEach((btn) => {
    btn.addEventListener("click", () => setLanguage(btn.dataset.lang));
  });

  document.querySelectorAll(".screen-tab").forEach((btn) => {
    btn.addEventListener("click", () => {
      currentScreen = Number(btn.dataset.screen);
      updateShowcase();
    });
  });

  updateShowcase();
});
