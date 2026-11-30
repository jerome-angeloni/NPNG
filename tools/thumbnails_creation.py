"""Regenerate the 192x192 thumbnails from the full-size pictures.

Run from anywhere:  python3 tools/thumbnails_creation.py   (needs Pillow)

Layout (paths relative to the repository root, which is the parent of this file):
  assets/workouts/full/*.jpeg       full-size originals, never modified
  assets/workouts/thumbnails/*.webp generated 192x192 thumbnails

The repository `assets/` folder is also an Android asset source directory
(see app/build.gradle.kts), so regenerated thumbnails are packaged on the next build.
"""

from pathlib import Path

from PIL import Image, ImageOps

ROOT = Path(__file__).resolve().parent.parent
FULL = ROOT / "assets" / "workouts" / "full"
THUMBS = ROOT / "assets" / "workouts" / "thumbnails"

THUMB_SIZE = (192, 192)
EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp"}

THUMBS.mkdir(parents=True, exist_ok=True)


def main() -> None:
    print(f"source={FULL}")
    for path in sorted(FULL.iterdir()):
        if path.suffix.lower() not in EXTENSIONS:
            continue

        with Image.open(path) as img:
            # Correct phone orientation, then fit the whole exercise into a square.
            # This avoids cutting off hands or feet.
            img = ImageOps.exif_transpose(img).convert("RGB")
            img.thumbnail(THUMB_SIZE, Image.Resampling.LANCZOS)

            canvas = Image.new("RGB", THUMB_SIZE, "#eeeeee")
            x = (THUMB_SIZE[0] - img.width) // 2
            y = (THUMB_SIZE[1] - img.height) // 2
            canvas.paste(img, (x, y))

            canvas.save(
                THUMBS / (path.stem + ".webp"),
                "WEBP",
                quality=82,
                method=6,
            )

        print(f"Processed: {path.name}")

    print(f"\nFinished! Thumbnails: {THUMBS}")


if __name__ == "__main__":
    main()
