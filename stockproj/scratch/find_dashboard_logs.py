import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"

with open(log_path, "r", encoding="utf-8") as f:
    for line_num, line in enumerate(f, 1):
        try:
            data = json.loads(line)
            step_index = data.get("step_index")
            step_type = data.get("type")
            tool_calls = data.get("tool_calls", [])
            for tc in tool_calls:
                name = tc.get("name")
                args = tc.get("args", {})
                target = args.get("TargetFile", "")
                if "Dashboard.jsx" in target:
                    print(f"Line {line_num} | Step {step_index} | Type: {step_type} | Tool: {name} | Start: {args.get('StartLine')} | End: {args.get('EndLine')} | Desc: {args.get('Description') or args.get('Instruction')}")
        except Exception as e:
            pass
