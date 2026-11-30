# property-budget-tracker
Personal property budgeting and expense tracking app

## Git hooks

To apply Java formatting before each commit, enable the repository's
pre-commit hook once:

```sh
git config core.hooksPath .githooks
```

The hook runs `./mvnw spotless:apply`. If it reformats staged Java files, it
restages files that had no prior unstaged edits, then stops the commit so you
can review the changes and commit again. If a file already had unstaged edits,
the hook leaves it unstaged to avoid including unrelated work.
