#!/usr/bin/env bash
set -euo pipefail

base=$1
realm=$base/realms/demo

for _ in $(seq 60); do
  curl -sf -o /dev/null "$realm" && break
  sleep 2
done

expect() {
  if ! grep -qF -- "$2" <<< "$1"; then
    echo "missing: $2"
    exit 1
  fi
}

refuse() {
  if grep -qF -- "$2" <<< "$1"; then
    echo "unexpected: $2"
    exit 1
  fi
}

css=$(curl -sf "$realm/monotheme/brand.css")
expect "$css" "--mono-primary: #0f766e;"
expect "$css" "--mono-card-shadow"
refuse "$css" "99px"
expect "$css" "--mono-layout: card"

app=$(curl -sf "$realm/monotheme/brand.css?client=shop")
expect "$app" "--mono-primary: #b45309;"
expect "$app" "--mono-layout: split"
expect "$app" "sticky"
expect "$(curl -sf "$realm/monotheme/brand.css?client=unknown")" "--mono-primary: #0f766e;"

logo=$(curl -sf "$realm/monotheme/logo")
expect "$logo" "<path"
refuse "$logo" "script"

expect "$(curl -sf "$realm/monotheme/icon")" ">D</text>"
expect "$(curl -sf "$realm/monotheme/icon?client=shop")" "#b45309"

login=$(curl -sf "$realm/protocol/openid-connect/auth?client_id=account-console&response_type=code&scope=openid&redirect_uri=$realm/account/&code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&code_challenge_method=S256")
expect "$login" "js/brand.js"
expect "$login" "https://example.org/imprint"
refuse "$login" "javascript:alert"

shop=$(curl -sf "$realm/protocol/openid-connect/auth?client_id=shop&response_type=code&scope=openid&redirect_uri=http://localhost/shop")
expect "$shop" "https://shop.example.org/help"

for page in realms/demo/account/ admin/demo/console/; do
  expect "$(curl -sf "$base/$page")" "css/console.css"
done

for asset in $(grep -oE '/resources/[^"]*monotheme/(css|js)/[^"]+' <<< "$login"); do
  curl -sf -o /dev/null "$base$asset"
done

fonts=$(grep -oE '/resources/[^"]*login/monotheme/' <<< "$login" | head -1)fonts
for font in inter-latin plus-jakarta-sans-latin space-grotesk-latin vazirmatn-arabic; do
  curl -sf -o /dev/null "$base$fonts/$font.woff2"
done

welcome=$(curl -sf "$base/" || true)
if grep -q "monotheme" <<< "$welcome"; then
  expect "$welcome" "realms/master/monotheme/brand.css"
fi

error=$(curl -s -H "Accept: text/html" "$base/nothing-here")
expect "$error" "login/monotheme/css/monotheme.css"

echo ok
