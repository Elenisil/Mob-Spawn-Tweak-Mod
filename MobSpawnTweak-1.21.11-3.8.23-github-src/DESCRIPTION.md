# Mob Spawn Tweak — Project Description (EN / 中文)

> 用途：CurseForge / Modrinth 项目页的 Summary 与 Description。
> 规则要求：英文必须排在其它语言之前（CF 的 English content 条款）。

## Summary

**EN:** Custom spherical no-spawn zones, with precise in-game UI control over mob spawning and mob griefing, plus mob-information tweaks.

**中文：** 自定义球形刷怪禁区、UI 精确控制生物生成和生物破坏，与生物信息相关功能。

> 游戏内的模组简介**跟随游戏语言**：只用 `modmenu.summaryTranslation.mob_spawn_tweak` 一个键（en_us / zh_cn 各一份），不再附带长介绍；未装 Mod Menu 时退回 `fabric.mod.json` 的英文 description。

## Description (English — put this first)

### Overview

Mob Spawn Tweak is a client-side Fabric mod that lets you carve out spherical "no natural spawning" zones in your world, and gives you fine-grained control over what mobs may spawn or grief.

It requires MaLiLib and only runs on the client.

### What it does

- **Spawn zones** — define any number of spheres (center + radius) that block natural mob spawning. Zones are stored per world save, each has its own on/off switch, and a master switch sits on top.
- **Per-mob spawn switches** — disable the natural spawning of individual mobs globally; the list is searchable by localized name or registry id.
- **Mob griefing switches** — turn off creeper terrain damage, enderman block pickup, villager harvesting, zombie door breaking, sheep eating grass and rabbit crop eating individually.
- **Tweaks page** — show the current/max health of nearby mobs above their heads, and copy the UUID of the mob you are aiming at (target selector format, usable as `@e[uuid=...]`).
- **Zone rendering** — optional translucent sphere rendering with adjustable color and opacity.

### Why you might want it

Keeping a base, farm or redstone build clear of hostile spawns without lighting everything up; keeping animals out of a build; or switching off one specific annoyance (such as creepers destroying terrain) without changing global game rules.

### Important information

- **MaLiLib is required**; the mod will not load without it.
- Spawn blocking and zone data are **singleplayer / integrated server only**. In multiplayer the zone logic has no effect.
- Zone data lives in `saves/<world>/mob_spawn_tweak_zones.json`; global settings in `config/mob_spawn_tweak.json`. Files from older versions are migrated automatically.
- Default hotkeys are unbound; the config screen can be opened from the "Open Config GUI" hotkey (default K + C).
- No data is collected, transmitted or uploaded — the mod performs no network access at all.
- Licensed under LGPL-3.0 (with the optional Mod Menu integration compiled against its MIT-licensed API).
- Built on MaLiLib (LGPL-3.0) by masa; MaLiLib is a runtime dependency and is not bundled or modified.

### Scope / limits

- Spawners, spawn eggs, breeding, raids and patrols are not blocked.
- World generation animal placement is skipped for chunks that overlap a zone.

### Requirements

- Minecraft 1.21.11 (Fabric)
- Fabric Loader 0.16.0+
- Java 21
- MaLiLib 0.27.19 – 0.27.x

## 项目介绍（中文 — 放在英文之后）

### 概述

Mob Spawn Tweak 是一个客户端 Fabric 模组：可以在存档里画出任意多个球形"禁止自然刷怪"区域，并细粒度地控制哪些生物能生成、哪些生物能搞破坏。

前置为 MaLiLib，仅客户端生效。

### 功能

- **刷怪禁区**：以中心点和半径定义球形区域，阻止自然刷怪。禁区按存档保存，每个区域有独立开关，另有一个总开关。
- **按生物生成开关**：可全局禁用指定生物的自然生成，列表支持中英文名称或注册 ID 搜索。
- **生物破坏开关**：可分别关闭苦力怕炸地形、末影人搬方块、村民收割、僵尸破门、羊吃草、兔子吃庄稼。
- **功能页**：在生物头顶显示"当前血量/血量上限"，以及把准星瞄准生物的 UUID 复制到剪贴板（目标选择器格式，可直接用于 `@e[uuid=...]`）。
- **禁区渲染**：可选的半透明球体渲染，颜色与不透明度可调。

### 适用场景

不想满地点火把就让基地/农场/红石区免于刷怪；把动物挡在建物之外；或者只想关掉某一个烦人的行为（比如苦力怕炸地形）而不改动全局游戏规则。

### 重要说明

- **必须安装 MaLiLib**，否则模组无法加载。
- 刷怪拦截与禁区数据**只在单人/内置服务器生效**，多人服务器上禁区逻辑无效。
- 禁区数据位于 `saves/<世界>/mob_spawn_tweak_zones.json`，全局设置位于 `config/mob_spawn_tweak.json`；旧版本文件会自动迁移。
- 快捷键默认均未绑定；配置界面可通过"打开配置界面"快捷键（默认 K + C）打开。
- 不收集、不上传任何数据，模组完全没有任何网络请求。
- 使用 LGPL-3.0 许可证（可选的 Mod Menu 集成仅编译期引用其 MIT 许可的 API）。
- 依赖 masa 的 MaLiLib（LGPL-3.0）；它是运行时前置，未打包、未修改。

### 边界

- 刷怪笼、刷怪蛋、繁殖、袭击与巡逻队不在拦截范围内。
- 与禁区相交的区块会跳过世界生成阶段的动物投放。

### 运行环境

- Minecraft 1.21.11（Fabric）
- Fabric Loader 0.16.0+
- Java 21
- MaLiLib 0.27.19 – 0.27.x
