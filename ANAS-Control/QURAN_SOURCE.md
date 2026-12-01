# Quran text source and integrity

The Quran reader bundles the Uthmani text from the Tanzil Project.

- Source: https://tanzil.net/download/
- Text edition: Tanzil Quran Text, Uthmani, Version 1.1
- Riwaya: Hafs
- License: Creative Commons Attribution 3.0
- License terms: https://tanzil.net/docs/Text_License
- Metadata: https://tanzil.net/res/text/metadata/quran-data.xml

The Tanzil text is copied verbatim. Do not edit, normalize, retype, remove diacritics, or otherwise alter the Quran text file. The app's search normalization is performed only in memory for matching; it never changes the stored source text.

Tanzil encodes the basmala at the beginning of the first-ayah line for surahs 2 through 114 except At-Tawbah, without adding a separate ayah line. At display time only, the app separates the first four basmala words onto their own line and displays the remainder as the first ayah. The bundled source file remains byte-for-byte unchanged. Surah 1 keeps its basmala as ayah 1, and Surah 9 has no opening basmala. See Tanzil's note on Bismillah: https://tanzil.net/docs/a_note_on_bismillah.

The Android build downloads the publisher file into app/src/main/assets/quran-uthmani.txt and checks its SHA-256, byte count, and verse-line count before compiling. The expected SHA-256 pinned from a mirror that reports a fresh match against the publisher download on 2026-10-08 is:

`ac0724796cbbda0f4801470fbbd11d0f3c5802067bae0493466d0128b0c667af`

Expected size: 1,334,737 bytes.
Expected ayah lines: 6,236.
Expected surahs: 114.

Required attribution to include with the text:

Tanzil Quran Text (Uthmani, Version 1.1)
Copyright (C) 2007-2021 Tanzil Project
License: Creative Commons Attribution 3.0

This copy of the Quran text is carefully produced, highly verified and continuously monitored by a group of specialists in Tanzil Project.

Permission is granted to copy and distribute verbatim copies of this text, but changing the text is not allowed. The text may be used in an application provided that Tanzil Project is clearly identified and a link to https://tanzil.net is included. This notice must accompany the verbatim text.

Check https://tanzil.net/updates/ for source updates.
