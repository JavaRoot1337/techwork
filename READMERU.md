# TechWork

Плагин режима технических работ для Paper и Folia (`1.21` - `26.4`, Java 21+).

## Возможности

- Включение и выключение техработ с киком игроков и боссбаром для админов.
- Отсчет до запуска (`/tw time`) и планирование по времени (`/tw set`) с пре-боссбаром за 60 секунд.
- Кастомный MOTD сервера во время техработ.
- Вайтлист по UUID, никам и правам.
- Поддержка цветов `&` и `&#RRGGBB` / `&RRGGBB`.
- Полная совместимость с Folia (`GlobalRegionScheduler`, `EntityScheduler`, `AsyncScheduler`).

## Команды

Алиасы: `/tw`, `/techwork`, `/twmaint`

| Команда | Право | Описание |
| --- | --- | --- |
| `/tw help` | `techwork.command.help` | Список команд |
| `/tw on` / `off` | `techwork.command.toggle` | Включить или выключить режим |
| `/tw reload` | `techwork.command.reload` | Перезагрузить конфиги |
| `/tw time <сек>` | `techwork.command.time` | Запустить таймер до техработ |
| `/tw set <час> <мин>` | `techwork.command.set` | Запланировать на время суток |
| `/tw cancel` | `techwork.command.cancel` | Отменить запланированный запуск |
| `/tw info` | `techwork.command.info` | Оставшееся время до старта |

Права доступа:
- `techwork.bypass` - вход при техработах (если `allow-admins: true`) и показ админ-боссбара.
- `techwork.join` - вход при техработах (если `allow-join-perm: true`).

## Сборка

```bash
./gradlew clean build
```

Итоговый jar: `build/libs/techwork-2.0.jar`.

[English documentation](README.md)
