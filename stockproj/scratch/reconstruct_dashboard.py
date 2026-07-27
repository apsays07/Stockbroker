import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"
dashboard_path = r"c:\Users\anike\OneDrive\Desktop\SP\stockbrokeproj\stockproj\src\components\Dashboard.jsx"

if not os.path.exists(log_path):
    print("Log path not found!")
    exit(1)

# Read the current clean Dashboard.jsx as starting text
with open(dashboard_path, "r", encoding="utf-8") as f:
    current_text = f.read()

print(f"Starting reconstruction. Original file size: {len(current_text)} chars, lines: {len(current_text.splitlines())}")

# Parse log file for edits
edits = []
with open(log_path, "r", encoding="utf-8") as f:
    for line in f:
        try:
            data = json.loads(line)
            step_idx = data.get("step_index")
            # We only want edits from the previous session (step_index < 170)
            if step_idx is not None and step_idx < 170:
                tool_calls = data.get("tool_calls", [])
                for tc in tool_calls:
                    if tc.get("name") == "replace_file_content":
                        args = tc.get("args", {})
                        if "Dashboard.jsx" in args.get("TargetFile", ""):
                            edits.append({
                                "step": step_idx,
                                "target": args.get("TargetContent"),
                                "replacement": args.get("ReplacementContent"),
                                "desc": args.get("Description")
                            })
        except Exception as e:
            pass

print(f"Found {len(edits)} edits to apply.")

# Sort edits by step index to ensure chronological order
edits.sort(key=lambda x: x["step"])

for edit in edits:
    step = edit["step"]
    target = edit["target"]
    replacement = edit["replacement"]
    desc = edit["desc"]
    
    # Normalize line endings to avoid mismatches
    target_norm = target.replace("\r\n", "\n")
    current_text_norm = current_text.replace("\r\n", "\n")
    
    if target_norm in current_text_norm:
        current_text = current_text_norm.replace(target_norm, replacement.replace("\r\n", "\n"))
        print(f"Apply Success | Step {step} | Desc: {desc[:60]}...")
    else:
        # Try without strict normalization or search for substring
        print(f"Apply FAILED  | Step {step} | Desc: {desc[:60]}...")
        # Print a snippet of the target we couldn't find
        print(f"  Target snippet (first 100 chars): {repr(target[:100])}")

# Save the reconstructed file
reconstructed_path = dashboard_path + ".reconstructed"
with open(reconstructed_path, "w", encoding="utf-8") as f:
    f.write(current_text)

print(f"Reconstructed file written to {reconstructed_path}. Size: {len(current_text)} chars, lines: {len(current_text.splitlines())}")
