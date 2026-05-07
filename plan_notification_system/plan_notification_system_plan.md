# Notification System Plan

## Goal
Update the frontend notification system so that notifications (toasts) no longer auto-dismiss, come from the top instead of the right, and feature a close button on the top left corner for manual dismissal.

## Proposed Changes
1. **app.js**: Modify `showInfoDialog` to disable the `setTimeout` auto-removal. Add a `<button class="close-toast">` element and an event listener to manually delete it.
2. **style.css**: Adjust the `.toast` position and animations. Use `@keyframes slideInTop` to come from above. Add styling for `.close-toast` so it sits at the top-left of the toast.
