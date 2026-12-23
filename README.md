<p align="center"><img src="branding/lucent-icon.svg" width="96" alt=""></p>

# Lucent Client

[English](README.en.md) | **한국어** | [日本語](README.ja.md)

Minecraft: Java Edition용 Fabric 클라이언트 모드와 전용 데스크톱 런처입니다.

이 저장소에는 설치 파일과 안내만 있습니다. 문제나 의견은 [Issues](https://github.com/mojunseo/Lucentclient/issues)에 남겨 주세요.

## 기능

게임 안에서 **오른쪽 Shift**를 누르면 메뉴가 열립니다. 모듈의 스위치를 누르면 켜고 끄고, 나머지 부분을 누르면 옆에 설정이 열립니다. 모듈은 위쪽 검색창에서 찾거나 왼쪽의 분류 이름을 눌러 바로 갈 수 있습니다.

- **HUD**: FPS, 좌표, 키 입력 표시, CPS, 갑옷과 내구도, 효과, 핑, TPS, 서버 주소, 시계, 게임 시간, 접속 시간, 스톱워치(**J**), 속도, 나침반, 포만감, 아이템 개수, 인벤토리, 블록 정보, 리소스팩, 메모리. 위치 편집 화면에서 원하는 곳으로 드래그하고, 모듈마다 글자 색, 배경, 그림자, 크기를 바꿀 수 있습니다.
- **PvP**: 리치와 콤보 표시, 쿨다운, TNT 타이머, 누르는 동안 자신을 뒤에서 보는 스냅룩(**V**), 토글 달리기와 웅크리기, 줌(줌 중 휠로 배율 조절), 걷기·달리기·신속·비행마다 따로 조절하는 FOV 체인저.
- **화면**: 조준점, 피격 색, 블록 테두리, 불·방패·호박 등에 가리지 않는 시야, 손 위치, 내 이름표, 풀브라이트, 시간 바꾸기, 안개 끄기.
- **웨이포인트**(**B**): 원하는 곳이나 죽은 곳을 저장하고 화면에 표시.
- **성능**: 거리에 따른 엔티티와 블록 엔티티 컬링, 파티클 줄이기, 비와 눈 숨기기, 갑옷 거치대 같은 장식 숨기기.
- **기타**: 채팅(시각 표시, 같은 말 묶기, 더 긴 기록), 점수판, 플레이어 목록 핑, 보스바, 디스코드 Rich Presence.
- **치장품**: 천처럼 움직이는 망토, 깃털·드래곤·나비 날개, 모자, 헤일로. 지금은 자신에게만 보입니다.

## 설치

### 모드

Minecraft **1.21.4, 26.1 ~ 26.3**을 지원합니다.

1. [Fabric Loader](https://fabricmc.net/use/) 0.19.5 이상과 [Fabric API](https://modrinth.com/mod/fabric-api)를 설치합니다.
2. [Releases](https://github.com/mojunseo/Lucentclient/releases)에서 사용하는 Minecraft 버전에 맞는 jar를 받아 `mods` 폴더에 넣습니다.

| Minecraft | 파일 |
|---|---|
| 1.21.4 | `lucentclient-<버전>+1.21.4.jar` |
| 26.1, 26.1.1, 26.1.2 | `lucentclient-<버전>+26.1.2.jar` |
| 26.2 | `lucentclient-<버전>+26.2.jar` |
| 26.3 | `lucentclient-<버전>+26.3.jar` |

### 런처

[Releases](https://github.com/mojunseo/Lucentclient/releases)에서 받으세요. Windows는 `.exe` 또는 `.msi`, macOS는 `.dmg`, Linux는 `.AppImage`, `.deb`, `.rpm`입니다.

런처는 Microsoft 계정으로 로그인한 뒤 게임, Fabric, Java, Lucent Client를 알아서 설치합니다. 1.19 이상의 모든 Minecraft 버전을 고를 수 있고, Modrinth에서 모드를 추가할 수 있어요. 모드 목록은 모든 버전이 함께 쓰고, 플레이할 때 버전에 맞는 파일을 받아 넣습니다.

서버 화면에서는 내 컴퓨터에 마인크래프트 서버(기본 또는 Fabric)를 열 수 있습니다. 친구를 초대하고 `이름.puritymc.kr` 주소를 알려 주면 공유기 포트를 열지 않아도 들어올 수 있어요. 서버는 런처가 켜져 있는 동안 열려 있습니다. 주소 기능은 아직 준비 중이라, 지금은 서버를 연 컴퓨터에서만 들어갈 수 있습니다.

> 런처는 아직 코드 서명이 없습니다. Windows에서는 "추가 정보 → 실행"을, macOS에서는 앱을 우클릭한 뒤 "열기"를 누르세요.

## 라이선스

[모든 권리 보유](LICENSE). 공식 릴리즈는 자유롭게 설치해서 쓸 수 있지만, 허락 없이 수정하거나 다시 배포할 수 없습니다. v0.1.10까지는 Apache-2.0으로 배포했습니다.
