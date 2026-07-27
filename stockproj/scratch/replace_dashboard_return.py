import os

dashboard_path = r"c:\Users\anike\OneDrive\Desktop\SP\stockbrokeproj\stockproj\src\components\Dashboard.jsx"
new_return_path = r"c:\Users\anike\OneDrive\Desktop\SP\stockbrokeproj\stockproj\scratch\new_return.jsx"

if not os.path.exists(dashboard_path):
    print("Dashboard.jsx not found!")
    exit(1)
if not os.path.exists(new_return_path):
    print("new_return.jsx not found!")
    exit(1)

with open(dashboard_path, "r", encoding="utf-8") as f:
    dashboard_lines = f.readlines()

with open(new_return_path, "r", encoding="utf-8") as f:
    new_return_text = f.read()

# 1-indexed lines: we want to replace from line 695 to 1887
# 0-indexed: we slice up to index 694 (exclusive) for the prefix, and index 1887 (inclusive) onwards for the suffix
prefix_lines = dashboard_lines[:694]
suffix_lines = dashboard_lines[1887:]

print(f"Prefix lines: {len(prefix_lines)} (ends with: {repr(prefix_lines[-1])})")
print(f"Suffix lines: {len(suffix_lines)} (starts with: {repr(suffix_lines[0] if suffix_lines else 'EOF')})")

reconstructed_content = "".join(prefix_lines) + new_return_text + "".join(suffix_lines)

with open(dashboard_path, "w", encoding="utf-8") as f:
    f.write(reconstructed_content)

print("Dashboard.jsx successfully updated with new return statement.")
