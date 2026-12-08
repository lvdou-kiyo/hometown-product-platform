from __future__ import annotations

import re
import sys
from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK, WD_LINE_SPACING
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor


BODY_FONT = "仿宋_GB2312"
HEADING_FONT = "仿宋_GB2312"
CODE_FONT = "Consolas"


def set_east_asia_font(run, name: str) -> None:
    run.font.name = name
    run._element.get_or_add_rPr().rFonts.set(qn("w:eastAsia"), name)


def clear_body(document: Document) -> None:
    body = document._element.body
    for child in list(body):
        if child.tag != qn("w:sectPr"):
            body.remove(child)


def configure_styles(document: Document) -> None:
    normal = document.styles["Normal"]
    normal.font.name = BODY_FONT
    normal.font.size = Pt(12)
    normal._element.get_or_add_rPr().rFonts.set(qn("w:eastAsia"), BODY_FONT)
    normal.paragraph_format.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    normal.paragraph_format.line_spacing = Pt(20)
    normal.paragraph_format.space_before = Pt(0)
    normal.paragraph_format.space_after = Pt(0)

    sizes = {"Heading 1": 16, "Heading 2": 15, "Heading 3": 14}
    for style_name, size in sizes.items():
        style = document.styles[style_name]
        style.font.name = HEADING_FONT
        style.font.size = Pt(size)
        style.font.bold = style_name != "Heading 3"
        style.font.color.rgb = RGBColor(0, 0, 0)
        style._element.get_or_add_rPr().rFonts.set(qn("w:eastAsia"), HEADING_FONT)
        style.paragraph_format.space_before = Pt(6)
        style.paragraph_format.space_after = Pt(6)
        style.paragraph_format.keep_with_next = True
        style.paragraph_format.first_line_indent = Cm(0)

    for style_name in ("TOC 1", "TOC 2", "TOC 3"):
        try:
            style = document.styles[style_name]
            style.font.name = BODY_FONT
            style.font.size = Pt(10.5)
            style._element.get_or_add_rPr().rFonts.set(qn("w:eastAsia"), BODY_FONT)
            style.paragraph_format.line_spacing_rule = WD_LINE_SPACING.EXACTLY
            style.paragraph_format.line_spacing = Pt(16)
            style.paragraph_format.space_before = Pt(0)
            style.paragraph_format.space_after = Pt(0)
        except KeyError:
            pass

    title = document.styles["Title"]
    title.font.name = "华文中宋"
    title.font.size = Pt(22)
    title.font.bold = True
    title.font.color.rgb = RGBColor(0, 0, 0)
    title._element.get_or_add_rPr().rFonts.set(qn("w:eastAsia"), "华文中宋")
    for border in title.element.xpath("./w:pPr/w:pBdr/w:bottom"):
        border.set(qn("w:val"), "nil")


def add_page_number(section) -> None:
    paragraph = section.footer.paragraphs[0]
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run()
    set_east_asia_font(run, BODY_FONT)
    run.font.size = Pt(9)
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instruction = OxmlElement("w:instrText")
    instruction.set(qn("xml:space"), "preserve")
    instruction.text = " PAGE "
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.extend([begin, instruction, end])


def add_cover(document: Document) -> None:
    for _ in range(2):
        document.add_paragraph()
    p = document.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("新乡工程学院")
    set_east_asia_font(r, "华文中宋")
    r.font.size = Pt(24)
    r.bold = True

    p = document.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("2026年秋《JAVA WEB应用开发》课程设计")
    set_east_asia_font(r, "华文中宋")
    r.font.size = Pt(18)
    r.bold = True

    for _ in range(3):
        document.add_paragraph()
    p = document.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("家乡特色产品交易平台的设计与实现")
    set_east_asia_font(r, "华文中宋")
    r.font.size = Pt(24)
    r.bold = True

    for _ in range(4):
        document.add_paragraph()
    info = [
        ("学生姓名：", "[填写姓名]"),
        ("学    号：", "[填写学号]"),
        ("班    级：", "[填写班级]"),
        ("导师姓名：", "刘尚旺 副教授"),
        ("完成时间：", "2026年12月"),
    ]
    for label, value in info:
        p = document.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r = p.add_run(f"{label}{value}")
        set_east_asia_font(r, "仿宋_GB2312")
        r.font.size = Pt(15)
        r.bold = True
    document.add_page_break()


def add_toc(document: Document) -> None:
    document.add_page_break()
    p = document.add_paragraph(style="Heading 1")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("目  录")
    set_east_asia_font(run, HEADING_FONT)
    run.font.size = Pt(16)
    toc_p = document.add_paragraph()
    run = toc_p.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instruction = OxmlElement("w:instrText")
    instruction.set(qn("xml:space"), "preserve")
    instruction.text = ' TOC \\o "1-3" \\h \\z \\u '
    separate = OxmlElement("w:fldChar")
    separate.set(qn("w:fldCharType"), "separate")
    placeholder = OxmlElement("w:t")
    placeholder.text = "打开 Word 后更新目录"
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.extend([begin, instruction, separate, placeholder, end])
    document.add_page_break()


def style_body_paragraph(p) -> None:
    p.paragraph_format.first_line_indent = Cm(0.74)
    p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    p.paragraph_format.line_spacing = Pt(20)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    for run in p.runs:
        set_east_asia_font(run, BODY_FONT)
        run.font.size = Pt(12)


def shade_cell(cell, fill: str) -> None:
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def apply_table_borders(table) -> None:
    tbl_pr = table._tbl.tblPr
    borders = OxmlElement("w:tblBorders")
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        element = OxmlElement(f"w:{edge}")
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), "6")
        element.set(qn("w:space"), "0")
        element.set(qn("w:color"), "C8C8C8")
        borders.append(element)
    tbl_pr.append(borders)


def add_table(document: Document, rows: list[list[str]]) -> None:
    if not rows:
        return
    cols = max(len(row) for row in rows)
    table = document.add_table(rows=len(rows), cols=cols)
    apply_table_borders(table)
    table.autofit = True
    header_props = OxmlElement("w:tblHeader")
    table.rows[0]._tr.get_or_add_trPr().append(header_props)
    for r_idx, row in enumerate(rows):
        for c_idx in range(cols):
            cell = table.cell(r_idx, c_idx)
            text = (row[c_idx] if c_idx < len(row) else "").replace("`", "").replace("**", "")
            cell.text = text
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            if r_idx == 0:
                shade_cell(cell, "E7E6E6")
            for p in cell.paragraphs:
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER if r_idx == 0 else WD_ALIGN_PARAGRAPH.LEFT
                for run in p.runs:
                    set_east_asia_font(run, BODY_FONT)
                    run.font.size = Pt(10.5)
                    if r_idx == 0:
                        run.bold = True
    document.add_paragraph()


def add_code_block(document: Document, lines: list[str]) -> None:
    table = document.add_table(rows=1, cols=1)
    apply_table_borders(table)
    cell = table.cell(0, 0)
    shade_cell(cell, "F5F5F5")
    cell.text = "\n".join(lines)
    for p in cell.paragraphs:
        p.paragraph_format.line_spacing = Pt(14)
        for run in p.runs:
            run.font.name = CODE_FONT
            run.font.size = Pt(9)
    document.add_paragraph()


def parse_markdown(markdown: str, document: Document, base_dir: Path) -> None:
    lines = markdown.splitlines()
    in_code = False
    code_lang = ""
    code_lines: list[str] = []
    table_rows: list[list[str]] = []
    started = False
    skip_manual_toc = False
    suppress_next_page_break = False

    def flush_table():
        nonlocal table_rows
        if table_rows:
            add_table(document, table_rows)
            table_rows = []

    for raw in lines:
        line = raw.rstrip()
        if not started:
            if line.strip() == "# 摘  要":
                started = True
            else:
                continue
        if skip_manual_toc:
            if line.startswith("# 第1章"):
                skip_manual_toc = False
                suppress_next_page_break = True
            else:
                continue
        if line.strip().startswith("```"):
            if in_code:
                if code_lang != "mermaid":
                    add_code_block(document, code_lines)
                code_lines = []
                in_code = False
                code_lang = ""
            else:
                flush_table()
                in_code = True
                code_lang = line.strip()[3:].strip()
            continue
        if in_code:
            code_lines.append(line)
            continue
        if line.startswith("|"):
            if re.match(r"^\|[\s:|-]+\|$", line):
                continue
            cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
            table_rows.append(cells)
            continue
        flush_table()
        stripped = line.strip()
        if not stripped or stripped.startswith("<!--") or stripped.startswith("<div"):
            continue
        if stripped.startswith("# "):
            text = stripped[2:].strip()
            if text == "目  录":
                add_toc(document)
                skip_manual_toc = True
                continue
            p = document.add_paragraph(style="Heading 1")
            if text.startswith("第") and not suppress_next_page_break:
                p.paragraph_format.page_break_before = True
            suppress_next_page_break = False
            p.alignment = WD_ALIGN_PARAGRAPH.LEFT
            run = p.add_run(text)
            set_east_asia_font(run, HEADING_FONT)
            continue
        if stripped.startswith("## "):
            p = document.add_paragraph(style="Heading 2")
            run = p.add_run(stripped[3:].strip())
            set_east_asia_font(run, HEADING_FONT)
            continue
        if stripped.startswith("### "):
            p = document.add_paragraph(style="Heading 3")
            run = p.add_run(stripped[4:].strip())
            set_east_asia_font(run, HEADING_FONT)
            continue
        if re.match(r"^(表|图)\d", stripped):
            p = document.add_paragraph()
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p.paragraph_format.space_before = Pt(3)
            p.paragraph_format.space_after = Pt(3)
            run = p.add_run(stripped)
            set_east_asia_font(run, BODY_FONT)
            run.font.size = Pt(10.5)
            run.bold = True
            continue
        image_match = re.match(r"!\[[^\]]*\]\(([^)]+)\)", stripped)
        if image_match:
            image_path = base_dir / image_match.group(1)
            paragraph = document.add_paragraph()
            paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
            paragraph.add_run().add_picture(str(image_path), width=Cm(15.5))
            continue
        p = document.add_paragraph()
        text = stripped.replace("**", "").replace("`", "")
        p.add_run(text)
        style_body_paragraph(p)


def main() -> None:
    if len(sys.argv) != 4:
        raise SystemExit("usage: build_course_report.py REFERENCE_DOCX REPORT_MD OUTPUT_DOCX")
    reference, markdown_path, output = map(Path, sys.argv[1:])
    document = Document(reference)
    clear_body(document)
    section = document.sections[0]
    section.page_width = Cm(21)
    section.page_height = Cm(29.7)
    section.top_margin = Cm(3)
    section.bottom_margin = Cm(3)
    section.left_margin = Cm(3)
    section.right_margin = Cm(3)
    configure_styles(document)
    add_page_number(section)
    add_cover(document)
    parse_markdown(
        markdown_path.read_text(encoding="utf-8"),
        document,
        markdown_path.parent,
    )
    document.core_properties.title = "家乡特色产品交易平台的设计与实现"
    document.core_properties.subject = "Java Web应用开发课程设计"
    document.save(output)
    print(output)


if __name__ == "__main__":
    main()
