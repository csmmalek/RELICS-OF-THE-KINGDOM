---
name: relics-mobile-optimization
description: Use when a change may affect frame rate, memory, battery or APK size.
---

# relics-mobile-optimization

- Decode large bitmaps with `RGB_565` or sampled size; recycle after prefetch.
- Prefer `graphicsLayer` over recomposition; hoist `remember`; avoid allocations in `draw`.
- Lists: `LazyColumn` with stable `key`.
- Particle/glow counts gated by `GraphicsQuality`; infinite animations off under `reduceMotion`.
- Keep APK small: move big images to cloud; use JPEG/WebP quality 82-86 for photos.
- Verify: CI APK size, compose compiler reports when available.
