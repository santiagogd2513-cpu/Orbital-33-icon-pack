#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
FILAMENT_VERSION=$(sed -n 's/^filamentVersion=//p' gradle.properties)
TOOLS_DIR=${FILAMENT_TOOLS_DIR:-"$PWD/.tools/filament"}
if [[ ! -x "$TOOLS_DIR/bin/matc" ]]; then
  mkdir -p .tools
  curl --fail --location --retry 3 "https://github.com/google/filament/releases/download/v${FILAMENT_VERSION}/filament-v${FILAMENT_VERSION}-linux.tgz" -o .tools/filament.tgz
  echo 'ce4ee046c9ed7254448bca2a08fd25afce5481ec48d8c457391d19bfddda3a1f  .tools/filament.tgz' | sha256sum --check
  tar -xzf .tools/filament.tgz -C .tools
fi
mkdir -p app/src/main/assets/materials app/src/main/assets/environment build/lighting
"$TOOLS_DIR/bin/matc" -p mobile -a all -o app/src/main/assets/materials/surface.filamat materials/surface.mat
python3 tools/make_environment.py
"$TOOLS_DIR/bin/cmgen" -q --format=ktx --size=256 --ibl-samples=128 --deploy=build/lighting build/lighting/andes.hdr
cp build/lighting/lighting_ibl.ktx app/src/main/assets/environment/andes_ibl.ktx
cp build/lighting/lighting_skybox.ktx app/src/main/assets/environment/andes_skybox.ktx
