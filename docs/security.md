# Security and privacy design

This MVP is a local development foundation and is **not ready for public production use**.

## Data classification
- Product serial numbers and model information may be commercially sensitive.
- Repair notes may contain personal data if users enter names, phone numbers, addresses, or other identifiers. Do not enter unnecessary personal information.
- Do not store payment-card data, government identifiers, passwords, or sensitive personal data in free-text repair notes.

## Required before production
1. Add OIDC/OAuth2 authentication and explicit customer, technician, manufacturer, and administrator authorization.
2. Verify technician identity and bind repair attestations to a credential.
3. Add customer consent, ownership-transfer, access-revocation, retention, and deletion workflows.
4. Validate uploaded evidence, scan for malware, and store files in private object storage.
5. Add API rate limits, abuse detection, secrets management, TLS, secure headers, and dependency scanning.
6. Add immutable audit export and independently anchor periodic Merkle roots or chain checkpoints.
7. Threat-model serial-number enumeration, fraudulent technician accounts, replay, event forgery, and insider access.
8. Conduct privacy/legal review in each operating jurisdiction.

A hash chain detects accidental or partial tampering. It does not prove that a technician's statement is true, nor does it prevent a privileged database operator from rewriting the full chain.
