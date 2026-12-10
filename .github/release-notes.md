**한국어** · [English](#english) · [日本語](#日本語)

Lucent Client는 Minecraft: Java Edition용 Fabric 클라이언트 모드와 데스크톱 런처입니다. 기능은 [README](https://github.com/mojunseo/Lucentclient#readme)를 참고하세요.

### 이번 버전에서 바뀐 것
- **런처 디자인을 밤빛 도시 테마로 복귀**: v0.1.7에서 바꿨던 미니멀·플랫 톤을 걷어내고, 글래스모피즘 패널에 보라·시안·핑크 오로라가 떠다니는 밤하늘 배경(별, 떠있는 블록, 블록 스카이라인)으로 되돌렸습니다.

v0.1.9에서 바뀐 것:
- **웨이포인트 전용 관리 화면 추가**: 모듈 메뉴 안에 들어가지 않아도, 단축키(기본 B) 한 번으로 웨이포인트를 만들고, 보이기/숨기기를 켜고 끄고, 지울 수 있는 화면이 바로 열립니다.
- **망토 3종 추가**: 크리스탈, 오로라, 폭풍 망토가 새로 생겼습니다.
- **커스텀 망토 추가**: 치장품 화면에서 색을 칠해 나만의 망토를 만들 수 있습니다. 16가지 염료 색으로 앞면과 뒷면을 칠하면 바로 반영되고, 다음 접속에도 그대로 남아있습니다.

v0.1.8에서 바뀐 것:
- **Fabric Loader를 항상 최신으로 설치**: 다른 모드(Fabric API 등)가 더 새로운 Fabric Loader를 요구하면 게임이 켜질 때 버전 검사에서 실패하던 문제를 고쳤습니다. 이제 런처가 항상 최신 안정 버전을 설치합니다.
- **천 망토와 시계 HUD 경량화**: 천 망토 계산량을 크게 줄이고, 시계 HUD는 1초에 한 번만 갱신해서 프레임 부담을 낮췄습니다.

v0.1.7에서 바뀐 것:
- **런처 디자인을 다시 새로 그렸습니다**: 화려한 글래스모피즘·오로라 배경을 걷어내고, 더 차분하고 절제된 톤으로 바꿨습니다.
- **Windows IME 키 입력 버그 수정**: 한국어·일본어 입력기가 켜진 상태에서 오른쪽 Shift 등을 누르면 설정하지 않은 다른 키들이 같이 눌리던 문제를 고쳤습니다. 영향이 남아있으면 설정에서 다른 키로 바꿔보라는 안내가 뜹니다.

v0.1.6에서 바뀐 것:
- **웨이포인트 모듈 추가**: 원하는 위치에 이름 붙은 지점을 찍으면 월드에 색깔 빛줄기와 이름표로 표시되고, HUD에 가까운 순서로 목록이 뜹니다.
- **모드 종속성 검사**: 게임을 켜기 전에 설치된 모드가 필요로 하는 다른 모드가 빠져 있는지 확인하고 알려줍니다.
- **로그인 실패 로그**: Microsoft 로그인이 안 되면 자세한 내용을 로그 파일에 남겨서, 제보할 때 첨부할 수 있어요.

v0.1.5에서 바뀐 것:
- **Minecraft 1.21.4 지원 추가**: 최신 버전뿐 아니라 1.21.4에서도 모드를 쓸 수 있습니다.

v0.1.4에서 바뀐 것:
- **모드 화면을 둘로 나눴습니다**: 왼쪽에는 설치한 모드, 오른쪽에는 Modrinth 검색이 함께 보여서 더 이상 아래로 오르내리지 않아도 됩니다.

v0.1.3에서 바뀐 것:
- **런처 디자인을 새로 그렸습니다**: 유리판(글래스모피즘) 화면에, 보라·시안·핑크 오로라가 떠다니는 밤하늘 배경(별, 떠있는 블록, 블록 스카이라인, 빛나는 해)을 깔았습니다. 메뉴는 화면 위쪽 가운데로 옮기고, 화면 전환과 목록에 움직임을 더했습니다.
- **서버 목록 맨 위에 PurityMC(puritymc.kr)가 자동으로 고정**됩니다. 지울 수 없어요.

v0.1.2에서 바뀐 것:
- **런처 자동 업데이트**: 이제 런처가 켜질 때 새 버전을 스스로 받아 설치하고 다시 시작합니다. 모드도 함께 새 버전으로 바뀌어요. (Linux .deb, .rpm 설치본은 새 버전 안내만 표시합니다.) v0.1.1 이하를 쓰고 있다면 이번 한 번만 직접 받아 주세요.

v0.1.1에서 바뀐 것:
- **경량 모드**: 저사양 PC용 모듈. 켜 있는 동안 그래픽 설정을 가장 가볍게 하고, 끄면 원래 설정으로 돌아갑니다.
- **런처가 성능 모드를 함께 설치**: Sodium, Lithium, FerriteCore, ImmediatelyFast, Entity Culling, More Culling을 버전에 맞춰 설치합니다. 설정에서 끌 수 있어요.
- 26.1, 26.2에서 날개·모자·헤일로를 끼면 캐릭터에 큰 덧씌움이 생기던 문제 수정 (3D Skin Layers와 함께 쓸 때)
- Windows에서 디스코드 상태 표시가 뜨지 않던 문제 수정
- 갑옷, 효과 HUD가 비어 있을 때 빈 상자가 남던 문제 수정
- 새 로고

### 모드
Minecraft 1.21.4, 26.1 ~ 26.3을 지원합니다. Fabric Loader 0.19.5 이상과 Fabric API를 설치하고, 버전에 맞는 jar를 `mods` 폴더에 넣으세요. 게임에서 오른쪽 Shift를 누르면 메뉴가 열립니다.

| Minecraft | 파일 |
|---|---|
| 1.21.4 | `lucentclient-*+1.21.4.jar` |
| 26.1, 26.1.1, 26.1.2 | `lucentclient-*+26.1.2.jar` |
| 26.2 | `lucentclient-*+26.2.jar` |
| 26.3 | `lucentclient-*+26.3.jar` |

### 런처
Windows: `*_x64-setup.exe` 또는 `.msi` · macOS(Apple Silicon과 Intel): `*_universal.dmg` · Linux: `.AppImage`, `.deb`, `.rpm`

런처는 Microsoft 계정으로 로그인해서 게임을 바로 실행합니다. 런처는 코드 서명이 없습니다. Windows에서는 "추가 정보 → 실행"을, macOS에서는 앱을 우클릭한 뒤 "열기"를 누르세요.

---

### English

Lucent Client is a Fabric client mod for Minecraft: Java Edition, with a desktop launcher. See the [README](https://github.com/mojunseo/Lucentclient/blob/main/README.en.md) for features.

**What's new**: the launcher's look is back to the night-city theme — glassmorphic panels over a drifting violet/cyan/pink aurora night sky with stars, floating blocks and a block skyline, replacing the flatter, more minimal tone from v0.1.7.

**From v0.1.9**: a dedicated waypoints screen — press a key (B by default) to open it directly, without going through the module menu, and create, show/hide, or delete waypoints right there; three new capes — Crystal, Aurora and Storm; and a paintable custom cape — pick from sixteen dye colors and paint your own front and back in the Cosmetics screen, which shows up immediately and is saved between sessions.

**From v0.1.8**: the launcher now always installs the newest stable Fabric Loader, fixing a startup version-check failure when another mod (such as Fabric API) required a newer loader; the cloth cape and clock HUD are also lighter on frame time.

**From v0.1.7**: the launcher has a new look — the glassmorphic panels and drifting aurora background are gone, replaced with a calmer, flatter, more restrained tone; fixed a Windows IME bug where, with Korean/Japanese input active, pressing Right Shift (or other keys) could also trigger other keybinds you never set — if it still happens, the launcher now suggests rebinding to a different key.

**From v0.1.6**: a Waypoints module — mark named spots in the world, shown as a colored beam and a floating name, plus a nearby list on the HUD; a dependency check before launch that warns about an installed mod missing one it needs; and a log file for failed Microsoft sign-ins to attach when reporting one.

**From v0.1.5**: added support for Minecraft 1.21.4, alongside the newer versions.

**From v0.1.4**: the Mods screen is now split in two — installed mods on the left, Modrinth search on the right — side by side instead of stacked.

**From v0.1.3**: the launcher has a new look — glassmorphic panels over a night-sky background with a drifting violet/cyan/pink aurora, stars, floating blocks, a block skyline and a glowing sun. The menu moved to the top of the window and is centered, and screens and lists now animate. PurityMC (puritymc.kr) is now pinned to the top of your server list automatically and can't be removed.

**From v0.1.2**: the launcher now updates itself: when it starts it downloads and installs a new release and restarts, and the mod updates with it (Linux .deb and .rpm installs only show a notice). If you have v0.1.1 or older, download this version by hand once.

**From v0.1.1**: Lightweight Mode (the lightest graphics settings while it's on, your own settings back when it's off); the launcher installs Sodium, Lithium, FerriteCore, ImmediatelyFast, Entity Culling and More Culling for your version (can be turned off in Settings); fixed a large overlay on the player with wings, hats or halos on 26.1 and 26.2 alongside 3D Skin Layers; fixed Discord status on Windows; empty armor and effect boxes are no longer drawn; new logo.

**Mod**: supports Minecraft 1.21.4 and 26.1 to 26.3. Install Fabric Loader 0.19.5 or newer and Fabric API, then put the jar for your version into `mods` (see the table above). Press Right Shift in game to open the menu.

**Launcher**: Windows `*_x64-setup.exe` or `.msi`, macOS (Apple silicon and Intel) `*_universal.dmg`, Linux `.AppImage`, `.deb` or `.rpm`.

The launcher signs in with your Microsoft account and starts the game. It isn't code-signed: on Windows choose "More info, Run anyway"; on macOS right-click the app and choose Open.

---

### 日本語

Lucent Client は Minecraft: Java Edition 向けの Fabric クライアント MOD とデスクトップランチャーです。機能は [README](https://github.com/mojunseo/Lucentclient/blob/main/README.ja.md) をご覧ください。

**今回の変更**: ランチャーの外観を「夜の街明かり」テーマに戻しました。v0.1.7で変更したフラットでミニマルなトーンをやめ、紫・シアン・ピンクのオーロラが漂う夜空(星、浮かぶブロック、ブロックのスカイライン)を背景にしたガラス風(グラスモーフィズム)パネルに戻しています。

**v0.1.9 の変更**: ウェイポイント専用の管理画面を追加しました。キー(初期設定は B)を押すだけで、モジュールメニューを開かずに直接呼び出せ、その場でウェイポイントの作成・表示/非表示の切り替え・削除ができます。また、クリスタル・オーロラ・ストームの新しいマント3種を追加し、コスメティック画面で16色の染料から選んで前面と背面を塗れるカスタムマントも追加しました。塗った内容はすぐに反映され、次回ログイン後も保持されます。

**v0.1.8 の変更**: ランチャーが常に最新の安定版 Fabric Loader をインストールするようになりました。Fabric API など他の MOD がより新しい Loader を要求すると、起動時のバージョンチェックで失敗する問題を修正しています。また、布マントと時計 HUD を軽量化し、フレームへの負荷を減らしました。

**v0.1.7 の変更**: ランチャーのデザインを一新しました。ガラス風(グラスモーフィズム)のパネルと漂うオーロラの背景をやめて、より落ち着いたフラットなトーンにしました。また、韓国語・日本語入力(IME)を使っている状態で右 Shift などを押すと、設定していない別のキーも一緒に反応してしまう Windows の不具合を修正しました。症状が残る場合は、設定で別のキーに変更するよう案内が表示されます。

**v0.1.6 の変更**: ウェイポイントモジュールを追加しました。ワールドに名前付きの地点を置くと、色付きの光の柱と名前で表示され、HUD には近い順のリストが出ます。また、起動前に導入済み MOD が必要とする MOD が欠けていないか確認して警告するようになりました。さらに、Microsoft サインインに失敗した際は詳細をログファイルに残すので、不具合報告のときに添付できます。

**v0.1.5 の変更**: 最新バージョンに加えて、Minecraft 1.21.4 にも対応しました。

**v0.1.4 の変更**: MOD画面を左右に分けました。左に導入済みMOD、右に Modrinth 検索が並んで表示され、上下にスクロールしなくて済みます。

**v0.1.3 の変更**: ランチャーのデザインを一新しました。ガラス風(グラスモーフィズム)のパネルに、紫・シアン・ピンクのオーロラが漂う夜空の背景(星、浮かぶブロック、ブロックのスカイライン、光る太陽)を重ねています。メニューはウィンドウ上部中央に移動し、画面切り替えやリストにも動きを加えました。サーバー一覧には PurityMC(puritymc.kr)が自動で一番上に固定されるようになり、削除できません。

**v0.1.2 の変更**: ランチャーが自動で更新されるようになりました。起動時に新しいリリースをダウンロード・インストールして再起動し、MOD も一緒に更新されます（Linux の .deb、.rpm 版はお知らせのみ表示）。v0.1.1 以前をお使いの場合は、今回だけ手動でダウンロードしてください。

**v0.1.1 の変更**: 軽量モードを追加（オンの間はグラフィック設定を最も軽くし、オフで元の設定に戻ります）。ランチャーが Sodium、Lithium、FerriteCore、ImmediatelyFast、Entity Culling、More Culling をバージョンに合わせて一緒にインストールします（設定でオフにできます）。26.1・26.2 で 3D Skin Layers と併用時に翼・帽子・ヘイローを付けるとプレイヤーに大きな重なりが出る問題を修正。Windows で Discord のステータスが表示されない問題を修正。防具・効果 HUD が空のとき空の枠が残る問題を修正。新しいロゴ。

**MOD**: Minecraft 1.21.4、26.1〜26.3 に対応しています。Fabric Loader 0.19.5 以降と Fabric API をインストールし、バージョンに合った jar を `mods` フォルダに入れてください（ファイルは上の表をご覧ください）。ゲーム内で右 Shift を押すとメニューが開きます。

**ランチャー**: Windows は `*_x64-setup.exe` または `.msi`、macOS（Apple シリコンと Intel）は `*_universal.dmg`、Linux は `.AppImage`、`.deb`、`.rpm` です。

ランチャーは Microsoft アカウントでサインインしてゲームを起動します。ランチャーはコード署名されていません。Windows では「詳細情報 → 実行」を、macOS ではアプリを右クリックして「開く」を選んでください。
