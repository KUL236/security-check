import shutil
import os

src = "C:/Users/DELL/AndroidStudioProjects/AIPRIVACYAUDITOR/app/build/outputs/apk/debug/app-debug.apk"
dst = "C:/Users/DELL/Downloads/AIPrivacyAuditor-debug.apk"

if os.path.exists(src):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copy2(src, dst)
    print(f"Successfully copied APK to {dst} (size: {os.path.getsize(dst)} bytes)")
else:
    print(f"Source APK not found at {src}")
    exit(1)
