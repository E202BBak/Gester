"""
기본 웹캠 + 기본 mediapipe 제스처 인식 모델
"""

import mediapipe as mp
from mediapipe.tasks import python
from mediapipe.tasks.python import vision
import cv2

model_path = 'models/gesture_recognizer.task'
base_options = mp.tasks.BaseOptions(model_asset_path=model_path)

options = vision.GestureRecognizerOptions(base_options=base_options)
recognizer = vision.GestureRecognizer.create_from_options(options)

# 0번 장치: 기본 카메라 (노트북 내장 캠)
cap = cv2.VideoCapture(0)

if not cap.isOpened():
    raise RuntimeError('웹캠을 열 수 없습니다.')

while True:
    ret, frame = cap.read()
    if not ret:
        break

    # MediaPipe 형식으로 변환 (RGB)
    rgb_frame = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
    mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=rgb_frame)

    # 제스처 인식 실행
    recognition_result = recognizer.recognize(mp_image)

    if recognition_result.gestures:
        top_gesture = recognition_result.gestures[0][0]
        print(f"Gesture: {top_gesture.category_name}, Score: {top_gesture.score:.2f}")
    
    cv2.imshow('Webcam', frame)

    if cv2.waitKey(1) & 0xFF == ord('q'):  # q키 종료
        break

cap.release()
cv2.destroyAllWindows()