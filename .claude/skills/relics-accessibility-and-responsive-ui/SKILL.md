---
name: relics-accessibility-and-responsive-ui
description: Use when making layouts adapt to phone sizes, RTL, font scale and reduced motion.
---

# relics-accessibility-and-responsive-ui

- Layout: `widthIn(max=...)`, weights, `BoxWithConstraints` to size boards; no fixed pixel widths.
- Text: sp units, `maxLines` + ellipsis for tight rows; test font scale 1.3.
- Contrast >= 4.5:1; never rely on color alone (add icon/text for locked/claimed).
- RTL: Arabic default; use `Arrangement.Start/End`, `AutoMirrored` icons.
- Motion: honor `settings.reduceMotion`; no flashing > 3 Hz.
- Touch: min 44x44 dp targets, 8 dp spacing; contentDescription on icon-only buttons.
