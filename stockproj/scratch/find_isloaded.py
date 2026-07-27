import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"

with open(log_path, "r", encoding="utf-8") as f:
    for line_num, line in enumerate(f, 1):
        try:
            data = json.loads(line)
            if "isLoaded" in line:
                print(f"Line {line_num} | Step {data.get('step_index')} | Type: {data.get('type')}")
        except Exception as e:
            pass
