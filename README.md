# monotheme

A Keycloak theme you can brand without rebuilding it. Covers login, account console, admin console, emails and the welcome page. Keycloak 26.4+.

## Install

```bash
mvn package
```

Copy `target/monotheme.jar` to `/opt/keycloak/providers/`, run `kc.sh build`, then pick `monotheme` in Realm settings > Themes. The welcome page is a server option: `--spi-theme--welcome-theme=monotheme`.

## Branding

Set realm attributes, or environment variables for the whole server. The realm wins. Realm changes show on the next page load, environment variables need a restart.

| Realm attribute | Environment variable | Value |
|---|---|---|
| `monotheme.primaryColor` | `MONOTHEME_PRIMARY_COLOR` | `#rrggbb` |
| `monotheme.accentColor` | `MONOTHEME_ACCENT_COLOR` | `#rrggbb` |
| `monotheme.backgroundColor` | `MONOTHEME_BACKGROUND_COLOR` | `#rrggbb`, card layout |
| `monotheme.layout` | `MONOTHEME_LAYOUT` | `split`, `card`, `minimal` |
| `monotheme.gradient` | `MONOTHEME_GRADIENT` | `on`, `off` |
| `monotheme.radius` | `MONOTHEME_RADIUS` | 0 to 24 |
| `monotheme.tagline` | `MONOTHEME_TAGLINE` | up to 120 characters |
| `monotheme.logoUrl` | `MONOTHEME_LOGO_URL` | https URL |
| `monotheme.logoHeight` | `MONOTHEME_LOGO_HEIGHT` | 16 to 120 |
| `monotheme.logoSvg` | | SVG source, up to 50 KB |
| `monotheme.logoImage` | | PNG or JPEG as base64, up to 100 KB and 1024 px |

Invalid values are ignored and logged once. Button text and link colours are adjusted to stay readable. Uploaded SVGs are stripped of scripts and external references, images are re-encoded.

[examples](examples) has a realm file, Helm values and a `kcadm.sh` script.

## Footer links

Add `monoImprintUrl`, `monoPrivacyUrl` or `monoHelpUrl` (https) in Realm settings > Localization, per language if needed.

## Limits

Emails and the welcome page have no realm branding: emails use `MONOTHEME_PRIMARY_COLOR` and `MONOTHEME_LOGO_URL`, the welcome page keeps the default look.

## License

Apache License 2.0
