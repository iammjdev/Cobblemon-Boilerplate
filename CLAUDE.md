## Commit and Delivery Rules

- Use Conventional Commits for the subject line, 72 characters or fewer.
  Format: `<type>(<scope>): <summary>`
  Example: `fix(auth): require password before issuing login code`
- Write the subject only, with no commit body.
- Add no AI attribution: no `Co-Authored-By` lines and no mention of an assistant.
- Work on one task in one branch. Merge it before starting the next.
- Do not open pull requests. Push the branch, fast-forward merge it into `master` locally, then delete the branch.
- Commit or push only when asked. Ask before every push.
- Run all checks before merging: `./gradlew build` (with `JAVA_HOME` set to JDK 21)
- Never commit secrets or generated files: `.env`, `build/`, `.gradle/`, `run/`, `logs/`
- Deploy only through `./gradlew publishMods`, and only with explicit approval.
