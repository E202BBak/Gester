import collections
from collections import deque
import math

class GestureRecognizer:
    def __init__(self):
        # 상태 제어 변수
        self.frame_len = 5
        self.angle_threshold = 30.0 # 다이얼 판정 임계값 (도)
        self.dist_threshold = 0.05 # 젓가락 판정 임계값 (정규화 거리)

        # 프레임 내에 최빈값 추출
        self.gesture_buffer = {
            "Left": deque(maxlen=self.frame_len),
            "Right": deque(maxlen=self.frame_len)
        }

        # 검지 끝, 손목 좌표 저장(각도 계산)
        # 각 프레임의 {finger_tip: (x, y), wrist: (x, y)} 형태로 저장
        self.coordinate_buffer = deque(maxlen=self.frame_len)

    def process_frame(self, hand_results, all_landmarks):
        """
        hand_results: {"Left": "Label", "Right": "Label"}
        all_landmarks: {"Left": [landmarks], "Right": [landmarks]}
        """
        # hand_results가 None이거나 비어있을 경우를 대비한 방어 코드
        if not hand_results:
            hand_results = {}

        hand_count = len(hand_results)

        # 각 손의 제스처를 버퍼에 추가
        for side in ["Left", "Right"]:
            # str()을 감싸서 None이 들어와도 "None" 문자열이 되도록 합니다.
            val = hand_results.get(side, "None")
            self.gesture_buffer[side].append(str(val) if val is not None else "None")

        # 손 개수에 따른 로직 분기
        if hand_count == 1:
            return self._handle_single_hand(hand_results, all_landmarks)
        elif hand_count == 2:
            return self._handle_double_hand(hand_results)
        
        # 데이터가 아예 잘 못 들어온 경우이므로
        return "ID_ERROR"
    
    def _handle_single_hand(self, hand_results, all_landmarks):
        side = list(hand_results.keys())[0] # 한 손이라서 0만 뽑아도 가능
        landmarks = all_landmarks[side]

        # 다이얼 돌리는 동작 분류를 위한 각도 저장
        index_tip = landmarks[8] # 검지 끝
        wrist = landmarks[0] # 손목
        self.coordinate_buffer.append({'tip': (index_tip.x, index_tip.y), 'wrist': (wrist.x, wrist.y)})

        # 단일 제스처
        smoothed_gesture = collections.Counter(self.gesture_buffer[side]).most_common(1)[0][0]

        # 젓가락 제스처 분류
        if smoothed_gesture in ["Victory", "Victory_90"]:
            dist = self._get_distance(landmarks[8], landmarks[12]) # 검지-중지 거리
            if dist < self.dist_threshold:
                return "ID_CHOPSTICKS_HORIZONTAL" if smoothed_gesture == "Victory" else "ID_CHOPSTICKS_VERTICAL"

        # 다이얼 제스처 분류
        if len(self.coordinate_buffer) == self.frame_len:
            angle_diff = self._calculate_angle_diff()
            if angle_diff > self.angle_threshold:
                self.coordinate_buffer.clear() # 중복 인식 방지, 버퍼 비우기
                return "ID_DIAL_TURN"

        # 잼잼 제스처 이상함

        return f"ID_{smoothed_gesture.upper()}"
    
    def _handle_double_hand(self, hand_results):
        left_g = collections.Counter(self.gesture_buffer["Left"]).most_common(1)[0][0]
        right_g = collections.Counter(self.gesture_buffer["Right"]).most_common(1)[0][0]

        # 숫자 1 1 (양손 Pointing_Up)
        if left_g == "Pointing_Up" and right_g == "Pointing_Up":
            return "ID_NUMBER_11"
        
        return "ID_DOUBLE_HAND_UNKNOWN"
    
    def _calculate_angle_diff(self):
        """첫 번째 프레임과 마지막 프레임의 검지-손목 벡터 각도 차이 계산"""
        start = self.coordinate_buffer[0]
        end = self.coordinate_buffer[-1]

        def get_angle(p1, p2):
            return math.atan2(p2[1] - p1[1], p2[0] - p1[0])

        angle1 = get_angle(start['wrist'], start['tip'])
        angle2 = get_angle(end['wrist'], end['tip'])

        return abs(math.degrees(angle2 - angle1))
    
    def _get_distance(self, p1, p2):
        """두 포인트 사이의 유클리드 거리 계산"""
        return math.sqrt((p1.x - p2.x)**2 + (p1.y - p2.y)**2)