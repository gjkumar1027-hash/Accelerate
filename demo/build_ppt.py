from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
from pptx.oxml.ns import qn

NAVY = RGBColor(0x0F, 0x25, 0x47)
NAVY_LIGHT = RGBColor(0x16, 0x34, 0x5F)
BLUE = RGBColor(0x4F, 0xA3, 0xFF)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
GREY = RGBColor(0xD7, 0xE0, 0xEE)
DARK_TEXT = RGBColor(0x1A, 0x1A, 0x2E)

SLIDE_W = Inches(13.333)
SLIDE_H = Inches(7.5)

prs = Presentation()
prs.slide_width = SLIDE_W
prs.slide_height = SLIDE_H
BLANK = prs.slide_layouts[6]


def add_slide(bg=NAVY):
    slide = prs.slides.add_slide(BLANK)
    bg_shape = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, 0, SLIDE_W, SLIDE_H)
    bg_shape.fill.solid()
    bg_shape.fill.fore_color.rgb = bg
    bg_shape.line.fill.background()
    bg_shape.shadow.inherit = False
    # send to back
    slide.shapes._spTree.remove(bg_shape._element)
    slide.shapes._spTree.insert(2, bg_shape._element)
    return slide


def add_text(slide, left, top, width, height, text, size=18, bold=False, color=WHITE,
             align=PP_ALIGN.LEFT, font="Segoe UI", anchor=None, line_spacing=None):
    box = slide.shapes.add_textbox(left, top, width, height)
    tf = box.text_frame
    tf.word_wrap = True
    if anchor:
        tf.vertical_anchor = anchor
    lines = text.split("\n")
    for i, line in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = line
        p.alignment = align
        if line_spacing:
            p.line_spacing = line_spacing
        for run in p.runs:
            run.font.size = Pt(size)
            run.font.bold = bold
            run.font.color.rgb = color
            run.font.name = font
    return box


def add_pill(slide, left, top, text, width=Inches(2.2), height=Inches(0.42)):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    shape.fill.solid()
    shape.fill.fore_color.rgb = RGBColor(0x1B, 0x3A, 0x66)
    shape.line.color.rgb = BLUE
    shape.line.width = Pt(1)
    shape.shadow.inherit = False
    tf = shape.text_frame
    tf.word_wrap = False
    tf.margin_left = Inches(0.05)
    tf.margin_right = Inches(0.05)
    p = tf.paragraphs[0]
    p.text = text
    p.alignment = PP_ALIGN.CENTER
    for run in p.runs:
        run.font.size = Pt(13)
        run.font.bold = True
        run.font.color.rgb = BLUE
    return shape


def add_box(slide, left, top, width, height, text, fill=RGBColor(0x1B, 0x3A, 0x66),
            border=BLUE, text_color=WHITE, size=14, bold=True):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    shape.fill.solid()
    shape.fill.fore_color.rgb = fill
    shape.line.color.rgb = border
    shape.line.width = Pt(1.25)
    shape.shadow.inherit = False
    tf = shape.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    p = tf.paragraphs[0]
    p.text = text
    p.alignment = PP_ALIGN.CENTER
    for run in p.runs:
        run.font.size = Pt(size)
        run.font.bold = bold
        run.font.color.rgb = text_color
    return shape


def add_bullets(slide, left, top, width, height, items, size=18, color=GREY, gap_pt=10):
    box = slide.shapes.add_textbox(left, top, width, height)
    tf = box.text_frame
    tf.word_wrap = True
    for i, item in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = f"•  {item}"
        p.space_after = Pt(gap_pt)
        for run in p.runs:
            run.font.size = Pt(size)
            run.font.color.rgb = color
            run.font.name = "Segoe UI"
    return box


def add_arrow_down(slide, left, top, height=Inches(0.35)):
    shape = slide.shapes.add_shape(MSO_SHAPE.DOWN_ARROW, left, top, Inches(0.3), height)
    shape.fill.solid()
    shape.fill.fore_color.rgb = BLUE
    shape.line.fill.background()
    shape.shadow.inherit = False
    return shape


# ---------------------------------------------------------------------------
# Slide 1 - Title
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(1), Inches(1.5), Inches(11.3), Inches(0.5), "CREDIT ORIGINATION · HACKATHON",
         size=14, bold=True, color=BLUE, align=PP_ALIGN.CENTER)
add_text(s, Inches(1), Inches(2.1), Inches(11.3), Inches(2.0), "Business Credit Application\nOpen API",
         size=44, bold=True, color=WHITE, align=PP_ALIGN.CENTER, line_spacing=1.1)
add_text(s, Inches(2), Inches(4.3), Inches(9.3), Inches(1.4),
         "Auto-populating the 600+ field BCA form from pluggable backend data sources — "
         "a dynamic wrapper service that connects the credit application to any number of "
         "upstream systems without code changes.",
         size=18, color=GREY, align=PP_ALIGN.CENTER, line_spacing=1.3)
add_pill(s, Inches(5.57), Inches(5.9), "CIB · SME · Facility Module Pilot", width=Inches(2.2))

# ---------------------------------------------------------------------------
# Slide 2 - Problem statement
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.5), Inches(11.9), Inches(0.7), "The Problem", size=32, bold=True)
add_bullets(s, Inches(0.9), Inches(1.5), Inches(11.5), Inches(5),
            [
                "Credit analysts fill in 600+ fields per Business Credit Application (BCA), largely by hand.",
                "Core data: client information, credit details, product terms, and facility amounts — "
                "mainly for CIB and SME clients.",
                "No automated data sources exist today, so most entry is manual — leading to duplication "
                "and inconsistency, especially in large syndicated deals.",
                "Facility letters are sometimes signed before the application is even created, and downstream "
                "re-entry by Operations introduces further discrepancies.",
                "Ongoing digitization of facility letters is a start — but there's no common integration "
                "layer to plug new data sources into the BCA form.",
            ], size=19, gap_pt=16)

# ---------------------------------------------------------------------------
# Slide 3 - Vision
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.5), Inches(11.9), Inches(0.7), "The Vision: An Open API for BCA", size=30, bold=True)
add_bullets(s, Inches(0.9), Inches(1.5), Inches(11.5), Inches(4.3),
            [
                "Auto-populate the BCA form — at least a first draft — from any connected data source.",
                "Not tied to a single application: the API must flex to multiple internal and external "
                "sources as they come online.",
                "Hackathon scope: pilot automation on the Facility module (always present, most critical "
                "section of a BCA).",
                "Long-term: automation across every field, governed by SLAs and controls per data source.",
            ], size=19, gap_pt=16)
add_pill(s, Inches(0.9), Inches(6.0), "Hackathon pilot: Facility module", width=Inches(3.0))
add_pill(s, Inches(4.1), Inches(6.0), "Long-term: all 600+ fields", width=Inches(2.6))

# ---------------------------------------------------------------------------
# Slide 4 - Architecture
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.4), Inches(11.9), Inches(0.6), "Architecture", size=30, bold=True)

ui_w, ui_h = Inches(6.5), Inches(0.7)
ui_left = (SLIDE_W - ui_w) / 2
add_box(s, ui_left, Inches(1.3), ui_w, ui_h, "React UI — dynamic tabs, auto-populated fields", size=16)
add_arrow_down(s, (SLIDE_W - Inches(0.3)) / 2, Inches(2.05))

wrap_w, wrap_h = Inches(7.5), Inches(0.7)
wrap_left = (SLIDE_W - wrap_w) / 2
add_box(s, wrap_left, Inches(2.5), wrap_w, wrap_h,
        "BCA Wrapper Service (Java / Spring Boot) — dynamic service registry", size=16,
        fill=RGBColor(0x24, 0x4A, 0x7D))
add_arrow_down(s, (SLIDE_W - Inches(0.3)) / 2, Inches(3.25))

svc_names = ["Scorecard\nFastAPI · 8001", "Facility\nFastAPI · 8002", "Cobower\nFastAPI · 8003",
             "Collateral\nFastAPI · 8004", "Collateral Owner\nFastAPI · 8005", "Balance Sheet\nFlask · 8006"]
n = len(svc_names)
box_w, box_h, gap = Inches(1.85), Inches(0.95), Inches(0.18)
total_w = n * box_w + (n - 1) * gap
start_left = (SLIDE_W - total_w) / 2
for i, name in enumerate(svc_names):
    left = start_left + i * (box_w + gap)
    fill = RGBColor(0x2E, 0x5D, 0x3F) if "Flask" in name else RGBColor(0x1B, 0x3A, 0x66)
    border = RGBColor(0x6F, 0xD6, 0x8C) if "Flask" in name else BLUE
    add_box(s, left, Inches(3.7), box_w, box_h, name, size=12, fill=fill, border=border)

add_text(s, Inches(1.2), Inches(5.0), Inches(11), Inches(0.9),
         "Each tab maps to one registered service. Any HTTP service qualifies — downstream "
         "services don't even need to share a language or framework (five are FastAPI, one is Flask).",
         size=16, color=GREY, align=PP_ALIGN.CENTER, line_spacing=1.3)

# ---------------------------------------------------------------------------
# Slide 5 - How the wrapper stays dynamic
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.5), Inches(11.9), Inches(0.7), "What Makes It Dynamic", size=30, bold=True)
add_bullets(s, Inches(0.9), Inches(1.5), Inches(11.5), Inches(5),
            [
                "ServiceDefinition config per tab: tabId, base URL, path template, HTTP method, and a "
                "response field mapping — all data, zero hardcoded Java.",
                "GET /api/bca/tabs — the UI asks the wrapper what tabs exist. No tab list is hardcoded "
                "in the frontend.",
                "GET /api/bca/{tabId}?applicationId=... — generic proxy: looks up the config, calls the "
                "downstream service, remaps its JSON onto the field names the UI expects.",
                "POST /api/admin/services — register a brand-new service at runtime. No wrapper code "
                "change. No restart.",
                "React UI fetches whatever fields come back and renders them — a new service's fields "
                "appear automatically, with no frontend changes either.",
            ], size=18, gap_pt=14)

# ---------------------------------------------------------------------------
# Slide 6 - Live example: adding balance sheet
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.5), Inches(11.9), Inches(0.7), "Live Example: Financial Balance Sheet", size=30, bold=True)
add_text(s, Inches(0.9), Inches(1.35), Inches(11.3), Inches(0.6),
         "Onboarded during the demo as a 6th tab, backed by a brand-new Flask service — "
         "a different framework than any of the other five.",
         size=17, color=GREY, line_spacing=1.3)

code_box = s.shapes.add_textbox(Inches(0.9), Inches(2.15), Inches(11.5), Inches(4.6))
tf = code_box.text_frame
tf.word_wrap = True
code_lines = [
    "POST http://localhost:9090/api/admin/services",
    "{",
    '  "tabId": "balance-sheet",',
    '  "label": "Financial Balance Sheet",',
    '  "serviceName": "Balance Sheet Service (Flask)",',
    '  "baseUrl": "http://localhost:8006",',
    '  "pathTemplate": "/balance-sheet/{applicationId}",',
    '  "method": "GET",',
    '  "responseMapping": {',
    '    "totalAssets": "totalAssets",',
    '    "totalLiabilities": "totalLiabilities",',
    '    "netWorth": "netWorth",',
    '    "statementDate": "statementDate",',
    '    "auditStatus": "auditStatus"',
    "  }",
    "}",
]
for i, line in enumerate(code_lines):
    p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
    p.text = line
    for run in p.runs:
        run.font.name = "Consolas"
        run.font.size = Pt(15)
        run.font.color.rgb = RGBColor(0xA5, 0xD6, 0xFF) if i > 0 else RGBColor(0x7E, 0xE7, 0x87)
bg = s.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(2.05), Inches(11.7), Inches(4.8))
bg.fill.solid()
bg.fill.fore_color.rgb = RGBColor(0x0B, 0x1A, 0x30)
bg.line.color.rgb = RGBColor(0x2A, 0x4A, 0x78)
bg.shadow.inherit = False
bg.text_frame.margin_left = Inches(0.25)
s.shapes._spTree.remove(bg._element)
s.shapes._spTree.insert(2, bg._element)
code_box.left, code_box.top = Inches(1.05), Inches(2.3)

# ---------------------------------------------------------------------------
# Slide 7 - Result
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.6), Inches(11.9), Inches(0.7), "Result", size=32, bold=True)
add_bullets(s, Inches(0.9), Inches(1.6), Inches(11.3), Inches(2.6),
            [
                "GET /api/bca/tabs now returns 6 tabs — Financial Balance Sheet included — with no restart.",
                "React UI shows the new tab immediately and auto-populates its 5 fields from the Flask service.",
                "The addition was then folded into services-config.json so it survives a cold restart too.",
            ], size=19, gap_pt=16)
tabs = ["Scorecard", "Facility", "Cobower", "Collateral", "Collateral Owner", "Financial Balance Sheet"]
n = len(tabs)
box_w, gap = Inches(1.85), Inches(0.15)
total_w = n * box_w + (n - 1) * gap
start_left = (SLIDE_W - total_w) / 2
for i, t in enumerate(tabs):
    left = start_left + i * (box_w + gap)
    fill = RGBColor(0x2E, 0x5D, 0x3F) if t == "Financial Balance Sheet" else RGBColor(0x1B, 0x3A, 0x66)
    border = RGBColor(0x6F, 0xD6, 0x8C) if t == "Financial Balance Sheet" else BLUE
    add_box(s, left, Inches(4.6), box_w, Inches(0.85), t, size=13, fill=fill, border=border)

# ---------------------------------------------------------------------------
# Slide 7b - Embedded demo video
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.4), Inches(11.9), Inches(0.7), "Demo Video", size=30, bold=True)
add_text(s, Inches(0.9), Inches(1.05), Inches(11.3), Inches(0.5),
         "Click to play — walks through the live UI, then registers the Balance Sheet "
         "service at runtime and shows the new tab appear.",
         size=15, color=GREY)

video_w, video_h = Inches(9.0), Inches(5.06)
video_left = (SLIDE_W - video_w) / 2
video_top = Inches(1.75)
s.shapes.add_movie(
    r"C:\Users\ADMIN\OneDrive\Desktop\Accerelate\demo\bca-demo.mp4",
    video_left, video_top, video_w, video_h,
    poster_frame_image=r"C:\Users\ADMIN\OneDrive\Desktop\Accerelate\demo\poster.jpg",
    mime_type="video/mp4",
)

# ---------------------------------------------------------------------------
# Slide 8 - Tech stack
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.5), Inches(11.9), Inches(0.7), "Tech Stack", size=30, bold=True)
cols = [
    ("Frontend", ["React (Vite)", "Fetches tabs + fields dynamically", "No hardcoded field lists"]),
    ("Wrapper / Gateway", ["Java 21, Spring Boot 3", "In-memory dynamic service registry", "Generic REST proxy + field mapper"]),
    ("Data Sources", ["5x FastAPI (Python)", "1x Flask (Python)", "Any HTTP service can be added"]),
]
col_w = Inches(3.9)
gap = Inches(0.35)
start_left = (SLIDE_W - (col_w * 3 + gap * 2)) / 2
for i, (title, items) in enumerate(cols):
    left = start_left + i * (col_w + gap)
    add_box(s, left, Inches(1.5), col_w, Inches(0.65), title, size=17, fill=RGBColor(0x24, 0x4A, 0x7D))
    add_bullets(s, left + Inches(0.15), Inches(2.35), col_w - Inches(0.3), Inches(3.5), items, size=15, gap_pt=10)

# ---------------------------------------------------------------------------
# Slide 9 - Roadmap
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(0.7), Inches(0.5), Inches(11.9), Inches(0.7), "Next Steps", size=30, bold=True)
add_bullets(s, Inches(0.9), Inches(1.6), Inches(11.3), Inches(5),
            [
                "Persist the service registry (currently in-memory for runtime adds) so onboarding survives "
                "a wrapper restart without a redeploy.",
                "Add field-type metadata to ServiceDefinition (date, currency, enum) so the UI can render "
                "richer inputs than plain text.",
                "Layer in governance: per-service SLAs, auth, and audit logging for the admin registration API.",
                "Extend from the Facility-module pilot to the full 600+ field BCA, and connect real upstream "
                "systems in place of the mock services.",
                "Align with the unified BCA form transformation program (90% common / 10% industry variance).",
            ], size=18, gap_pt=14)

# ---------------------------------------------------------------------------
# Slide 10 - Closing
# ---------------------------------------------------------------------------
s = add_slide()
add_text(s, Inches(1), Inches(2.6), Inches(11.3), Inches(1.6),
         "New Data Source =\n1 Microservice + 1 JSON Registration",
         size=36, bold=True, align=PP_ALIGN.CENTER, line_spacing=1.15)
add_text(s, Inches(2), Inches(4.5), Inches(9.3), Inches(1.2),
         "No wrapper redeploy. No frontend redeploy. No shared framework requirement.",
         size=18, color=GREY, align=PP_ALIGN.CENTER)
add_pill(s, Inches(5.67), Inches(5.8), "Thank you", width=Inches(2.0))

prs.save(r"C:\Users\ADMIN\OneDrive\Desktop\Accerelate\BCA_Open_API_Hackathon.pptx")
print("PPTX_SAVED")
