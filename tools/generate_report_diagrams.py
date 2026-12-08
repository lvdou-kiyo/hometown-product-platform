from pathlib import Path

import fitz


FONT_PATH = r"C:\Windows\Fonts\simhei.ttf"
BLUE = (0.22, 0.38, 0.27)
ORANGE = (0.85, 0.36, 0.21)
LIGHT = (0.96, 0.95, 0.91)
LINE = (0.55, 0.57, 0.52)


def text(page, point, value, size=18, color=(0, 0, 0), align=fitz.TEXT_ALIGN_CENTER):
    shape = page.new_shape()
    shape.insert_text(
        point,
        value,
        fontsize=size,
        fontname="china",
        fontfile=FONT_PATH,
        color=color,
        text_align=align,
    )
    shape.commit()


def box(page, rect, value, fill=LIGHT):
    page.draw_rect(rect, color=LINE, fill=fill, width=1.1, radius=0.08)
    x0, y0, x1, y1 = rect
    text(page, fitz.Point((x0 + x1) / 2, (y0 + y1) / 2 + 5), value, 16)


def arrow(page, start, end):
    page.draw_line(start, end, color=LINE, width=1.8)
    end_rect = fitz.Rect(end.x - 5, end.y - 4, end.x + 5, end.y + 4)
    page.draw_polyline(
        [fitz.Point(end.x - 8, end.y - 5), end, fitz.Point(end.x - 8, end.y + 5)],
        color=LINE,
        width=1.8,
        closePath=True,
        fill=LINE,
    )


def architecture(output: Path):
    page = fitz.open().new_page(width=900, height=470)
    text(page, fitz.Point(450, 38), "家乡特色产品交易平台总体架构", 24, BLUE)
    box(page, fitz.Rect(325, 75, 575, 130), "浏览器：Vue 3 + Element Plus")
    box(page, fitz.Rect(325, 160, 575, 215), "Web 层：Controller / JWT / 全局异常")
    box(page, fitz.Rect(325, 245, 575, 300), "Service：商品、购物车、订单、评价")
    box(page, fitz.Rect(325, 330, 575, 385), "MyBatis-Plus Mapper")
    box(page, fitz.Rect(70, 330, 255, 385), "MySQL 8\nhometown_market", (0.91, 0.94, 0.88))
    box(page, fitz.Rect(645, 245, 830, 300), "Redis 7\n一次性验证码", (0.98, 0.92, 0.84))
    for y1, y2 in ((130, 160), (215, 245), (300, 330)):
        arrow(page, fitz.Point(450, y1), fitz.Point(450, y2))
    arrow(page, fitz.Point(325, 357), fitz.Point(255, 357))
    arrow(page, fitz.Point(575, 272), fitz.Point(645, 272))
    page.get_pixmap(matrix=fitz.Matrix(2, 2), alpha=False).save(output)
    page.parent.close()


def er_diagram(output: Path):
    page = fitz.open().new_page(width=900, height=520)
    text(page, fitz.Point(450, 38), "核心交易数据库 E-R 关系", 24, BLUE)
    box(page, fitz.Rect(55, 120, 235, 175), "sys_user\n买家 / 商家 / 管理员")
    box(page, fitz.Rect(335, 75, 565, 130), "merchant_shop\n商家店铺")
    box(page, fitz.Rect(645, 120, 845, 175), "product\n商品与库存")
    box(page, fitz.Rect(330, 215, 570, 270), "trade_order\n订单主表", (0.99, 0.90, 0.83))
    box(page, fitz.Rect(55, 215, 235, 270), "user_address\n收货地址")
    box(page, fitz.Rect(645, 215, 845, 270), "order_item\n订单商品快照")
    box(page, fitz.Rect(55, 340, 235, 395), "cart_item\n购物车")
    box(page, fitz.Rect(645, 340, 845, 395), "payment_record\n支付记录")
    box(page, fitz.Rect(330, 430, 570, 485), "product_review\n商品评价")
    connections = [
        ((235, 148), (335, 103)),
        ((565, 103), (645, 148)),
        ((235, 242), (330, 242)),
        ((450, 130), (450, 215)),
        ((570, 242), (645, 242)),
        ((235, 365), (330, 260)),
        ((645, 365), (570, 260)),
        ((565, 242), (645, 365)),
        ((450, 270), (450, 430)),
    ]
    for start, end in connections:
        arrow(page, fitz.Point(*start), fitz.Point(*end))
    page.get_pixmap(matrix=fitz.Matrix(2, 2), alpha=False).save(output)
    page.parent.close()


def main():
    output = Path(r"D:\codex\hometown-product-platform\docs\images")
    output.mkdir(parents=True, exist_ok=True)
    architecture(output / "architecture.png")
    er_diagram(output / "er-diagram.png")
    print(output)


if __name__ == "__main__":
    main()
