# Notification Queue Changelog

## [Unreleased]
- Refactored `TaskQueue` into `NotificationQueue` to handle system notifications exclusively.
- Updated `BST.java` with a method to pop the highest priority task for execution.
- Removed the manual frontend notification triggers and implemented backend polling.
- Moved the notification toast container to the left side of the screen.
