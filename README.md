# DieuAnhATC

A **Paper / Folia 1.21** Anti-Cheat plugin written in **Java 21**, powered by **PacketEvents 2.7.0** and shaded **SQLite JDBC**.

## Features

- **5 Check Categories (`107` unique concrete check classes across `34` check types)**:
  - **Combat**: AimAssist (A–D), AutoClicker (A–F), AutoCrystal (A–B), AutoTotem (A–E), Criticals (A–C), KillAura (A–H), Reach (A–E), Velocity (B–C)
  - **Movement**: ElytraFly, Fly (A–F), Glide, HighJump, Jesus, LongJump, NoFall, NoSlow, Speed (A–F), Spider, Step, Timer, Velocity
  - **Packet**: BadPackets (A–Z), Blink, Disabler, PacketFly, PingSpoof
  - **Player**: AutoArmor, AutoEat, AutoFish, Eagle, InventoryMove
  - **World**: FastBreak, FastPlace, Nuker, Scaffold (A–H)
- **False-Positive Mitigation**: Grace ticks for teleport (`20`), respawn (`40`), and world change (`60`), plus ping & TPS compensation (`tps-threshold: 18.0`).
- **Risk Scoring & Flood Protection**: `RiskAnalyzer` category/aim risk scoring and `JoinFloodGuard`.
- **Async Storage & Alerts**: Evidence collection persisted asynchronously in SQLite, with configurable VL thresholds for ActionBar, staff chat, console (with Case ID), and Discord webhook embeds.
- **Internal Events API**: `CheckFailEvent`, `PlayerPunishEvent`, `ViolationManager`, `PunishmentManager`, and `Buffer`.
- **Folia-Safe**: Declared `folia-supported: true`.

## Commands & Permissions

| Command | Aliases | Permission | Default |
| --- | --- | --- | --- |
| `/atc <subcommand>` | `/dac`, `/dieuanhatc` | `atc.admin` | `op` |

Additional permissions: `atc.alerts` (`op`), `atc.debug` (`op`), `atc.reload` (`op`), `atc.bypass` (`false`).

## Configuration

Set your own Discord webhook URL inside `src/main/resources/discord.yml` (or generated `plugins/DieuAnhATC/discord.yml`) before enabling Discord alerts.

## Requirements & Build

- **Java 21**
- **Maven**
- **PacketEvents** installed on the server at runtime

```bash
mvn clean package
```

Drop the shaded JAR from `target/` into your Paper/Folia `plugins/` folder.

## License

Released under the [MIT License](LICENSE).
