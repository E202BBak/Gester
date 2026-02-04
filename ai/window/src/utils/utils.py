import psutil
import os
import time
import cv2
import mediapipe as mp
from mediapipe.tasks import python
from mediapipe.tasks.python import vision

class PerformanceMonitor:
    def __init__(self):
        self.process = psutil.Process(os.getpid())
        self.prev_time = 0
        self.start_time = 0

    # 1. 메모리 사용량 (MB)
    def get_memory_usage(self):
        mem_info = self.process.memory_info()
        return mem_info.rss / 1024 / 1024

    # 2. FPS 및 인퍼런스 타임 계산용 시작 점찍기
    def start_timer(self):
        self.start_time = time.time()

    # 3. 통계 데이터 계산
    def get_stats(self):
        curr_time = time.time()
        
        # FPS 계산
        fps = 1 / (curr_time - self.prev_time) if self.prev_time != 0 else 0
        self.prev_time = curr_time
        
        # 인퍼런스 지연 시간 (ms)
        latency = (curr_time - self.start_time) * 1000
        
        return {
            "fps": fps,
            "latency": latency,
            "memory": self.get_memory_usage(),
            "cpu": self.process.cpu_percent(interval=None)
        }

    # 4. 화면에 한꺼번에 그리기 (편의 기능)
    def draw_performance(self, frame, stats):
        display_text = [
            f"FPS: {stats['fps']:.1f}",
            f"Latency: {stats['latency']:.1f}ms",
            f"CPU: {stats['cpu']:.1f}%",
            f"Memory: {stats['memory']:.1f}MB"
        ]
        
        for i, text in enumerate(display_text):
            cv2.putText(frame, text, (10, 30 + (i * 30)), 
                        cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 255, 255), 2)
            
class Datacollector:
    def __init__(self, model_path, base_path="data"):
        self.base_path = base_path
        self.gesture_name = None
        self.save_path = None
        self.count = 0
        self.save_flag = False
        
        # 최신 결과를 담을 변수
        self.latest_landmarks = None

        # 1. LIVE_STREAM 모드 설정
        base_options = python.BaseOptions(model_asset_path=model_path)
        options = vision.HandLandmarkerOptions(
            base_options=base_options,
            running_mode=vision.RunningMode.LIVE_STREAM, # 실시간 스트림 모드
            num_hands=1,
            result_callback=self._update_result # 결과가 나오면 호출될 함수
        )
        self.detector = vision.HandLandmarker.create_from_options(options)

    def _update_result(self, result: vision.HandLandmarkerResult, output_image: mp.Image, timestamp_ms: int):
        """AI가 손을 찾으면 자동으로 호출되는 콜백 함수"""
        if result.hand_landmarks:
            self.latest_landmarks = result.hand_landmarks
        else:
            self.latest_landmarks = None

    def set_gesture(self, name):
        self.gesture_name = name
        self.save_path = os.path.join(self.base_path, name)
        os.makedirs(self.save_path, exist_ok=True)
        self.count = len([f for f in os.listdir(self.save_path) if f.endswith('.jpg')])
        print(f"📂 [{name}] 준비 완료. 현재 데이터: {self.count}개")

    def detect_async(self, frame, timestamp_ms):
        """비동기 방식으로 추론 요청 (결과는 콜백으로 전달됨)"""
        mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=cv2.cvtColor(frame, cv2.COLOR_BGR2RGB))
        self.detector.detect_async(mp_image, timestamp_ms)

    def draw_landmarks_manual(self, frame, hand_landmarks_list):
        """수동으로 점 찍기 (가장 최근의 인식 결과 사용)"""
        if not hand_landmarks_list:
            return

        h, w, _ = frame.shape
        for landmarks in hand_landmarks_list:
            for lm in landmarks:
                cx, cy = int(lm.x * w), int(lm.y * h)
                cv2.circle(frame, (cx, cy), 3, (0, 255, 0), -1)

    def save_frame(self, frame):
        """아무 가공 없는 원본 저장"""
        if self.gesture_name is None: return
        file_name = f"{self.gesture_name}_{self.count}.jpg"
        full_path = os.path.join(self.save_path, file_name)
        cv2.imwrite(full_path, frame)
        print(f"📸 원본 저장 완료 ({self.count}): {full_path}")
        self.count += 1