# MultiSearch

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green?style=flat-square)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1.247%2B-blue?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

Search the recipe book and the creative inventory from **any language**.

Minecraft's item search only matches names in your current game language. MultiSearch
indexes item and block names from **every language you configure**, so you can look
things up in another language without ever switching your game's language setting.

> **Client-side only** — no server-side install needed, works on any server.

## Features

- Search recipe book and creative inventory using item and block names from any configured language
- Full tooltip text stays searchable, just like vanilla
- Stays true to vanilla search logic, so matching and ordering are unchanged
- Covers modded content — names are indexed from the game *and* every installed mod
- Your current game language is always indexed automatically
- Configure extra languages in-game via the NeoForge config screen — search results
  update live when you save
- Memory-friendly: bulky UI/system translation categories are skipped as they normally don't go in item tooltips (configurable)
- No server-side install needed — works on any server

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.247+

## Usage

1. Install MultiSearch into your `mods` folder like any other mod.
2. Open the mod's config screen (Mods → MultiSearch → Config) and add the languages
   you want to search in, e.g. `zh_cn`.
3. Save — the search index rebuilds immediately.
4. Open the creative inventory or recipe book and search in any configured language.

## Configuration

The `langs` option lists the language codes to index. It defaults to `["en_us"]`.

```toml
langs = ["en_us", "zh_cn"]
```

Every entry you put in the game config menu must match an existing `lang/<code>.json`
file, so `zh_cn` works but a made-up code like `zz_zz` will be rejected. The currently
selected game language is always included, even if it isn't in the list.

## Building from source

```sh
./gradlew clean build
```

The built jar lands in `build/libs/`.

## License

[MIT](LICENSE) © Harnocca
