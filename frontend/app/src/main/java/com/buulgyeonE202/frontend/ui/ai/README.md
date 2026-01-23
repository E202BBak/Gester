> 나중에 삭제하겠습니다.

### 📂 폴더 및 파일 역할

1. **`AiFragment.kt` (View)**
    - 카메라 프리뷰 화면을 구성하고 `OverlayView`를 통해 분석 결과를 렌더링합니다.
    - `CameraX` 라이브러리를 사용하여 실시간 프레임을 `MediaPipeDataSource`로 전달합니다.

2. **`AiViewModel.kt` (ViewModel)**
    - MediaPipe로부터 전달받은 Raw 데이터를 가공합니다.
    - **하이브리드 필터링**: 5프레임 버퍼(`ArrayDeque`)를 이용한 최빈값 추출(Smoothing) 로직을 수행합니다.
    - 최종 확정된 `Action ID`를 `LiveData` 형태로 발행하여 UI와 블루투스 매니저에 공유합니다.

3. **`OverlayView.kt` (Custom View)**
    - 카메라 화면 위에 손 랜드마크(0~20번)와 포즈 가이드라인을 그립니다.
    - 현재 인식 중인 동작의 상태(ID, 방향 등)를 텍스트로 시각화하여 디버깅을 돕습니다.

### 💾 관련 리소스 (Assets)
- 모델 파일 위치: `app/src/main/assets/`
- 사용 모델:
    - `gesture_recognizer.task`: 제스처 인식
    - `pose_landmarker_lite.task`: 사람 추적 및 어깨 좌표 추출