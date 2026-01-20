import psutil
import os
import time
import cv2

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
