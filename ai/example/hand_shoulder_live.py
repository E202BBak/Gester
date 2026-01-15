# 추론 및 시각화 관련
import mediapipe as mp
from mediapipe.tasks import python # modelpipe python 쑬 때
from mediapipe.tasks.python import vision # modelpipe 중 vision 작업할 때
import cv2
from configs.settings import HAND_MODEL, POSE_MODEL

# 성능 분석
from src.utils.utils import PerformanceMonitor
import time

# 전역 변수: 비동기 처리의 지연 시간 계산을 위한 타임스탬프 맵
# {timestamp_ms: start_time_ms} 형태로 저장
request_start_times = {}

# 분석 결과 저장 변수
latest_hand_landmarks = None
latest_gesture_name = ""

"""
콜백 함수 정의 (AI 결과가 나오면 해당 함수 호출)
"""
def gesture_callback(result: vision.GestureRecognizerResult, output_image: mp.Image, timestamp_ms: int):
    global latest_hand_landmarks, latest_gesture_name

    current_time = time.time() * 1000
    start_time = request_start_times.pop(timestamp_ms, None) # 시작 시간 가져오고 삭제

    if start_time:
        latency = current_time - start_time
        # 터미널 결과 출력
        if result.gestures:
            gesture = result.gestures[0][0]
            print(f"[Gesture] {gesture.category_name} ({gesture.score:.2f}) | Latency: {latency:.1f}ms")
        else:
            # 손이 없어도 레이턴시는 찍기
            print(f"[Gesture] No hand detected | Latency: {latency:.1f}ms")

    if result.hand_landmarks:
        latest_hand_landmarks = result.hand_landmarks
        latest_gesture_name = result.gestures[0][0].category_name
    else:
        latest_hand_landmarks = None

def pose_callback(result: vision.PoseLandmarkerResult, output_image: mp.Image, timestamp_ms: int):
    """포즈 인식 결과 처리 콜백"""
    # 포즈는 데이터가 많으니 레이턴시만 확인하고 넘어갑니다.
    # 필요하면 위와 똑같이 Latency 계산 로직 추가 가능
    if result.pose_landmarks:
        # print(f"[Pose] Pose detected at timestamp {timestamp_ms}")
        pass

"""
모델 설정
"""
# hand recognize
base_options = mp.tasks.BaseOptions

hand_gesture_options = vision.GestureRecognizerOptions(
    base_options = base_options(
        model_asset_path = HAND_MODEL,
        delegate = python.BaseOptions.Delegate.GPU
    ),
    running_mode = vision.RunningMode.LIVE_STREAM,
    num_hands = 2,
    result_callback = gesture_callback
)
"""
# 나중에 커스텀 데이터로 학습 시켰을 때 필요
with hand_recognizer.create_from_options(hand_options) as recognizer:
    pass
"""

# body
body_options = vision.PoseLandmarkerOptions(
    base_options = base_options(
        model_asset_path = POSE_MODEL,
        delegate = python.BaseOptions.Delegate.GPU
    ),
    running_mode = vision.RunningMode.LIVE_STREAM,
    result_callback = pose_callback
)

hand_gesture = vision.GestureRecognizer.create_from_options(hand_gesture_options)
body_landmarker = vision.PoseLandmarker.create_from_options(body_options)

cap = cv2.VideoCapture(0)
monitor = PerformanceMonitor()

print("LIVE_STREAM 테스트 시작! 터미널 로그를 확인하세요.")

if not cap.isOpened():
    raise RuntimeError('웹캠을 열 수 없습니다.')

while cap.isOpened():
    ret, frame = cap.read()
    if not ret:
        break

    # 화면 설정
    h, w, _ = frame.shape
    mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=cv2.cvtColor(frame,cv2.COLOR_BGR2RGB)) # 색 변환, opencv로 불러오는거라 BGR로 불러오기 때문

    # 타임스탬프 생성 (밀리초 단위)
    timestamp_ms = int(time.time() * 1000)
    
    # 시작 시간 기록 (레이턴시 계산)
    request_start_times[timestamp_ms] = timestamp_ms

    # 비동기 추론
    hand_gesture.recognize_async(mp_image, timestamp_ms)
    body_landmarker.detect_async(mp_image, timestamp_ms)

    if latest_hand_landmarks:
        for landmarks in latest_hand_landmarks:
            for lm in landmarks:
                cx, cy = int(lm.x * w), int(lm.y * h)
                cv2.circle(frame, (cx, cy), 3, (0, 255, 0), -1)
        cv2.putText(frame, latest_gesture_name, (50,150), cv2.FONT_HERSHEY_SIMPLEX, 1, (255, 0, 0), 2)
    
    stats = monitor.get_stats()
    monitor.draw_performance(frame, stats)
    
    cv2.imshow('webcam', frame)

    if cv2.waitKey(1) & 0xFF == ord('q'):
        break

# 종료 시 자원 해제 필수
hand_gesture.close()
body_landmarker.close()
cap.release()
cv2.destroyAllWindows()