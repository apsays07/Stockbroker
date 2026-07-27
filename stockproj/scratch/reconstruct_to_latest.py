import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"
step53_path = "Dashboard.jsx.step53"

if not os.path.exists(step53_path):
    print("Dashboard.jsx.step53 not found!")
    exit(1)

with open(step53_path, "r", encoding="utf-8") as f:
    current_text = f.read()

# Parse log file for edits from step 68 to 160
edits = []
with open(log_path, "r", encoding="utf-8") as f:
    for line in f:
        try:
            data = json.loads(line)
            step_idx = data.get("step_index")
            if step_idx is not None and 60 < step_idx < 170:
                tool_calls = data.get("tool_calls", [])
                for tc in tool_calls:
                    if tc.get("name") == "replace_file_content":
                        args = tc.get("args", {})
                        if "Dashboard.jsx" in args.get("TargetFile", ""):
                            edits.append({
                                "step": step_idx,
                                "target": args.get("TargetContent"),
                                "replacement": args.get("ReplacementContent"),
                                "desc": args.get("Description"),
                                "start": args.get("StartLine"),
                                "end": args.get("EndLine")
                            })
        except Exception as e:
            pass

# Sort edits chronologically
edits.sort(key=lambda x: x["step"])
print(f"Applying {len(edits)} edits chronologically...")

for edit in edits:
    step = edit["step"]
    target = edit["target"]
    replacement = edit["replacement"]
    desc = edit["desc"]
    start = edit["start"]
    end = edit["end"]
    
    # Normalize line endings
    target_norm = target.replace("\r\n", "\n").strip()
    current_text_norm = current_text.replace("\r\n", "\n")
    
    # We do a substring search. Since the target content is unique, we replace it.
    if target_norm in current_text_norm:
        current_text = current_text_norm.replace(target_norm, replacement.replace("\r\n", "\n"))
        print(f"Apply SUCCESS | Step {step} | Lines: {start}-{end} | Desc: {desc[:50]}...")
    else:
        # Let's try matching with some flexibility (whitespace/linebreaks tolerance)
        print(f"Apply FAILED  | Step {step} | Lines: {start}-{end} | Desc: {desc[:50]}...")
        # Print first few chars of target
        print(f"  Target starts with: {repr(target_norm[:120])}")
        print(f"  File length: {len(current_text.splitlines())} lines")

with open("Dashboard.jsx.reconstructed_latest", "w", encoding="utf-8") as f:
    f.write(current_text)

print(f"Reconstructed latest file size: {len(current_text.splitlines())} lines.")
