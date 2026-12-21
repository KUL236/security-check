import glob
import os

for ext in ["*.webp"]:
    for f in glob.glob(f"C:/Users/DELL/AndroidStudioProjects/AIPRIVACYAUDITOR/app/src/main/res/mipmap-*/{ext}"):
        print(f"Deleting old webp: {f}")
        os.remove(f)

print("Cleanup complete.")
