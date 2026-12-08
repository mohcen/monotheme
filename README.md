# monotheme

A Keycloak login theme you can brand without rebuilding it (Keycloak 26+).

Work in progress.

## Build

```bash
mvn package
```

Copy `target/monotheme.jar` to `/opt/keycloak/providers/`, run `kc.sh build`, then pick `monotheme` as the login theme of your realm.

## License

Apache License 2.0
