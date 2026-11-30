# Security and privacy

- No network permission is declared in the initial app manifest.
- No analytics, advertising SDK, account system, or remote telemetry is included.
- Android permissions must be added only for a documented user-facing feature.
- Sensitive settings are opened through official Android settings screens where direct changes are restricted.
- Never request Accessibility, notification-listener, Device Admin, or overlay access as a shortcut around Android safeguards.
- Never store passwords, PINs, authentication tokens, or private user content in source control.
- Report suspected vulnerabilities privately to the repository owner rather than publishing exploit details.
