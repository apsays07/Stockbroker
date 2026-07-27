import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"

with open(log_path, "r", encoding="utf-8") as f:
    for line_num, line in enumerate(f, 1):
        try:
            data = json.loads(line)
            step_index = data.get("step_index")
            step_type = data.get("type")
            if step_idx := data.get("step_index"):
                if step_idx >= 170:
                    tool_calls = data.get("tool_calls", [])
                    for tc in tool_calls:
                        if tc.get("name") == "view_file" and "Dashboard.jsx" in tc.get("args", {}).get("AbsolutePath", ""):
                            args = tc.get("args", {})
                            print(f"Line {line_num} | Step {step_idx} | view_file Dashboard.jsx | Start: {args.get('StartLine')} | End: {args.get('EndLine')}")
        except Exception as e:
            pass
