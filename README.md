# TechWork

Maintenance mode plugin for Paper and Folia (`1.21` - `26.4`, Java 21+).

## Features

- Toggle maintenance mode with automatic player kick and admin bossbar.
- Countdown timer (`/tw time`) and scheduled start (`/tw set`) with pre-maintenance bossbar.
- Custom MOTD during maintenance.
- UUID, nickname, and permission-based whitelist.
- Legacy `&` and `&#RRGGBB` / `&RRGGBB` hex colors.
- Full Folia thread safety (`GlobalRegionScheduler`, `EntityScheduler`, `AsyncScheduler`).

## Commands

Aliases: `/tw`, `/techwork`, `/twmaint`

| Command | Permission | Description |
| --- | --- | --- |
| `/tw help` | `techwork.command.help` | Show command list |
| `/tw on` / `off` | `techwork.command.toggle` | Toggle maintenance mode |
| `/tw reload` | `techwork.command.reload` | Reload config and messages |
| `/tw time <sec>` | `techwork.command.time` | Schedule maintenance after delay |
| `/tw set <hour> <min>` | `techwork.command.set` | Schedule maintenance at time of day |
| `/tw cancel` | `techwork.command.cancel` | Cancel scheduled maintenance |
| `/tw info` | `techwork.command.info` | Show remaining countdown time |

Bypass permissions:
- `techwork.bypass` - join during maintenance (if `allow-admins: true`) and view admin bossbar.
- `techwork.join` - join during maintenance (if `allow-join-perm: true`).

## Build

```bash
./gradlew clean build
```

Output jar: `build/libs/techwork-2.0.jar`.

[Русская документация](READMERU.md)
