# 나스닥 Top 10

나스닥 시가총액 상위 10개 종목(`NVDA`, `AAPL`, `MSFT`, `AMZN`, `GOOGL`, `META`, `AVGO`, `TSLA`, `COST`, `NFLX`)의 실시간 시세, 미니 차트, 상세 차트를 확인하는 Android 앱입니다. API 키 없이 Yahoo Finance 공개 차트 데이터를 사용합니다.

## APK 설치 방법

1. GitHub 저장소의 **Actions** 탭을 엽니다.
2. 최신 **Android APK** 워크플로 실행을 선택합니다.
3. **Artifacts**에서 `stockApp-debug-apk`를 다운로드합니다.
4. 압축을 풀면 `app-debug.apk`가 있습니다.
5. 휴대폰으로 옮긴 뒤 파일을 눌러 설치합니다.
6. Android 설정에서 **출처를 알 수 없는 앱 설치**를 허용해야 할 수 있습니다.
   - 설정 → 보안(또는 애플리케이션) → 이 출처 허용
7. 설치가 끝나면 **나스닥 Top 10** 앱을 실행합니다.

디버그 APK이므로 Play 스토어 서명이 아닌 개발용 빌드입니다.

## 주요 기능

- 나스닥 종합, 나스닥 100, 원/달러 요약
- 시가총액순 / 등락률순 / 가격순 정렬
- 기본 한국식 색상(상승 빨강, 하락 파랑), 상단에서 미국식 색상 전환
- 종목 상세: 1일·1주·1개월·3개월·1년 차트와 주요 지표
- 마지막 성공 시세를 기기에 저장해 오프라인에서도 표시
- 업데이트 시각은 한국 시간(KST)으로 표시

## 로컬 빌드

Android SDK 35와 JDK 17 이상이 필요합니다.

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

생성 위치: `app/build/outputs/apk/debug/app-debug.apk`
