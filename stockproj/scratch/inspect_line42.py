import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"

with open(log_path, "r", encoding="utf-8") as f:
    for line_num, line in enumerate(f, 1):
        try:
            data = json.loads(line)
            step_index = data.get("step_index")
            step_type = data.get("type")
            # If line_num is 42 (the line after line 41)
            if line_num == 42:
                print(f"Line {line_num} | Step {step_index} | Type: {step_type}")
                content = data.get("content", "")
                print("RAW CONTENT LINES:")
                for l in content.splitlines()[:20]:
                    print(repr(l))
        except Exception as e:
            pass
