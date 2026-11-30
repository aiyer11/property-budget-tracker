# property-budget-tracker
Personal property budgeting and expense tracking app

## Git hooks

To format Java code automatically before each commit, enable the repository's
pre-commit hook once:

```sh
git config core.hooksPath .githooks
```

The hook runs `./mvnw spotless:apply`.
