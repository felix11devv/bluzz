# Architecture

Bluzz is being designed as a set of small, separable components.

## Planned areas

- **bluzz-motion:** platform-independent motion tokens, easing curves, and interpolation helpers.
- **bluzz-systemui:** research notes for understanding where system UI motion is controlled. No SystemUI modifications are implemented.
- **bluzz-core:** shared configuration and future compatibility checks.
- **docs:** design decisions, supported-device notes, and research records.

## Design principles

1. Separate motion definitions from the mechanism that eventually applies them.
2. Keep defaults conservative and testable.
3. Avoid assuming that behavior from another Android skin maps directly to One UI.
4. Make device-specific behavior explicit rather than silently applying it everywhere.

## Current implementation

The first prototype is a Kotlin motion model. It describes durations and cubic Bézier easing curves; it is not yet connected to Android views, Compose, SystemUI, or framework animation hooks.
