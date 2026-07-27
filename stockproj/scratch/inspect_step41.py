import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"

with open(log_path, "r", encoding="utf-8") as f:
    for line in f:
        try:
            data = json.loads(line)
            if data.get("step_index") == 41 and data.get("type") == "VIEW_FILE":
                content = data.get("content", "")
                print("RAW CONTENT LINES OF STEP 41:")
                for l in content.splitlines()[:20]:
                    print(repr(l))
        except Exception as e:
            pass
