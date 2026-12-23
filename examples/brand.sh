#!/usr/bin/env bash
set -euo pipefail

realm=$1
logo=$2

kcadm.sh update "realms/$realm" \
  -s 'attributes."monotheme.primaryColor"=#0f766e' \
  -s "attributes.\"monotheme.logoImage\"=$(base64 < "$logo" | tr -d '\n')"
