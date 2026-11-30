# Security notes

- Keep the Android manifest free of INTERNET unless a reviewed feature genuinely requires it.
- No analytics, ads, account system, remote configuration, or third-party tracking SDKs.
- Keep app data local and disable cloud backup/device transfer.
- Request location only after a clear in-app explanation and explicit Android runtime consent; provide manual city selection.
- Never commit signing keys, passwords, tokens, or private user data.
- Treat prayer times and religious text as content requiring review; do not label an unverified calculation as an official local timetable.
- Do not claim a feature is implemented until it has passed a device test.
