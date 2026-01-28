import socket
import json

def start_server():
    # 블루투스 RFCOMM 소켓 생성
    server_sock = socket.socket(socket.AF_BLUETOOTH, socket.SOCK_STREAM, socket.BTPROTO_RFCOMM)
    
    # 안드로이드 BluetoothManager에서 1번 채널로 시도하므로 1번 사용
    port = 1
    server_sock.bind(("", port))
    server_sock.listen(1)

    print(f"라즈베리파이 수신 대기 중... (RFCOMM 채널 {port})")

    try:
        while True:
            client_sock, client_info = server_sock.accept()
            print(f"연결됨: {client_info}")

            try:
                while True:
                    # 데이터 수신 (안드로이드에서 \n으로 구분해서 보냄)
                    data = client_sock.recv(1024).decode('utf-8').strip()
                    if not data:
                        break

                    # 여러 줄이 뭉쳐서 올 경우를 대비해 분리 처리
                    for line in data.split('\n'):
                        if not line.strip(): continue
                    
                    # 수신된 원본 문자열 출력
                    print(f"Raw Data: {data.strip()}")

                    # JSON 파싱 테스트 (규격 확인)
                    try:
                        # 1. 안드로이드 규격에 맞춘 JSON 파싱
                        p = json.loads(line.strip())

                        # 2. 데이터 추출 (ex, ey, ev, sx, sy, sv)
                        # .get(key, 0)을 써서 혹시 모를 누락에 대비합니다.
                        ex, ey, ev = p.get('ex', 0), p.get('ey', 0), p.get('ev', 0)
                        sx, sy, sv = p.get('sx', 0), p.get('sy', 0), p.get('sv', 0)

                        # 3. 터미널 출력 (디버깅용)
                        print(f"[수신] 눈({ex:4}, {ey:4}) V:{ev:3} | 어깨({sx:4}, {sy:4}) V:{sv:3}")

                    except json.JSONDecodeError:
                        print("JSON 파싱 에러: 데이터가 잘렸거나 형식이 맞지 않음")

            except Exception as e:
                print(f"통신 중 오류: {e}")
            finally:
                client_sock.close()
                print("연결 종료. 다시 대기합니다...")

    except KeyboardInterrupt:
        print("\n서버 중단")
    finally:
        server_sock.close()

if __name__ == "__main__":
    start_server()