# 초간단 큰글씨시계 (Simple Big Clock)

어르신도 한눈에 읽는 초대형 시계·타이머 안드로이드 앱 — **v1.0.2** (`com.jootaanim.bigclock`) · 무료 + AdMob 배너 광고 전용

- **초대형 디지털·아날로그 시계**: 날짜·요일, 오전/오후, 시:분:초를 화면 가득. 가로·세로 어느 방향에서도 남는 공간에 맞춰 자동 크기 조절. 시계 영역을 누르면 하단 탭·버튼·배너를 숨긴 **풀스크린 모드**(다시 누르면 복귀, 뒤로 가기로도 복귀).
- **고대비 테마 5종**: 깔끔 화이트 · 딥 블랙(야간 탁상) · 블루 · 그린/민트 · 웜 앰버. 선택한 테마가 시계·타이머·설정 화면 전체에 적용됩니다.
- **화면 항상 켜짐 + 야간 밝기**: `FLAG_KEEP_SCREEN_ON` 토글(기본 켜짐)과 10%~100% 밝기 슬라이더.
- **음성으로 현재 시각 읽기(TTS)**: "지금은 오후 2시 10분입니다" — 10개 언어 문장 지원.
- **초간단 큰글씨 타이머**: 1·3·5·10·30분 큰 프리셋 + 직접 설정(분·초), 초대형 카운트다운, 시작/일시정지/계속/초기화, 종료 시 진동 + 알림음.
- **설정**: 맨 위 **앱 공유 · 더 보기**(앱 공유하기 · 개발자의 다른 앱 보기) 카드, 글자 크기(보통/크게/아주 크게), 색상 테마, 디지털/아날로그, 24시간제, 초 표시, 날짜·요일 표시, 화면 항상 켜짐, 야간 밝기, 앱 언어(시스템 기본 + 10개 언어), 문의하기 · 앱 정보, 개인정보처리방침.
- **앱 공유하기 · 개발자의 다른 앱 보기**: 설정 탭 제일 위 첫 카드의 `앱 공유하기`는 앱 이름·간단 소개·Play 스토어 링크를 시스템 공유 시트로 보내고, `개발자의 다른 앱 보기`는 `https://jootaanim.github.io/`를 엽니다(10개 언어).
- **문의하기 · 앱 정보**: 모든 화면 헤더에는 제목만 두고(ⓘ·문의 버튼 없음), 설정 → 문의하기 · 앱 정보에서 운영자 `psdus`, 이메일 `psdus0331@gmail.com` 열기/복사, `contact.html` · `privacy-policy.html` 링크를 엽니다.
- **접근성**: 모든 버튼 터치 영역 52dp 이상, 고대비 색.
- **광고**: 하단 Google AdMob 배너(릴리스: `ca-app-pub-4656291081553950~7183830648` · `banner_main` `ca-app-pub-4656291081553950/9088627617` / 디버그: Google 공식 테스트 ID). `MobileAds.initialize` 직전에 전역 `RequestConfiguration`으로 최대 광고 콘텐츠 등급을 전체이용가(G)로 잠급니다(18세 이상 성인·도박·주류·선정적 광고 제외). 비겹침 3단 레이아웃(본문 weight=1 / 배너 슬롯 / 하단 3탭 바).
- **요금**: 모든 기능 무료 — 유료 상품·결제 기능 없음, 배너 광고만 표시

## 10개 언어

| 코드 | 앱 이름 |
|---|---|
| `en` (기본) | Simple Big Clock |
| `ko` | 초간단 큰글씨시계 |
| `ja` | シンプル大文字時計 |
| `zh-TW` | 簡易大字時鐘 |
| `es` | Reloj Grande Simple |
| `pt-BR` | Relógio Grande Simples |
| `de` | Einfache Großuhr |
| `fr` | Grande Horloge Simple |
| `id` (`values-in`) | Jam Besar Sederhana |
| `vi` | Đồng Hồ Chữ Lớn |

그 외 언어 기기에서는 영어로 자동 폴백됩니다.

## 구조

```
app/src/main/java/com/jootaanim/bigclock/
  MainActivity.kt      루트 3단 레이아웃, 탭, 풀스크린, 시계 갱신, TTS, 타이머 엔진, 배너, 언어/글자 크기
  ClockScreen.kt       시계 탭 (초대형 시:분 · 초 · 오전/오후 · 날짜/요일 · 아날로그)
  TimerScreen.kt       타이머 탭 (프리셋 · 직접 설정 다이얼로그 · 카운트다운)
  SettingsScreen.kt    설정 탭 (앱 공유 · 더 보기 · 글자 크기 · 테마 · 표시 · 화면 · 언어 · 정보)
  InfoDialog.kt        문의하기 · 앱 정보 다이얼로그
  ClockLogic.kt        12/24시간 포맷 · 음성 문장 · 타이머 계산(CountdownTimerEngine)
  Theme.kt             고대비 테마 5종 팔레트
  SettingsStore.kt     SharedPreferences 설정 저장
  AnalogClockView.kt   큰 아날로그 시계 커스텀 뷰
  Formats.kt / AppClock.kt / Ui.kt   로케일 날짜 포맷 · 시각 공급자 · UI 도우미
app/src/test/          Robolectric API 35 단위·UI·렌더 테스트
tools/                 문자열 10개 언어 생성 · 아이콘 · 피처 그래픽 · 스토어 문구 생성기
docs/                  GitHub Pages (index.html · contact.html · privacy-policy.html)
```

## 빌드 · 테스트

```bash
. /workspace/tools/env.sh
cd /workspace/tmp/big-clock

# 단위·Robolectric 테스트 (debug + release)
./gradlew testDebugUnitTest testReleaseUnitTest --no-daemon --offline

# 서명 릴리스 빌드 (키·비밀번호는 저장소 밖에서 주입)
RELEASE_SIGNING_PROPERTIES=<keystore.properties 경로> ./gradlew assembleRelease bundleRelease --no-daemon --offline
```

- JDK 17, Android SDK(compileSdk 36, minSdk 26, targetSdk 36), AGP 8.10.1, Kotlin 2.21.
- 고정 업로드 키스토어·비밀번호는 저장소에 커밋하지 않습니다(`.gitignore`: `*.jks`, `keystore.properties` 등).

## 개인정보 · 문의

- 모든 설정은 기기 내부에만 저장됩니다. 회원가입·로그인·계정이 없습니다.
- 문의하기: https://jootaanim.github.io/big-clock/contact.html
- 개인정보처리방침: https://jootaanim.github.io/big-clock/privacy-policy.html
- 운영자 `psdus` · psdus0331@gmail.com
