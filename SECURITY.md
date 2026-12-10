# Security Policy

## Security & Encrypted Storage

IMPSTR uses `SecurePreferences`, a custom AES-256-GCM (`AES/GCM/NoPadding`) key-value wrapper backed directly by `AndroidKeyStore`, replacing the deprecated `androidx.security:security-crypto` library.

Remote word catalog updates are fetched strictly over HTTPS from allow-listed hosts (`raw.githubusercontent.com`, `cdn.jsdelivr.net`) with bounded response reading and strict payload validation (`CatalogValidator`).

## Reporting a Vulnerability

If you discover a security vulnerability or crypto implementation flaw in IMPSTR:
- Please report it privately to the maintainers with technical details and PoC steps.
- We will review and release a patch as quickly as possible.
