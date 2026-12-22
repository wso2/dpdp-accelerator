# WSO2 DPDP Identity Server Accelerator

Adds a DPDP consent self-care portal on top of WSO2 Identity Server 7.3, backed by
the Identity Server's own consent management APIs. No separate consent server is
involved.

Full documentation: **https://wso2.github.io/dpdp-accelerator/**. This zip does not
carry a copy of the docs — the links below go to the source repository instead.

## What it deploys

| Artifact | Location |
|---|---|
| Consent portal (React SPA + JSP shell; no Java BFF) | `<IS_HOME>/repository/deployment/server/webapps/consent-portal/` |
| Portal runtime configuration | `<IS_HOME>/repository/deployment/server/webapps/consent-portal/deployment.config.json` |
| Server settings | `<IS_HOME>/repository/conf/deployment.toml`, replaced from the shipped template |
| Generated accelerator configuration | `<IS_HOME>/repository/conf/dpdp-accelerator.xml` |

## Prerequisites

- WSO2 Identity Server 7.3.0 at U2 update level 17 or later
- JDK 21 or later on the PATH

## Installation

Building from source? See the [repository README](../../../README.md#build)
— this section installs an already-built accelerator zip.

`merge.sh` below is safe for any environment. `configure.sh` is for evaluation
and development: it replaces `deployment.toml` and sets up the databases. For
production, run `merge.sh` and then configure by hand instead of running
`configure.sh`; see the [Setup Guide](../../../docs/content/setup-guide.md).

1. Unzip this accelerator inside `<IS_HOME>` (or anywhere, passing `<IS_HOME>` to each script).

2. Copy the artifacts in, with the server stopped:
   ```
   bash bin/merge.sh <IS_HOME>
   ```

3. Apply the configuration, still stopped:
   ```
   bash bin/configure.sh <IS_HOME>
   ```
   Edit `repository/conf/configure.properties` first for hostname,
   administrator-credential, database type, and schema-migration settings.
   `IS_PORT` is not currently substituted. The script installs
   `deployment.toml`, applies the Identity Server consent migration and DPDP
   feature schemas automatically for the embedded H2 database. For
   `DB_TYPE=mysql` or `DB_TYPE=postgresql`, it downloads the configured JDBC driver, configures the
   datasources, creates missing databases, and applies the Identity Server
   schemas to newly created databases. The consent and DPDP migrations are
   controlled by their respective flags in `configure.properties`. Keep
   `RECREATE_DATABASES=false` to preserve existing databases.

   See the [Setup Guide](../../../docs/content/setup-guide.md) for automated
   MySQL and PostgreSQL prerequisites and manual database setup. Do not repeat
   migrations already applied by the installer. H2, MySQL and PostgreSQL are the
   supported databases.

   > **`deployment.toml` is replaced, not merged.** The accelerator ships a
   > complete file — `repository/resources/wso2is-7.3.0-deployment.toml`, the
   > stock Identity Server 7.3.0 configuration plus the accelerator's own
   > settings. Your existing file is copied to `deployment.toml.bak-<timestamp>`
   > first; re-apply any local customisation from that backup before starting
   > the server. To target a different Identity Server version, add a template
   > beside the shipped one and point `PRODUCT_CONF_PATH` at it.

4. Start the Identity Server.

5. Wait for tenant provisioning to create the **DPDP Consent Portal**
   application and the three portal roles. For a new ordinary tenant, create
   the tenant after startup. For an existing tenant, update one tenant property
   to run reconciliation.

6. Assign the required role to a user and sign in again to obtain a fresh
   access token.

7. Open `https://<host>:9443/consent-portal/`.

For a first local verification, follow the
[`Quickstart`](../../../docs/content/quickstart.md).

## Granting administration access

Every authenticated user can see and manage their own consents without a
portal role. Assign `dpdp-consent-user` for personal history and complaint
self-service; `dpdp-consent-admin` for full portal
administration; or `dpdp-consent-dpo` for organization-wide complaint handling
without full administration. See the
[`Role Management Guide`](../../../docs/content/role-guide.md).
