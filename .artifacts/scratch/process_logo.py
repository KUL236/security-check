import os
import glob

files = glob.glob("C:/Users/DELL/Downloads/*.jpeg") + glob.glob("C:/Users/DELL/Downloads/*.jpg") + glob.glob("C:/Users/DELL/Downloads/*.png")
source_path = None
for f in files:
    if "WhatsApp Image" in f or "6638b" in f or "logo" in f.lower():
        source_path = f
        break

if not source_path and files:
    source_path = files[0]

if not source_path:
    print("No image found in Downloads!")
    exit(1)

print(f"Using source logo: {source_path}")

from PIL import Image, ImageDraw

img = Image.open(source_path).convert("RGBA")

def make_icon(size, output_path, round_mask=False):
    base = Image.new("RGBA", (size, size), (255, 255, 255, 255))
    padding = int(size * 0.15)
    target_size = size - (2 * padding)

    img_copy = img.copy()
    img_copy.thumbnail((target_size, target_size), Image.Resampling.LANCZOS)

    w, h = img_copy.size
    x = padding + (target_size - w) // 2
    y = padding + (target_size - h) // 2

    base.paste(img_copy, (x, y), img_copy)

    if round_mask:
        mask = Image.new("L", (size, size), 0)
        draw = ImageDraw.Draw(mask)
        draw.ellipse((0, 0, size, size), fill=255)
        base.putalpha(mask)

    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    base.save(output_path, "PNG")
    print(f"Saved {output_path}")

res_dir = "C:/Users/DELL/AndroidStudioProjects/AIPRIVACYAUDITOR/app/src/main/res"

make_icon(512, os.path.join(res_dir, "drawable", "ic_app_logo.png"))

densities = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192
}

for density, size in densities.items():
    make_icon(size, os.path.join(res_dir, density, "ic_launcher.png"))
    make_icon(size, os.path.join(res_dir, density, "ic_launcher_round.png"), round_mask=True)

print("Logo processing complete!")
