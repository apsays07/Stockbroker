import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"

with open(log_path, "r", encoding="utf-8") as f:
    for line in f:
        try:
            data = json.loads(line)
            if data.get("step_index") == 101:
                tool_calls = data.get("tool_calls", [])
                for tc in tool_calls:
                    if tc.get("name") == "replace_file_content":
                        args = tc.get("args", {})
                        print("TARGET:")
                        print(repr(args.get("TargetContent")))
                        print("REPLACEMENT:")
                        print(repr(args.get("ReplacementContent")))
        except Exception as e:
            pass
