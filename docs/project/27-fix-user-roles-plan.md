# Implementation Plan - Fix User Roles UnsupportedOperationException

The system is currently failing 17 tests with `java.lang.UnsupportedOperationException`. This is caused by `User.getRoles()` returning an unmodifiable set, while both the service layer (`UserManagementService`) and various test classes attempt to modify the set directly using `.add()` or `.addAll()`.

## User Review Required

> [!IMPORTANT]
> I am proposing to revert `User.getRoles()` to return a mutable set (standard Lombok behavior). 
> Although the previous implementation attempted to enforce encapsulation by returning an unmodifiable set, it directly contradicts the existing usage in `UserManagementService` and all integration tests. 
> Restoring mutability is the most direct and stable fix to restore system functionality.

## Proposed Changes

### Domain Layer

#### [MODIFY] [User.java](file:///home/pollochang/Documents/git/grant/src/main/java/com/grant/financial/domain/entity/User.java)
- Remove the manual `getRoles()` implementation that returns an unmodifiable set.
- Allow Lombok's `@Getter` to generate the default mutable getter.

## Verification Plan

### Automated Tests
- Run `./gradlew clean test` to verify all 79 tests pass.
- Specifically verify:
    - `UserTest.testUserGettersAndSetters`
    - `SecurityRBAC_IT`
    - `UserManagementIT`
    - `AccountServiceIT`

### Manual Verification
- None required as this is a core logic fix verified by existing automated tests.
