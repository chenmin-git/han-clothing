# Security Policy

This repository contains a graduation-project style demo system and sample data.
Do not use the bundled demo credentials or database dump in production.

## Reporting A Vulnerability

Please open a private report with the repository owner or create an issue that
describes the affected module, reproduction steps, and expected impact. Do not
include live tokens, database passwords, private keys, or personal user data in
public issues.

## Production Hardening Notes

- Replace all demo passwords before deploying.
- Store database credentials in environment variables or a secret manager.
- Hash user passwords with a modern adaptive algorithm before accepting real users.
- Restrict upload directories and validate file types on both client and server.
- Serve uploaded files through controlled static-resource rules.
- Rotate any credentials that were accidentally committed or pasted into logs.
- Review the sample SQL before importing it into a shared database.

