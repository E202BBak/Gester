import os
import tensorflow as tf
from mediapipe_model_maker import gesture_recognizer
import numpy as np
import matplotlib.pyplot as plt
from sklearn.metrics import confusion_matrix
import seaborn as sns

# 하드웨어 체크
print("사용 가능한 GPU 장치:", tf.config.list_physical_devices('GPU'))

# 프로젝트 구조에 따른 경로 설정
# 현재 스크립트 위치를 기준으로 data/ 폴더를 찾습니다.
base_path = os.getcwd()
dataset_path = os.path.join(base_path, "data")
export_path = os.path.join(base_path, "models")

# 데이터셋 로드
# 25개 클래스의 이미지 데이터를 읽어옵니다.
data = gesture_recognizer.Dataset.from_folder(
    dirname=dataset_path,
    hparams=gesture_recognizer.HandDataPreprocessingParams()
)

# 데이터 분할 (학습용 80%, 검증용 10%, 테스트용 10%)
train_data, rest_data = data.split(0.8) # train -> 80%, 나머지 20%
validation_data, test_data = rest_data.split(0.5) # 나머지 20%에서 validation, test 0.5(10%)씩

# 하이퍼파라미터 설정 (64GB RAM 사양에 최적화)
hparams = gesture_recognizer.HParams(
    learning_rate=0.001,
    batch_size=32,      # 사양이 좋으므로 32~64까지 넉넉히 설정 가능합니다.
    epochs=100,          # 클래스가 많으므로 최소 20회 이상 학습을 권장합니다.
    export_dir=export_path
)
options = gesture_recognizer.GestureRecognizerOptions(hparams=hparams)

# 모델 생성 및 학습 시작
# RTX 4070 GPU가 여기서 본격적으로 일을 시작합니다.
model = gesture_recognizer.GestureRecognizer.create(
    train_data=train_data,
    validation_data=validation_data,
    options=options
)

# 오차 행렬(Confusion Matrix) 생성 및 저장
print("📊 테스트 데이터를 활용해 오차 행렬을 그리는 중...")
y_true = []
y_pred = []

for image, label in test_data.gen_tf_dataset():
    prediction = model._model.predict(image)
    y_true.append(np.argmax(label))
    y_pred.append(np.argmax(prediction))

labels = test_data.label_names
cm = confusion_matrix(y_true, y_pred)

plt.figure(figsize=(16, 12))
sns.heatmap(cm, annot=True, fmt='d', xticklabels=labels, yticklabels=labels, cmap='Greens')
plt.title(f'Confusion Matrix (Epochs: {hparams.epochs})')
plt.ylabel('Actual Gesture')
plt.xlabel('Predicted Gesture')
plt.xticks(rotation=45)
plt.tight_layout()
plt.savefig('confusion_matrix.png')
print("✅ 분석 완료! 'confusion_matrix.png'를 확인하세요.")

# 성능 평가
loss, acc = model.evaluate(test_data)
print(f"테스트 데이터셋 정확도: {acc:.4f}")

# 최종 모델 내보내기 (.task 파일 생성)
model.export_model()
print(f"학습 완료! 모델이 {export_path}/gesture_recognizer.task 에 저장되었습니다.")