import json
import os

log_path = r"C:\Users\anike\.gemini\antigravity\brain\891869cb-8fff-45ad-abb3-00d06996c9af\.system_generated\logs\transcript_full.jsonl"
step53_path = "Dashboard.jsx.step53"

if not os.path.exists(step53_path):
    print("Dashboard.jsx.step53 not found!")
    exit(1)

with open(step53_path, "r", encoding="utf-8") as f:
    file_lines = f.read().splitlines()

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
print(f"Applying {len(edits)} edits by line numbers...")

for edit in edits:
    step = edit["step"]
    target = edit["target"]
    replacement = edit["replacement"]
    desc = edit["desc"]
    start_line = edit["start"]
    end_line = edit["end"]
    
    # 1-based to 0-based indices
    start_idx = start_line - 1
    end_idx = end_line # slice end is exclusive
    
    # Extract the lines in the range
    extracted_lines = file_lines[start_idx:end_idx]
    extracted_content = "\n".join(extracted_lines).strip()
    target_norm = target.replace("\r\n", "\n").strip()
    
    # Let's compare normalized versions
    if extracted_content.replace(" ", "").replace("\n", "") == target_norm.replace(" ", "").replace("\n", ""):
        # Match success!
        replacement_lines = replacement.replace("\r\n", "\n").splitlines()
        file_lines[start_idx:end_idx] = replacement_lines
        print(f"SUCCESS | Step {step} | Lines: {start_line}-{end_line} | Desc: {desc[:50]}...")
    else:
        print(f"WARNING Mismatch | Step {step} | Lines: {start_line}-{end_line} | Desc: {desc[:50]}")
        print(f"  Expected: {repr(target_norm[:100])}")
        print(f"  Got in file: {repr(extracted_content[:100])}")
        # Even if it is a mismatch (e.g. minor shifts or index adjustments), let's see if we should fallback or try to find it nearby
        # Try to find the exact target string within +/- 5 lines of the index
        found = False
        for offset in range(-5, 6):
            check_start = start_idx + offset
            check_end = end_idx + offset
            if check_start >= 0 and check_end <= len(file_lines):
                check_lines = file_lines[check_start:check_end]
                check_content = "\n".join(check_lines).strip()
                if check_content.replace(" ", "").replace("\n", "") == target_norm.replace(" ", "").replace("\n", ""):
                    file_lines[check_start:check_end] = replacement.replace("\r\n", "\n").splitlines()
                    print(f"  -> Found and replaced at shifted index (offset {offset})!")
                    found = True
                    break
        if not found:
            # Fallback to string replace if unique in the whole file
            target_count = "\n".join(file_lines).count(target_norm)
            if target_count == 1:
                file_text = "\n".join(file_lines)
                file_text = file_text.replace(target_norm, replacement.replace("\r\n", "\n"))
                file_lines = file_text.splitlines()
                print(f"  -> Found and replaced via unique string match in the whole file!")
            else:
                print(f"  -> CRITICAL: Could not find match (occurrences: {target_count})")

# Write the final reconstructed file
with open("Dashboard.jsx.reconstructed_by_lines", "w", encoding="utf-8") as f:
    f.write("\n".join(file_lines) + "\n")

print(f"Reconstructed by lines file written. Total lines: {len(file_lines)}")
