import json
from pathlib import Path
from typing import List, Dict, Any


def convert(source_path: Path) -> List[Dict[str, Any]]:
    messages: List[Dict[str, Any]] = []
    with source_path.open(encoding="utf-8") as fh:
        for raw_line in fh:
            line = raw_line.strip()
            if not line:
                continue
            event = json.loads(line)
            if event.get("type") != "response_item":
                continue
            payload = event.get("payload", {})
            if payload.get("type") != "message":
                continue
            role = payload.get("role") or "assistant"
            parts: List[str] = []
            for chunk in payload.get("content", []):
                chunk_type = chunk.get("type")
                if chunk_type in {"input_text", "output_text"}:
                    parts.append(chunk.get("text", ""))
                elif chunk_type == "tool_log":
                    parts.append(f"[tool:{chunk.get('tool_name', '')}] {chunk.get('log', '')}")
                elif chunk_type == "image_asset":
                    parts.append(f"[image:{chunk.get('asset_id', '')}] {chunk.get('display_name', '') or ''}")
            text = "\n\n".join(filter(None, parts)).strip()
            if not text:
                continue
            messages.append({"role": role, "content": [{"type": "text", "text": text}]})
    return messages


def main():
    import argparse

    parser = argparse.ArgumentParser(description="Convert Codex rollout JSONL to trajectory.json format.")
    parser.add_argument("input", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()

    messages = convert(args.input)
    args.output.write_text(json.dumps(messages, indent=2), encoding="utf-8")


if __name__ == "__main__":
    main()
