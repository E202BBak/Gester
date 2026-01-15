import mediapipe as mp
from mediapipe.tasks import python # modelpipe python 쑬 때
from mediapipe.tasks.python import vision # modelpipe 중 vision 작업할 때
import cv2
from configs.settings import HAND_MODEL, POSE_MODEL

# hand
hand_baseoptions = mp.tasks.BaseOptions
hand_recognizer = mp.tasks.vision.GestureRecognizer
hand_recognizer_option = mp.tasks.vision.GestureRecognizerOptions
hand_recognizer_result = mp.tasks.vision.GestureRecognizerResult
hand_vision_runningmode = mp.tasks.vision.RunningMode

def print_result(result: hand_recognizer_result, output_image: mp.Image, timestamp_ms: int):
    print('gesture recognition result: {}'.format(result))

hand_options = hand_recognizer_option(
    base_options = hand_baseoptions(model_asset_path = HAND_MODEL),
    running_mode = hand_vision_runningmode.LIVE_STREAM,
    num_hands = 2
    result_callback = print_result
)
"""
# 나중에 커스텀 데이터로 학습 시켰을 때 필요
with hand_recognizer.create_from_options(hand_options) as recognizer:
    pass
"""

# body
body_baseoptions = mp.tasks.BaseOptions
body_recognizer = mp.tasks.vision.GestureRecognizer
body_recognizer_option = mp.tasks.vision.GestureRecognizerOptions
body_recognizer_result = mp.tasks.vision.GestureRecognizerResult
body_vision_runningmode = mp.tasks.vision.RunningMode


print(f"OpenCV 버전: {cv2.__version__}")
print(f"MediaPipe 버전: {mp.__version__}")
