# Code Refactor Changelog

## [Unreleased]
- Removed the critical bug causing `ActionStack` and `TaskStack` instances to share memory by removing the `static` keyword from their data pointers.
- Strictly maintained the pointer naming logic (`aux`, `pb`, `first`, `last`) from the `@refs` implementation.
- Renamed Queue operations from `enqueue` and `dequeue` to `insert` and `delete` across the application.
