from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "app/src/main/res/drawable-nodpi/anas_wordmark.png"
OUT.parent.mkdir(parents=True, exist_ok=True)

SIZE = 512
GREEN = (18, 61, 49, 255)
WHITE = (255, 255, 255, 255)
image = Image.new("RGBA", (SIZE, SIZE), GREEN)
draw = ImageDraw.Draw(image)
font_path = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
font = ImageFont.truetype(font_path, 74, layout_engine=ImageFont.Layout.RAQM)
label = "أنس | وِرد"
bbox = draw.textbbox((0, 0), label, font=font, direction="rtl", language="ar")
width = bbox[2] - bbox[0]
while width > 440 and font.size > 48:
    font = ImageFont.truetype(font_path, font.size - 2, layout_engine=ImageFont.Layout.RAQM)
    bbox = draw.textbbox((0, 0), label, font=font, direction="rtl", language="ar")
    width = bbox[2] - bbox[0]
x = (SIZE - width) / 2 - bbox[0]
y = (SIZE - (bbox[3] - bbox[1])) / 2 - bbox[1]
draw.text((x, y), label, font=font, fill=WHITE, direction="rtl", language="ar", embedded_color=False)
image.convert("RGB").save(OUT, format="PNG", optimize=True)
print(f"Generated {OUT} ({SIZE}x{SIZE})")
