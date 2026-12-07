#!/bin/sh
set -e
D="$HOME/.gradle/wrapper/dists/gradle-8.9-bin"
B="$D/gradle-8.9/bin/gradle"
[ -x "$B" ] || { mkdir -p "$D"
  curl -fsSL -o "$D/g.zip" https://services.gradle.org/distributions/gradle-8.9-bin.zip
  unzip -q "$D/g.zip" -d "$D"; rm "$D/g.zip"; }
exec "$B" "$@"
