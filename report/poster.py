"""Draw the A0 showcase as vectors. See AI_ASSISTANCE.md for project authorship."""
import argparse
import os
from pathlib import Path
from random import Random

from reportlab.graphics.barcode.qr import QrCodeWidget
from reportlab.graphics.renderPDF import draw
from reportlab.graphics.shapes import Drawing
from reportlab.lib.colors import HexColor
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen.canvas import Canvas


PAPER = "#F7F2E7"
INK = "#172D27"
GREEN = "#246451"
DEEP = "#184838"
MINT = "#DCEDBF"
GOLD = "#EBC566"
RUST = "#A94E37"
REPO = "https://github.com/RuMeoDiNhau/Mobile_Wifi_Optimizer"
LANDING_PAGE = "https://rumeodinhau.github.io/Mobile_Wifi_Optimizer/landing-page/"


def make_poster(path, link, fonts):
    for name, font in (("Regular", fonts[0]), ("Bold", fonts[1])):
        pdfmetrics.registerFont(TTFont(name, str(font)))
    c = Canvas(str(path), pagesize=(841 * mm, 1189 * mm), pageCompression=1)
    c.setTitle("Wi-Fi Location Optimizer / Product Showcase")
    c.setAuthor("Wi-Fi Location Optimizer")
    rng = Random(43)

    def y(top):
        return (1189 - top) * mm

    def label(x, top, words, size, color=INK, font="Regular"):
        c.setFillColor(HexColor(color))
        c.setFont(font, size * mm)
        c.drawString(x * mm, y(top), words)

    def box(x, top, w, h, color, radius=0):
        c.setFillColor(HexColor(color))
        c.roundRect(x * mm, y(top + h), w * mm, h * mm, radius * mm, stroke=0, fill=1)

    def sketch(points, color, width=1.25, wobble=0.75):
        c.setStrokeColor(HexColor(color))
        c.setLineWidth(width * mm)
        c.setLineCap(1)
        c.setLineJoin(1)
        path = c.beginPath()
        for i, (x, top) in enumerate(points):
            px = (x + rng.uniform(-wobble, wobble)) * mm
            py = y(top + rng.uniform(-wobble, wobble))
            if i == 0:
                path.moveTo(px, py)
            else:
                path.lineTo(px, py)
        c.drawPath(path)

    def circle(x, top, radius, fill):
        c.setFillColor(HexColor(fill))
        c.circle(x * mm, y(top), radius * mm, stroke=0, fill=1)

    box(0, 0, 841, 1189, PAPER)
    label(39, 50, "WI-FI LOCATION OPTIMIZER", 12, GREEN, "Bold")
    label(667, 50, "ANDROID  /  CO3043", 9, GREEN, "Bold")
    sketch([(38, 61), (801, 61)], GREEN, 0.8, 0)
    label(37, 132, "Cùng một Wi-Fi.", 55, INK, "Bold")
    label(37, 192, "Ngồi đâu thì ổn?", 55, GREEN, "Bold")
    label(40, 236, "So sánh hai chỗ ngồi trước giờ học online, tải tài liệu hay vào trận.", 17)
    sketch([(39, 204), (96, 206), (143, 209), (199, 208), (255, 205)], RUST, 2.25)

    box(40, 275, 761, 498, DEEP, 18)
    c.saveState()
    c.setFillColor(HexColor("#326552"))
    for row in range(18):
        for col in range(34):
            c.circle((72 + col * 21) * mm, y(320 + row * 23), 0.62 * mm, stroke=0, fill=1)
    c.restoreState()
    label(68, 313, "SƠ ĐỒ MINH HỌA MỘT PHÒNG", 10, "#E1ECD9", "Bold")

    # A room seen from above. The irregular strokes, textured surfaces and
    # annotated route evoke a plan sketched while walking between seats.
    box(108, 353, 579, 329, "#F0EDD7", 5)
    sketch([(112, 675), (109, 566), (111, 356), (285, 352), (466, 355),
            (688, 353), (684, 485), (688, 680), (516, 682), (495, 680)], "#F7F2E7", 4.0)
    sketch([(405, 681), (285, 682), (109, 680)], "#F7F2E7", 4.0)
    sketch([(405, 680), (406, 603), (448, 610), (476, 637), (491, 673)], GREEN, 1.4)
    sketch([(301, 355), (464, 355)], "#8DB4B0", 5)
    sketch([(303, 362), (465, 362)], "#8DB4B0", 1.1)
    box(148, 390, 165, 65, "#BFD8A9", 6)
    sketch([(151, 393), (309, 391), (313, 451), (151, 454), (151, 393)], GREEN, 2)
    for offset in range(0, 130, 12):
        sketch([(161 + offset, 447), (176 + offset, 397)], "#94B486", 0.85)
    box(202, 470, 58, 47, "#C6D7B1", 12)
    sketch([(211, 472), (249, 472), (258, 501), (244, 514), (219, 512), (207, 500), (211, 472)], GREEN, 2)
    label(159, 418, "Bàn học", 12, DEEP, "Bold")
    box(520, 503, 118, 145, "#E6C9AB", 10)
    box(529, 514, 100, 35, "#F5E5D0", 5)
    for top in range(561, 632, 12):
        sketch([(531, top), (626, top + 4)], "#BF9677", 0.85)
    label(543, 616, "Góc nghỉ", 11, RUST, "Bold")
    box(394, 402, 68, 24, "#C6D7B1", 6)
    sketch([(411, 403), (409, 386)], GREEN, 2)
    sketch([(449, 402), (447, 386)], GREEN, 2)
    circle(440, 414, 2.1, GREEN)
    label(391, 448, "Router", 10, GREEN, "Bold")
    for depth in (0, 11, 23):
        sketch([(402 - depth, 379 - depth), (414, 370 - depth),
                (435, 368 - depth), (452 + depth, 379 - depth)], GREEN, 1.5)
    for points in (
        [(266, 522), (304, 511), (352, 517)],
        [(365, 520), (402, 535), (440, 568)],
        [(451, 575), (480, 587), (518, 587)],
        [(518, 587), (508, 580)],
        [(518, 587), (507, 595)],
    ):
        sketch(points, RUST, 2.1)
    circle(239, 542, 17, GREEN)
    circle(584, 484, 17, RUST)
    label(233, 548, "A", 17, "#FFFFFF", "Bold")
    label(578, 490, "B", 17, "#FFFFFF", "Bold")
    label(100, 729, "Giữ nguyên Wi-Fi và nhu cầu để hai lượt đo dễ so sánh.", 15, MINT)

    for left, tag, title, lines in (
        (40, "01", "Chọn nhu cầu", ("Học online, tải tài liệu", "hoặc chơi game.")),
        (306, "02", "Đo ở hai chỗ", ("Chuyển chỗ ngồi, giữ", "cùng một mạng Wi-Fi.")),
        (572, "03", "Xem chỗ phù hợp", ("Đối chiếu điểm trong", "tab Đã lưu.")),
    ):
        sketch([(left, 816), (left + 227, 816)], GREEN, 1.4, 0)
        label(left, 856, tag, 16, RUST, "Bold")
        label(left, 891, title, 22, INK, "Bold")
        label(left, 920, lines[0], 15)
        label(left, 942, lines[1], 15)

    box(40, 990, 761, 161, MINT, 12)
    label(67, 1045, "Thử với điện thoại Android", 24, DEEP, "Bold")
    label(67, 1077, "Bật Wi-Fi, cấp quyền vị trí rồi mở tab Đo.", 15)
    label(67, 1109, "Quét mã để mở trang sản phẩm và tải bản cài đặt APK v1.1.0.", 13, GREEN)
    qr = QrCodeWidget(link, barLevel="M", barBorder=4)
    x1, y1, x2, y2 = qr.getBounds()
    size = 111 * mm
    drawing = Drawing(size, size, transform=[size / (x2 - x1), 0, 0, size / (y2 - y1), 0, 0])
    drawing.add(qr)
    box(657, 1015, 111, 111, "#FFFFFF")
    draw(drawing, c, 657 * mm, y(1126))
    c.linkURL(link, (657 * mm, y(1126), 768 * mm, y(1015)), relative=0)
    label(41, 1174, "TRƯỜNG ĐẠI HỌC BÁCH KHOA · ĐHQG TP.HCM", 8, GREEN, "Bold")
    label(649, 1174, "DECEMBER 2026 / A0", 8, GREEN, "Bold")
    c.showPage()
    c.save()


if __name__ == "__main__":
    here = Path(__file__).resolve().parent
    windows_fonts = Path(os.getenv("WINDIR", "C:/Windows")) / "Fonts"
    default = (windows_fonts / "arial.ttf", windows_fonts / "arialbd.ttf")
    if not default[0].exists():
        default = tuple(Path("/usr/share/fonts/truetype/dejavu") / name
                        for name in ("DejaVuSans.ttf", "DejaVuSans-Bold.ttf"))
    parser = argparse.ArgumentParser()
    parser.add_argument("--url", default=LANDING_PAGE)
    parser.add_argument("--output", type=Path, default=here / "poster-A0.pdf")
    parser.add_argument("--font", type=Path, default=default[0])
    parser.add_argument("--bold", type=Path, default=default[1])
    args = parser.parse_args()
    make_poster(args.output, args.url, (args.font, args.bold))
