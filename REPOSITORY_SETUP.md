# MGM Diagnostics — Separate GitHub repository preparation

Suggested repository: `mohd012z/mgm` (private, if available).

## Status
This is a local repository-ready source package, **not** a repository created on GitHub. The connected GitHub integration does not expose a create-repository operation. The name `mohd012z/mgm` returned Not Found when checked, which does not prove availability for creation.

## Create without modifying existing repositories
1. On GitHub, create a new repository named `mgm`. Choose **Private** and do not initialize it with README, .gitignore, or license.
2. Upload the **contents** of this archive to that new repository, preserving `.github/workflows/build-debug-apk.yml`.
3. Review GitHub Actions billing/usage settings before any run; a free build is not guaranteed for all accounts.
4. The workflow is `workflow_dispatch` only. Do not run it until separately approved.
5. After authorization, run `MGM Diagnostics - Build Debug APK` manually; it checks debug signature and package and uploads a 7-day artifact.

## Scope and limitations
- Diagnostic Android launcher only, no game modifications or game hooks.
- No deployment, no workflow dispatch, no modification of existing repositories.
- Workflow syntax and source archive can be statically inspected; APK compilation and installability are **not verified** until CI runs and device installation succeeds.
- Debug signatures are development-only and should not be used for production distribution.
