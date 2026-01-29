# 추론 및 시각화 관련
import mediapipe as mp
from mediapipe.tasks import python # modelpipe python 쑬 때
from mediapipe.tasks.python import vision # modelpipe 중 vision 작업할 때
import cv2
from configs.settings import HAND_MODEL, POSE_MODEL

# 성능 분석
from src.utils.utils import PerformanceMonitor

# hand recognize
base_options = mp.tasks.BaseOptions

hand_gesture_options = vision.GestureRecognizerOptions(
    base_options = base_options(
        model_asset_path = HAND_MODEL,
        delegate = python.BaseOptions.Delegate.GPU),
        num_hands = 1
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
        delegate = python.BaseOptions.Delegate.GPU),
)

hand_gesture = vision.GestureRecognizer.create_from_options(hand_gesture_options)
body_landmarker = vision.PoseLandmarker.create_from_options(body_options)
    

cap = cv2.VideoCapture(0)
monitor = PerformanceMonitor()

if not cap.isOpened():
    raise RuntimeError('웹캠을 열 수 없습니다.')

while cap.isOpened():
    ret, frame = cap.read()
    if not ret:
        break

    # 측정 시작
    monitor.start_timer()

    # 화면 설정
    h, w, _ = frame.shape
    mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=cv2.cvtColor(frame,cv2.COLOR_BGR2RGB)) # 색 변환, opencv로 불러오는거라 BGR로 불러오기 때문

    # 추론
    recognition_result = hand_gesture.recognize(mp_image)
    body_result = body_landmarker.detect(mp_image)

    # 손 제스처 및 랜드마크 표시
    # 지금 cv로 그리는 것들은 나중에는 다 없앨 것들
    # 앱에서는 안보이는게 좋을 것 같음
    if recognition_result.hand_landmarks:
        for i, landmarker in enumerate(recognition_result.hand_landmarks):
            for lm in landmarker:
                cx, cy = int(lm.x * w), int(lm.y * h)
                cv2.circle(frame, (cx,cy), 3, (0,255,0), -1)

            if recognition_result.gestures:
                gesture_name = recognition_result.gestures[i][0].category_name
                cv2.putText(frame, gesture_name, (int(landmarker[0].x * w), int(landmarker[0].y * h) - 20),
                            cv2.FONT_HERSHEY_SIMPLEX, 1, (255, 0, 0), 2)

    # 몸(어깨 랜드마크 표시)
    if body_result.pose_landmarks:
        for landmarks in body_result.pose_landmarks:
            for idx in [11, 12]:
                lm = landmarks[idx]
                cx, cy = int(lm.x * w), int(lm.y * h)
                cv2.circle(frame, (cx,cy), 5, (0,0,255), -1)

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