#!/usr/bin/env python3
"""초간단 큰글씨시계 Play Store 등록 문구 10개 언어 생성기.

출력:
  /workspace/downloads/big-clock-store-v1.0.0/playstore_listings_10lang.json
  /workspace/downloads/big-clock-store-v1.0.0/playstore_listings_10lang.md
제한: 제목 30자, 간단한 설명 80자, 자세한 설명 4,000자, 출시 노트 500자.
"""
import json
import os

STORE = "/workspace/downloads/big-clock-store-v1.0.0"
OUT_JSON = os.path.join(STORE, "playstore_listings_10lang.json")
OUT_MD = os.path.join(STORE, "playstore_listings_10lang.md")
PKG = "com.jootaanim.bigclock"
VERSION = "1.0.0"
VERSION_CODE = 1
PRIVACY = "https://jootaanim.github.io/big-clock/privacy-policy.html"
CONTACT = "https://jootaanim.github.io/big-clock/contact.html"
EMAIL = "psdus0331@gmail.com"

LISTINGS = [
    {
        "locale": "ko-KR", "language": "ko", "title": "초간단 큰글씨시계",
        "short_description": "어르신도 한눈에 읽는 초대형 시계. 고대비 테마 5종, 시각 듣기, 큰 타이머.",
        "full_description": """어르신도 한눈에 읽는 초대형 시계, 초간단 큰글씨시계입니다.

날짜와 요일, 오전·오후, 시·분·초를 화면 가득 큼직하게 보여 줘요. 화면을 한 번 누르면 하단 버튼이 사라지고 시계가 화면 전체를 채우는 탁상용 전체 화면 시계가 됩니다. 다시 누르면 원래 화면으로 돌아와요.

■ 초대형 큰글씨 시계
• 시·분을 화면 너비에 맞춰 최대한 크게, 초는 옆에 강조색으로 표시
• 날짜와 요일을 그 언어로 표시, 오전·오후를 큼직하게
• 12시간제 / 24시간제 선택, 초 표시·날짜/요일 표시 켜고 끄기
• 디지털 시계와 큰 아날로그 시계 중 선택
• 가로·세로 어느 방향에서도 남는 공간에 맞춰 자동 크기 조절
• 시계 영역을 누르면 풀스크린, 다시 누르거나 뒤로 가기로 복귀

■ 고대비 테마 5종
• 깔끔 화이트 · 딥 블랙(야간 탁상) · 블루 · 그린/민트 · 웜 앰버
• 선택한 테마가 시계·타이머·설정 화면 전체에 적용

■ 화면 항상 켜짐 · 야간 밝기
• 화면이 꺼지지 않게 항상 켜짐(기본 켜짐)
• 야간 밝기를 10%~100%로 조절해 침실 탁상 시계로 사용

■ 지금 시각 듣기
• 큰 버튼 하나로 “지금은 오후 2시 10분입니다”처럼 현재 시각을 소리로 안내
• 한국어를 포함한 10개 언어 지원

■ 초간단 큰글씨 타이머
• 1분 · 3분 · 5분 · 10분 · 30분 큰 프리셋 버튼
• 직접 설정(분·초)
• 초대형 카운트다운, 시작 / 일시정지 / 계속 / 초기화
• 종료 시 진동과 알림음으로 알림

■ 글자 크기와 버튼
• 글자 크기: 보통 / 크게 / 아주 크게
• 모든 버튼 터치 영역 52dp 이상

■ 개인정보와 저장
• 모든 설정은 기기 안에만 저장되며 외부 서버로 전송하지 않습니다.
• 회원가입·로그인·계정이 없습니다.
• 하단에는 Google AdMob 배너 광고가 표시되며, 광고 게재를 위해 인터넷 권한과 광고 ID를 사용합니다.
• 타이머 종료 알림을 위해 진동 권한을 사용합니다.
• 개인정보처리방침: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10개 언어 지원
• 한국어, 영어, 일본어, 중국어 번체, 스페인어, 포르투갈어(브라질), 독일어, 프랑스어, 인도네시아어, 베트남어
• 그 외 언어 기기에서는 영어로 표시됩니다.

문의: 운영자 psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 첫 출시 — 초대형 디지털·아날로그 시계, 고대비 테마 5종, 시각 듣기, 큰 타이머, 10개 언어",
    },
    {
        "locale": "en-US", "language": "en", "title": "Simple Big Clock",
        "short_description": "A huge, high-contrast clock with 5 themes, spoken time, and a big timer.",
        "full_description": """A huge, high-contrast clock that is easy to read at a glance — Simple Big Clock.

The date, weekday, AM/PM and hours:minutes:seconds are shown in very large type. Tap the clock once to hide the buttons and fill the whole screen as a bedside clock; tap again or press Back to return.

■ Extra-large clock
• Hours and minutes as large as the screen allows, with seconds in an accent colour
• Date and weekday in your language, with a big AM/PM label
• Choose 12-hour or 24-hour time; turn seconds and date/weekday on or off
• Digital clock or a large analog clock
• Fits itself to the available space in portrait and landscape
• Tap the clock area for full screen; tap again or press Back to return

■ Five high-contrast themes
• Clean White · Deep Black (night stand) · Blue · Green Mint · Warm Amber
• The selected theme applies to the clock, timer and settings screens

■ Keep screen on · Night brightness
• Keep screen on (on by default)
• Night brightness from 10% to 100% for use as a bedside clock

■ Hear the time
• One big button reads the current time aloud, e.g. “The time is 2:10 PM”
• Supports 10 languages

■ Simple big-button timer
• Big presets: 1, 3, 5, 10 and 30 minutes
• Custom time (minutes and seconds)
• Extra-large countdown with Start / Pause / Resume / Reset
• Vibration and an alert sound when the timer ends

■ Text size and buttons
• Text size: Normal / Large / Extra large
• Every button has a touch area of at least 52dp

■ Privacy and storage
• All settings are stored only on your device and are never sent to a server.
• No sign-up, login or account.
• A Google AdMob banner is shown at the bottom; ads use internet access and the advertising ID.
• The vibrate permission is used for the timer alert.
• Privacy policy: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10 languages
• Korean, English, Japanese, Traditional Chinese, Spanish, Portuguese (Brazil), German, French, Indonesian, Vietnamese
• Other languages fall back to English.

Contact: developer psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 — first release: huge digital/analog clock, 5 high-contrast themes, hear the time, big timer, 10 languages",
    },
    {
        "locale": "ja-JP", "language": "ja", "title": "シンプル大文字時計",
        "short_description": "ひと目で読める特大時計。高コントラスト5テーマ、時刻読み上げ、大きなタイマー。",
        "full_description": """シニアの方にもひと目で読める特大時計、シンプル大文字時計です。

日付・曜日・午前/午後・時:分:秒を画面いっぱいに大きく表示します。時計を一度タップすると下のボタンが消えて全画面の置き時計になり、もう一度タップするか戻るボタンで元に戻ります。

■ 特大時計
• 時・分を画面幅いっぱいに最大表示、秒はアクセントカラーで横に表示
• 日付と曜日はその言語で、午前/午後も大きく表示
• 12時間表示 / 24時間表示を選択、秒・日付/曜日の表示をオン/オフ
• デジタル時計と大きなアナログ時計を切り替え
• 縦・横どちらの向きでも余白に合わせて自動でサイズ調整
• 時計エリアをタップで全画面、もう一度タップまたは戻るで復帰

■ 高コントラストのテーマ5種
• クリーンホワイト・ディープブラック（夜間用）・ブルー・グリーンミント・ウォームアンバー
• 選んだテーマは時計・タイマー・設定画面全体に反映

■ 画面を常にオン・夜間の明るさ
• 画面が消えない「常にオン」（初期設定でオン）
• 夜間の明るさを10%〜100%で調整、寝室の置き時計に

■ 今の時刻を聞く
• 大きなボタンひとつで「今は午後2時10分です」のように現在時刻を読み上げ
• 10言語に対応

■ シンプルな大文字タイマー
• 1分・3分・5分・10分・30分の大きなプリセット
• 自分で設定（分・秒）
• 特大カウントダウン、スタート / 一時停止 / 再開 / リセット
• 終了時は振動とアラーム音でお知らせ

■ 文字サイズとボタン
• 文字サイズ：標準 / 大きめ / 特大
• すべてのボタンのタッチ領域は52dp以上

■ プライバシーと保存
• 設定は端末内にのみ保存され、外部サーバーには送信されません。
• 会員登録・ログイン・アカウントはありません。
• 画面下部に Google AdMob のバナー広告が表示され、広告にはインターネット権限と広告IDを使用します。
• タイマー終了のお知らせに振動権限を使用します。
• プライバシーポリシー: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10言語対応
• 韓国語、英語、日本語、繁体字中国語、スペイン語、ポルトガル語（ブラジル）、ドイツ語、フランス語、インドネシア語、ベトナム語
• その他の言語の端末では英語で表示されます。

お問い合わせ: 開発者 psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 初回リリース — 特大デジタル・アナログ時計、高コントラスト5テーマ、時刻読み上げ、大きなタイマー、10言語",
    },
    {
        "locale": "zh-TW", "language": "zh-TW", "title": "簡易大字時鐘",
        "short_description": "一眼就能看清的超大時鐘。高對比5種主題、語音報時、大字計時器。",
        "full_description": """長輩也能一眼看清的超大時鐘，簡易大字時鐘。

日期、星期、上午/下午與時:分:秒以超大字顯示。點一下時鐘，下方按鈕會隱藏並變成全螢幕床頭時鐘；再點一下或按返回鍵即可回到原本畫面。

■ 超大時鐘
• 時、分依螢幕寬度放到最大，秒數以強調色顯示在旁
• 以當地語言顯示日期與星期，上午/下午也大字顯示
• 可選 12 小時制或 24 小時制，可開關秒數與日期/星期顯示
• 可選擇數位時鐘或大型指針時鐘
• 直向、橫向都會依剩餘空間自動調整大小
• 點時鐘區域進入全螢幕，再點一下或按返回鍵復原

■ 高對比主題 5 種
• 簡潔白 · 深黑（夜間床頭）· 藍色 · 綠色薄荷 · 暖琥珀
• 所選主題會套用到時鐘、計時器與設定畫面

■ 保持螢幕開啟 · 夜間亮度
• 保持螢幕開啟（預設開啟）
• 夜間亮度 10%~100%，適合當臥室床頭時鐘

■ 聽現在時間
• 按一個大按鈕，以語音說出「現在是下午2點10分」等目前時間
• 支援 10 種語言

■ 簡易大字計時器
• 1、3、5、10、30 分鐘大預設按鈕
• 自訂時間（分、秒）
• 超大倒數、開始 / 暫停 / 繼續 / 重設
• 結束時以震動與提示音通知

■ 字體大小與按鈕
• 字體大小：標準 / 大 / 特大
• 所有按鈕觸控區域至少 52dp

■ 隱私與儲存
• 所有設定只儲存在您的裝置中，不會傳送到伺服器。
• 無需註冊、登入或帳號。
• 畫面下方會顯示 Google AdMob 橫幅廣告，廣告使用網路權限與廣告 ID。
• 計時器提示會使用震動權限。
• 隱私權政策: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 支援 10 種語言
• 韓語、英語、日語、繁體中文、西班牙語、葡萄牙語（巴西）、德語、法語、印尼語、越南語
• 其他語言的裝置會以英語顯示。

聯絡: 開發者 psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 首次推出 — 超大字數位/指針時鐘、高對比5種主題、語音報時、大字計時器、10種語言",
    },
    {
        "locale": "es-ES", "language": "es", "title": "Reloj Grande Simple",
        "short_description": "Reloj gigante de alto contraste: 5 temas, hora hablada y gran temporizador.",
        "full_description": """Un reloj gigante y de alto contraste que se lee de un vistazo: Reloj Grande Simple.

La fecha, el día de la semana, la mañana/tarde y las horas:minutos:segundos se muestran en letra muy grande. Toca el reloj una vez para ocultar los botones y llenar toda la pantalla como reloj de mesa; toca de nuevo o pulsa Atrás para volver.

■ Reloj extra grande
• Horas y minutos lo más grandes posible, con los segundos en color de acento
• Fecha y día de la semana en su idioma y una gran etiqueta de mañana/tarde
• Formato de 12 o 24 horas; mostrar u ocultar segundos y fecha/día
• Reloj digital o reloj analógico grande
• Se adapta al espacio disponible en vertical y horizontal
• Toca el reloj para pantalla completa; toca de nuevo o pulsa Atrás para volver

■ Cinco temas de alto contraste
• Blanco limpio · Negro profundo (mesita de noche) · Azul · Menta verde · Ámbar cálido
• El tema elegido se aplica al reloj, al temporizador y a los ajustes

■ Mantener pantalla encendida · Brillo nocturno
• Mantener pantalla encendida (activado por defecto)
• Brillo nocturno del 10 % al 100 % para usarlo como reloj de mesita

■ Escuchar la hora
• Un botón grande lee la hora en voz alta: «Son las 2:10 de la tarde»
• Compatible con 10 idiomas

■ Temporizador simple de botones grandes
• Presets grandes de 1, 3, 5, 10 y 30 minutos
• Tiempo personalizado (minutos y segundos)
• Cuenta atrás extra grande con Iniciar / Pausar / Reanudar / Reiniciar
• Vibración y sonido de alerta al terminar

■ Tamaño de letra y botones
• Tamaño de letra: Normal / Grande / Muy grande
• Todos los botones tienen un área táctil de 52dp o más

■ Privacidad y almacenamiento
• Todos los ajustes se guardan solo en su dispositivo y nunca se envían a un servidor.
• Sin registro, inicio de sesión ni cuenta.
• En la parte inferior se muestra un anuncio de banner de Google AdMob; los anuncios usan internet y el ID de publicidad.
• El permiso de vibración se usa para la alerta del temporizador.
• Política de privacidad: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10 idiomas
• Coreano, inglés, japonés, chino tradicional, español, portugués (Brasil), alemán, francés, indonesio y vietnamita
• Otros idiomas se muestran en inglés.

Contacto: desarrollador psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 — primera versión: reloj digital/analógico gigante, 5 temas de alto contraste, hora hablada, gran temporizador, 10 idiomas",
    },
    {
        "locale": "pt-BR", "language": "pt-BR", "title": "Relógio Grande Simples",
        "short_description": "Relógio gigante de alto contraste com 5 temas, hora falada e um timer grande.",
        "full_description": """Um relógio gigante e de alto contraste que dá para ler de relance — Relógio Grande Simples.

Data, dia da semana, manhã/tarde e horas:minutos:segundos aparecem em letras muito grandes. Toque no relógio uma vez para esconder os botões e ocupar a tela inteira como relógio de cabeceira; toque de novo ou pressione Voltar para retornar.

■ Relógio extra grande
• Horas e minutos do maior tamanho possível, com os segundos em cor de destaque
• Data e dia da semana no seu idioma e manhã/tarde em letras grandes
• Formato de 12 ou 24 horas; mostrar ou ocultar segundos e data/dia
• Relógio digital ou relógio analógico grande
• Ajusta-se ao espaço disponível em pé ou deitado
• Toque na área do relógio para tela cheia; toque de novo ou pressione Voltar para sair

■ Cinco temas de alto contraste
• Branco limpo · Preto profundo (mesa de cabeceira) · Azul · Verde menta · Âmbar quente
• O tema escolhido vale para o relógio, o timer e as configurações

■ Manter tela ligada · Brilho noturno
• Manter tela ligada (ativado por padrão)
• Brilho noturno de 10% a 100% para usar como relógio de cabeceira

■ Ouvir a hora
• Um botão grande fala a hora atual: “São 2:10 da tarde”
• Suporte a 10 idiomas

■ Timer simples com botões grandes
• Predefinições grandes de 1, 3, 5, 10 e 30 minutos
• Tempo personalizado (minutos e segundos)
• Contagem regressiva extra grande com Iniciar / Pausar / Continuar / Redefinir
• Vibração e som de alerta ao terminar

■ Tamanho do texto e botões
• Tamanho do texto: Normal / Grande / Muito grande
• Todos os botões têm área de toque de pelo menos 52dp

■ Privacidade e armazenamento
• Todas as configurações ficam apenas no seu aparelho e nunca são enviadas a um servidor.
• Sem cadastro, login ou conta.
• Um banner do Google AdMob aparece na parte inferior; os anúncios usam internet e o ID de publicidade.
• A permissão de vibração é usada para o alerta do timer.
• Política de privacidade: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10 idiomas
• Coreano, inglês, japonês, chinês tradicional, espanhol, português (Brasil), alemão, francês, indonésio e vietnamita
• Outros idiomas aparecem em inglês.

Contato: desenvolvedor psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 — primeiro lançamento: relógio digital/analógico gigante, 5 temas de alto contraste, hora falada, timer grande, 10 idiomas",
    },
    {
        "locale": "de-DE", "language": "de", "title": "Einfache Großuhr",
        "short_description": "Riesige kontrastreiche Uhr mit 5 Designs, Zeitansage und großem Timer.",
        "full_description": """Eine riesige, kontrastreiche Uhr, die man auf einen Blick liest – Einfache Großuhr.

Datum, Wochentag, AM/PM und Stunden:Minuten:Sekunden werden in sehr großer Schrift angezeigt. Tippen Sie einmal auf die Uhr, verschwinden die Schaltflächen und die Uhr füllt den ganzen Bildschirm als Nachttischuhr; erneutes Tippen oder Zurück bringt alles zurück.

■ Extra große Uhr
• Stunden und Minuten so groß wie der Bildschirm erlaubt, Sekunden in Akzentfarbe daneben
• Datum und Wochentag in Ihrer Sprache, große AM/PM-Anzeige
• 12- oder 24-Stunden-Anzeige; Sekunden und Datum/Wochentag ein- oder ausblendbar
• Digitale Uhr oder große analoge Uhr
• Passt sich im Hoch- und Querformat automatisch an den Platz an
• Uhrfläche antippen für Vollbild; erneut antippen oder Zurück zum Verlassen

■ Fünf kontrastreiche Designs
• Sauberes Weiß · Tiefschwarz (Nachttisch) · Blau · Grün-Minze · Warmes Bernstein
• Das gewählte Design gilt für Uhr, Timer und Einstellungen

■ Bildschirm bleibt an · Nachthelligkeit
• Bildschirm bleibt an (standardmäßig aktiv)
• Nachthelligkeit von 10 % bis 100 % für den Nachttisch

■ Uhrzeit anhören
• Eine große Taste liest die aktuelle Uhrzeit vor: „Es ist 2:10 nachmittags“
• Unterstützt 10 Sprachen

■ Einfacher Großtasten-Timer
• Große Voreinstellungen: 1, 3, 5, 10 und 30 Minuten
• Eigene Zeit (Minuten und Sekunden)
• Extra großer Countdown mit Start / Pause / Fortsetzen / Zurücksetzen
• Vibration und Hinweiston am Ende

■ Schriftgröße und Tasten
• Schriftgröße: Normal / Groß / Sehr groß
• Alle Tasten haben eine Touchfläche von mindestens 52dp

■ Datenschutz und Speicherung
• Alle Einstellungen werden nur auf Ihrem Gerät gespeichert und nie an einen Server gesendet.
• Keine Registrierung, kein Login, kein Konto.
• Am unteren Rand wird ein Google-AdMob-Banner angezeigt; Anzeigen nutzen Internet und die Werbe-ID.
• Die Vibrationsberechtigung wird für den Timer-Hinweis verwendet.
• Datenschutzerklärung: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10 Sprachen
• Koreanisch, Englisch, Japanisch, Traditionelles Chinesisch, Spanisch, Portugiesisch (Brasilien), Deutsch, Französisch, Indonesisch, Vietnamesisch
• Andere Sprachen werden auf Englisch angezeigt.

Kontakt: Entwickler psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 – erste Version: riesige Digital-/Analoguhr, 5 kontrastreiche Designs, Zeitansage, großer Timer, 10 Sprachen",
    },
    {
        "locale": "fr-FR", "language": "fr", "title": "Grande Horloge Simple",
        "short_description": "Horloge géante contrastée : 5 thèmes, heure lue et grand minuteur.",
        "full_description": """Une horloge géante et très contrastée, lisible d’un coup d’œil — Grande Horloge Simple.

La date, le jour de la semaine, le matin/soir et heures:minutes:secondes s’affichent en très grand. Touchez l’horloge une fois pour masquer les boutons et occuper tout l’écran comme horloge de chevet ; touchez de nouveau ou appuyez sur Retour pour revenir.

■ Horloge extra grande
• Heures et minutes les plus grandes possibles, secondes dans la couleur d’accent
• Date et jour de la semaine dans votre langue, grand libellé matin/soir
• Format 12 ou 24 heures ; afficher ou masquer secondes et date/jour
• Horloge numérique ou grande horloge analogique
• S’adapte automatiquement à la place disponible en portrait et en paysage
• Touchez la zone de l’horloge pour le plein écran ; touchez de nouveau ou Retour pour quitter

■ Cinq thèmes très contrastés
• Blanc épuré · Noir profond (chevet) · Bleu · Vert menthe · Ambre chaud
• Le thème choisi s’applique à l’horloge, au minuteur et aux réglages

■ Écran toujours allumé · Luminosité de nuit
• Garder l’écran allumé (activé par défaut)
• Luminosité de nuit de 10 % à 100 % pour une horloge de chevet

■ Écouter l’heure
• Un grand bouton lit l’heure à voix haute : « Il est 2:10 de l’après-midi »
• Prend en charge 10 langues

■ Minuteur simple à gros boutons
• Grandes préréglages : 1, 3, 5, 10 et 30 minutes
• Durée personnalisée (minutes et secondes)
• Compte à rebours extra grand avec Démarrer / Pause / Reprendre / Réinitialiser
• Vibration et son d’alerte à la fin

■ Taille du texte et boutons
• Taille du texte : Normal / Grand / Très grand
• Tous les boutons ont une zone tactile d’au moins 52dp

■ Confidentialité et stockage
• Tous les réglages sont enregistrés uniquement sur votre appareil et ne sont jamais envoyés à un serveur.
• Sans inscription, connexion ni compte.
• Une bannière Google AdMob s’affiche en bas ; les annonces utilisent Internet et l’identifiant publicitaire.
• L’autorisation de vibration sert à l’alerte du minuteur.
• Politique de confidentialité : https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10 langues
• Coréen, anglais, japonais, chinois traditionnel, espagnol, portugais (Brésil), allemand, français, indonésien, vietnamien
• Les autres langues s’affichent en anglais.

Contact : développeur psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 — première version : horloge numérique/analogique géante, 5 thèmes contrastés, heure lue, grand minuteur, 10 langues",
    },
    {
        "locale": "id", "language": "id", "title": "Jam Besar Sederhana",
        "short_description": "Jam raksasa kontras tinggi: 5 tema, waktu dibacakan, dan pengatur waktu besar.",
        "full_description": """Jam raksasa berkontras tinggi yang mudah dibaca sekilas — Jam Besar Sederhana.

Tanggal, hari, AM/PM, dan jam:menit:detik ditampilkan dengan huruf sangat besar. Ketuk jam sekali untuk menyembunyikan tombol dan memenuhi layar sebagai jam meja; ketuk lagi atau tekan Kembali untuk kembali.

■ Jam ekstra besar
• Jam dan menit sebesar mungkin, detik ditampilkan dengan warna aksen
• Tanggal dan hari dalam bahasa Anda, label AM/PM besar
• Format 12 atau 24 jam; tampilkan atau sembunyikan detik dan tanggal/hari
• Jam digital atau jam analog besar
• Menyesuaikan ruang kosong secara otomatis di posisi tegak maupun mendatar
• Ketuk area jam untuk layar penuh; ketuk lagi atau Kembali untuk keluar

■ Lima tema kontras tinggi
• Putih Bersih · Hitam Pekat (jam meja malam) · Biru · Hijau Mint · Ambar Hangat
• Tema yang dipilih berlaku untuk jam, pengatur waktu, dan pengaturan

■ Layar selalu menyala · Kecerahan malam
• Layar selalu menyala (aktif secara bawaan)
• Kecerahan malam 10%–100% untuk dipakai sebagai jam meja kamar

■ Dengarkan waktu
• Satu tombol besar membacakan waktu saat ini: “Sekarang pukul 2:10 siang”
• Mendukung 10 bahasa

■ Pengatur waktu sederhana bertombol besar
• Prasetel besar: 1, 3, 5, 10, dan 30 menit
• Atur sendiri (menit dan detik)
• Hitung mundur ekstra besar dengan Mulai / Jeda / Lanjutkan / Atur ulang
• Getaran dan bunyi peringatan saat selesai

■ Ukuran teks dan tombol
• Ukuran teks: Normal / Besar / Sangat besar
• Semua tombol memiliki area sentuh minimal 52dp

■ Privasi dan penyimpanan
• Semua pengaturan hanya tersimpan di perangkat Anda dan tidak pernah dikirim ke server.
• Tanpa daftar, masuk, atau akun.
• Banner Google AdMob tampil di bagian bawah; iklan memakai internet dan ID iklan.
• Izin getar dipakai untuk peringatan pengatur waktu.
• Kebijakan privasi: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10 bahasa
• Korea, Inggris, Jepang, Tionghoa Tradisional, Spanyol, Portugis (Brasil), Jerman, Prancis, Indonesia, Vietnam
• Bahasa lain ditampilkan dalam bahasa Inggris.

Kontak: pengembang psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 — rilis pertama: jam digital/analog raksasa, 5 tema kontras tinggi, dengarkan waktu, pengatur waktu besar, 10 bahasa",
    },
    {
        "locale": "vi-VN", "language": "vi", "title": "Đồng Hồ Chữ Lớn",
        "short_description": "Đồng hồ khổng lồ tương phản cao: 5 chủ đề, đọc giờ, hẹn giờ chữ lớn.",
        "full_description": """Đồng hồ khổng lồ, tương phản cao, dễ đọc trong nháy mắt — Đồng Hồ Chữ Lớn.

Ngày, thứ, SA/CH và giờ:phút:giây được hiển thị bằng chữ rất lớn. Chạm vào đồng hồ một lần để ẩn các nút và chiếm toàn màn hình như đồng hồ để bàn; chạm lần nữa hoặc nhấn Quay lại để trở về.

■ Đồng hồ siêu lớn
• Giờ và phút lớn tối đa theo chiều rộng màn hình, giây ở màu nhấn bên cạnh
• Ngày và thứ theo ngôn ngữ của bạn, nhãn SA/CH thật lớn
• Chọn định dạng 12 giờ hoặc 24 giờ; bật/tắt giây và ngày/thứ
• Chọn đồng hồ kỹ thuật số hoặc kim đồng hồ lớn
• Tự động vừa khung khi xoay dọc hoặc ngang
• Chạm vùng đồng hồ để toàn màn hình; chạm lần nữa hoặc Quay lại để thoát

■ Năm chủ đề tương phản cao
• Trắng Gọn · Đen Sâu (đồng hồ để bàn ban đêm) · Xanh Dương · Xanh Bạc Hà · Hổ Phách Ấm
• Chủ đề đã chọn áp dụng cho đồng hồ, hẹn giờ và cài đặt

■ Luôn bật màn hình · Độ sáng ban đêm
• Luôn bật màn hình (mặc định bật)
• Độ sáng ban đêm 10%–100% để dùng làm đồng hồ đầu giường

■ Nghe giờ hiện tại
• Một nút lớn đọc giờ hiện tại: “Bây giờ là 2 giờ 10 phút chiều”
• Hỗ trợ 10 ngôn ngữ

■ Hẹn giờ chữ lớn đơn giản
• Các nút đặt nhanh lớn: 1, 3, 5, 10 và 30 phút
• Tự đặt thời gian (phút và giây)
• Đếm ngược siêu lớn với Bắt đầu / Tạm dừng / Tiếp tục / Đặt lại
• Rung và âm báo khi kết thúc

■ Cỡ chữ và nút bấm
• Cỡ chữ: Thường / Lớn / Rất lớn
• Mọi nút đều có vùng chạm ít nhất 52dp

■ Quyền riêng tư và lưu trữ
• Mọi cài đặt chỉ lưu trên thiết bị của bạn và không bao giờ gửi lên máy chủ.
• Không cần đăng ký, đăng nhập hay tài khoản.
• Quảng cáo biểu ngữ Google AdMob hiển thị ở dưới cùng; quảng cáo dùng internet và ID quảng cáo.
• Quyền rung được dùng cho cảnh báo hẹn giờ.
• Chính sách quyền riêng tư: https://jootaanim.github.io/big-clock/privacy-policy.html

■ 10 ngôn ngữ
• Hàn, Anh, Nhật, Trung phồn thể, Tây Ban Nha, Bồ Đào Nha (Brazil), Đức, Pháp, Indonesia, Việt
• Ngôn ngữ khác sẽ hiển thị bằng tiếng Anh.

Liên hệ: nhà phát triển psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.0 — bản phát hành đầu tiên: đồng hồ số/kim khổng lồ, 5 chủ đề tương phản cao, đọc giờ, hẹn giờ lớn, 10 ngôn ngữ",
    },
]

LIMITS = {"title": 30, "short_description": 80, "full_description": 4000, "release_notes": 500}


def main():
    os.makedirs(STORE, exist_ok=True)
    errors = []
    for item in LISTINGS:
        for field, lim in LIMITS.items():
            n = len(item[field])
            if n > lim:
                errors.append(f"{item['locale']} {field} {n} > {lim}")
            if field in ("title", "short_description", "full_description") and n == 0:
                errors.append(f"{item['locale']} {field} empty")
    # 금지 브랜드명 0건
    banned = ["토스", "toss", "피클", "pickle"]
    for item in LISTINGS:
        blob = json.dumps(item, ensure_ascii=False).lower()
        for b in banned:
            if b in blob:
                errors.append(f"{item['locale']} contains banned word: {b}")
    if errors:
        raise SystemExit("LISTING ERRORS:\n" + "\n".join(errors))

    doc = {
        "app": "초간단 큰글씨시계 (Simple Big Clock)",
        "package": PKG,
        "version_name": VERSION,
        "version_code": VERSION_CODE,
        "generated_on": "2026-12-29",
        "primary_language": "ko-KR",
        "privacy_policy_url": PRIVACY,
        "contact_page_url": CONTACT,
        "contact_email": EMAIL,
        "limits": LIMITS,
        "supported_locales": [x["locale"] for x in LISTINGS],
        "listings": LISTINGS,
    }
    with open(OUT_JSON, "w", encoding="utf-8") as f:
        json.dump(doc, f, ensure_ascii=False, indent=2)
        f.write("\n")

    md = [f"# {doc['app']} — Play Store 문구 10개 언어 (v{VERSION}, {PKG})", ""]
    md.append(f"- 개인정보처리방침: {PRIVACY}")
    md.append(f"- 문의하기: {CONTACT} · 운영자 psdus · {EMAIL}")
    md.append("")
    for item in LISTINGS:
        md.append(f"## {item['locale']} (`{item['language']}`)")
        md.append(f"- **제목** ({len(item['title'])}/30): {item['title']}")
        md.append(f"- **간단한 설명** ({len(item['short_description'])}/80): {item['short_description']}")
        md.append(f"- **출시 노트** ({len(item['release_notes'])}/500): {item['release_notes']}")
        md.append(f"- **자세한 설명** ({len(item['full_description'])}/4000):")
        md.append("")
        md.append("```")
        md.append(item["full_description"])
        md.append("```")
        md.append("")
    with open(OUT_MD, "w", encoding="utf-8") as f:
        f.write("\n".join(md))

    print("wrote", OUT_JSON, OUT_MD)
    for item in LISTINGS:
        print(f"{item['locale']:6} title={len(item['title']):2} short={len(item['short_description']):2} "
              f"full={len(item['full_description']):4} notes={len(item['release_notes']):3}")


if __name__ == "__main__":
    main()
