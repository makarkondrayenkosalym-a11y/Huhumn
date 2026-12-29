## Huhumn 0.76.3 — implementation committed; CI pending



- New gait helper `HumanNpcModel.applyNaturalGait`: vanilla swing remains primary; added pelvis bounce, alternating foot clearance / leg pivot lift, hip and shoulder counter-sway, steadier head and stride-scaled sprint lean.

- Sprint arm pump now derives from `limbSwing` phase instead of `ageInTicks`, keeping it synchronized with the walk cycle.

- Existing sitting, surrender, knockdown/corpse, injury limp, smoking, social gestures and hit recoil branches remain intact.

- City Population Hub density improvements from 0.76.2 remain: at density 3 the configured cap reaches 48 per hub district, scan/candidate rate is increased while global throttles and loaded-chunk-only safety remain.

- Protocol remains 12; no synced fields, packets, NBT, appearance seeds, model geometry or dependency changes.

- Validate social-life gait tokens, run full CI, confirm dedicated-server startup and artifact upload. Client-side animation/foot contact still requires visual test with Forge 1.20.1.



> Previous handoff and release history follow.

## Актуальное состояние на 29 декабря 2026 года — Huhumn 0.76.2 (implementation committed; CI pending)

- Репозиторий: https://github.com/makarkondrayenkosalym-a11y/Huhumn. Рабочая ветка — только `main`. Цель: Minecraft 1.20.1 / Forge 47.3.10 / Java 17; версия `0.76.2`; protocol **12**.
- 0.76.2 усиливает заселение районов от City Population Hub. Fresh config: base cap 16 (было 14), interval 180 ticks (было 240), attempts 8 (было 6). При density 3: local cap до 48 NPC, attempts до 16.
- Density scaling специально усиливает и старые Forge configs: cap = base*density + density*2, attempts = base + (density-1)*4, interval = max(40, (baseInterval/density)*3/4). Это значит, что эффект не ограничен только свежими конфигами.
- Все ограничения сохранены: никакого player-centred scanner, никакой force-load chunk; только активный/загруженный hub, built-area checks, player-distance/forward-view occlusion, resident/monster spacing, global scan cooldown 2 ticks и global successful-spawn cooldown.
- Network protocol 12, NBT/entity data, appearance seed, dependencies не менялись. В 0.76.1 ранее добавлены natural gait/head stabilization/idle breathing, проверка spawn egg attributes и client model renderer registration; 0.76.0 включает all-side fabric textures и ambient walk-by bubbles.
- CI 0.76.1 run #579: Gradle build уже success; на момент обновления был in progress dedicated-server startup smoke-test, проверить итог перед релизом. Новый commit 0.76.2 должен запустить отдельный CI run; не выдавать JAR до полного success и upload.
- В загруженном пользователем лог-файле от 29.12.2026 crash Description 'Ticking entity' на `alien:tripod` (Alien Hexapod Stalker 1.2.5), class `com.makar.alien.entity.TripodEntity`, ID 681, position -94.5 65 43.5. NPE: Visceral mixin path calls into LivingEntity gravity attribute with null instance; suspected mod in crash report is Alien Hexapod Stalker. Это не Huhumn NPC и не доказывает Huhumn spawn crash. Не патчить Huhumn для чужого entity; отдельно запросить соответствующую пару Alien Hexapod/Visceral versions or source if user asks to fix that compatibility.
- В том же логе GeckoLib reports fail to parse animations `sit`, `attack`, `dig2` with malformed MoLang expressions; это отдельные resource/animation warnings, не тот же stack, что серверный crash.
- Manual testing for 0.76.2: old/new config, Hub rate, 48 cap, hidden spawning, chunk safety and server tick timings. Для client crash Huhumn требуется отдельный crash-report именно с `huhumn:human_npc` в `Entity being ticked`, не чужой tripod log.

> Ниже сохранён handoff 0.76.1 и более ранних версий.

## Актуальное состояние на 29 декабря 2026 года — Huhumn 0.76.1 (implementation committed; CI pending)

- Репозиторий: https://github.com/makarkondrayenkosalym-a11y/Huhumn. Рабочая ветка — только main. Цель: Minecraft 1.20.1 / Forge 47.3.10 / Java 17; версия 0.76.1; network protocol **12**.
- Сохранён 0.76.0: all-side материал одежды на фронт/зад/боковые UV торса, рукава/внешние слои и обе штанины; редкие overhead walk-by bubbles без чата и новых NBT полей.
- Новая анимация HumanNpcModel добавляет к ванильному циклу ног лёгкий перенос веса корпуса/плеч, компенсацию головы и малый foot-impact bob. В простое — мягкое дыхание с фазой от существующего appearance seed. Не менялись seed, NBT, entity data, packets и обязательные зависимости.
- Анимация применяется только после отдельных ранних ветвей corpse/knockdown, surrender и bench-resting; социальные жесты, травма и sprint остаются поверх обычного gait.
- Regression validation дополнен регистрацией spawn egg, living attributes, client-only renderer и base/hair/headwear model layers. В 0.76.0 CI #578 дошёл до социального валидатора и остановился на устаревшем mod_version=0.75.0; это была ошибка проверки версии. Нужно дождаться нового workflow для 0.76.1.
- Важно: наличие spawn egg/attributes/renderer/model layers проверяется исходниками, но полноценный клиентский spawn не воспроизводится dedicated-server smoke-test. При сохраняющемся crash запросить crash-report/latest.log и исправлять по точному stack trace, не делать вид, что известная причина найдена.
- Ручная проверка: spawn egg на клиенте в новом/старом мире; движение NPC, поворот, idle breathing, sprint, bench, surrender, knockdown; classic/slim; headwear/hair; walk-by speech bubbles; многопользовательская синхронизация.
- Не помечать релиз успешным до прохождения всех validators, Java 17 Gradle build, dedicated Forge server startup smoke-test и JAR upload. Записать точный commit/run/artifact ID/JAR hash.

> Ниже сохранён handoff 0.76.0 и более ранних версий.

## Актуальное состояние на 29 декабря 2026 года — Huhumn 0.76.0 (implementation committed; CI pending)

- Репозиторий: https://github.com/makarkondrayenkosalym-a11y/Huhumn. Рабочая ветка — только `main`. Цель: Minecraft 1.20.1 / Forge 47.3.10 / Java 17; текущая версия `0.76.0`. Network protocol остаётся **12**.
- 0.76.0 добавляет отдельный material pass на весь видимый 64×64 skin atlas: перед/зад/боковые поверхности торса, оба рукава и внешние рукавные слои, все поверхности обеих штанин. Denim, knit, coated outerwear и uniform получают разные спокойные направления текстуры; прозрачность, открытая кожа и отдельный 3D footwear atlas не затрагиваются.
- Все варианты остаются seed-stable: `NpcAppearance`, старые roll внешности, NBT и UV-развёртка не менялись. Не добавлять новые сетевые или сохранённые поля без необходимости.
- Добавлен серверный `tickAmbientGreeting()`: раз в 40 тиков проверяется ближайший видимый игрок в радиусе 5 блоков; спокойный житель иногда показывает короткую реплику над головой. Используется существующая `talkBubbleFor`, поэтому учитываются характер, знакомство, доверие, страх, подозрение, память о преступлениях и маскировка. Чат не спамится, новая player-memory запись не создаётся, cooldown 90–180 секунд transient.
- Ambient greeting подавляется при драке, панике, сдаче, курении, разговоре NPC с NPC, сидении, спринте, получении урона или отсутствии line of sight. Новых переводов не нужно: используются существующие RU/EN keys.
- Изменены `NpcSkinTexture`, `HumanNpcEntity`, `gradle.properties`, три version/regression validators, visual/social validators и project docs. CI ещё не проверен: сначала проверить статус workflow на commit 0.76.0; при ошибке изучить log и исправить, не помечая сборку успешной.
- Ручная проверка клиента обязательна: текстуры одежды с front/back/left/right, classic/slim arms, normal viewing distance, headwear/hair overlap; затем walk-by greeting, cooldown, bubble expiry, crouch suppression, combat suppression, two-player visibility и RU/EN.
- Не утверждать, что dedicated-server smoke-test проверил клиентский рендер. После успешного CI записать точный commit, run ID, artifact ID, JAR размер/SHA-256 и отдельно оставить ручные проверки.

> Ниже сохранён handoff 0.75.0 и более ранних версий.

## Актуальное состояние на 29 декабря 2026 года — Huhumn 0.75.0 (CI verified; manual gameplay review pending)

- Репозиторий: https://github.com/makarkondrayenkosalym-a11y/Huhumn. Рабочая ветка — только main. Версия **0.75.0**, Minecraft 1.20.1 / Forge 47.3.10 / Java 17. Network protocol **12**.
- Implementation commit: `c227ba1199affef88877cb277a166ec961678d81`; **GitHub Actions #575** (`52485123104`) — success. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact: ID `18129761295`, `huhumn-0.75.0.jar`, **434013 bytes**, SHA-256 `aa6d8071fa73639c7786ceb79192c5824c20d9a0b9562c070e993b6219687ef0`. ZIP SHA-256 `e3ec154104b44430e83c267ce2c19c385f8d3038dadc6fe4875391d05f113929`. Local paths: `/mnt/data/huhumn075/huhumn-0.75.0.jar`, `/mnt/data/Huhumn-0.75.0-artifact.zip`.
- CI verified the server startup and artifact, but not live-client visuals or gameplay. Manual checks remain required.
- **Street activity:** countNearbyResidents samples only the target's 24-block local AABB, caps count at 12, includes ambient civilians, excludes police and target, and does not request chunks. Activity categories: quiet (<3), steady (3–5), busy (6–12).
- **Complications:** 0 standard, 1 crowded, 2 watchful, 3 patrol. Security-guard outfit role forces patrol. Busy local crowd takes priority over watchful target; Bold/Curious target yields watchful; some higher-tier offers can get patrol.
- Gameplay effects: crowded expands witness-memory query to 80 blocks and line-of-sight scene-observer radius to 26 blocks; watchful tightens spyglass stakeout suspicion cap from 35 to 18; patrol increases police clearance during safe extraction from 24 to 36 blocks. Modifier and local count are stored in player career NBT at acceptance and remain fixed through extraction.
- Board/dossier/active board show activity + complication. Packet includes activityCount/complication on offers and active contract. Protocol **12**. Legacy active contracts lacking the new tags fall back to standard complication and zero activity.
- Modified: CareerManager, ContractBoardDataPacket, Huhumn protocol, ContractBoardScreen, TargetDossierScreen, GearShopScreen, SupplyShopScreen, RU/EN locales, career/localization/population/social validators, README/CHANGELOG/handoff.
- Preserve rank tiers, optional challenges, safe extraction, clean streak, witness reports and hub-only ambient population. No chunk forcing; do not broaden city sampling.
- Manual gameplay review: compare quiet vs busy street offers, test each complication, verify crowd witness radius only affects crowded jobs, watchful stakeout threshold, patrol 36-block extraction, save/reload and small-screen board/dossier rendering. Dedicated server smoke-test does not test client rendering/live city.
- Next: richer city-side schedule events and non-contract resident activity, keeping all scans bounded and state server-authoritative.

> Ниже сохранены исторические handoff для 0.51.0 и более ранних версий. Актуальное состояние разработки — этот блок и README.md.


- Репозиторий: https://github.com/makarkondrayenkosalym-a11y/Huhumn. Рабочая ветка — **только main**.
- Версия в `gradle.properties`: **0.52.0**. Последний кодовый коммит: `7fda0cd0a1320896eb83274fc947670ba1ee8f6f`; исправление валидатора локализации: `d27721a0ddbb6dfb8f52034e7af3489a74c9f0fe`; исправление бинарной записи PNG: `522f96cc9e3e9a8f55e591c967c72de9a217ce59`. Все коммиты находятся в `main`.
- GitHub Actions #496, run ID `52145656877`, проверяет последний кодовый commit `522f96cc9e3e9a8f55e591c967c72de9a217ce59`.
- На последней проверке прошли: RU/EN localisation validation, PNG integrity validation, career/suspicion regression validation, настройка Java 17/Gradle и **Gradle Build mod**. Шаг **Smoke-test dedicated server startup** оставался `in_progress`; overall run ещё не завершился. Артефакта JAR в run #496 пока нет. Не называть 0.52.0 проверенным релизом и не выдавать старый 0.51.0 JAR за новую сборку.
- 0.52.0 добавляет игроку надеваемую `urban_mask` (слот головы) и `urban_hoodie` (слот нагрудника), оба предмета в арсенале: 75 и 125 городских кредитов соответственно. Косметический ArmorMaterial не даёт защиты. Иконки 32×32, armour UV текстура 64×32; добавлены модели предметов, RU/EN тексты, регистрация в творческой вкладке и whitelist покупок на сервере.
- В `Huhumn.java` проверяется комплект маскировки в момент смерти жителя. Свидетель не передаёт личность атакующего в `witnessNpcDeath`, только если надеты оба предмета. Сцена всё равно вызывает реакцию толпы; полиция может получить анонимное сообщение о месте убийства. Старые подозрения не стираются; реакции на выстрелы не отключаются.
- Сетевой Protocol остаётся **8**; packet layouts, NBT, сохранения игрока и обязательные зависимости не менялись.
- Первые две попытки CI выявили и исправили проблемы проверки: run #494 (`52145454239`) — новые 6 RU/EN ключей не были внесены в allowlist валидатора; run #495 (`52145551783`) — PNG файлы были сохранены как текст Base64. Последний run #496 прошёл все валидаторы и компиляцию, но серверный smoke-test ещё не завершился. Нужно заново проверить его итог и наличие JAR.
- **Не проверено вручную в Minecraft-клиенте:** внешний вид маски/худи на персонаже, UV со всех сторон, иконки в слотах/инвентаре, частичная и полная маскировка в сценах преступления. Dedicated server smoke-test не подтверждает клиентский рендер.
- Следующие этапы: (1) завершить и проверить CI #496 и подтвердить JAR; (2) ручной клиентский тест новой экипировки и witness logic; (3) развить память свидетелей/распознавание после снятия маскировки с временным окном и ограничениями; (4) продолжать интерактивные городские объекты и большую отдельную карту города.
- Для получения следующей сборки сначала убедись, что GitHub Actions завершился с `success` и приложил именно `huhumn-0.52.0.jar`. Если серверный smoke-test завершился ошибкой/тайм-аутом, сначала изучи его log и исправь причину, а не помечай релиз успешным.

> Ниже сохранены исторические handoff для 0.51.0 и более ранних версий. Актуальное состояние разработки — этот блок и README.md.


- Репозиторий: https://github.com/makarkondrayenkosalym-a11y/Huhumn. Рабочая ветка — **только main**.
- Версия в gradle.properties: **0.51.0**. Кодовый коммит: 9e16f8d2985508e4493be2c0a507b5d627e53086; последующие исправления валидаторов и ресурсов: 43833fc91064e9e9e01f5e5d27e78397e6a0742f, 7ed4092db19976600e93d832d2dfaa51c1cef55f.
- CI #492 (run ID 52116021655) — **success**: 416 RU/EN translation keys, 27 PNG checks, career/appearance/city-prop regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload.
- Artifact 17978901497: huhumn-0.51.0.jar, **321,316 bytes**, SHA-256 da68820404cb64b3f490039b95fc7b8a5d7b367b4ea15131f2bcdf8974f89a4b. JAR metadata: Minecraft 1.20.1, Forge 47.3.10.
- Новые варианты одежды NPC: IDs 60–63 — кожаная косуха, вельветовая куртка, зимняя парка с капюшоном, рубашка с жилетом. Детали прорисованы для передней/задней стороны, внешних слоёв, рукавов и брюк; досье поддерживает новые названия.
- Новые редкие детали внешности NPC: тканевый шнурок с городским ID-бейджем, наручные часы, кулон. Тот же аксессуар прорисовывается в портрете досье.
- Важно: новые seed-roll добавлены после старых выборов внешности, поэтому прежние решения для существующих NPC не сдвигаются. Пакет доски контрактов принимает outfit IDs 0–63; структура пакета и Protocol **8** не менялись.
- Новые блоки city_fire_hydrant и city_parking_meter: поворачиваемые модели, формы столкновений, item-модели, рецепты крафта, self-drop loot tables, локализация RU/EN, сообщения при нажатии и регистрация в творческой вкладке.
- В проекте теперь восемь городских объектов (лавка, урна, фонарь, остановочный знак, конус, почтовый ящик, гидрант, паркомат). Идентификаторы блоков можно использовать для будущей отдельной карты-мира ZIP: улицы, дома, рабочие места, общественные места и заранее расставленные объекты. **Готовой карты в этом релизе ещё нет.**
- **Не проверено вручную в игровом клиенте:** вид новых курток/парки/жилета спереди и сзади, classic/slim профильные UV, совпадение портретов, посадка бейджа/часов/кулона, визуальный вид и collision обоих новых блоков. CI подтверждает компиляцию и dedicated-server startup, но не клиентский рендер.
- Следующие этапы: (1) ручная проверка внешности и 3D-моделей в клиенте; (2) настоящий надеваемый гардероб игрока; (3) дополнительные городские объекты с более содержательными взаимодействиями; (4) отдельная большая карта города, использующая зарегистрированные блоки/POI и системы NPC.

> Ниже сохранены исторические записи handoff для 0.49.0 и 0.50.0; актуальное состояние — этот раздел и README.md.

## Текущее состояние на 27 декабря 2026 года

- Рабочая ветка: **только main**. Текущая версия в gradle.properties: **0.49.0**. Последний проверенный кодовый commit: 8a590f5f4297ffa1afba8136ae91a41eae15a35d.
- GitHub Actions #485 (52101386826) — **success**: 408 RU/EN localization keys, 27 CRC-correct PNG assets and hat texture dimension checks, career/appearance regression, Java 17 Gradle build, dedicated Forge server startup и JAR upload. Artifact 17972623247: huhumn-0.49.0.jar, **312,385 bytes**, SHA-256 b460b478400ca65aa12068b2b0fdbb364264696b50843cc2d8f0ac2e6051ec23.
- 0.49.0 исправляет носимую игроком шляпу: единый широкий козырёк вместо раздельных секций, полный 128×64 armour UV atlas, корректная окраска сторон/затылка и отдельная объёмная латунная застёжка. NPC gambler hat использует непересекающиеся UV для тульи/ленты/козырька и единую геометрию brim.
- Лица NPC стали разнообразнее, не меняя существующие identity seed: девять оттенков радужки, шесть форм глаз, брови/веки, выражения, веснушки/родинки и редкий nose stud. Портрет досье использует тот же выбор формы/цвета глаз.
- Добавлены объёмные оправы очков: прозрачные линзы или тёмные солнцезащитные, перемычка и дужки; редкие серьги с золотым/серебряным/медным/светлым металлом. Все аксессуары выбираются детерминированно по старому seed.
- Протокол остаётся **8**; сетевой формат не менялся, новые зависимости не добавлялись.
- **Не проверено вручную в игровом клиенте:** посадка игроковой шляпы при движении/поворотах, вид шляпы со всех сторон, classic/slim NPC и пересечения с волосами/капюшонами, читаемость глаз на обычной дистанции, соответствие портрета живому NPC. CI проверяет компиляцию и dedicated-server startup, но не клиентский рендер.
- Релиз 0.48.0: CI #478 (52089001077) — success, source 10ff6492a5e2901a1eda9137068309715e0322d4; artifact 17966969382, 309,682 bytes; SHA-256 a3bcefebcf7a3beeca51e80b32cd55f745a849d0a5f47e686ca8f28e7d420927. Добавил детерминированные портреты целей в досье по сохранённому appearance seed. Протокол поднят до 8.
- Релиз 0.47.0: CI #472 (52087011067) — success, source 2f8512919f0cf655ae7adc71610c4dcc77c1719d; artifact 17966388646, 301,452 bytes; SHA-256 a362149395e18fce66a58e2b63bc2cdbc5dc1812f62fcdc171c0e8f34fc3cddc. Исправил переносы текста/прокрутку интерфейса и улучшил одежду/текстуры.

## Текущее состояние на 27 декабря 2026 года

- Рабочая ветка: **только main**. Текущая версия в `gradle.properties`: **0.50.0**.
- Реализация внешности: commit `f5bb217d4808613ee7e3cd4aea258b6dbf7fbb36`; исправление version assertion в `tools/validate_career.py`: commit `aa37fbdad738a2ff92c3fa0f8e6547ad5d61df0c`.
- GitHub Actions #488 (run ID `52110543954`) — **success** на проверенном commit `aa37fbdad738a2ff92c3fa0f8e6547ad5d61df0c`: локализации (408 RU/EN), PNG integrity (27), career/appearance regression, Gradle Java 17 build, dedicated Forge server startup и JAR upload.
- Artifact `17976856205`: `huhumn-0.50.0.jar`, **314,645 bytes**, SHA-256 `fca1170693db998786497eb918074a10dcb99998dca996489c7f04746f0d8c39`. JAR metadata: Minecraft 1.20.1, Forge 47.3.10. В архиве проверены классы `NpcFacialHair`, `NpcSkinTexture` и `NpcPortraitTexture`.
- 0.50.0 добавляет общий `NpcFacialHair`: восемь профилей (clean-shaven, короткая аккуратная борода, полная борода, лёгкая/густая щетина, усы, goatee и Van Dyke). Существующая частота растительности 34% и первичный roll `seed >>> 7` сохранены; отдельные старые случайные решения внешности не затронуты.
- `NpcSkinTexture` и `NpcPortraitTexture` вызывают один style selector. Портрет использует тот же тип бороды и тон волос, что и живой NPC; живая текстура дополнительно рисует боковые пиксели челюсти/бакенбардов на профильных UV.
- Сохранения, NBT и сетевые поля не изменялись. Protocol остаётся **8**; новые обязательные зависимости отсутствуют.
- Первый CI #487 показал только устаревшую проверку строки `mod_version=0.49.0` в валидаторе; проверка обновлена на 0.50.0, после чего run #488 прошёл все шаги.
- **Не проверено вручную в игровом клиенте:** совпадение портрета с живым NPC для всех форм бороды, читаемость щетины на обычной дистанции, профильные UV, расположение относительно ушей/рта/волос на classic/slim. CI подтверждает компиляцию и dedicated-server startup, но не клиентский рендер.
- Следующий этап: после визуальной проверки можно перейти к новым деталям силуэта лица/шейным аксессуарам и затем к полноценному городскому геймплею; не дублировать уже существующие hairstyle/headwear варианты.

### 0.50.0 — общая система растительности на лице и синхронные портреты

- Добавлен `NpcFacialHair` — общий seed-based renderer для игрового скина и портрета досье. Восемь вариантов: clean-shaven, short boxed beard, full beard, light stubble, heavy stubble, moustache, goatee, Van Dyke.
- Сохранены прежняя частота 34%, исходный roll `Math.floorMod(seed >>> 7, 100)`, identity seed и все старые appearance/NBT поля. Дополнительные варианты распределяются поздним roll `seed >>> 15`.
- Старые независимые блоки рисования бороды удалены из `NpcSkinTexture` и `NpcPortraitTexture`; оба вызывают один `NpcFacialHair.styleFor`. В живом скине прорисованы также профильные пиксели боковых UV, а портрет строит увеличенный силуэт тем же цветом волос.
- `tools/validate_career.py` проверяет классы, все профили и оба вызова общего helper; ожидаемая версия обновлена на 0.50.0.
- Protocol 8, NBT, сохранения и зависимости не менялись.
- **CI:** #488 success, run ID `52110543954`; tested commit `aa37fbdad738a2ff92c3fa0f8e6547ad5d61df0c`, implementation commit `f5bb217d4808613ee7e3cd4aea258b6dbf7fbb36`; artifact `17976856205`, `huhumn-0.50.0.jar`, **314,645 bytes**, SHA-256 `fca1170693db998786497eb918074a10dcb99998dca996489c7f04746f0d8c39`. Все шаги: localization, PNG integrity, career/appearance regression, Gradle build, dedicated server startup, JAR upload — пройдены.
- **Нужно вручную проверить в клиенте:** все face profiles, портрет и живого NPC рядом, профильные стороны головы, classic/slim, чтение текстуры на обычной дистанции. Не считать server smoke-test проверкой рендера.
- Следующий шаг — проверить визуально все варианты; после этого расширять facial shapes и небольшие городские аксессуары, сохраняя один источник внешности.

### 0.49.0 — лица, аксессуары и исправление шляпы

- GamblerHatArmorModel: player hat перешла на цельный brim и отдельную brass clasp geometry; PNG armour atlas теперь **128×64**. Все поверхности brim/crown/ribbon покрыты согласованным материалом; тулья, лента и feather не делят один UV-квадрат.
- NpcHairLayer: NPC gambler hat получила единый brim mesh и непересекающиеся UV острова (crown U80/V0, band U80/V48, brim U80/V72); добавлены объёмные eyeglasses rims/bridge/temples и маленькие earrings.
- NpcSkinTexture: face UV остаётся vanilla 8×8, но глаза больше не один изолированный пиксель: 6 seed-stable стилей с белком/радужкой/зрачком/веком и 9 оттенками iris. Добавлены детали бровей/выражений, редкие веснушки/родинки и nose stud.
- NpcPortraitTexture: те же 9 оттенков радужки и 6 eye styles выводятся в 64×64 портрете, чтобы лицо в досье визуально соответствовало live NPC.
- tools/validate_png_assets.py проверяет 128×64 шляпу и целостность PNG; tools/validate_career.py проверяет 88 headwear geometry parts, UV islands, glasses/earrings seed rolls и связку глаз в live texture/portrait.
- Существующие roll внешности и protocol 8 сохранены. Новых зависимостей нет.
- **CI:** #485 success, run ID 52101386826, source commit 8a590f5f4297ffa1afba8136ae91a41eae15a35d; artifact 17972623247, huhumn-0.49.0.jar, **312,385 bytes**, SHA-256 b460b478400ca65aa12068b2b0fdbb364264696b50843cc2d8f0ac2e6051ec23. Прошли localization (408 keys), PNG integrity (27), career/appearance regression, Gradle Java 17 build, dedicated-server startup и загрузка JAR.
- **Нужно вручную проверить в клиенте:** модель player hat со всех сторон и в движении, clear glasses vs sunglasses, серьги, classic/slim NPC, читаемость глаз на дистанции и соответствие dossier portrait живому NPC.

### 0.48.0 — портреты целей по реальной внешности NPC

- `CareerManager.Offer` дополнен полем `appearanceSeed`, который берётся из конкретного `HumanNpcEntity.getAppearanceSeed()`. `ContractBoardDataPacket` сериализует это поле после headwear variant и восстанавливает его на клиенте.
- В `Huhumn.java` protocol изменён с 7 на 8. Клиент/сервер только на одной версии; packet layout несовместим с 0.47.0.
- Новый `NpcPortraitTexture` строит детерминированный 64×64 портрет на основе `NpcAppearance.fromSeed(seed)`: skin tone, face variant, eye colour, beard/stubble, hair style, clothing style and palette, headwear, glasses, scarf/mask and seed-based details.
- `TargetDossierScreen`: wide portrait 48×48 и compact 32×32, тонкая рамка, имя и дистанция рядом; высота full dossier поднята до 360px, compact viewport сдвинут с учётом portrait card.
- Не создаётся клиентская фальшивая NPC-сущность. DynamicTexture cache ограничен 256 записью; при LRU eviction вызывается `getTextureManager().release(...)`.
- Validator теперь проверяет seed в Offer, encode/decode, protocol 8, обе компоновки портрета и bounded cache.
- **CI:** #478 success, run ID `52089001077`, source commit `10ff6492a5e2901a1eda9137068309715e0322d4`; artifact `17966969382`, `huhumn-0.48.0.jar`, **309,682 bytes**, SHA-256 `a3bcefebcf7a3beeca51e80b32cd55f745a849d0a5f47e686ca8f28e7d420927`. Прошли localization (408 keys), PNG (27), career/appearance/UI regression, Gradle Java 17 build, dedicated Forge server startup и JAR upload.
- **Требуется ручная проверка в клиенте:** сравнить портрет с живой целью для нескольких headwear/hair/face/outfit вариантов, оценить фактический GUI scale и узкие экраны, убедиться в отсутствии визуальных artefacts и проверить multiplayer с protocol 8. Dedicated-server smoke-test не подтверждает рендеринг GUI.
- **Следующий шаг:** ручной клиентский осмотр; затем расширить seed-stable аксессуары/оттенки/текстуры одежды и проверить их реальные UV/наложения на classic/slim модели без нарушения прежних appearance seed.

### 0.47.0 — полный текст в интерфейсе, аккуратный гардероб и обновлённая текстура шляпы

- `TargetDossierScreen`: удалена фиксированная высота контента. Compact layout теперь рендерит label/value как переносимые компоненты, вычисляет реальную высоту по `font.split`, учитывает заголовок поведения и бонус разведки, прокручивает всю область. `init()` также ограничивает scrollOffset через динамический `compactContentHeight()`.
- Full dossier: блок поведения динамически рассчитывает высоту по перенесённым строкам; панель увеличена до 320 px. Поля пола/телосложения/причёски/головного убора/одежды/профессии/распорядка видимы без фиксированного overflow.
- `GearShopScreen`: compact/normal card height теперь 60/74 px. Название и описание переносятся по ширине текстовой области; кнопка покупки расположена в нижней части карточки, цена/требование ранга — ниже описания.
- `NpcSkinTexture`: добавлен `drawFabricMicrotexture` со стабильным per-seed зерном только на cloth UV; усилили передние/задние/рукавные детали 56–59: шнурки/карман hoodie, пуговицы/карманы cardigan, webbing/ID/cargo courier, воротник/листовой узор summer shirt.
- Felt/ribbon/band для новых головных уборов окрашиваются по seed; wearable `gambler_hat_layer_1.png` заменён на детальную 64×32 текстуру felt, ribbon, buckle, seams и feather. PNG checker подтверждает CRC.
- Network protocol остаётся 7; нет новых пакетов/обязательных зависимостей.
- **CI:** #472 success, run ID `52087011067`, source commit `2f8512919f0cf655ae7adc71610c4dcc77c1719d`; artifact `17966388646`, 301,452 bytes; SHA-256 `a362149395e18fce66a58e2b63bc2cdbc5dc1812f62fcdc171c0e8f34fc3cddc`. Прошли localization, PNG integrity, career/appearance/UI regression, Gradle build, dedicated Forge server startup, artifact upload.
- Нужна ручная проверка client-side: узкие и wide экраны, длинные русские/английские строки, прокрутка досье, armory карточки, текстуры шляпы/одежды со всех сторон, classic/slim, player armor fit, intersections с hair/hood/backpack. Не считать dedicated server smoke-test проверкой рендера.
- Предложение 0.47.0 улучшить портрет/визуальную карточку цели выполнено в 0.48.0.

### 0.46.0 — новые городские шляпы, расширенный гардероб и носимая шляпа игрока

- Добавлены три редких 3D-головных убора жителей: широкополая карточная шляпа с бордовой лентой и пером (ID 25), трилби (26), котелок (27). Поля разделены на отдельные геометрические части; новые UV-зоны входят в отдельную 128×128 headwear atlas.
- Добавлены seed-selected варианты одежды 56–59: джинсовое худи, полосатый кардиган, курьерская полевая куртка и летняя рубашка с узором. Каталог увеличен до 60 outfit styles и 27 resident headwear choices; новые решения appended after legacy rolls.
- Новый предмет Gambler Hat: отдельные GamblerHatArmorItem, GamblerHatArmorMaterial, GamblerHatArmorModel, item icon 16×16 и armor texture 64×32. В main creative tab и карьерном арсенале; цена 65 кредитов без XP lock.
- Target dossier отображает головной убор. CareerManager.Offer / ContractBoardDataPacket переносят headwear variant; protocol = 7; decoder bounds: hair 0–17, outfit 0–59, headwear 0–27. Клиент/сервер только на одной версии.
- RU/EN: +35 обязательных ключей в каждой локали. PNG checker подтверждает CRC новых item/armor PNG.
- **CI:** #465 success, run ID `52084363878`, source commit `5ea4979fa6f2dfb8222695f19a89629281d7bf67`; artifact `17966315594`, 297,296 bytes; SHA-256 `7243d64f36f278ade9d719dd8440d52fe6a9a13e8253289195d10c66c4fcdfe2`. Прошли localization, PNG integrity, career regression, Gradle build, dedicated Forge server startup, artifact upload.
- Нужна ручная проверка client-side: 3 новых шляпы с четырёх сторон, classic/slim, hair/hood/backpack clipping, новая armor model на игроке, gear shop purchase/equip, contract dossier headwear в multiplayer. Не считать dedicated server smoke-test проверкой рендера.
- Следующий шаг: осмотреть модели в клиенте и после проверки расширить цветовые варианты шляп/лент, значки и дополнительные виды одежды без потери seed-стабильности NPC.

### 0.45.0 — расследование места убийства без опознания нападавшего

- В `Huhumn.onHumanNpcDeath` фиксируется, видел ли хотя бы один гражданский свидетель погибшего напрямую. Если игрок является источником смерти, но ни один свидетель не видел и не опознал игрока, вызывается `PoliceManager.reportUnidentifiedCrime`.
- Новый путь не передаёт полиции UUID подозреваемого. До двух офицеров появляются на безопасных уличных позициях и получают маршрут к месту происшествия; существующий путь `reportCrime` для прямо опознанного нападавшего остаётся без изменений.
- Повторные анонимные сообщения ограничены cooldown 1,200 тиков на измерение/чанк. Кэш ограничен 256 ключами и очищается при остановке сервера.
- Добавлены RU/EN строки и регрессионные проверки в `validate_localization.py` / `validate_career.py`. Нет новых пакетов, обязательных зависимостей или изменений контракта сетевого протокола.
- Жизненный цикл смерти не отменяется и не подменяется: кровь, ragdoll и расчленение остаются ответственностью Minecraft/Visceral. Huhumn только обрабатывает реакции свидетелей и полицейскую диспетчеризацию.
- **CI:** #442 success; source commit `60a44ef54dc17057d8c0bc7f3a00af15a9fde975`; artifact `17964701573`, `huhumn-0.45.0.jar`, 286,441 bytes, SHA-256 `bc7b6b5c7bbfb4f839db7ac6724680d02a8cef433f2d71f884625e4e7c406e7e`. Localization, PNG, career regression, Gradle build и dedicated server startup прошли.
- Нужна ручная проверка в клиенте: опознанный / неопознанный убийца, свидетели за стеной и с прямой видимостью, cooldown в одном/разных чанках и измерениях, multiplayer, совместимость с Visceral. Не считать dedicated smoke-test доказательством работы рендера или поведения в реальном мире.

### 0.44.0 — разведка цели и бонус за подготовку

- Подзорная труба — ванильный Items.SPYGLASS — продаётся в карьерном арсенале за 65 кредитов после достижения Runner rank (60 XP); сохраняет штатную оптику/анимацию Minecraft.
- После принятия контракта игрок может накопить 100 тиков (5 секунд) разведки: присесть, активно использовать подзорную трубу, удерживать прицел на цели с дистанции 12–48 блоков. Цель должна быть видна, находиться в своём обычном распорядке, а подозрение к игроку должно быть не выше 35.
- StakeoutTicks и StakeoutComplete сохраняются в persistent player data; прогресс кумулятивный, не сбрасывается при коротких перерывах/перезагрузке мира. Доска показывает процент и полосу прогресса; досье объясняет условия.
- Успешная разведка даёт после выполнения принятого контракта ещё 35 кредитов и 10 XP. Бонус суммируется с уже существующими оценками Ghost/Clean/Exposed, бонусом распорядка и ранговым множителем выплаты.
- Расширен CareerManager.Board и ContractBoardDataPacket; сетевой протокол поднят с 5 до 6. Все клиенты и сервер должны работать на одной версии мода. Арсенал поддерживает прокрутку колёсиком в одноколоночной и двухколоночной раскладках, когда карточки не помещаются.
- **CI:** #438 success; артефакт и SHA-256 указаны выше. Нужна ручная проверка в Minecraft-клиенте: штатный zoom подзорной трубы, попадание в прицел, 5 секунд наблюдения, обновление доски, сохранение после выхода/входа, начисление бонуса за контракт и прокрутка магазина на разных разрешениях.

### 0.43.0 — surrender, прогрессия рангов и полевые расходники

- При сильном страхе/уроне мирные NPC могут сдаться: в зависимости от личности, остатка здоровья, накопленного страха и силы удара они прекращают бой, приседают с поднятыми руками, смотрят на угрозу и произносят локализованную реплику. Состояние синхронизируется и сохраняется в NBT; повторный удар прерывает сдачу. Полицейские в эту систему не включены.
- Новая аптечка: 7 здоровья, снятие слабости/замедления, Regeneration I на 3 секунды; использование 1,8 секунды, цена 45 кредитов, открывается на 150 XP.
- Новый адреналиновый инъектор: Speed II, Jump Boost I и Haste I на 9 секунд, затем Weakness I на 4 секунды; cooldown 12 секунд, цена 90 кредитов, открывается на 600 XP.
- Все восемь предметов арсенала доступны; на компактном экране магазин прокручивается колёсиком мыши и обрезает карточки по viewport.
- Карьерные преимущества стали механическими: Runner получает -25% к непрямым подозрениям во время крадущегося движения; Specialist и выше — ещё -10% к непрямым подозрениям. Ранги Contractor/Operator/Specialist/Phantom/Legend дают соответственно +5/+8/+12/+16/+20% к контрактным выплатам. Текущий perk показывается на доске.
- **CI:** #435 success; artifact and SHA-256 are recorded above. Manual in-game checks remain: surrender timing, look direction after reload, NPC reaction to follow-up hits, field-item use/effect timing, compact armory scrolling and career bonus progression. Dedicated-server startup does not confirm client rendering.

### 0.42.0 — городская кепка, сигареты в главном магазине и оптимизация рендера

- Городская кепка переведена с обычного cubic ArmorItem на отдельный CityCapArmorItem и CityCapArmorModel: низкая облегающая тулья, трёхсегментный козырёк, тёмная нижняя часть, кнопка и нашивка. Тактический шлем не менялся.
- Сигарета осталась в основном ITEMS_TAB и теперь продаётся прямо в главном экране GearShop рядом с экипировкой. Отдельная creative-вкладка Cigarettes удалена, сигарета из SupplyShop убрана; кофе и газеты остаются в SupplyShop. Кепка добавлена в карьерный магазин за 40 кредитов.
- После завершения курения игрок получает Speed I на 160 тиков (8 секунд), затем Weakness I на 80 тиков (4 секунды). Таймер хранится в persistent player data и отрабатывает только на сервере. Трансформы cigarette item model развёрнуты, чтобы горящий конец был направлен от рта; нужна ручная проверка в клиенте и от первого, и от третьего лица.
- HumanNpcEntity.getAppearance() кэширует неизменяемую внешность на экземпляре NPC, сбрасывая кэш при изменении synced seed/загрузке. Renderer/skin/backpack layers используют кэш; списки деталей волос и палитра сумок статические — уменьшены повторные Random и массивы в рендер-пути без снижения качества или количества NPC.
- Валидаторы 0.42.0 проверяют кепку, расположение сигарет в главном магазине, отсутствие Cigarette tab/offer в SupplyShop, последовательность эффектов, кэш внешности и соответствующие RU/EN ключи.
- CI: #431 success; артефакт и SHA-256 указаны выше. Ручная проверка Minecraft-клиента всё ещё нужна: форма кепки на голове со всех сторон, ориентация сигареты, дым/рука/эффекты и FPS в городе.

### 0.41.0 — шесть новых 3D-причёсок и отдельный атлас волос

- Каталог вырос с 12 до 18 детерминированных причёсок: высокий хвост, пучок, объёмные кудри, две косички, удлинённое каре и текстурная короткая стрижка. Старый выбор из 12 вариантов не менялся; новый 24% roll добавлен после прежних выборов внешности и шапок.
- Добавлены 35 деталей 3D-геометрии для шести причёсок. Все детали сбрасываются перед каждым рендером, после чего активируется только выбранный стиль.
- Новая отдельная 64×64 текстура волос содержит цвет, соответствующий seed NPC, слабые пряди/блики и пиксельное зерно. Это предотвращает выбор UV-пикселей лица, глаз и одежды при крупных объёмах волос. Для неё отдельный LRU-cache на 512 текстур с освобождением вытесненных GPU-ресурсов.
- Под шапками скрываются объёмные кудри, пучок, каре и текстурная короткая стрижка; капюшон скрывает длинную геометрию. Хвост и косы могут оставаться видны ниже совместимых головных уборов.
- Обновлены hairline UV, названия причёсок в досье и RU/EN локализация (343 ключа). CI проверяет 44 hair ModelPart, UV в 64×64, регистрацию/reset 35 новых деталей и прежние 61 части шапок в 128×128.
- CI: pending. Нужна ручная проверка в клиенте на Steve/Alex, со всех сторон, при ходьбе и поворотах головы; особенно проверить хвост/косы/афро под головными уборами.

### 0.40.0 — исправление UV и отдельный атлас 3D-головных уборов

- Разделены две модельные области: волосы остаются на обычной текстуре 64×64, вся геометрия головных уборов рендерится из отдельного atlas 128×128. Причина — 61 ModelPart шапок использовали UV за пределами U=64 (максимум около 76), из-за чего стороны/спинка могли захватывать пиксели лица или одежды.
- Сохранены исходные пиксельные рисунки шапок на первой половине атласа; UV продолжение для U=64..80 заполняется повтором последней задней панели, чтобы не было прозрачного края или чужой текстуры.
- У новых шапок в обычном skin overlay остаётся слой волос, а отдельная 3D-модель рисуется поверх; это убирает двойной квадратный корпус. У фуражки ОВД теперь своя navy/blue/gold текстура и нет плоского квадратного колпака в 64×64 слое.
- tools/validate_career.py проверяет 61 headwear box, UV≤128×128, отсутствие выхода hair box за 64×64, регистрацию двух ModelLayer и отдельный texture cache.
- После CI нужен графический тест в клиенте Minecraft: виды спереди/сзади/слева/справа, повороты головы, Алекс/Стив руки, движение, капюшоны и сумки. Dedicated-server smoke-test не подтверждает клиентский рендер.
- CI: run #418 — success; artifact 17931555491, SHA-256 записан выше. Осталась ручная проверка client render в Minecraft: четыре стороны, вращение головы, slim/classic и clipping.

### 0.39.0 — новые головные уборы и фуражка ОВД

- ID 1–13 сохранены; 14–23: берет, федора, кепка-восьмиклинка (newsboy), ушанка, ковбойская шляпа, trucker cap с сеткой, велосипедный шлем с вентиляцией, короткая dockworker beanie, спортивный козырёк, поварской колпак. ID 24 — отдельная форменная фуражка ОВД для NPC-полицейских.
- У каждого типа свои 3D ModelPart с короной, полями/козырьком, околышем, клапанами, вентиляцией, помпоном или плиссировкой там, где это нужно. Части включаются одной группой стиля; reset всей HEADWEAR_PARTS обязателен до выбора.
- У новых гражданских моделей индивидуальные детали верхней 64×64 skin UV: ленты, швы, клетки, мех, сетка, отражатели, вязка и кокарда. Фуражка ОВД использует синюю ткань и отдельную объёмную золотую кокарду.
- Дополнительный roll выполняется только после старых headwear, backpack/messenger и outfit rolls. Он назначает новый головной убор лишь части NPC без прежнего головного убора; предыдущие deterministic seed choices не меняются.
- Не добавлять NBT, synced entity data, packets, network protocol changes или save migration без отдельной необходимости. Тестировать оба arm model type и clipping под капюшонами; если есть hood, шляпа не должна рендериться поверх него.
- GitHub Actions run #413 (51982471764) прошёл предварительные проверки и Gradle build; dedicated Forge server smoke-test выполняется. Artifact/final CI SHA будут добавлены после завершения.


### 0.38.0 — восемь новых городских комплектов одежды

- Гардероб увеличен с 48 до 56 детерминированных фасонов. Дополнительный стиль выбирается у 20% жителей отдельным roll после прежних решений внешности/аксессуаров; старые 48 фасонов и вероятности сумок не сдвигаются.
- Новые варианты: шерстяное пальто, флисовая куртка, свитер на молнии, свитшот с городским принтом, отражающая commuter-куртка, плотная рабочая рубашка, стёганый бомбер и повседневный пиджак.
- Для каждой модели предусмотрены собственные спокойные палитры и детали 64×64 skin UV: передние воротники/лацканы/молнии/карманы/пуговицы, спинные кокетки/швы/вентиляция/стёжка, боковые панели, рукавные манжеты/светоотражающие полосы и соответствующая отделка брюк.
- Обновлены dossier outfit labels и одеждой обусловленные профессии. Добавлены 8 ключей в обе локализации. CI проверяет 56 вариантов, новые UV-детали и соответствие досье.
- Нет новых NBT/packet/protocol/save migration changes. Требуется графический тест в клиенте: все новые варианты на slim/classic руках, спереди/сзади/сбоку, при ходьбе/беге/падении; серверный smoke-test не подтверждает качество рендера.
- Source/validation commit: `e73b83df1aefcd2d8c3644eebd10c81ef8fdf59d`. GitHub Actions run #406 `51977727365` — success. Artifact ID `17923268512`, JAR `huhumn-0.38.0.jar`, 255,720 bytes, SHA-256 `13038a2cb8698ed608695d525cafe41b68c7033bc97247dfe25765bd048a72af`.


### 0.37.0 — 3D messenger bags

- `NpcAppearance` preserves the old 9% backpack outcome and adds `accessoryRoll < 15 ? 2` as a separate 6% messenger-bag outcome. Both decisions happen after the original headwear roll. Do not move the extra draw earlier: body/face/hair/outfit/skin/headwear selections must remain stable.
- `NpcBackpackLayer` now supports two mutually exclusive styles: classic backpack (six parts) and messenger bag (five parts). The messenger style has a low side-mounted satchel, flap, pocket, diagonal chest strap and slider. It copies `getParentModel().body` so gear follows torso animation.
- `BACKPACK_PARTS` contains all eleven optional pieces. Every render resets the full list hidden before enabling one style. Keep this reset guard in `tools/validate_career.py`; police are explicitly excluded.
- Reuses `assets/huhumn/textures/entity/npc_backpack.png` and the existing eight subdued deterministic tints. No new texture dependency, NBT, entity data, packets, protocol changes or migration.
- Source commit `b4b641208819930f5b6d81aab9caf505f3a21223`; GitHub Actions run #402 `51973084572` success; artifact `17922435331`, JAR 253,271 bytes, SHA-256 `e26b721ab912cc5a73668268986fb9e5430b7ee7f00b4dd905e2228ab5fc1b26`.
- Still manually test both styles on classic and slim arms, front/back/side angles, diagonal strap alignment, clipping with hoodies/jackets and sprint/knockdown animation in a graphical client.

### 0.36.0 — deterministic civilian backpacks

- `NpcAppearance` appends one additional draw to its separate wardrobe stream only after the existing headwear roll. About 9% of civilian identities receive `bodyAccessoryVariant == 1`; police are excluded at render time. Do not move this roll earlier, or legacy residents' headwear/outfit appearance changes.
- `NpcBackpackLayer` is registered through `HuhumnClientEvents.NPC_BACKPACK_LAYER` and attached to `HumanNpcRenderer`. It copies the current player-model body transform and explicitly resets all six optional parts before enabling the bag, pocket, straps and side pockets. Keep this reset guard in `tools/validate_career.py`.
- Texture: `assets/huhumn/textures/entity/npc_backpack.png`, custom 64×64 atlas, tint palette chosen deterministically from the appearance seed. CI PNG validation and career regression both pass.
- Source commit `e756b7fb1cc2c53a1fa3b8a456e79b57236cd114`; GitHub Actions run #399 `51965771261` success; artifact `17919062551`, JAR 252,834 bytes, SHA-256 `ebecf53c9c0a6952310c408dae1e1bf1f9db658efa2ba4d8ef604ba9be642347`.
- No network protocol, NBT, save migration or required dependency changes. Still manually check backpacks on Alex/Steve arms, front/back/side angles, shoulder strap alignment, clipping during sprint/knockdown and all eight tint variants in a graphical client.

### 0.35.1 — headwear visibility hotfix

- `ModelPart.visible` по умолчанию true. Перед выбором аксессуара обязательно скрыть все 18 optional частей шляп/полей/помпона/наушников и включить только нужные части конкретной внешности. Иначе на одном NPC одновременно рендерятся несколько видов головных уборов.
- `tools/validate_career.py` должен проверять существование полного списка `HEADWEAR_PARTS` и что reset loop расположен до включения `baseball_bill`. После правок запускать весь workflow.
- Не менялись appearance seed, chance roll, skin UV или NBT. Нужно вручную осмотреть хотя бы каждого типа шапки на Alex/Steve и при разных поворотах головы.

### 0.35.0 — all-side NPC wardrobe and rare separate headwear

- Все 56 outfits используют корректные UV участки 64×64: спина/бока торса, обе внешние рукава, обе внешние штанины, кисти и обувь покрыты отдельными пиксельными деталями и тенями. Не допускать возврата к front-only раскраске или заполнению не тех областей UV.
- Лица: оттенки глаз, нос/щёки, веснушки и seed-based beard/stubble. Боковые стороны головы должны оставаться skin-tone, а 3D пряди брать волосы, не текстуру лица.
- Шляпы — независимое редкое решение: исходные 1–13 сохранены; добавлены 14–23 и отдельная полицейская фуражка 24. Все optional 3D части сначала скрываются; каждый новый аксессуар требует ручной проверки со всех сторон. Козырьки/поля/помпоны/клапаны/кокарда имеют собственную геометрию.
- Сигарета: 20 тиков рука у лица с UseAnim.DRINK, 20 тиков без жевательной анимации с движущимся вперёд источником дыма; расходуется ровно одна. Не возвращать UseAnim.EAT.
- Проверки: RU/EN localisation, PNG CRC/zlib, wardrobe/career regression, Gradle Java 17 и dedicated Forge server smoke-test. Всё ещё требуется ручная проверка client render, 3D fit, Alex/Steve arms, seating и реального TaCZ.

### 0.34.0 — исправления после первого клиентского теста

- Добавлены две отдельные творческие вкладки: Huhumn (иконка городской кепки, весь контент мода) и Cigarettes. Кепка — отдельный носимый предмет с кожаной броневой UV-текстурой и рецептом.
- Восстановлены валидные PNG для тактических брюк и боевых ботинок; CI теперь проверяет подписи, CRC чанков, IEND и распаковку IDAT у каждого PNG.
- Палитры волос/одежды жителей приглушены и приближены к повседневной городской одежде; добавлена лёгкая светотень лица. Существующий NpcHairLayer теперь зарегистрирован в клиентских событиях и подключён к игрокоподобному рендереру.
- Сигарета отображается как небольшой 3D-прямоугольник; старая 80-тиковая анимация UseAnim.EAT и серверный дым сохраняются.
- Пустой стаканчик кофе стал размещаемым 3D-блоком с открытым ободком и тёмным дном; размер стопки сохранён 16, выпадение и рецепт добавлены, переработка в урне сохраняется.
- Скамейка стала местом для сидения через временную невидимую passenger entity. Соседние скамейки с одинаковым направлением соединяются моделями краёв/середины.
- Исправлено пересечение верхней кромки урны. Реакция жителей на выстрелы TaCZ стала быстрее и сильнее, увеличены радиус слышимости и продолжительность бегства. TaCZ остаётся необязательной зависимостью.
- Сетевой протокол не менялся (5); миграция старых миров не требуется.
- Не проверено вручную: клиентская графика, реальные посадка/соединение скамеек и поведение в multiplayer. CI не заменяет игровой тест.

### Уже реализовано

- В 0.32.0 почтовый ящик стал интерактивным: игрок с пустой рукой получает одну бесплатную городскую газету за игровой день. День получения хранится в NBT игрока; если инвентарь заполнен, награда не сгорает. CI проверяет лимит, безопасную выдачу и локализации.
- В 0.31.0 добавлены 48 вариантов повседневной одежды и четыре дополнительных аксессуара в 64×64 внешнем слое скина. Появились шесть городских блоков: скамейка, урна, фонарь, табличка остановки, дорожный конус и почтовый ящик. Урна принимает бумагу и пустые стаканчики, награждая максимум пятью кредитами за игровой день; фонарь даёт свет 14, табличка показывает расписание маршрута. В 0.31.0 CI run #373 завершился успешно: Gradle build, dedicated-server smoke-test и загрузка JAR (artifact ID 17898098209).
- В 0.27.0 добавлены расписанные маршруты persistent civilians к ближайшим vanilla POI: кровать HOME, рабочий блок ACQUIRABLE_JOB_SITE или колокол MEETING. Радиус 48 блоков, cooldown повторного посещения, ограниченные retries, без force-load chunk и без POI ticket reservation; временные прохожие и полиция исключены.
- В 0.29.0 около 14% гражданских получили редкую привычку курить: NPC останавливается, держит сигарету, выпускает частицы дыма и возвращает прежний предмет в руке после завершения. Курение временное и не сохраняется как экипировка NPC.
- В 0.29.1 дым от сигареты игрока отправляется единым серверным источником, без второго локального дубля. Курение NPC имеет приоритет выше случайной прогулки; strolling-goal явно прекращает движение, пока NPC курит.
- Игрок может купить восемь сигарет за 22 карьерных кредита в разделе «Расходники» арсенала. Использование длится 80 тиков, создаёт дым и расходует одну сигарету; никаких боевых бонусов нет.
- В 0.30.0 гардероб гражданских расширен до 48 детерминированных стилей. Новые фасоны включают джинсовые и бомбер-куртки, фланель/клетку, varsity, дождевик, пуховик, рабочий комбинезон, светоотражающий жилет, свитшот, водолазку, тренч, ветровку, rugby и форму курьера. Дополнительно генерируются кепки, шапки-бини, bucket hats, наушники, повязки и flat caps. Рисование идёт в штатной 64×64 UV-развёртке игрока.
- Магазин расходников продаёт кофе за 12 кредитов и газету за 5. Кофе даёт Speed I на 25 секунд и оставляет стаканчик; газета выводит один из восьми локализованных городских выпусков в зависимости от игрового дня. У предметов собственные 32×32 пиксельные иконки и generated item-модели.
- Успешное ограбление даёт случайную серверную добычу: 40% — 6–18 карьерных кредитов, 25% — 1–3 изумруда, 30% — обычный предмет (в том числе сигареты), 5% — золотой слиток. Cooldown, последствия для отношений, свидетели и полиция сохранены.

- Постоянные NPC-люди с игрокоподобной моделью Steve/Alex и процедурными 64×64 скинами.
- Индивидуальные имена, пол, пропорции тела, одежда, лицо и шесть характеров.
- Шесть детерминированных дневных распорядков, одинаково вычисляемых сервером и клиентом из уже существующих признаков внешности/характера. Они меняют временные окна прогулок и социальных подходов; старые NBT-сохранения не мигрируются.
- В 0.26.0 досье цели получает компактный двухколоночный режим с прокруткой для низкого разрешения; большие экраны сохраняют прежнюю раскладку.
- В 0.26.0 завершение активного контракта отслеживает UUID цели во всех измерениях. Старое поле `ActiveDimension` больше не создаётся и безопасно очищается из сохранённых данных.
- Досье цели раскрывает её распорядок и часы активности. Контракт, завершённый в обычное окно активности цели, получает серверную премию +40 кредитов.
- Разговоры, знакомство между NPC, отношения, небольшие компании и совместные прогулки.
- Память NPC об игроке, свидетелях преступлений и слухах; слух об убийстве может передаваться максимум трём знакомым, не раскрывает личность убийцы автоматически и не распространяется дальше.
- В версии 0.25.4 исправлены восстановление скорости полиции после NBT, двойная обработка смертельного удара, конфликт паники с нокдауном, ограничения runtime-кэшей и серверный антиспам действий/контрактов.
- Контрактная доска сохраняет последний подтверждённый снимок во время cooldown, очищает его при отключении клиента и правильно восстанавливает кнопку отмены активного контракта.
- Драки и ограниченные ответные атаки NPC, бегство, падения и временная хромота после несмертельных попаданий.
- Реакция на успешные выстрелы TaCZ через необязательную совместимость.
- Полиция: вызов, преследование и добровольная сдача.
- Необязательный городской спавн прохожих, выключенный по умолчанию.
- Ключевые команды и сетевой обмен для существующих взаимодействий.

Подробный текущий перечень и совместимость находятся в `README.md`. История версий — в `CHANGELOG.md`.

## Главная идея следующего крупного этапа

Huhumn должен стать **живым городским sandbox с отдельной карьерой наёмного исполнителя в духе Hitman**. Контракты — это дополнительный игровой режим, а не замена обычной жизни NPC и свободной песочницы.

Выбранное направление — **гибрид**:
- вручную подготовленные сюжетные контракты с уникальными персонажами, локациями и условиями;
- процедурные повторяемые задания, чтобы карьеру можно было продолжать после сюжетных миссий;
- свободная песочница остаётся доступной и не заставляет игрока постоянно выполнять задания.

### Каким должен быть игровой цикл

1. Игрок открывает отдельное красивое меню карьеры/контрактного бюро.
2. Видит активный заказ, доску доступных контрактов, краткое досье цели, условия, награду и историю результатов.
3. Изучает цель: имя, внешность, одежду, привычки, расписание, характер, социальные связи и возможных свидетелей.
4. Выбирает игровой подход и снаряжение. Предусмотреть разные стили, включая скрытный подход и дальнюю дистанцию, но не навязывать единственный способ прохождения.
5. После завершения контракт оценивается по игровым событиям: заметили ли игрока, поднята ли тревога, обнаружили ли происшествие, запомнили ли свидетели личность игрока. Не выдавать «идеальную скрытность», если данные о ней фактически не собирались.
6. Результаты влияют на карьерный прогресс, доступность заказов, репутацию и последующие задания.

### Важные системы карьеры

- Профиль игрока: опыт, ранг, деньги/награды, завершённые и проваленные контракты, рекорды.
- Состояния контракта: доступен, принят, выполнен, провален; не более одного активного основного заказа на первом этапе.
- Досье цели: индивидуальные косметические признаки, имя, поведение, расписание и связи; цель должна быть настоящим NPC в мире, а не только записью в меню.
- Оценка прохождения: Ghost / Clean / Exposed или аналогичные ранги с чёткими условиями.
- Контрактное меню: читаемая тёмная панель в стилистике секретного бюро, вкладки «Контракты», «Активный заказ», «Досье», «Снаряжение», «Гардероб», «Карьера» и «Статистика». Не перегружать экран.
- Процедурные цели должны иметь разнообразную внешность, характеры и распорядок, но не повторяться визуально как клоны.
- В будущем: собственное убежище, витрина наград, коллекция костюмов, сюжетные цепочки и пользовательские контракты.

## Поведение NPC и городская симуляция

NPC должны ощущаться разными людьми, а не одинаковыми манекенами:
- индивидуальные характеры и темпераменты, узнаваемые реакции на угрозы и подозрительные события;
- разговоры и группы, знакомство, дружба, конфликты, свидетели, память и пересказы;
- повседневные занятия и расписания, маршруты, места интереса, встречи и причины находиться в конкретном месте;
- реакции на необычные звуки и выстрелы, укрытие/отступление, поиск помощи, вызов полиции и дальнейшее поведение после происшествия;
- личность игрока распознаётся только при наличии игровых оснований: видимость, свидетельство, запомненный внешний вид/личность и т. п.

## Внешний вид и ресурсы

- Модель NPC сохраняет ванильные пропорции Minecraft и узнаваемую модель игрока.
- Индивидуальная косметика должна быть разнообразной и аккуратной: кроссовки, кепки, шапки, причёски, очки, куртки, худи, жилеты, сумки и другие уместные детали.
- Скины — оригинальные, в едином стиле, с корректной 64×64 UV-развёрткой и внешним слоем. Не копировать чужие скины.
- Перед созданием текстур/моделей изучать качественные визуальные референсы в интернете; использовать их как ориентир, а не как материал для копирования. Проверять лицензии любых сторонних ресурсов.
- Избегать случайных чёрно-фиолетовых/плоских заглушек, неверных UV, предметов, висящих в руке, и косметики, которая ломает силуэт.

## Границы ответственности модов

- **Huhumn:** NPC, характеры, распорядок, социальная жизнь, свидетельства, память, подозрения, полиция, контракты и игровая карьера.
- **TaCZ:** оружие, стрельба, боеприпасы, снаряды и баллистика. Интеграция TaCZ необязательная; Huhumn обязан загружаться и работать без него.
- **Visceral: Ragdoll & Gore:** физика тел, ragdoll, кровь и расчленение. Не дублировать и не ломать его обработку смерти. Huhumn должен обогащать реакции NPC до/во время/после происшествия и не перехватывать жизненный цикл смерти без необходимости.

## Технические требования

- Не ломать существующие сохранения миров и NBT. Новые поля должны иметь безопасные значения по умолчанию.
- Сетевые пакеты валидировать на сервере: проверять игрока, дистанцию, измерение, состояние цели, частоту запросов и права.
- Данные карьеры хранить серверно и сохранять между перезапусками/смертями игрока. Не доверять клиенту начисление наград или подтверждение выполнения.
- Ограничивать количество NPC-сканирований, обработчиков событий, записей памяти и обновлений GUI. Не создавать постоянный спам чата/пакетов.
- Поддерживать обе локализации: `ru_ru.json` и `en_us.json`; запускать `tools/validate_localization.py`.
- Сначала изучать существующие классы и расширять их, а не плодить дублирующие системы.
- Любые новые интеграции делать reflection/optional-safe, если мод не является обязательной зависимостью.
- Цель каждого обновления — законченная игровая функция, а не десятки сырых механик.

## Ближайшая последовательность разработки

### 0.20.0 — реализованная первая версия карьеры
- Клавиша **P** открывает отдельную доску контрактов; клиент запрашивает данные у сервера, сервер возвращает до четырёх ближайших доступных гражданских NPC.
- В карточке доступны имя цели, характер, расстояние и базовая награда. Внизу видны XP, кредиты, завершённые контракты и статистика оценок.
- На сервере разрешён только один активный контракт. Сервер самостоятельно проверяет UUID, доступность, живое состояние, роль NPC и дистанцию при принятии.
- Игровой профиль и активная цель сохраняются в persistent player data; награды не могут быть начислены клиентским пакетом.
- Смерть цели проверяется в обычном `LivingDeathEvent`, не отменяя и не заменяя жизненный цикл смерти, необходимый Visceral.
- Первая оценка: Ghost — рядом не было свидетелей; Clean — свидетели видели происшествие, но не распознали игрока; Exposed — хотя бы один свидетель имел прямую видимость игрока.
- Это рабочий фундамент, но ещё не полная стелс-система: пока нет обнаружения выстрелов как условия контракта, поиска тела, полноценной шкалы подозрения, расписаний целей, маскировок, сюжетной цепочки и планирования снаряжения.

### 0.21.0 — реализованные досье и полировка контрактов
- Доска и досье показывают пол, телосложение, причёску и одежду из сохранённого seed внешности NPC; эти характеристики совпадают с реально отрисованным скином.
- В контрактной доске отдельные действия для просмотра досье и принятия заказа; компактная раскладка под стандартный GUI-scale.
- Контракт можно отменить; отмена записывается отдельно от провала.
- Временные прохожие исключены из целей; сервер принимает только цель из текущей доски.
- Контракт засчитывается, даже если заказчик находится в другом измерении в момент смерти цели.
- Для следующего шага ещё нужны настоящая система подозрения/опознания, наблюдение за расписанием NPC, обнаружение скрытого игрока, реакции на найденное происшествие и более глубокая оценка стелса.

### 0.22.0 — реализованная память подозрения и проверка запуска
- У каждого NPC есть отдельная память подозрения и опознания для каждого из ограниченного набора запомненных игроков.
- Пять состояний: unaware, watchful, suspicious, alarmed, identified. Очки подозрения затухают со временем; прямое наблюдение за преступлением фиксирует личность.
- Слухи и выстрелы через стены повышают подозрение, но не раскрывают личность автоматически. Видимый стрелок TaCZ распознаётся; реакция на выстрелы остаётся необязательной интеграцией.
- Высокое подозрение заставляет NPC осторожничать/избегать игрока; добавлены отдельные реплики по уровням подозрения.
- Оценка заказа использует сохранённую память свидетелей за время текущего контракта; для распознавания/тревоги ищутся живые гражданские свидетели в радиусе 64 блоков, а Clean требует близкого свидетеля с видимостью места происшествия.
- Добавлен rate limit запросов доски контрактов и статический регрессионный валидатор.
- GitHub Actions запускает dedicated Forge server для smoke-теста до публикации JAR; последняя версия прошла этот тест в run #323, сервер достиг состояния готовности. Клиентский графический запуск и ручные игровые сценарии ещё не проверены.

### Следующая проверка: ручная проверка клиента 0.30.0 и реальные городские занятия
- Сначала запустить графический клиент Minecraft 1.20.1 / Forge 47.3.10+ и проверить контрактную доску, досье, арсенал и Supplies screen на обычном и малом GUI scale. Для досье отдельно проверить прокрутку и clipping.
- Заспавнить 20–30 NPC с разными seed, сравнить одежду, головные аксессуары, рукава/плащи/штаны с досье. Проверить все 32 фасона и обе модели рук Alex/Steve, отсутствие розовых/чёрных текстур и стабильность скинов после сохранения и перезагрузки мира.
- Проверить магазин: кофе за 12 кредитов, газета за 5. Выпить кофе — анимация около 1,6 секунды, Speed I на 25 секунд, расход одной бутылочки/стаканчика и корректный overflow при полном инвентаре. Прочитать газету в разные Minecraft-дни, проверить все восемь локализованных выпусков и cooldown.
- Проверить курящих NPC в городе: долю около 14%, видимую сигарету в руке, позу, дым, отсутствие курения у полиции и прерывание привычки при уроне, панике, преследовании, follow и combat.
- Сохранить мир во время курения NPC, перезагрузить его и убедиться, что исходный предмет в руке не заменился сигаретой; проверить также, что NPC не остаётся в позе курения.
- Купить пачку из 8 сигарет за 22 кредита, попробовать правый клик с первой и последней сигаретой, проверить 80 тиков анимации, дым, расход ровно одной сигареты, creative и отказ при нехватке баланса.
- Проверить ограбления: успешный/неуспешный исход, 30-секундный cooldown, денежную добычу в карьерный баланс, изумруды/обычные предметы/сигареты/редкий золотой слиток и выпадение предмета при полном инвентаре. Убедиться, что свидетели и полиция реагируют как раньше и повторный запрос не даёт второй награды.
- Вручную пройти контракты: принять, выполнить в активное/неактивное окно цели, проверить Ghost/Clean/Exposed, timing bonus, cancel, смерть игрока и reload мира; проверить, что старые сохранения открываются без миграций/потери данных.
- Проверить AI-сценарии: knockdown во время panic, monster avoidance, armed-player avoidance, follow, gunfire flee, retaliation и death witness; убедиться, что одновременно активен только один конфликтующий movement goal.
- Проверить multiplayer: два игрока, покупки/ограбления у разных NPC, повторные/быстрые пакеты, disconnect/reconnect, смена измерения и dedicated server без клиентских классов.
- Проверить POI-маршруты в настоящей деревне: NPC у кроватей, рабочих блоков и колоколов; пройти все шесть распорядков, включая переход через полночь. Проверить отсутствие force-load чанков/POI tickets, циклов маршрута и конфликтов с combat/follow/panic.
- Сохранить свободную песочницу, серверную валидацию и необязательные зависимости TaCZ/Visceral. Не дублировать ragdoll/gore.
- После клиентской проверки продолжать городскую инфраструктуру в ванильном стиле: лавки/скамейки, фонари, урны, остановочные таблички, дорожные конусы/барьеры и вывески. Каждый объект должен иметь корректную модель/текстуру, понятное назначение или интерактивную функцию; не добавлять десятки бесполезных декораций.
Это приоритетный порядок, не запрет на исправление найденных ошибок. Критические баги, краши, потерю данных и проблемы совместимости исправляй раньше новых функций.


## Критерии готовности каждого обновления

- Проект компилируется Java 17 под Minecraft 1.20.1 / Forge 47.3.10–47.x.
- Workflow проверяет локализации, компилирует, упаковывает и загружает JAR.
- Нет новых обязательных зависимостей без согласования.
- Сохранены обратная совместимость мира и существующие механики.
- В `README.md` и `CHANGELOG.md` отражены реальные изменения.
- Отдельно записано, что проверено автоматически и что ещё нужно проверить в игре.

---

**Для нового чата:** «Продолжай Huhumn по `AI_CONTINUATION.md`. Сначала проверь актуальный `main` и состояние сборки, затем реализуй следующий законченный этап. Работай только в `main`, продолжай нумерацию версий и приложи JAR из успешного GitHub Actions.»
