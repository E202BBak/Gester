import cv2
import time
import json
import mediapipe as mp
from mediapipe.tasks import python
from mediapipe.tasks.python import vision
from configs.settings import POSE_MODEL

# 1. 전역 변수 및 결과 저장소
latest_pose_landmarks = None
request_start_times = {}

def calculate_center_all(landmarks, indices):
    """지정한 인덱스들의 중심 좌표 반환 (가시성 상관없이 좌표 계산)"""
    if not landmarks: return 0.0, 0.0
    
    target_points = [landmarks[i] for i in indices]
    avg_x = sum([p.x for p in target_points]) / len(target_points)
    avg_y = sum([p.y for p in target_points]) / len(target_points)
    return round(avg_x, 4), round(avg_y, 4)

# 2. 비동기 콜백 함수
def pose_callback(result: vision.PoseLandmarkerResult, output_image: mp.Image, timestamp_ms: int):
    global latest_pose_landmarks
    if result.pose_landmarks:
        latest_pose_landmarks = result.pose_landmarks[0]

# 3. Pose Landmarker 설정
base_options = mp.tasks.BaseOptions
pose_options = vision.PoseLandmarkerOptions(
    base_options=base_options(
        model_asset_path= POSE_MODEL,
        delegate=python.BaseOptions.Delegate.GPU
    ),
    running_mode=vision.RunningMode.LIVE_STREAM,
    result_callback=pose_callback
)

pose_landmarker = vision.PoseLandmarker.create_from_options(pose_options)
cap = cv2.VideoCapture(0)

print("--- Multi-Point Tracking Started ---")

while cap.isOpened():
    ret, frame = cap.read()
    if not ret: break

    h, w, _ = frame.shape
    mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=cv2.cvtColor(frame, cv2.COLOR_BGR2RGB))
    
    timestamp_ms = int(time.time() * 1000)
    request_start_times[timestamp_ms] = timestamp_ms
    pose_landmarker.detect_async(mp_image, timestamp_ms)

    # 시각화용 가이드라인 (1/3, 2/3 지점)
    cv2.line(frame, (w // 3, 0), (w // 3, h), (200, 200, 200), 1)
    cv2.line(frame, (2 * w // 3, 0), (2 * w // 3, h), (200, 200, 200), 1)

    # 4. 세 가지 중심점 동시 계산 및 JSON 생성
    if latest_pose_landmarks:
        # 각 부위별 중심점 좌표 추출
        ex, ey = calculate_center_all(latest_pose_landmarks, [2, 5])          # Eyes
        sx, sy = calculate_center_all(latest_pose_landmarks, [11, 12])        # Shoulders
        tx, ty = calculate_center_all(latest_pose_landmarks, [11, 12, 23, 24]) # Torso
        
        # 픽셀 기준으로 임계값 설정 (실수 오차 방지)
        w_1_3 = w // 3
        w_2_3 = (w * 2) // 3

        # 각 부위의 x 좌표를 실제 픽셀 위치로 변환
        ex_px, sx_px, tx_px = ex * w, sx * w, tx * w

        # 방향 판정 로직: 어느 하나라도 경계를 벗어나면 발동!
        direction = "CENTER"
        if ex_px < w_1_3 or sx_px < w_1_3 or tx_px < w_1_3:
            direction = "LEFT"
        elif ex_px > w_2_3 or sx_px > w_2_3 or tx_px > w_2_3:
            direction = "RIGHT"

        # 요청하신 JSON 형식 ({} 안만 수정)
        # e: eyes, s: shoulders, t: torso
        json_string = f'{{"ex":{ex},"ey":{ey},"sx":{sx},"sy":{sy},"tx":{tx},"ty":{ty}}}\n'
        print(json_string, end="", flush=True)

        # 6. 시각화 (각 점을 다른 색상으로 표시)
        cv2.line(frame, (w_1_3, 0), (w_1_3, h), (100, 100, 100), 1)
        cv2.line(frame, (w_2_3, 0), (w_2_3, h), (100, 100, 100), 1)

        cv2.circle(frame, (int(ex * w), int(ey * h)), 8, (255, 0, 0), -1)   # Eyes: Blue
        cv2.circle(frame, (int(sx * w), int(sy * h)), 8, (0, 255, 0), -1)   # Shoulders: Green
        cv2.circle(frame, (int(tx * w), int(ty * h)), 8, (0, 0, 255), -1)   # Torso: Red

        # 좌표 텍스트 출력
        cv2.putText(frame, f"E: {ex}, {ey}", (10, 30), cv2.FONT_HERSHEY_SIMPLEX, 0.5, (255, 0, 0), 1)
        cv2.putText(frame, f"S: {sx}, {sy}", (10, 50), cv2.FONT_HERSHEY_SIMPLEX, 0.5, (0, 255, 0), 1)
        cv2.putText(frame, f"T: {tx}, {ty}", (10, 70), cv2.FONT_HERSHEY_SIMPLEX, 0.5, (0, 0, 255), 1)

        # 상태 출력
        color = (0, 0, 255) if direction != "CENTER" else (0, 255, 0)
        cv2.putText(frame, f"DIR: {direction}", (w // 2 - 70, 50), 
                    cv2.FONT_HERSHEY_DUPLEX, 1.2, color, 2)

    cv2.imshow('Multi-Point Redundant Tracking', frame)

    if cv2.waitKey(1) & 0xFF == ord('q'):
        break

pose_landmarker.close()
cap.release()
cv2.destroyAllWindows()