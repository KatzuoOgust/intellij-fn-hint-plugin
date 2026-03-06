#!/bin/sh
# Build script for Untech F-Key Hint Plugin using Docker

set -e

echo "🚀 Building Untech F-Key Hint Plugin with Docker..."
echo ""

# Get the directory where this script is located
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
OUTPUT_DIR="$SCRIPT_DIR/build/distributions"

# Create output directory if it doesn't exist
mkdir -p "$OUTPUT_DIR"

# Remove old Docker image to avoid cache issues
echo "🧹 Removing old Docker image (if exists)..."
docker rmi intellij-fn-hint-plugin-builder 2>/dev/null || true

# Build the Docker image with no cache and DNS entries
echo "📦 Building Docker image (no cache)..."
docker build --no-cache \
  --network host \
  -t intellij-fn-hint-plugin-builder "$SCRIPT_DIR"

# Run the container and extract the built plugin
echo ""
echo "🔨 Extracting plugin from container..."
docker run --rm \
  --dns 8.8.8.8 \
  --dns 8.8.4.4 \
  --entrypoint sh \
  -v "$OUTPUT_DIR:/host-output" \
  intellij-fn-hint-plugin-builder -c "cp /output/*.zip /host-output/ && ls -lh /host-output/*.zip"

echo ""
echo "✅ Build complete!"
echo "📁 Plugin location: $OUTPUT_DIR/"
ls -lh "$OUTPUT_DIR"/*.zip 2>/dev/null || echo "⚠️  No ZIP file found"

echo ""
echo "📌 To install the plugin in Rider:"
echo "   1. Open Rider"
echo "   2. Go to Settings → Plugins → ⚙️ → Install Plugin from Disk"
echo "   3. Select: $OUTPUT_DIR/intellij-fn-hint-plugin-1.0.0.zip"
echo "   4. Restart Rider"

