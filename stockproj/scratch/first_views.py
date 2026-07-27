import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"

with open(log_path, "r", encoding="utf-8") as f:
    for line_num, line in enumerate(f, 1):
        try:
            data = json.loads(line)
            step_index = data.get("step_index")
            step_type = data.get("type")
            content = data.get("content", "")
            
            # Print any view_file of Dashboard.jsx
            if step_type == "VIEW_FILE" and "Dashboard.jsx" in content:
                print(f"Line {line_num} | Step {step_index} | VIEW_FILE Dashboard.jsx")
                # print first line of content
                c_lines = content.splitlines()
                for cl in c_lines[:5]:
                    print("  ", cl)
        except Exception as e:
            pass
