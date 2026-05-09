# Walkthrough - Fixed User Roles UnsupportedOperationException

I have successfully resolved the `java.lang.UnsupportedOperationException` that was causing 17 test failures.

## Changes Made

### Domain Layer

#### [User.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/domain/entity/User.java)
- Removed the manual implementation of `getRoles()` which returned an unmodifiable set.
- By removing this, Lombok's `@Getter` (at the class level) now generates a standard mutable getter for the `roles` field.
- This restores compatibility with `UserManagementService` and integration tests that need to modify roles.

## Verification Results

### Code Style & Quality
- Ran `./gradlew spotlessApply` to fix formatting violations in `User.java`.
- Ran `./gradlew check`
- **Result**: `BUILD SUCCESSFUL`
- All quality checks and 79 tests passed.

```bash
BUILD SUCCESSFUL in 20s
6 actionable tasks: 6 executed
```
