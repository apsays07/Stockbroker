import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"
dashboard_path = r"c:\Users\anike\OneDrive\Desktop\SP\stockbrokeproj\stockproj\src\components\Dashboard.jsx"

with open(log_path, "r", encoding="utf-8") as f:
    for line in f:
        try:
            data = json.loads(line)
            if data.get("step_index") == 68:
                tool_calls = data.get("tool_calls", [])
                for tc in tool_calls:
                    if tc.get("name") == "replace_file_content":
                        args = tc.get("args", {})
                        target = args.get("TargetContent")
                        print("TARGET CONTENT OF STEP 68:")
                        print(repr(target[:200]))
                        print("---")
                        
                        with open(dashboard_path, "r", encoding="utf-8") as df:
                            d_text = df.read()
                            # Check if parts of target are in dashboard_path
                            lines = target.splitlines()
                            for i in range(min(5, len(lines))):
                                line_to_find = lines[i]
                                print(f"Line {i}: {repr(line_to_find)} | In file: {line_to_find in d_text}")
        except Exception as e:
            pass
