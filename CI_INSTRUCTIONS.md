# MGM Diagnostics — Manual debug APK build

1. Create a separate research branch in your GitHub repository (do not commit to `main`).
2. Upload this project and `.github/workflows/build-debug-apk.yml` to that branch.
3. GitHub Actions > MGM Diagnostics - Build Debug APK > Run workflow > select the research branch.
4. Wait for the build and verification job to pass. Download the `MGM-Diagnostics-debug-apk` artifact from the run.
5. Unzip the artifact and install `app-debug.apk` on Android after reviewing its source and package name.

The workflow is **manual-only** (`workflow_dispatch`), requires no secrets, does not deploy, and does not invoke game modification. GitHub may require the workflow to exist on the default branch before its manual dispatch UI is available. Do not modify `main` merely to enable it; use an authorized alternative build environment if necessary.

Free-tier note: GitHub Actions usage, artifact storage and account eligibility are subject to GitHub's current limits. This workflow does not enable billing, but cannot guarantee zero cost for every account. Debug APKs are signed automatically by Android Gradle tooling with a generated debug key. A future rebuild may use a different debug certificate and may not update the existing installation without uninstalling it first.

The archive has no Gradle wrapper, so the workflow provisions Gradle 8.4. The signing check requires APK Signature Scheme v2, supported by minSdk 24. The job checks signature validity and SHA-256 but does not perform on-device installation or runtime tests.
