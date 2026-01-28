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
                    data = client_sock.recv(1024).decode('utf-8')
                    if not data:
                        break
                    
                    # 수신된 원본 문자열 출력
                    print(f"Raw Data: {data.strip()}")

                    # JSON 파싱 테스트 (규격 확인)
                    try:
                        parsed_json = json.loads(data.strip())
                        print(f"Parsed -> Dir: {parsed_json.get('dir')}, TX: {parsed_json.get('tx')}")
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