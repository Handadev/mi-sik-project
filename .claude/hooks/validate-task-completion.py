#!/usr/bin/env python3
"""
Task 완료 전 qa-validator 실행 여부를 확인하는 hook.
TaskUpdate 도구가 status를 "completed"로 변경할 때 경고를 출력합니다.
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
    
    # TaskUpdate가 status를 completed로 변경하는 경우
    if tool_name == "TaskUpdate":
        status = tool_input.get("status", "")
        if status == "completed":
            # 검증 플래그 파일 확인
            project_dir = os.environ.get("CLAUDE_PROJECT_DIR", ".")
            flag_file = os.path.join(project_dir, ".claude", ".qa-validated")
            
            if not os.path.exists(flag_file):
                # 경고 메시지 출력 (stderr로 출력하면 Claude에게 피드백됨)
                warning = """
⚠️ QA-VALIDATOR 미실행 경고 ⚠️

Task를 완료로 표시하기 전에 qa-validator 에이전트를 실행해야 합니다.

CLAUDE.md 작업 흐름:
1. 루트 task 확인
2. 컴포넌트 task `[ ]` → `[-]` 변경
3. 코드 작업 수행
4. **qa-validator 에이전트로 검증** ← 현재 단계
5. 컴포넌트 task `[-]` → `[x]` 변경
6. git commit 수행

qa-validator를 먼저 실행하세요:
Task tool로 subagent_type="general-purpose"를 사용하여 qa-validator 검증을 수행하세요.
"""
                print(warning, file=sys.stderr)
                # Exit code 2는 도구 호출을 차단하고 경고를 표시
                sys.exit(2)
            # 플래그 파일 유지 (여러 TaskUpdate가 통과할 수 있도록)
            # 다음 qa-validator 실행 전 수동 삭제 또는 새 세션에서 삭제
    
    sys.exit(0)

if __name__ == "__main__":
    main()
