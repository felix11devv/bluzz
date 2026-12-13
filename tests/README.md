# Tests

The motion model should receive automated unit tests before it is integrated into any UI layer.

## Planned cases

- Reject zero and negative durations.
- Reject Bézier x control points outside [0, 1].
- Return exactly 0 and 1 at the easing endpoints.
- Keep outputs finite for normalized inputs.
- Verify monotonic timing behavior for the initial curves.
- Document behavior for inputs outside [0, 1] (currently clamped).
