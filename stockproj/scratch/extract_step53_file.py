import json
import os
import re

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"
reconstructed_file = {}

line_re = re.compile(r"^(\d+): (.*)$")

with open(log_path, "r", encoding="utf-8") as f:
    for line_num, line in enumerate(f, 1):
        try:
            data = json.loads(line)
            step_index = data.get("step_index")
            step_type = data.get("type")
            
            # Extract content from VIEW_FILE steps of Dashboard.jsx (response steps are 42, 45, 48, 50, 52, 54)
            if step_type == "VIEW_FILE" and step_index in [42, 45, 48, 50, 52, 54]:
                content = data.get("content", "")
                for c_line in content.splitlines():
                    m = line_re.match(c_line)
                    if m:
                        ln = int(m.group(1))
                        line_content = m.group(2)
                        reconstructed_file[ln] = line_content
        except Exception as e:
            pass

# Verify if we have all lines from 1 to 1442
missing_lines = []
for i in range(1, 1443):
    if i not in reconstructed_file:
        missing_lines.append(i)

print(f"Total lines reconstructed for step 53: {len(reconstructed_file)}")
print(f"Missing lines (first 20): {missing_lines[:20]} ... Total missing: {len(missing_lines)}")

# Save the step 53 file
with open("Dashboard.jsx.step53", "w", encoding="utf-8") as f:
    for i in sorted(reconstructed_file.keys()):
        f.write(reconstructed_file[i] + "\n")

print("Dashboard.jsx.step53 saved.")
