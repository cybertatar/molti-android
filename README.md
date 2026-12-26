<p align="center">
  <img src="docs/images/cover.jpg" alt="Molti для Android: Material 3 Expressive" width="100%" />
</p>

<h1 align="center">Molti для Android</h1>

<p align="center">
  Нативное приложение для изучения IT-профессий (UX/UI и QA) на <b>Material 3 Expressive</b>.<br/>
  Бесплатно, без рекламы навсегда и полностью оффлайн.
</p>

<p align="center">
  <a href="https://github.com/cybertatar/molti-android/releases/latest">
    <img src="https://img.shields.io/badge/Скачать_APK-v2.0.0-2563EB?style=for-the-badge&logo=android&logoColor=white" alt="Скачать APK" />
  </a>
  <a href="https://t.me/moltiapp_bot">
    <img src="https://img.shields.io/badge/Telegram_Mini_App-@moltiapp__bot-0088CC?style=for-the-badge&logo=telegram&logoColor=white" alt="Telegram Mini App" />
  </a>
  <a href="https://github.com/cybertatar/molti-ios">
    <img src="https://img.shields.io/badge/Версия_для_iOS-SideStore-111521?style=for-the-badge&logo=apple&logoColor=white" alt="iOS версия" />
  </a>
  <img src="https://img.shields.io/badge/Languages-RU%20%2F%20EN-10B981?style=for-the-badge" alt="RU / EN" />
</p>

---

<p align="center">
  <img src="docs/images/features-overview.svg" alt="Ключевые возможности Molti для Android" width="100%" />
</p>

## Что внутри

Полноценный нативный Android-клиент экосистемы **Molti**, собранный на **Kotlin + Jetpack Compose + Material 3 Expressive**. Никаких веб-обёрток: плавные пружинные анимации, свайпы, Material You и мгновенный нативный рендер всех 613+ векторных вайрфреймов.

- **37 тем и 226 уроков** в структурированном «Учебнике»: 25 тем по **UX/UI-дизайну** (эвристики, законы UX, HIG, Material 3, WCAG, Figma, дизайн-системы) и 12 тем по **QA-тестированию** (ISTQB 4.0, SDLC/Agile/Waterfall, тест-дизайн, HTTP, DevTools, API, SQL, Mobile, Security, AQA).
- **2 300+ вопросов и 8 механик:** выбор ответа, выбор из вайрфреймов, мультивыбор, сортировка, слайдер, сопоставление пар, поиск ошибки тапом по макету (`hotspot`) и поиск нескольких нарушений (`spot`).
- **Честные тесты без «угадайки»:** длина вариантов ответов сбалансирована во всех темах на RU и EN, чтобы правильный вариант не выделялся визуально.
- **Первоисточники в каждом вопросе и уроке:** ссылки на NN/g, Apple HIG, Material 3, W3C WCAG, Figma Help, ISTQB и другие материалы. После теста сразу открывается блок «Что подтянуть».
- **Умный двуязычный поиск:** понимает русский, английский, транслитерации и сбитую раскладку, с быстрыми чипсами под выбранную профессию.
- **Полная двуязычность (RU / EN):** язык подтягивается из системы, переключается в любой момент в Настройках, переводятся все экраны, уроки, вопросы и иллюстрации.
- **Профиль, 12 коллекционных 3D-наград и 6-осевой радар навыков:** награды можно крутить пальцем, а профилем и результатами квиза делиться карточкой с Мольти.
- **Экзамен по выбранной профессии:** честная проверка теоретической базы по UX/UI или QA и обновление радара навыков.
- **Живой маскот Мольти и пасхалка:** покадровая анимация с 12 эмоциями и тянущийся Мольти при оверскролле сверху экрана.
- **Виджеты на рабочий стол:** два двуязычных (RU/EN) виджета в стиле Material 3: компактный **«Стрик» (2×2)** с Мольти и прогрессом дневной цели и большой **«Календарь» (4×2)** за 2 недели.
- **Живая синхронизация с Telegram:** выбранная профессия, стрик, календарь, ответы и прочитанные уроки синхронизируются с [`@moltiapp_bot`](https://t.me/moltiapp_bot) и iOS-версией.
- **Работает оффлайн:** весь учебник, вопросы, маскот и иллюстрации зашиты внутрь APK.

---

## Как установить на Android (за 1 минуту)

<p align="center">
  <img src="docs/images/install-flow.svg" alt="Установка Molti на Android за 3 шага" width="100%" />
</p>

В отличие от iOS с SideStore и сертификатами, на Android всё максимально просто: скачал APK, нажал «Установить», готово.

### Шаг 1. Скачай свежий APK

Открой страницу [Releases](https://github.com/cybertatar/molti-android/releases/latest) прямо с телефона и скачай актуальный файл APK.

### Шаг 2. Разреши установку из браузера (если Android спросит)

1. Нажми на скачанный APK в шторке уведомлений или в приложении «Файлы» (**Downloads / Загрузки**).
2. Если Android покажет предупреждение о безопасности, нажми **Настройки** и включи тумблер **Разрешить установку из этого источника** для своего браузера (Chrome, Telegram или Файлы).
3. Вернись назад и нажми **Установить**.

> [!TIP]
> Если при установке выскочит окно **Google Play Защита (Play Protect)** с кнопкой «Проверить» или «Установить всё равно», это стандартное сообщение для любых приложений не из Google Play. Нажми **Подробнее -> Всё равно установить**. Весь исходный код полностью открыт прямо в этом репозитории.

### Шаг 3. Настрой профиль и (по желанию) свяжи с Telegram

При первом запуске короткий онбординг поможет выбрать профессию (**UX/UI** или **QA**), имя, аватарку с Мольти (или фото из галереи) и дневную цель.

Чтобы перенести стрик и прогресс из Telegram Mini App:
1. Нажми **Получить код в `@moltiapp_bot`** (или открой бота и отправь команду `/ios`, код подходит и для Android).
2. Введи полученный 6-значный код (в онбординге или позже в **Настройках -> Синхронизация с Telegram**).
3. Готово: стрик, календарь, профессия, ответы и прочитанные уроки будут синхронизироваться между Android, iOS и Telegram Mini App.

---

## Material 3 Expressive и Material You

Приложение поддерживает:
- **Светлую, тёмную и системную темы** (переключаются в Настройках).
- **Material You (динамические цвета обоев)** на Android 12+: по умолчанию включена контрастная кобальтовая палитра, но в Настройках можно одним тумблером подстроить всё приложение под цвета обоев.
- **Звуковую и тактильную обратную связь** на ответы, уроки и выполнение дневной цели (звук отключается в Настройках).

---

## Сборка из исходников

Требования: **JDK 17**, **Android SDK 36** (`compileSdk = 36`, `minSdk = 26`).

```bash
git clone https://github.com/cybertatar/molti-android.git
cd molti-android
./gradlew testDebugUnitTest assembleDebug
```

Готовый APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

---

## Стек

- **Язык:** Kotlin 2.1 + Coroutines + `kotlinx.serialization`
- **UI:** Jetpack Compose + Material 3 Expressive (`MaterialExpressiveTheme`, `MotionScheme.expressive()`)
- **Векторная графика:** нативный рендер 613+ SVG-вайрфреймов на Compose `Canvas` через `AndroidSVG`
- **Хранение:** локальный атомарный JSON-стор + опциональная двусторонняя синхронизация с Cloudflare Worker (D1)
- **Идентификатор пакета:** `design.tyncherov.molti`, deep-link схема `molti://`

---

## Экосистема Molti и автор

- Telegram Mini App: [`@moltiapp_bot`](https://t.me/moltiapp_bot) ([cybertatar/molti](https://github.com/cybertatar/molti))
- Нативная версия для iOS: [cybertatar/molti-ios](https://github.com/cybertatar/molti-ios)
- Telegram-канал про сайд-проекты и дизайн: [`@daniiltyncherov`](https://t.me/daniiltyncherov)
- Портфолио: [tyncherov.design](https://tyncherov.design)

Сделал **Даниил Тынчеров**, продуктовый дизайнер из Санкт-Петербурга.
