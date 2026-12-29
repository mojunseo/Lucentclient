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
- **치장품**: 무늬가 살아 움직이는 천 망토, 깃털·드래곤·나비·얼음·태엽 같은 여러 날개, 모자, 헤일로. 불꽃과 오로라, 헤일로는 어두운 곳에서 빛납니다. 같은 서버에 있는 Lucent 사용자끼리 서로의 치장이 보입니다. 다른 사람의 치장은 치장품 화면에서 끌 수 있습니다.

## 설치

### 모드

Minecraft **1.21.4, 1.21.11, 26.1 ~ 26.4.1**을 지원합니다.

1. [Fabric Loader](https://fabricmc.net/use/) 0.19.5 이상(26.4부터는 0.20.0 이상)과 [Fabric API](https://modrinth.com/mod/fabric-api)를 설치합니다.
2. [Releases](https://github.com/mojunseo/Lucentclient/releases)에서 사용하는 Minecraft 버전에 맞는 jar를 받아 `mods` 폴더에 넣습니다.

| Minecraft | 파일 |
|---|---|
| 1.21.4 | `lucentclient-<버전>+1.21.4.jar` |
| 1.21.11 | `lucentclient-<버전>+1.21.11.jar` |
| 26.1, 26.1.1, 26.1.2 | `lucentclient-<버전>+26.1.2.jar` |
| 26.2 | `lucentclient-<버전>+26.2.jar` |
| 26.3 | `lucentclient-<버전>+26.3.jar` |
| 26.4, 26.4.1 | `lucentclient-<버전>+26.4.1.jar` |

### 런처

[Releases](https://github.com/mojunseo/Lucentclient/releases)에서 받으세요. Windows는 `.exe` 또는 `.msi`, Linux는 `.AppImage`, `.deb`, `.rpm`입니다.

런처는 Microsoft 계정으로 로그인한 뒤 게임, Fabric, Java, Lucent Client를 알아서 설치합니다. 1.19 이상의 모든 Minecraft 버전을 고를 수 있고, Modrinth에서 모드를 추가할 수 있어요. 모드 목록은 모든 버전이 함께 쓰고, 플레이할 때 버전에 맞고 서로 함께 돌아가는 파일을 받아 넣습니다. 모드에 필요한 다른 모드가 빠져 있으면 게임을 켜기 전에 설치할지 물어봅니다. 게임의 멀티플레이 화면에 추가한 서버는 플레이 버튼 위에서 바로 들어갈 수 있습니다.

서버 화면에서는 내 컴퓨터에 마인크래프트 서버(기본, Fabric, Paper)를 열 수 있습니다. 포트포워딩은 필요 없습니다. 친구에게 열면 중계 서버를 거쳐 `이름.puritymc.kr` 주소로 열리고, 내 인터넷 주소(IP)는 친구에게 보이지 않습니다. 서버는 런처가 켜져 있는 동안 열려 있습니다.

> 런처는 아직 코드 서명이 없습니다. Windows에서는 "추가 정보 → 실행"을 누르세요.

## 비공식 제품

**Minecraft 공식 제품이 아닙니다. Mojang이나 Microsoft의 승인을 받지 않았고 두 회사와 관련이 없습니다.** 루센트가 만들고 운영합니다. 문의: [lucent@puritymc.kr](mailto:lucent@puritymc.kr), [개인정보 처리방침](https://puritymc.kr/client/privacy/)

## 라이선스

[모든 권리 보유](LICENSE). 공식 릴리즈는 자유롭게 설치해서 쓸 수 있지만, 허락 없이 수정하거나 다시 배포할 수 없습니다. v0.1.10까지는 Apache-2.0으로 배포했습니다.
