# Code Refactor Plan

## Goal
To clean up redundant code across data structures, enforce the `insert` and `delete` naming convention for the Notification Queue (instead of `enqueue`/`dequeue`), and fix critical architecture bugs discovered during the code review.

## Proposed Changes
1. **NotificationQueue.java**: Rename `enqueue` -> `insert` and `dequeue` -> `delete`. Remove class-level pointers `aux` and `pb`.
2. **ActionStack.java & TaskStack.java**: Remove `public static Action last = null, pb = null, aux = null;` and replace with `private Action top = null;`. This prevents stacks from sharing variables incorrectly.
3. **TaskSchedulerService.java**: Update to use `insert` and `delete` for queues.
4. **TaskController.java**: Minor naming updates if needed.
