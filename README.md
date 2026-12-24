# monotheme

A Keycloak theme you can brand without rebuilding it. Covers login, account console, admin console, emails and the welcome page. Keycloak 26.4+.

## Install

```bash
mvn package
```

Copy `target/monotheme.jar` to `/opt/keycloak/providers/`, run `kc.sh build`, then pick `monotheme` in Realm settings > Themes. Two pages belong to the server and not to a realm. Set these options for them:

| Page | Option |
|---|---|
| Welcome page | `KC_SPI_THEME__WELCOME_THEME=monotheme` |
| Errors outside a realm, such as "Page not found" | `KC_SPI_THEME__DEFAULT=monotheme` |

The second one also becomes the theme of every realm that has none selected.

## Presets

Pick one with `monotheme.preset` or `MONOTHEME_PRESET`. Every preset has a light and a dark version and works with every layout.

| Preset | Look | Layout | Font |
|---|---|---|---|
| `aurora` (default) | soft colour glow, rounded card | card | Plus Jakarta Sans |
| `horizon` | sunset panel, warm paper, pill buttons | split | Plus Jakarta Sans |
| `block` | thick borders, hard shadows, square corners | card | Space Grotesk |
| `graphite` | black and white on a thin grid | card | Inter |
| `meadow` | green, large organic shapes, very round | card | Plus Jakarta Sans |

The colours below recolour the preset, so two apps can share a brand colour and still look different, or the other way round. A realm colour also applies to apps that only set a preset.

For your own preset, make a theme with `parent=monotheme` and add `login/resources/css/presets/<name>.css`. Copy one of the existing files to start.

## Branding

Set client attributes for one app, realm attributes for a realm, or environment variables for the whole server. The app wins over the realm, the realm over the server. Client and realm changes show on the next page load, environment variables need a restart.

| Client or realm attribute | Environment variable | Value |
|---|---|---|
| `monotheme.preset` | `MONOTHEME_PRESET` | see above |
| `monotheme.primaryColor` | `MONOTHEME_PRIMARY_COLOR` | `#rrggbb` |
| `monotheme.accentColor` | `MONOTHEME_ACCENT_COLOR` | `#rrggbb` |
| `monotheme.backgroundColor` | `MONOTHEME_BACKGROUND_COLOR` | `#rrggbb`, light mode |
| `monotheme.layout` | `MONOTHEME_LAYOUT` | `split`, `card`, `minimal` |
| `monotheme.gradient` | `MONOTHEME_GRADIENT` | `on`, `off` |
| `monotheme.radius` | `MONOTHEME_RADIUS` | 0 to 24 |
| `monotheme.showName` | `MONOTHEME_SHOW_NAME` | `off` if the logo already has the name |
| `monotheme.tagline` | `MONOTHEME_TAGLINE` | up to 120 characters |
| `monotheme.logoUrl` | `MONOTHEME_LOGO_URL` | https URL |
| `monotheme.logoHeight` | `MONOTHEME_LOGO_HEIGHT` | 16 to 120 |
| `monotheme.logoSvg` | | SVG source, up to 50 KB |
| `monotheme.logoImage` | | PNG or JPEG as base64, up to 100 KB and 1024 px |
| `monotheme.iconUrl` | `MONOTHEME_ICON_URL` | https URL of the browser tab icon |
| `monotheme.iconSvg`, `monotheme.iconImage` | | same rules as the logo |

Without an icon, the tab shows the first letter of the realm name in the brand colour.

Invalid values are ignored and logged once. Button text and link colours are adjusted to stay readable. Uploaded SVGs are stripped of scripts and external references, images are re-encoded.

[examples](examples) has a realm file, Helm values and a `kcadm.sh` script.

## Fonts

The fonts are in the jar, nothing is loaded from outside. The browser only fetches the files a page needs.

| Script | Font |
|---|---|
| Latin, Vietnamese | the font of the preset |
| Cyrillic, Greek | Inter |
| Persian, Arabic, Urdu, Kurdish | Vazirmatn |
| Chinese, Japanese, Korean, Thai and others | the font of the device |

## Footer links

Set `monotheme.imprintUrl`, `monotheme.privacyUrl` or `monotheme.helpUrl` (https) on the client or realm. For links per language, use `monoImprintUrl`, `monoPrivacyUrl` and `monoHelpUrl` in Realm settings > Localization.

## Emails

Emails use the colour, corners and logo of the app the user is signing in to, otherwise those of the realm. Mail programs do not show SVG files reliably, so an uploaded SVG logo is left out. Use `monotheme.logoImage` for emails.

If you set `KC_SPI_EMAIL_TEMPLATE__PROVIDER`, use `monotheme` there, otherwise emails only get the `MONOTHEME_` colour and logo.

## Limits

The consoles use the realm branding. The welcome page and errors outside a realm use the branding of the `master` realm.

## Registration pages

The pages of [monogate](https://github.com/mohcen/monogate) and [monotify](https://github.com/mohcen/monotify) are styled too.

## License

Apache License 2.0. The fonts are under the SIL Open Font License, see the files next to them.
