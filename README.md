# monotheme

A Keycloak login theme you can brand without rebuilding it (Keycloak 26+).

Work in progress.

## Colours

Everything comes from CSS variables (`--mono-primary`, `--mono-accent`, `--mono-bg`, `--mono-radius`, ...). To try your own colours today, extend the theme and override them:

```css
:root {
  --mono-primary: #0f766e;
  --mono-accent: #f59e0b;
}
```

Setting them without a custom theme is coming next.

## Build

```bash
mvn package
```

Copy `target/monotheme.jar` to `/opt/keycloak/providers/`, run `kc.sh build`, then pick `monotheme` as the login theme of your realm.

## License

Apache License 2.0
