# Gesture Recognition Dataset for Presentation Control

이 데이터셋은 발표 환경에서 S24를 활용한 AI 제스처 제어를 위해 구성되었습니다.

## 1. 기본 제스처 (Standard Gestures)
* **None**: 제스처 없음. 배경이나 의미 없는 손의 움직임
* **Open_Palm**: 🖐️ 모든 손가락을 다 편 상태 (정면)
* **Closed_Fist**: ✊ 모든 손가락을 꽉 쥔 주먹 상태
* **Pointing_Up**: ☝️ 주먹 상태에서 검지만 위로 편 상태
* **Thumb_Up**: 👍 엄지를 위로 세운 상태
* **Thumb_Down**: 👎 엄지를 아래로 내린 상태
* **Victory**: ✌️ 검지와 중지를 V자 모양으로 벌린 상태
* **Okay**: 👌 엄지와 검지로 원을 만들고 나머지 세 손가락은 편 상태
* **ILoveYou**: 🤟 엄지, 검지, 새끼손가락을 편 상태 (수어 '사랑해')
* **Call_hand**: 🤙 엄지와 새끼손가락만 펴서 전화기 모양을 만든 상태

## 2. 응용 및 변형 제스처 (Variation & Orientation)
* **Curve_Palm**: 🖐️ 모든 손가락을 갈고리처럼 약간 구부린 상태 (open과 close의 중간 단계)
* **Flat_Palm**: 🤚 손바닥 전체를 펴서 바닥과 평평하게 둔 상태 (손등이 천장을 향함)
* **Flat_Palm_Flip**: ✋ 손바닥 전체를 펴서 바닥과 평평하게 둔 상태를 뒤집은 상태 (손바닥이 천장을 향함)
* **Knife_Hand**: ✋ 손날을 세운 상태 (엄지가 나를 향함)

## 3. 회전 및 반전 제스처 (Rotated & Flipped)
* **Curve_Palm_90**: `Curve_Palm` 상태에서 손목을 몸 바깥쪽으로 90도 회전한 상태
* **ILoveYou_90**: `ILoveYou` 상태에서 몸 안쪽으로 90도 회전 (손등이 카메라를 향함)
* **Knife_Hand_90**: `Knife_Hand` 상태에서 몸 안쪽으로 90도 회전한 상태
* **Open_Palm_90**: `Open_Palm` 상태에서 몸 안쪽으로 90도 회전 (손등이 카메라를 향함)
* **Open_Palm_90_Filp**: `Open_Palm_90` 상태를 뒤집어 손바닥이 카메라를 향하게 한 상태
* **Open_Palm_135**: `Open_Palm` 상태에서 몸 안쪽으로 135도 회전 (손등이 카메라를 향함)
* **Victory_90**: `Victory` 상태에서 몸 안쪽으로 90도 회전 (손등이 카메라를 향함)
* **Pinky_90**: 주먹 상태에서 새끼손가락만 펴고 몸 안쪽으로 90도 회전 (손등이 카메라를 향함)

## 4. 특수 포즈 (Special Poses)
* **Son_pose_Left**: 손흥민 세레머니 시 **왼손**의 형태 (ㄴ자, 손등이 카메라)
* **Son_pose_Right**: 손흥민 세레머니 시 **오른손**의 형태 (ㄱ자, 손바닥이 카메라)

---
**Note:** `Filp` 명칭은 데이터셋 일관성을 위해 폴더명 그대로 유지되었습니다. (Flip의 오타 허용)