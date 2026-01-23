# 🖐️ GestureGuide AI/CV

본 프로젝트는 삼성 S24의 온디바이스 AI 자원을 활용하여 사용자의 제스처를 인식하고, 위치를 실시간으로 추적하여 거치대 및 PPT를 제어하는 기능입니다.

## 🚀 프로젝트 개요
* **핵심 기능**: MediaPipe 기반 제스처 인식 및 OpenCV 기반 ROI 인체 트래킹
* **타겟 환경**: Samsung Galaxy S24 (Available: 2.3GB)
* **통신 아키텍처**: 
    - **Tracking**: USB CDC(Serial) → Raspberry Pi (모터 제어)
    - **Gesture**: Bluetooth HID → PC (PPT 제어)

---

## 📂 프로젝트 구조 (Directory Structure)

```text
HAND_GESTURE_PROJECT/
├── configs/                # 시스템 임계값 및 설정 상수 관리
│   └── settings.py         # ROI 크기, 데드존, 속도 가중치, 제스처 임계값 정의
├── data/                   # 커스텀 제스처 학습 데이터 및 테스트 이미지 보관
├── example/                # 간단한 테스트 코드 모음
├── models/                 # MediaPipe 온디바이스 추론 모델 파일 (.task)
│   └── gesture_recognizer.task
│   └── pose_landmarker_lite.task
├── src/                    # 메인 소스 코드 코드
│   ├── core/               # 핵심 AI/CV 알고리즘 엔진
│   │   ├── recognizer.py   # 상태 머신 기반 동적 제스처 분류 로직
│   │   └── tracker.py      # 중심점 ROI 이탈 판별 및 이동 평균 속도 계산
│   ├── comm/               # 외부 장치 통신 인터페이스
│   │   ├── usb_serial.py   # 라즈베리 파이 송신용 (USB CDC Protocol)
│   │   └── bt_hid.py       # PC 송신용 (Bluetooth HID Protocol)
│   ├── utils/              # 이미지 전처리 및 좌표 정규화 유틸리티
│   └── main.py             # 멀티스레드 제어 및 시스템 Entry Point
├── tests/                  # 유닛 테스트 및 모델 성능 검증 코드
│   └── general_gesture.py  # 기본 제스처 모델 추론 테스트
├── requirements.txt        # 의존성 패키지 목록 (mediapipe, opencv-python 등)
└── README.md               # 프로젝트 가이드라인 및 사양 정의서