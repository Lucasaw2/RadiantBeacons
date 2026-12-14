#!/bin/sh
# Turns the frames filmed by `./gradlew runRecordShowcase` (runs/showcase/frames/<clip>/f0000.png ...) into GIFs in
# docs/gifs/. Needs ffmpeg. Run from the repository root. CurseForge refuses gallery images over 2 MB, so the GIF is
# made smaller until it fits.
set -e
mkdir -p docs/gifs
for dir in runs/showcase/frames/*/; do
    name=$(basename "$dir")
    out="docs/gifs/$name.gif"
    for width in 720 600 480 400; do
        ffmpeg -y -loglevel error -framerate 10 -i "$dir/f%04d.png" \
            -vf "scale=$width:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=128:stats_mode=diff[p];[b][p]paletteuse=dither=bayer:bayer_scale=4:diff_mode=rectangle" \
            -loop 0 "$out"
        size=$(wc -c < "$out")
        if [ "$size" -lt 1950000 ]; then
            break
        fi
    done
    echo "$out: ${width}px, $((size / 1024)) KB"
done
