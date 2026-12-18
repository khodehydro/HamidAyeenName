# Traffic-sign image provenance

This directory and `res/drawable-nodpi/ir_*.webp` contain a **partial** set of 75 Iranian traffic-sign illustrations, obtained from the Iranian image directory in [panomatix/panomatix](https://github.com/panomatix/panomatix/tree/ef16b91c21fe9a5967ca19b1888ffc6fa25196e9/road_sign_images/ir_iran). Panomatix is a useful index, not the source of the per-image licenses or an official complete Iranian sign catalogue.

## Image licenses and conversions

- 74 SVG sign drawings are attributed on their respective Wikimedia Commons file pages to **มองโกเลีย๔๔** and marked **CC0 1.0**. The SVGs were rasterized, resized to fit within 128 × 128 px, and converted to WebP (quality 45, alpha quality 55). The file-level source links and license labels are in `manifest.json`.
- `ir_14562.webp` is derived from [14562-olpi.png](https://commons.wikimedia.org/wiki/File:14562-olpi.png), by **Alborzagros**, licensed **CC BY-SA 3.0**. It was resized to fit within 128 × 128 px and converted to WebP. This adapted image is distributed under CC BY-SA 3.0. Source: [original file](https://upload.wikimedia.org/wikipedia/commons/1/16/14562-olpi.png); [license](https://creativecommons.org/licenses/by-sa/3.0/).

The source image labels are recorded as `imageCode`; **they are not verified INSO 14815-1 identifiers**. The current set is not a complete inventory: several classes, including supplementary signs, have no illustrations here, and all artwork still needs an exact, code-by-code crosswalk against the standard. No official-standard completeness claim is made.

## Standards consulted

- INSO 14815-1 (2013), *Traffic control devices — Fixed vertical signs — Part 1: Signs*: [PDF](http://imentaraddod.com/wp-content/uploads/2017/06/استاندارد-ملی-علائم-14815-1.pdf)
- INSO 14815-2 (2013), *Part 2: Specifications and technical characteristics*: [PDF](https://shaghool.ir/Files/transport-14815-2.pdf)

The standard PDFs are references for future catalog reconciliation; the illustrations in this app are sourced from Wikimedia Commons, not extracted from the PDFs.
