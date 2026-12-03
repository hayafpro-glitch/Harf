# Hayaf v48 — "حَ" key removed, Arabic dot key opens the marks + punctuation grid

- Version: `versionCode 61` / `versionName Hayaf.v48`.
- The "حَ" key (the Arabic shift key, left end of the third letter row) is removed from the Arabic letters page, also from custom layouts. On the harakat page (opened from the toolbar tool "تشكيل") the same slot stays as an exit key labelled "أبج", so there is still a way back.
- Long-press on the "." key (Arabic layout) opens a 4×8 grid popup (`AR_DOT`): row 1 fatha kasra damma sukun shadda and the three tanween; row 2 dagger alef, maddah, hamza above/below, subscript alef, inverted damma, noon ghunna mark, tatweel; row 3 ؟ ! ، ؛ : - " …; row 4 / * @ _ ( ) « ». Hold, slide in any direction, release to type; releasing outside a cell types nothing. The old seven punctuation variants are all still in the grid, except none were dropped.
- `openPopup` / `selectPop` / `closePopup` gained optional grid mode (`sp.grid` columns, 2D nearest-cell selection, nothing pre-selected). Normal one-row popups are unchanged. English "." popup unchanged.
- Not built or device-tested.
