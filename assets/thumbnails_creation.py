from pathlib import Path
from PIL import Image, ImageOps
import shutil

SOURCE = Path("workouts")
OUTPUT = Path("output")
print ("source="), SOURCE
FULL = OUTPUT / "full"
THUMBS = OUTPUT / "thumbnails"

THUMB_SIZE = (192, 192)

FULL.mkdir(parents=True, exist_ok=True)
THUMBS.mkdir(parents=True, exist_ok=True)

extensions = {".jpg", ".jpeg", ".png", ".webp"}

for path in SOURCE.iterdir():
    if path.suffix.lower() not in extensions:
        continue

    # Keep an untouched copy of the original
    shutil.copy2(path, FULL / path.name)

    # Open and correct image orientation
    with Image.open(path) as img:
        img = ImageOps.exif_transpose(img).convert("RGB")

        # Fit the entire exercise into a square.
        # This avoids cutting off hands or feet.
        img.thumbnail(THUMB_SIZE, Image.Resampling.LANCZOS)

        canvas = Image.new("RGB", THUMB_SIZE, "#eeeeee")

        x = (THUMB_SIZE[0] - img.width) // 2
        y = (THUMB_SIZE[1] - img.height) // 2

        canvas.paste(img, (x, y))

        # Save thumbnail as WebP
        output_name = path.stem + ".webp"
        canvas.save(
            THUMBS / output_name,
            "WEBP",
            quality=82,
            method=6
        )

    print(f"Processed: {path.name}")

print("\nFinished!")
print(f"Originals: {FULL}")
print(f"Thumbnails: {THUMBS}")

