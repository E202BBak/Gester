"""
기본틀
오른손, 왼손 구분 말고도
하나의 손에서 다른 동작이 나왔을 때도 분류해야함
"""

from collections import deque
import collections

class GestureController:
    def __init__(self):
        # 1. 좌/우 독립 큐 버퍼 (각 최근 5프레임 저장)
        self.buffers = {
            "Left": deque(maxlen=5),
            "Right": deque(maxlen=5)
        }
        
    def process_frame(self, hand_results):
        """
        hand_results: {"Left": "Gesture_A", "Right": "Gesture_B"} 형태
        """
        smoothed_results = {}

        # 각 손에 대해 독립적으로 스무딩 수행
        for side in ["Left", "Right"]:
            current_gesture = hand_results.get(side, "None")
            self.buffers[side].append(current_gesture)
            
            # 버퍼 내 최빈값 계산
            if self.buffers[side]:
                smoothed = collections.Counter(self.buffers[side]).most_common(1)[0][0]
                smoothed_results[side] = smoothed
            else:
                smoothed_results[side] = "None"

        # 정제된 결과를 바탕으로 동작(ID) 분류 실행
        action_id = self.classify_combination(smoothed_results)
        
        if action_id:
            self.execute_action(action_id, smoothed_results)

    def classify_combination(self, smoothed_results):
        """
        정제된 제스처 조합을 바탕으로 특정 ID를 부여하는 로직
        """
        left = smoothed_results.get("Left", "None")
        right = smoothed_results.get("Right", "None")
        
        # 현재 프레임에 존재하는 제스처 집합 (중복 제거 및 None 제외)
        active_gestures = {left, right} - {"None"}

        # --- 규칙 1: 프레임 내 특정 제스처 2가지 조합 (순서/방향 상관 없음) ---
        # 예: Curve_Palm과 Curve_Palm_90이 동시에 보일 때
        if {"Curve_Palm", "Curve_Palm_90"}.issubset(active_gestures):
            return "ID_COMBINATION_CURVE"

        # --- 규칙 2: 오른손/왼손 각각의 특정 제스처 조합 (방향 중요) ---
        # 예: 양손 모두 Pointing_Up을 하고 있을 때
        if left == "Pointing_Up" and right == "Pointing_Up":
            return "ID_DOUBLE_POINTING"

        """
        나중에나 쓸 수 있는 것
        """
        if left == "Knife_Hand" and right == "Knife_Hand":
            return "ID_PRAY"
        
        if left == "Open_Palm" and right == "Open_Palm":
            return "ID_HONGCHEOL"
        
        if left == "Knife_Hand_90" and right == "Knife_Hand_90":
            return "ID_CLAB"
        
        if left == "Son_Pose" and right == "Son_Pose":
            # 검지, 엄지 랜드마크 값 가져와야함
            if landmark < 임계값:
                return "ID_SMALL"
            else:
                return "ID_BIG" 
    
        return None

    def execute_action(self, action_id, smoothed_results):
        # 최종 결정된 동작 ID 출력
        print(f"[ACTION DETECTED] {action_id} | Details: {smoothed_results}")