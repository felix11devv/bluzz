# Bluzz

**A motion and visual refinement project for Samsung One UI.**

Bluzz explores ways to make One UI interactions feel smoother, more cohesive, and more expressive while keeping One UI as the system foundation.

## Initial target

- **Device:** Samsung Galaxy A05s
- **First focus:** motion and animation design
- **Platform:** Samsung One UI (exact firmware compatibility is still being documented)

## Project status

<em>Early research / prototype stage.</em>

The current code defines reusable motion specifications. It does not modify SystemUI, change system settings, or install anything on a phone.

## Goals

- Create a consistent motion language.
- Prototype and test animation curves and durations.
- Document device and firmware compatibility.
- Prefer reversible, low-risk experiments.
- Keep the project modular so future visual features can be explored independently.

## Repository layout

```text
bluzz/
├── bluzz-motion/       # Motion tokens and interpolation
├── docs/               # Design, architecture and compatibility notes
└── tests/              # Test plan and future automated tests
```

## Safety and compatibility

Bluzz is experimental. Nothing in this repository should be treated as a ready-to-install system modification. Compatibility must be verified against the exact device model, Android version, One UI version, and firmware build before any device-level experiment.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

No license has been selected yet. Until one is added, the repository's contents are not granted an open-source license.
