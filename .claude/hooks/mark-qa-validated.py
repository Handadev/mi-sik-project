#!/usr/bin/env python3
"""
qa-validator 에이전트 실행 완료 후 검증 플래그를 생성하는 hook.
Task 도구가 "qa-validator" 또는 "품질 검증" 키워드를 포함할 때 플래그 파일 생성.
"""
import json
import sys
import os

def main():
    try:
        input_data = json.load(sys.stdin)
    except json.JSONDecodeError:
        sys.exit(0)
    
    tool_name = input_data.get("tool_name", "")
    tool_input = input_data.get("tool_input", {})
    
    # Task 도구 실행 완료 후
    if tool_name == "Task":
        description = tool_input.get("description", "").lower()
        prompt = tool_input.get("prompt", "").lower()
        
        # qa-validator 관련 키워드 확인
        qa_keywords = ["qa-validator", "qa validator", "품질 검증", "quality validation"]
        
        if any(kw in description or kw in prompt for kw in qa_keywords):
            # 검증 플래그 파일 생성
            project_dir = os.environ.get("CLAUDE_PROJECT_DIR", ".")
            flag_file = os.path.join(project_dir, ".claude", ".qa-validated")
            
            # 플래그 파일 생성
            with open(flag_file, "w") as f:
                f.write("validated")
            
            print("✅ qa-validator 검증 완료. Task 완료 가능.", file=sys.stderr)
    
    sys.exit(0)

if __name__ == "__main__":
    main()
