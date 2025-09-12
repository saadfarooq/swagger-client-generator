#!/bin/bash

# Swagger Client Generator - Convenience Script
# Usage: ./generate.sh [yaml-file] [output-dir] [kotlin-package]

set -e

YAML_FILE=${1:-"example-api.yaml"}
OUTPUT_DIR=${2:-"output"}
KOTLIN_PACKAGE=${3:-"com.life360.api"}

echo "🚀 Swagger Client Generator"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📄 Input YAML: $YAML_FILE"
echo "📁 Output Dir:  $OUTPUT_DIR"
echo "📦 Package:     $KOTLIN_PACKAGE"
echo ""

# Check if YAML file exists
if [ ! -f "$YAML_FILE" ]; then
    echo "❌ Error: YAML file '$YAML_FILE' not found!"
    echo ""
    echo "Available example files:"
    find . -name "*.yaml" -o -name "*.yml" | head -5
    exit 1
fi

# Clean previous output
if [ -d "$OUTPUT_DIR" ]; then
    echo "🧹 Cleaning previous output..."
    rm -rf "$OUTPUT_DIR"
fi

# Build and run generator
echo "🔨 Building generator..."
./gradlew :generator:build -q

echo "⚡ Generating clients..."
./gradlew :generator:run --args="$YAML_FILE --output $OUTPUT_DIR --kotlin-package $KOTLIN_PACKAGE" -q

echo ""
echo "✅ Generation complete!"
echo ""

# Show generated structure
if command -v tree >/dev/null 2>&1; then
    echo "📁 Generated structure:"
    tree "$OUTPUT_DIR" -I "__pycache__|*.pyc|.DS_Store"
else
    echo "📁 Generated files:"
    find "$OUTPUT_DIR" -type f | sort
fi

echo ""
echo "🔍 Preview generated files:"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# Show first few lines of generated Kotlin API
KOTLIN_API=$(find "$OUTPUT_DIR" -name "*Api.kt" | head -1)
if [ -f "$KOTLIN_API" ]; then
    echo "📄 Kotlin API Preview ($KOTLIN_API):"
    head -20 "$KOTLIN_API" | sed 's/^/   /'
    echo ""
fi

# Show first few lines of generated Swift API
SWIFT_API=$(find "$OUTPUT_DIR" -name "*.swift" | head -1)
if [ -f "$SWIFT_API" ]; then
    echo "📄 Swift API Preview ($SWIFT_API):"
    head -20 "$SWIFT_API" | sed 's/^/   /'
    echo ""
fi

echo "🎉 Ready to integrate generated clients into your project!"