Upgrade to Java 21 (LTS)
=========================

This project was prepared to build with Java 21 by adding a minimal `pom.xml` and CI workflow.

Local quickstart
---------------

1. Option A — quick local (no admin): use the included PowerShell helper to download a local JDK and (optionally) Maven:

   Open PowerShell in the project root and run:

   .\scripts\setup-jdk21.ps1 -InstallMaven

   Then run:

   mvn -U clean package

2. Option B — install system JDK 21 and Maven using your preferred installer, then run `mvn -U clean package`.

CI

A GitHub Actions workflow `.github/workflows/build-java21.yml` was added to build the project using Java 21 on push/pull requests.

Notes
-----

- If compilation fails, inspect `target` for errors and update dependencies in `pom.xml` as needed.
- If the project uses libraries in `libs/`, ensure they are compatible with Java 21 or replace with newer versions.
