# RiseUp CI/CD Pipeline Architecture & User Guide

This guide details the complete production-grade Continuous Integration (CI) and Continuous Deployment (CD) pipeline implemented for the RiseUp stock brokerage platform backend.

---

## 1. Pipeline Architecture & Decoupled Workflows

To ensure optimal execution times, isolated concern logic, and environment segregation, the CI/CD pipeline consists of several decoupled GitHub Actions workflows:

```mermaid
graph TD
    PR[Pull Request] -->|Triggers| CI[backend-ci.yml]
    PR -->|Triggers| DR[dependency-review.yml]
    
    Merge[Merge to main] -->|Triggers| CD[backend-cd.yml]
    Merge -->|Triggers| CQ[code-quality.yml]
    
    Tag[Semantic Tag Push v*] -->|Triggers| CD
    Tag -->|Triggers| REL[release.yml]
    
    Weekly[Weekly Cron Schedule] -->|Triggers| DS[dependency-scan.yml]
    
    Manual[Manual dispatch] -->|Deploy Dev| D_DEV[deploy-dev.yml]
    Manual -->|Deploy Stage| D_STAGE[deploy-stage.yml]
    Manual -->|Deploy Prod| D_PROD[deploy-prod.yml]
```

### Workflow Reference:
1. **[backend-ci.yml](file:///.github/workflows/backend-ci.yml)**: Runs on pushes and PRs to check commit standards, scan for secrets/licenses, compile/verify Maven builds, check coverage (JaCoCo), verify bugs (SpotBugs), lint styles (Checkstyle), scan libraries (OWASP), and run a complete multi-container `docker compose` smoke test.
2. **[backend-cd.yml](file:///.github/workflows/backend-cd.yml)**: Runs on semantic tags (`v*`). Builds a cached production Docker image, runs a Trivy scan on it, pushes it to Docker Hub, and signs it using `Cosign`.
3. **[dependency-review.yml](file:///.github/workflows/dependency-review.yml)**: Runs on pull requests, blocking the merging of packages with high/critical security advisories.
4. **[code-quality.yml](file:///.github/workflows/code-quality.yml)**: Triggers on PR/push to `main` to run SonarQube static code quality analysis and verify gates.
5. **[dependency-scan.yml](file:///.github/workflows/dependency-scan.yml)**: Executes weekly to scan all Java libraries for CVEs using OWASP dependency check.
6. **[release.yml](file:///.github/workflows/release.yml)**: Runs on SemVer tag pushes. Creates a GitHub Release and attaches the packaged JAR, CycloneDX SBOM, and JaCoCo coverage reports.
7. **deploy-dev.yml / deploy-stage.yml / deploy-prod.yml**: Manual-trigger workflows for environments `Development`, `Staging`, and `Production` mapping to GitHub Environments. They download the image, verify the Cosign signature, and print target metadata.

---

## 2. Java & Maven Build Enforcement

The backend project [pom.xml](file:///backend/pom.xml) integrates strict quality verification:

- **JaCoCo**: Verifies that overall test coverage remains **above 80%**. Boilerplate code such as DTOs, entities, mappers, and security configs are excluded to prevent skewed results.
- **SpotBugs**: Runs static bug pattern detection. Exclusions can be added to [spotbugs-exclude.xml](file:///backend/spotbugs-exclude.xml).
- **Checkstyle**: Validates standard naming, layout, and imports. Customized in [checkstyle.xml](file:///backend/checkstyle.xml).
- **OWASP Dependency Check**: Analyzes third-party libraries for vulnerabilities. Fails the build if any dependency has a CVSS score $\ge$ 7. Suppressions are configured in [owasp-suppressions.xml](file:///backend/owasp-suppressions.xml).
- **CycloneDX**: Generates a Software Bill of Materials (SBOM) under `target/sbom/sbom.json` and `target/sbom/sbom.xml`.
- **Enforcer**: Validates that Java $\ge$ 17 and Maven $\ge$ 3.6.3 are utilized.

To run the complete verification check locally, run:
```bash
mvn clean verify
```

---

## 3. Production Docker Packaging

The project utilizes a production-grade multi-stage [Dockerfile](file:///backend/Dockerfile):

- **Caching**: The builder stage copies the `pom.xml` and runs `mvn dependency:go-offline` before copying source code, allowing Docker to cache Maven dependencies.
- **Security**: The runner runs as a non-root user (`appuser` of `appgroup`) to prevent container breakout exploits.
- **OCI Labels**: Adheres to the Open Containers Initiative (OCI) image format standards for metadata labelling (created, revision, version, source, title).
- **Optimization**: Configures explicit JVM optimizations:
  ```env
  JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"
  ```
- **Probes**: Configures an internal readiness probe using Actuator:
  ```dockerfile
  HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
    CMD wget -q --spider http://localhost:5027/actuator/health/readiness || exit 1
  ```

---

## 4. Conventional Commits Specification

The CI workflow actively enforces conventional commits format. Each commit message must follow this format:

```text
type(scope): description
```

### Acceptable Types:
- `feat:` introducing a new feature
- `fix:` fixing a bug
- `docs:` documentation modifications
- `style:` code formatting (semicolons, spacing, etc.)
- `refactor:` code restructuring without changing behavior
- `test:` adding or fixing tests
- `build:` changes affecting build dependencies / maven
- `ci:` workflows or CI scripting modifications
- `chore:` maintenance tasks

### Examples:
- `feat(auth): add email verification support`
- `fix(security): exclude actuator endpoints from SPA filter`
- `ci: pin action versions to commit SHAs`

---

## 5. Repository Protection & GitHub Environments

### Branch Protection Requirements for `main`
It is recommended that the following GitHub branch protection settings are applied to the `main` branch:
1. **Require a pull request before merging**: Commits cannot be pushed directly.
2. **Require approvals**: Require at least 1 approval from code owners.
3. **Require status checks to pass before merging**: Enforce passing CI workflows (`Build & Maven Verification`, `Conventional Commits Lint`).
4. **Require linear history**: Keep commit history clean by only allowing merge commits or squashing.
5. **Prevent force pushes** and **Prevent deletions**.

### GitHub Environments
Workflows map to three distinct GitHub environments:
- `Development`
- `Staging`
- `Production`

Reviewers and environment-specific secrets can be configured directly in **GitHub Settings -> Environments** to prevent unauthorized deployments to production.

---

## 6. Secrets Configuration Guide

The CD and deployment pipelines expect the following secrets to be declared within the GitHub repository under **Settings -> Secrets and variables -> Actions**:

| Secret Name | Description |
| :--- | :--- |
| `DOCKER_USERNAME` | Username for logging into Docker Hub (`shivam0405`) |
| `DOCKER_PASSWORD` | Access Token or Password for Docker Hub |
| `SONAR_TOKEN` | Security access token to push static scans to SonarQube / SonarCloud |
| `DEPLOY_HOST` | Host IP address of the target deployment instance (Future Phases) |
| `DEPLOY_USER` | SSH Username for deployment login (Future Phases) |
| `DEPLOY_KEY` | SSH Private Key for remote target logins (Future Phases) |

*Note: No credentials or tokens are saved inside application properties or docker configuration files. Everything is pulled dynamically via environment variables.*

---

## 7. Container Security, Scan & Signing

### Container Image Scans
The CD workflow builds the container and runs a vulnerability analysis using **Trivy**. The build fails immediately if any unfixed vulnerabilities of severity **HIGH** or **CRITICAL** are discovered.

### Cosign Container Signing
To prevent man-in-the-middle / container tampering exploits, published images are signed using **Cosign**.
The CD workflow performs **keyless signing** leveraging GitHub's OIDC token provider.

To verify a published image signature, run:
```bash
cosign verify \
  --certificate-identity-regexp "https://github.com/shivam0405/riseup-backend/.*" \
  --certificate-oidc-issuer "https://token.actions.githubusercontent.com" \
  docker.io/shivam0405/riseup-backend:<tag>
```
