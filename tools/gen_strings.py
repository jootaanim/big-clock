#!/usr/bin/env python3
"""초간단 큰글씨시계 문자열 리소스 10개 언어 생성기.

기본(values/, 영어) + values-ko / ja / zh-rTW / es / pt-rBR / de / fr / in / vi.
실행: python3 tools/gen_strings.py
"""
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

# Google AdMob 배너 광고 단위 (Simple Big Clock · banner_main, pub-4656291081553950) — 발급 후 실제 값으로 갱신한다.
ADMOB_BANNER_UNIT_ID = "ca-app-pub-4656291081553950/9088627617"
PRIVACY_URL = "https://jootaanim.github.io/big-clock/privacy-policy.html"
CONTACT_URL = "https://jootaanim.github.io/big-clock/contact.html"
VERSION_LABEL = "v1.0.2"

LANGS = [
    ("values", 0),          # en (default)
    ("values-ko", 1),
    ("values-ja", 2),
    ("values-zh-rTW", 3),
    ("values-es", 4),
    ("values-pt-rBR", 5),
    ("values-de", 6),
    ("values-fr", 7),
    ("values-in", 8),
    ("values-vi", 9),
]

# key: (en, ko, ja, zh-TW, es, pt-BR, de, fr, id, vi)
S = {}


def k(key, *tr):
    assert len(tr) == 10, key
    S[key] = tr


k("app_name",
  "Simple Big Clock", "초간단 큰글씨시계", "シンプル大文字時計", "簡易大字時鐘",
  "Reloj Grande Simple", "Relógio Grande Simples", "Einfache Großuhr", "Grande Horloge Simple",
  "Jam Besar Sederhana", "Đồng Hồ Chữ Lớn")

k("tab_clock", "Clock", "시계", "時計", "時鐘", "Reloj", "Relógio", "Uhr", "Horloge", "Jam", "Đồng hồ")
k("tab_timer", "Timer", "타이머", "タイマー", "計時器", "Temporizador", "Timer", "Timer", "Minuteur", "Pengatur Waktu", "Hẹn giờ")
k("tab_settings", "Settings", "설정", "設定", "設定", "Ajustes", "Configurações", "Einstellungen", "Paramètres", "Pengaturan", "Cài đặt")

k("clock_tap_hint", "Tap the clock for full screen", "시계를 누르면 전체 화면",
  "時計をタップで全画面", "點擊時鐘即可全螢幕", "Toca el reloj para pantalla completa",
  "Toque no relógio para tela cheia", "Uhr antippen für Vollbild", "Touchez l’horloge pour le plein écran",
  "Ketuk jam untuk layar penuh", "Chạm đồng hồ để toàn màn hình")
k("speak_time", "Hear the time", "지금 시각 듣기", "今の時刻を聞く", "聽現在時間",
  "Escuchar la hora", "Ouvir a hora", "Uhrzeit anhören", "Écouter l’heure", "Dengarkan waktu", "Nghe giờ hiện tại")
k("am", "AM", "오전", "午前", "上午", "a. m.", "AM", "AM", "AM", "AM", "SA")
k("pm", "PM", "오후", "午後", "下午", "p. m.", "PM", "PM", "PM", "PM", "CH")
k("am_speech", "AM", "오전", "午前", "上午", "de la mañana", "da manhã", "vormittags",
  "du matin", "pagi", "sáng")
k("pm_speech", "PM", "오후", "午後", "下午", "de la tarde", "da tarde", "nachmittags",
  "de l’après-midi", "siang", "chiều")
k("tts_time_format",
  "The time is %2$d:%3$02d %1$s",
  "지금은 %1$s %2$d시 %3$d분입니다",
  "今は%1$s%2$d時%3$d分です",
  "現在是%1$s%2$d點%3$d分",
  "Son las %2$d:%3$02d %1$s",
  "São %2$d:%3$02d %1$s",
  "Es ist %2$d:%3$02d %1$s",
  "Il est %2$d:%3$02d %1$s",
  "Sekarang pukul %2$d:%3$02d %1$s",
  "Bây giờ là %2$d giờ %3$d phút %1$s")
k("tts_unavailable", "Voice guidance isn’t available on this device", "이 기기에서 음성 안내를 사용할 수 없어요",
  "この端末では音声案内を使えません", "此裝置無法使用語音朗讀",
  "La lectura en voz alta no está disponible en este dispositivo",
  "A leitura em voz alta não está disponível neste aparelho",
  "Die Sprachausgabe ist auf diesem Gerät nicht verfügbar",
  "La lecture à voix haute n’est pas disponible sur cet appareil",
  "Suara tidak tersedia di perangkat ini", "Thiết bị này không hỗ trợ đọc to")
k("desc_clock_area", "Current time", "현재 시각", "現在の時刻", "目前時間", "Hora actual",
  "Hora atual", "Aktuelle Uhrzeit", "Heure actuelle", "Waktu sekarang", "Giờ hiện tại")

k("clock_style_title", "Clock style", "시계 모양", "時計の表示", "時鐘樣式", "Estilo de reloj",
  "Estilo do relógio", "Uhrstil", "Style d’horloge", "Gaya jam", "Kiểu đồng hồ")
k("style_digital", "Digital", "디지털", "デジタル", "數位", "Digital", "Digital", "Digital", "Numérique", "Digital", "Kỹ thuật số")
k("style_analog", "Analog", "아날로그", "アナログ", "指針", "Analógico", "Analógico", "Analog", "Analogique", "Analog", "Kim đồng hồ")

# ── 타이머 ──
k("preset_minutes", "%1$d min", "%1$d분", "%1$d分", "%1$d分鐘", "%1$d min", "%1$d min",
  "%1$d Min.", "%1$d min", "%1$d mnt", "%1$d phút")
k("timer_custom", "Custom", "직접 설정", "自分で設定", "自訂時間", "Personalizado", "Personalizado",
  "Eigene Zeit", "Personnalisé", "Atur sendiri", "Tự đặt")
k("timer_custom_title", "Set timer", "타이머 시간 설정", "タイマー時間の設定", "設定計時器時間",
  "Configurar temporizador", "Definir temporizador", "Timer einstellen", "Régler le minuteur",
  "Atur pengatur waktu", "Đặt thời gian hẹn giờ")
k("timer_minutes", "Minutes", "분", "分", "分鐘", "Minutos", "Minutos", "Minuten", "Minutes", "Menit", "Phút")
k("timer_seconds", "Seconds", "초", "秒", "秒", "Segundos", "Segundos", "Sekunden", "Secondes", "Detik", "Giây")
k("timer_start", "Start", "시작", "スタート", "開始", "Iniciar", "Iniciar", "Start", "Démarrer", "Mulai", "Bắt đầu")
k("timer_pause", "Pause", "일시정지", "一時停止", "暫停", "Pausar", "Pausar", "Pause", "Pause", "Jeda", "Tạm dừng")
k("timer_resume", "Resume", "계속", "再開", "繼續", "Reanudar", "Continuar", "Fortsetzen", "Reprendre", "Lanjutkan", "Tiếp tục")
k("timer_reset", "Reset", "초기화", "リセット", "重設", "Reiniciar", "Redefinir", "Zurücksetzen", "Réinitialiser", "Atur ulang", "Đặt lại")
k("timer_finished", "Time’s up!", "시간이 다 됐어요!", "時間です！", "時間到了！", "¡Se acabó el tiempo!",
  "Tempo esgotado!", "Die Zeit ist um!", "Temps écoulé !", "Waktu habis!", "Hết giờ!")
k("timer_ready", "Choose a time and press Start", "시간을 고르고 시작을 눌러 주세요",
  "時間を選んでスタートを押してください", "選擇時間並按下開始", "Elige un tiempo y pulsa Iniciar",
  "Escolha um tempo e toque em Iniciar", "Zeit wählen und auf Start drücken",
  "Choisissez une durée puis appuyez sur Démarrer", "Pilih waktu lalu tekan Mulai",
  "Chọn thời gian rồi nhấn Bắt đầu")
k("timer_zero_error", "Set at least 1 second", "1초 이상으로 맞춰 주세요", "1秒以上に設定してください",
  "請設定至少 1 秒", "Configura al menos 1 segundo", "Defina pelo menos 1 segundo",
  "Mindestens 1 Sekunde einstellen", "Réglez au moins 1 seconde", "Atur minimal 1 detik",
  "Đặt ít nhất 1 giây")

# ── 설정 ──
k("settings_subtitle", "Big clock settings", "큰글씨시계 설정", "大きな時計の設定", "大字時鐘設定",
  "Ajustes del reloj grande", "Ajustes do relógio grande", "Einstellungen der großen Uhr",
  "Réglages de la grande horloge", "Pengaturan jam besar", "Cài đặt đồng hồ chữ lớn")
k("font_size_title", "Text size", "글자 크기", "文字サイズ", "字體大小", "Tamaño de letra",
  "Tamanho do texto", "Schriftgröße", "Taille du texte", "Ukuran teks", "Cỡ chữ")
k("font_size_normal", "Normal", "보통", "標準", "標準", "Normal", "Normal", "Normal", "Normal", "Normal", "Thường")
k("font_size_large", "Large", "크게", "大きめ", "大", "Grande", "Grande", "Groß", "Grand", "Besar", "Lớn")
k("font_size_xlarge", "Extra large", "아주 크게", "特大", "特大", "Muy grande", "Muito grande",
  "Sehr groß", "Très grand", "Sangat besar", "Rất lớn")
k("theme_section", "Color theme", "색상 테마", "カラーテーマ", "色彩主題", "Tema de color",
  "Tema de cor", "Farbthema", "Thème de couleur", "Tema warna", "Chủ đề màu")
k("theme_white", "Clean White", "깔끔 화이트", "クリーンホワイト", "簡潔白", "Blanco limpio",
  "Branco limpo", "Sauberes Weiß", "Blanc épuré", "Putih Bersih", "Trắng Gọn")
k("theme_black", "Deep Black", "딥 블랙", "ディープブラック", "深黑", "Negro profundo",
  "Preto profundo", "Tiefschwarz", "Noir profond", "Hitam Pekat", "Đen Sâu")
k("theme_blue", "Blue", "블루", "ブルー", "藍色", "Azul", "Azul", "Blau", "Bleu", "Biru", "Xanh Dương")
k("theme_mint", "Green Mint", "그린/민트", "グリーンミント", "綠色薄荷", "Menta verde", "Verde menta",
  "Grün-Minze", "Vert menthe", "Hijau Mint", "Xanh Bạc Hà")
k("theme_amber", "Warm Amber", "웜 앰버", "ウォームアンバー", "暖琥珀", "Ámbar cálido", "Âmbar quente",
  "Warmes Bernstein", "Ambre chaud", "Ambar Hangat", "Hổ Phách Ấm")
k("section_clock", "Clock display", "시계 표시", "時計の表示", "時鐘顯示", "Visualización del reloj",
  "Exibição do relógio", "Uhranzeige", "Affichage de l’horloge", "Tampilan jam", "Hiển thị đồng hồ")
k("toggle_24h", "24-hour time", "24시간제", "24時間表示", "24 小時制", "Formato de 24 horas",
  "Formato 24 horas", "24-Stunden-Anzeige", "Format 24 heures", "Format 24 jam", "Định dạng 24 giờ")
k("toggle_seconds", "Show seconds", "초 표시", "秒を表示", "顯示秒數", "Mostrar segundos",
  "Mostrar segundos", "Sekunden anzeigen", "Afficher les secondes", "Tampilkan detik", "Hiển thị giây")
k("toggle_date", "Show date and weekday", "날짜·요일 표시", "日付・曜日を表示", "顯示日期與星期",
  "Mostrar fecha y día", "Mostrar data e dia", "Datum und Wochentag anzeigen",
  "Afficher la date et le jour", "Tampilkan tanggal dan hari", "Hiển thị ngày và thứ")
k("section_screen", "Screen", "화면", "画面", "螢幕", "Pantalla", "Tela", "Bildschirm", "Écran", "Layar", "Màn hình")
k("toggle_keep_on", "Keep screen on", "화면 항상 켜짐", "画面を常にオンにする", "保持螢幕開啟",
  "Mantener la pantalla encendida", "Manter tela ligada", "Bildschirm bleibt an",
  "Garder l’écran allumé", "Layar selalu menyala", "Luôn bật màn hình")
k("brightness_title", "Night brightness", "야간 밝기", "夜間の明るさ", "夜間亮度", "Brillo nocturno",
  "Brilho noturno", "Nachthelligkeit", "Luminosité de nuit", "Kecerahan malam", "Độ sáng ban đêm")
k("brightness_value", "%1$d%%", "%1$d%%", "%1$d%%", "%1$d%%", "%1$d%%", "%1$d%%", "%1$d%%", "%1$d%%", "%1$d%%", "%1$d%%")
k("section_language", "Language", "언어", "言語", "語言", "Idioma", "Idioma", "Sprache", "Langue", "Bahasa", "Ngôn ngữ")
k("language_label", "App language", "앱 언어", "アプリの言語", "應用程式語言", "Idioma de la app",
  "Idioma do app", "App-Sprache", "Langue de l’app", "Bahasa aplikasi", "Ngôn ngữ ứng dụng")
k("language_system", "System default", "시스템 기본", "システムの既定", "系統預設",
  "Predeterminado del sistema", "Padrão do sistema", "Systemstandard", "Langue du système",
  "Bawaan sistem", "Mặc định hệ thống")
k("dialog_language_title", "Choose language", "언어 선택", "言語の選択", "選擇語言", "Elegir idioma",
  "Escolher idioma", "Sprache wählen", "Choisir la langue", "Pilih bahasa", "Chọn ngôn ngữ")
k("btn_change", "Change", "변경", "変更", "變更", "Cambiar", "Alterar", "Ändern", "Changer", "Ubah", "Đổi")

# ── 정보·문의 ──
k("section_info", "About", "앱 정보", "アプリ情報", "應用程式資訊", "Acerca de", "Sobre",
  "Über die App", "À propos", "Tentang", "Giới thiệu")
k("contact_info_title", "Contact · App info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報",
  "聯絡我們・應用程式資訊", "Contacto · Info de la app", "Contato · Sobre o app",
  "Kontakt · App-Info", "Contact · À propos", "Kontak · Info aplikasi", "Liên hệ · Giới thiệu")
k("contact_intro", "Questions or bug reports are welcome by email.",
  "앱 사용 중 궁금한 점이나 오류는 이메일로 보내 주세요.",
  "ご不明な点や不具合はメールでお知らせください。",
  "如有疑問或錯誤，歡迎寄信告訴我們。",
  "Para dudas o errores, escríbenos por correo.",
  "Dúvidas ou erros podem ser enviados por e-mail.",
  "Fragen oder Fehler gern per E-Mail melden.",
  "Pour toute question ou erreur, écrivez-nous par e-mail.",
  "Pertanyaan atau laporan kesalahan bisa dikirim lewat email.",
  "Mọi câu hỏi hoặc lỗi xin gửi qua email.")
k("contact_operator_label", "Developer", "운영자", "運営者", "開發者", "Desarrollador", "Desenvolvedor",
  "Entwickler", "Développeur", "Pengembang", "Nhà phát triển")
k("contact_email_label", "Email", "이메일", "メール", "電子郵件", "Correo", "E-mail", "E-Mail", "E-mail", "Email", "Email")
k("contact_open_email", "Send email", "메일 보내기", "メールを送る", "寄送郵件", "Enviar correo",
  "Enviar e-mail", "E-Mail senden", "Envoyer un e-mail", "Kirim email", "Gửi email")
k("contact_copy_email", "Copy email", "이메일 복사", "メールをコピー", "複製電子郵件", "Copiar correo",
  "Copiar e-mail", "E-Mail kopieren", "Copier l’e-mail", "Salin email", "Sao chép email")
k("contact_copy_done", "Email address copied", "이메일 주소를 복사했어요", "メールアドレスをコピーしました",
  "已複製電子郵件地址", "Correo copiado", "E-mail copiado", "E-Mail-Adresse kopiert",
  "Adresse e-mail copiée", "Alamat email disalin", "Đã sao chép địa chỉ email")
k("contact_copy_failed", "Couldn’t copy", "복사하지 못했어요", "コピーできませんでした", "無法複製",
  "No se pudo copiar", "Não foi possível copiar", "Kopieren fehlgeschlagen", "Impossible de copier",
  "Gagal menyalin", "Không thể sao chép")
k("contact_page", "Contact page", "문의하기 페이지", "お問い合わせページ", "聯絡頁面",
  "Página de contacto", "Página de contato", "Kontaktseite", "Page de contact", "Halaman kontak", "Trang liên hệ")
k("privacy_policy", "Privacy policy", "개인정보처리방침", "プライバシーポリシー", "隱私權政策",
  "Política de privacidad", "Política de privacidade", "Datenschutzerklärung",
  "Politique de confidentialité", "Kebijakan privasi", "Chính sách quyền riêng tư")
k("app_version", "App version", "앱 버전", "アプリのバージョン", "應用程式版本", "Versión de la app",
  "Versão do app", "App-Version", "Version de l’app", "Versi aplikasi", "Phiên bản ứng dụng")
k("local_only_notice",
  "All settings are stored only on this device. No sign-up or login.",
  "모든 설정은 이 기기에만 저장됩니다. 회원가입·로그인이 없습니다.",
  "設定はこの端末にのみ保存されます。登録・ログインはありません。",
  "所有設定只儲存在此裝置，無需註冊或登入。",
  "Todos los ajustes se guardan solo en este dispositivo. Sin registro ni inicio de sesión.",
  "Todas as configurações ficam só neste aparelho. Sem cadastro nem login.",
  "Alle Einstellungen werden nur auf diesem Gerät gespeichert. Keine Anmeldung.",
  "Tous les réglages sont enregistrés uniquement sur cet appareil. Sans inscription ni connexion.",
  "Semua pengaturan hanya tersimpan di perangkat ini. Tanpa daftar atau masuk.",
  "Mọi cài đặt chỉ lưu trên thiết bị này. Không cần đăng ký hay đăng nhập.")
k("admob_notice",
  "A Google AdMob banner is shown at the bottom. Ads use internet access and the advertising ID.",
  "하단에는 Google AdMob 배너 광고가 표시됩니다. 광고 게재를 위해 인터넷 권한과 광고 ID를 사용합니다.",
  "画面下部に Google AdMob のバナー広告が表示されます。広告にはインターネット権限と広告 ID を使用します。",
  "畫面下方會顯示 Google AdMob 橫幅廣告，廣告使用網路權限與廣告 ID。",
  "En la parte inferior se muestra un anuncio de banner de Google AdMob. Los anuncios usan internet y el ID de publicidad.",
  "Um banner do Google AdMob aparece na parte inferior. Os anúncios usam internet e o ID de publicidade.",
  "Am unteren Rand wird ein Google-AdMob-Banner angezeigt. Anzeigen nutzen Internet und die Werbe-ID.",
  "Une bannière Google AdMob s’affiche en bas. Les annonces utilisent Internet et l’identifiant publicitaire.",
  "Banner Google AdMob tampil di bagian bawah. Iklan memakai internet dan ID iklan.",
  "Quảng cáo biểu ngữ Google AdMob hiển thị ở dưới cùng. Quảng cáo dùng internet và ID quảng cáo.")

k("btn_close", "Close", "닫기", "閉じる", "關閉", "Cerrar", "Fechar", "Schließen", "Fermer", "Tutup", "Đóng")
k("btn_cancel", "Cancel", "취소", "キャンセル", "取消", "Cancelar", "Cancelar", "Abbrechen", "Annuler", "Batal", "Hủy")
k("btn_ok", "OK", "확인", "OK", "確定", "Aceptar", "OK", "OK", "OK", "OK", "OK")
k("toast_cant_open_browser", "Couldn’t open the browser", "브라우저를 열 수 없어요",
  "ブラウザを開けませんでした", "無法開啟瀏覽器", "No se pudo abrir el navegador",
  "Não foi possível abrir o navegador", "Browser konnte nicht geöffnet werden",
  "Impossible d’ouvrir le navigateur", "Tidak bisa membuka browser", "Không thể mở trình duyệt")


# ── 가이드 14번 · 16번: 설정 맨 위 ‘앱 공유하기’ · ‘개발자의 다른 앱 보기’ ──
k("section_share_more", "Share & more", "앱 공유 · 더 보기", "共有・その他", "分享・更多",
  "Compartir y más", "Compartilhar e mais", "Teilen & mehr", "Partager et plus",
  "Bagikan & lainnya", "Chia sẻ & thêm")
k("btn_share_app", "Share app", "앱 공유하기", "アプリを共有", "分享 App", "Compartir app",
  "Compartilhar app", "App teilen", "Partager l’app", "Bagikan aplikasi", "Chia sẻ ứng dụng")
k("btn_dev_apps", "See developer’s other apps", "개발자의 다른 앱 보기", "開発者のほかのアプリを見る",
  "查看開發者的其他 App", "Ver otras apps del desarrollador", "Ver outros apps do desenvolvedor",
  "Andere Apps des Entwicklers ansehen", "Voir les autres apps du développeur",
  "Lihat aplikasi lain dari pengembang", "Xem ứng dụng khác của nhà phát triển")
k("share_app_tagline",
  "A simple large-type clock with a huge display, timer, and five high-contrast themes",
  "초대형 시계와 타이머, 고대비 테마 5종을 담은 초간단 큰글씨 시계",
  "大きな文字の時計とタイマー、高コントラストのテーマ5種類を備えたシンプルな大時計",
  "超大顯示時鐘與計時器，內建 5 種高對比主題的簡單大字時鐘",
  "Un reloj grande y sencillo con pantalla gigante, temporizador y cinco temas de alto contraste",
  "Um relógio grande e simples com visor gigante, timer e cinco temas de alto contraste",
  "Eine einfache Großuhr mit riesiger Anzeige, Timer und fünf kontrastreichen Designs",
  "Une grande horloge simple avec affichage géant, minuteur et cinq thèmes à fort contraste",
  "Jam besar sederhana dengan tampilan raksasa, timer, dan lima tema kontras tinggi",
  "Đồng hồ chữ lớn đơn giản với màn hình cỡ lớn, hẹn giờ và năm giao diện tương phản cao")
k("share_app_message", r"%1$s\n%2$s\n%3$s", r"%1$s\n%2$s\n%3$s", r"%1$s\n%2$s\n%3$s",
  r"%1$s\n%2$s\n%3$s", r"%1$s\n%2$s\n%3$s", r"%1$s\n%2$s\n%3$s", r"%1$s\n%2$s\n%3$s",
  r"%1$s\n%2$s\n%3$s", r"%1$s\n%2$s\n%3$s", r"%1$s\n%2$s\n%3$s")
k("share_app_chooser_title", "Share app", "앱 공유하기", "アプリを共有", "分享 App", "Compartir app",
  "Compartilhar app", "App teilen", "Partager l’app", "Bagikan aplikasi", "Chia sẻ ứng dụng")
k("toast_share_app_failed", "No app available to share", "공유할 앱을 찾을 수 없어요",
  "共有できるアプリが見つかりませんでした", "找不到可分享的 App",
  "No hay ninguna app disponible para compartir", "Nenhum app disponível para compartilhar",
  "Keine App zum Teilen gefunden", "Aucune app disponible pour partager",
  "Tidak ada aplikasi untuk membagikan", "Không có ứng dụng nào để chia sẻ")

def esc(s: str) -> str:
    return (s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
             .replace('"', '\\"'))


def write_locale(dirname: str, idx: int):
    lines = []
    is_en = idx == 0
    lines.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
    lines.append("<!-- %s -->" % ("English (default)" if is_en else dirname))
    lines.append("<resources>")
    if is_en:
        lines.append(f'    <string name="privacy_policy_url" translatable="false">{PRIVACY_URL}</string>')
        lines.append(f'    <string name="contact_page_url" translatable="false">{CONTACT_URL}</string>')
        lines.append(f'    <string name="admob_banner_unit_id" translatable="false">{ADMOB_BANNER_UNIT_ID}</string>')
        lines.append(f'    <string name="app_version_label" translatable="false">{VERSION_LABEL}</string>')
        lines.append('    <string name="operator_name" translatable="false">psdus</string>')
        lines.append('    <string name="contact_email" translatable="false">psdus0331@gmail.com</string>')
        lines.append('    <string name="app_package" translatable="false">com.jootaanim.bigclock</string>')
        lines.append('    <string name="play_store_url" translatable="false">https://play.google.com/store/apps/details?id=com.jootaanim.bigclock</string>')
        lines.append('    <string name="dev_page_url" translatable="false">https://jootaanim.github.io/</string>')
    for key, tr in S.items():
        lines.append(f'    <string name="{key}">{esc(tr[idx])}</string>')
    lines.append("</resources>")
    lines.append("")
    out_dir = os.path.join(RES, dirname)
    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, "strings.xml"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines))


def main():
    for dirname, idx in LANGS:
        write_locale(dirname, idx)
    print(f"wrote {len(LANGS)} locales x {len(S)} strings")


if __name__ == "__main__":
    main()
