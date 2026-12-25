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
    install_title: "Cài và thử Wi-Fi Location Optimizer",
    install_device: "Dùng điện thoại Android 8 trở lên. Buổi thử của môn học ưu tiên Android 13.",
    install_step1: "Bấm nút Tải APK v1.1.0 bên dưới (hoặc mở trang GitHub Releases để tải tệp APK kèm SHA-256).",
    install_step2: "Mở tệp APK trên Android. Nếu hệ thống yêu cầu, cho phép trình duyệt hoặc ứng dụng Tệp cài bản tải này.",
    install_step3: "Kết nối Wi-Fi, cấp quyền vị trí chính xác rồi đo ở hai chỗ trên cùng một mạng.",
    install_download: "Tải APK v1.1.0 (Android)",
    install_releases: "Xem GitHub Release",
    install_feedback: "Gửi lỗi hoặc phản hồi",
    hero_image_note: "Ảnh chụp thực tế từ bản APK v1.1.0 (đã ẩn thông tin riêng)",
    skip: "Chuyển đến nội dung chính",
    nav_problem: "Vấn đề",
    nav_features: "Tính năng",
    nav_screens: "Giao diện",
    nav_roadmap: "Tiến độ",
    nav_team: "Nhóm",
    nav_cta: "Cài ứng dụng",
    hero_status: "Android · Bản thử nghiệm Assignment 3",
    hero_title: "Cùng một Wi-Fi. Ngồi đâu thì ổn?",
    hero_slogan: "Đo tại từng chỗ · So sánh theo nhu cầu",
    hero_desc: "Wi-Fi Location Optimizer (WLO) giúp sinh viên và người làm việc từ xa so sánh chất lượng Wi-Fi giữa các chỗ ngồi để học online, tải tài liệu hoặc chơi game.",
    cta_figma: "Trải nghiệm Figma Prototype",
    cta_behance: "Xem Behance Case Study",
    meta_github: "GitHub Repository & Wiki",
    meta_course: "CO3043 · Phát triển Ứng dụng Di động (HCMUT)",
    badge_excellent: "Kết nối rất tốt",
    badge_latency: "Liên kết Wi-Fi thực tế",
    prob_overline: "VẤN ĐỀ & NGƯỜI DÙNG MỤC TIÊU",
    prob_title: "Cùng một căn phòng, chỉ lệch vài mét là mất kết nối.",
    prob_desc: "Khi cuộc gọi bị đứt quãng, bạn có thể đo ở hai chỗ trên cùng mạng rồi chọn dựa trên kết quả.",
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
    aud3_desc: "Xem độ trễ TCP và mức phản hồi để tham khảo trước khi vào trận.",
    feat_overline: "GIÁ TRỊ KHÁC BIỆT & TÍNH NĂNG CỐT LÕI",
    feat_title: "Đo phần cứng thật. Chấm điểm thông minh. Dễ dùng ngay lần đầu.",
    feat_desc: "WLO biến các thông số mạng phức tạp (RSSI, LinkSpeed, TCP Latency) thành thang điểm 0–100 trực quan gắn liền với đúng mục đích sử dụng của bạn.",
    f1_title: "Đo Wi-Fi đang kết nối",
    f1_desc: "Đọc đồng thời cường độ sóng (RSSI), tốc độ liên kết Wi-Fi và độ trễ TCP socket trên luồng nền, giới hạn phép đo trong 10 giây.",
    f2_title: "Ba bộ trọng số tính điểm",
    f2_desc: "Học tập và tải tệp, Họp video và Chơi game có bộ trọng số riêng. Lựa chọn Thư giãn dùng cùng nhóm Học tập và tải tệp.",
    f3_title: "Bản đồ Wi-Fi và vị trí",
    f3_desc: "Khám phá các điểm đã đo xung quanh bạn theo tọa độ GPS thực tế, lọc nhanh theo điểm chất lượng và nhu cầu làm việc.",
    f4_title: "Lưu & so sánh vị trí trong phiên",
    f4_desc: "Lưu nhanh các góc ngồi đã đo, xếp hạng tự động và làm nổi bật vị trí tốt nhất; dữ liệu xử lý cục bộ tôn trọng quyền riêng tư.",
    scr_overline: "XEM TRƯỚC GIAO DIỆN ỨNG DỤNG",
    scr_title: "Trải nghiệm 5 màn hình cốt lõi trên nền thiết kế Light Emerald",
    scr_desc: "Ảnh chụp màn hình thực tế từ bản cài đặt Android APK v1.1.0 (đã ẩn tên mạng riêng).",
    tab1_title: "01. Trang chủ",
    tab1_sub: "Tìm điểm Wi-Fi, chọn nhu cầu và đo Wi-Fi",
    tab2_title: "02. Bản đồ Wi-Fi",
    tab2_sub: "Bản đồ đường phố và vệ tinh, ghim điểm số & lọc thông minh",
    tab3_title: "03. Đo chất lượng mạng",
    tab3_sub: "Đồng hồ Gauge bán nguyệt, độ trễ TCP & chi tiết kết nối",
    tab4_title: "04. Địa điểm đã lưu",
    tab4_sub: "Bộ sưu tập điểm yêu thích & lịch sử so sánh trong phiên",
    tab5_title: "05. Cá nhân & Cài đặt",
    tab5_sub: "Cấp độ đóng góp, quản lý quyền vị trí & quyền riêng tư",
    road_overline: "TRẠNG THÁI PHÁT TRIỂN SẢN PHẨM",
    road_title: "Lộ trình xuyên suốt học phần CO3043",
    road_desc: "Mục cài đặt bên trên hướng dẫn thử app và gửi phản hồi. Bản APK được công bố qua GitHub Releases.",
    rm1_badge: "Hoàn thành · Assignment 1",
    rm1_title: "Nghiên cứu & Xác định MVP",
    rm1_desc: "Khảo sát 30+ sinh viên, xác định bài toán Zero Friction, thiết lập GitHub Wiki và kiến trúc Android Clean Architecture.",
    rm2_badge: "Hoàn thành · Assignment 2",
    rm2_title: "Thiết kế, Prototype & Kiểm chứng",
    rm2_desc: "Hoàn thiện Design System Light Emerald trên Figma, Interactive Prototype, Usability Testing (3+ người dùng), Behance Case Study và Landing Page.",
    rm3_badge: "Đang phát hành · Assignment 3",
    rm3_title: "Hoàn thiện & Phát hành APK",
    rm3_desc: "Tối ưu hiệu năng cảm biến thực tế trên đa thiết bị Android, phát hành bản Release APK công khai và thu thập phản hồi người dùng cuối.",
    team_overline: "ĐỘI NGŨ THỰC HIỆN",
    team_title: "Nhóm phát triển Wi-Fi Location Optimizer",
    final_title: "Khám phá toàn bộ quy trình thiết kế & tương tác",
    final_desc: "Xem trực tiếp Interactive Prototype trên Figma hoặc đọc câu chuyện thiết kế đầy đủ trên Behance.",
    footer_copy: "© 2026 Wi-Fi Location Optimizer (WLO) · Môn Phát triển Ứng dụng Di động (CO3043) — ĐH Bách Khoa TP.HCM."
  },
  en: {
    install_title: "Install and try Wi-Fi Location Optimizer",
    install_device: "Use an Android 8 or later phone. Android 13 is the course pilot target.",
    install_step1: "Tap Download APK v1.1.0 below (or open GitHub Releases to download the signed APK with SHA-256).",
    install_step2: "Open the APK on Android. If prompted, allow the browser or Files app to install this download.",
    install_step3: "Connect to Wi-Fi, grant precise location, then measure two spots on the same network.",
    install_download: "Download APK v1.1.0 (Android)",
    install_releases: "View GitHub Release",
    install_feedback: "Report a bug or send feedback",
    hero_image_note: "Real Android APK v1.1.0 capture (SSID redacted)",
    skip: "Skip to main content",
    nav_problem: "Problem",
    nav_features: "Features",
    nav_screens: "Screens",
    nav_roadmap: "Status",
    nav_team: "Team",
    nav_cta: "Install the app",
    hero_status: "Android · Assignment 3 pilot",
    hero_title: "Same Wi-Fi. Which seat works better?",
    hero_slogan: "Measure each spot · Compare for your task",
    hero_desc: "Wi-Fi Location Optimizer (WLO) helps university students and remote workers compare Wi-Fi between desks for video calls, studying and downloads, or gaming.",
    cta_figma: "Try Figma Prototype",
    cta_behance: "Read Behance Case Study",
    meta_github: "GitHub Repository & Wiki",
    meta_course: "CO3043 · Mobile Application Development (HCMUT)",
    badge_excellent: "Excellent connection",
    badge_latency: "Real Wi-Fi link speed",
    prob_overline: "PROBLEM STATEMENT & TARGET USERS",
    prob_title: "Same room, just a few meters apart — yet your call drops.",
    prob_desc: "If your call keeps dropping, measure from two seats on the same network and compare the results.",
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
    aud3_desc: "Prioritize low TCP latency and successful TCP connections before checking in the game.",
    feat_overline: "UNIQUE VALUE PROPOSITION & KEY FEATURES",
    feat_title: "Real hardware metrics. Smart scoring. Effortless UX.",
    feat_desc: "WLO translates raw RSSI, Wi-Fi LinkSpeed, and TCP socket latency into a clear 0–100 score tailored to what you are doing right now.",
    f1_title: "Measure your current Wi-Fi",
    f1_desc: "Simultaneously samples RSSI, Wi-Fi LinkSpeed, and TCP latency on background I/O threads with a 10-second deadline.",
    f2_title: "3 Use-Case Scoring Profiles",
    f2_desc: "Study and downloads, Video Call, and Gaming use different weights. Relax shares the Study and downloads profile.",
    f3_title: "Wi-Fi map and location",
    f3_desc: "Browse measured Wi-Fi spots around your real GPS coordinates with color-coded score pins and quick filters.",
    f4_title: "Session Save & Comparison",
    f4_desc: "Bookmark tested spots, automatically rank the best corner in your session, and keep all data local for privacy.",
    scr_overline: "APPLICATION DESIGN PREVIEW",
    scr_title: "Explore the 5 core screens built on our Light Emerald Design System",
    scr_desc: "Actual screenshots captured from Android APK v1.1.0 (private network identifiers redacted).",
    tab1_title: "01. Home",
    tab1_sub: "Area quality summary, task selection and Wi-Fi benchmark",
    tab2_title: "02. Wi-Fi Map",
    tab2_sub: "Interactive street and satellite map, score teardrop pins & smart filters",
    tab3_title: "03. Network Measure",
    tab3_sub: "Semi-circular gauge, TCP latency & connection breakdown",
    tab4_title: "04. Saved Places",
    tab4_sub: "Bookmarked spots collection & session comparison history",
    tab5_title: "05. Profile & Settings",
    tab5_sub: "Contribution level, location permission & local privacy controls",
    road_overline: "DEVELOPMENT STATUS & ROADMAP",
    road_title: "Product progression across CO3043",
    road_desc: "See the installation section for pilot instructions and feedback. Android builds are distributed through GitHub Releases.",
    rm1_badge: "Completed · Assignment 1",
    rm1_title: "Research & MVP Alignment",
    rm1_desc: "Surveyed 30+ students, validated Zero Friction concept, established GitHub Wiki and Clean Architecture foundation.",
    rm2_badge: "Completed · Assignment 2",
    rm2_title: "Design, Prototype & Validation",
    rm2_desc: "Completed Light Emerald Figma Design System, Interactive Prototype, Usability Testing (3+ participants), Behance Case Study, and Landing Page.",
    rm3_badge: "Release · Assignment 3",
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
      desc: "Hiển thị tổng quan điểm chất lượng khu vực, bộ chọn nhu cầu sử dụng và nút nổi \"Đo Wi-Fi tại đây\" luôn sẵn sàng trong tầm ngón cái."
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
