import cv2
import mediapipe as mp
import time
from mediapipe.tasks import python # modelpipe python 쑬 때
from mediapipe.tasks.python import vision # modelpipe 중 vision 작업할 때
from configs.settings import POSE_MODEL


# 전역 변수: 최신 결과를 저장
latest_pose_landmarks = None


"""
콜백 함수 정의
"""
def pose_callback(result: vision.PoseLandmarkerResult, output_image: mp.Image, timestamp_ms: int):
    global latest_pose_landmarks
    # pose_landmarks 속성에서 감지된 랜드마크 리스트를 가져옴
    if result.pose_landmarks:
        latest_pose_landmarks = result.pose_landmarks

"""
모델 설정
"""
base_options = mp.tasks.BaseOptions

body_options = vision.PoseLandmarkerOptions(
    base_options = base_options(
        model_asset_path = POSE_MODEL,
        delegate = python.BaseOptions.Delegate.GPU
    ),
    running_mode = vision.RunningMode.LIVE_STREAM,
    result_callback = pose_callback
)

body_landmarker = vision.PoseLandmarker.create_from_options(body_options)

cap = cv2.VideoCapture(0)

if not cap.isOpened():
    raise RuntimeError('웹캠을 열 수 없습니다.')

while cap.isOpened():
    ret, frame = cap.read()
    if not ret:
        break

    # 화면 설정
    h, w, _ = frame.shape
    mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=cv2.cvtColor(frame,cv2.COLOR_BGR2RGB)) # 색 변환, opencv로 불러오는거라 BGR로 불러오기 때문

    # 비동기 추론 호출 (타임스탬프는 밀리초 단위 정수여야 함)
    timestamp_ms = int(time.time() * 1000)
    body_landmarker.detect_async(mp_image, timestamp_ms)

    # 몸(어깨 랜드마크 표시)
    if latest_pose_landmarks:
        for landmarks in latest_pose_landmarks:
            # 1. 모든 랜드마크(0~32번) 그리기
            for i, lm in enumerate(landmarks):
                cx, cy = int(lm.x * w), int(lm.y * h)
                # 가시성(visibility)이 높은 경우만 그리기
                if lm.presence > 0.5:
                    cv2.circle(frame, (cx, cy), 3, (0, 255, 0), -1)
                    # 랜드마크 번호 표시 (디버깅용)
                    # cv2.putText(frame, str(i), (cx, cy), cv2.FONT_HERSHEY_SIMPLEX, 0.3, (255, 255, 255), 1)

            # 2. 어깨(11, 12) 중앙점 시각화 (트래킹 기준점)
            l_sh, r_sh = landmarks[11], landmarks[12]
            center_x = int(((l_sh.x + r_sh.x) / 2) * w)
            center_y = int(((l_sh.y + r_sh.y) / 2) * h)
            cv2.circle(frame, (center_x, center_y), 7, (0, 0, 255), -1) # 빨간색 중앙점

    cv2.imshow('Tracking Test', frame)
    if cv2.waitKey(1) & 0xFF == ord('q'):
        break

# 종료 시 자원 해제 필수
body_landmarker.close()
cap.release()
cv2.destroyAllWindows()