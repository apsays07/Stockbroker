# Description

Please include a summary of the changes and the issues they resolve. Provide clear context for reviewers.

Fixes # (issue link or number)

## Type of Change

- [ ] Bug fix (non-breaking change which fixes an issue)
- [ ] New feature (non-breaking change which adds functionality)
- [ ] Breaking change (fix or feature that would cause existing functionality to not work as expected)
- [ ] CI/CD or documentation update

# Quality Assurance & Testing Checklist

- [ ] All unit and integration tests have passed locally (`mvn clean verify`)
- [ ] JaCoCo test coverage is verified to be >= 80%
- [ ] SpotBugs and Checkstyle clean execution (no blockers or critical alerts)
- [ ] Docker image compiles successfully with multi-stage build and non-root runner
- [ ] Integration smoke test run and passed successfully via `docker compose`
- [ ] No exposed secrets or credentials committed in the source code
- [ ] Documentation (Markdown guides, README, etc.) updated accordingly
- [ ] Pull request branch protection guidelines followed
- [ ] Commit message conforms to Conventional Commit format
