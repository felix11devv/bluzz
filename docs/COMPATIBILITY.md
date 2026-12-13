# Compatibility

## Confirmed test target

| Field | Value |
|---|---|
| Device | Samsung Galaxy A05s |
| Model | SM-A057M |
| Android | 15 |
| One UI | 7.0 |
| Build number | AP3A.240905.015.A2.A057MUBSHDZK2 |
| Kernel | 5.15.194-android13-8-31192385-abA057MUBSHDZK2 |
| Baseband | A057MUBSHDZK2 |
| CSC / carrier software | SAOMC_SM-A057M_OWO_ZTO_15_0013 (ZTO) |
| Android security patch | 5 November 2026 |
| Google Play system update | 1 March 2026 |
| SELinux | Enforcing |
| SE for Android | SEPF_SM-A057M_13_0001 |
| ASKS | v9.5 (Release 20260911) |
| ADP | v3.5 (Release 20260312) |
| SMR | Nov-2026 Release 1 |

## Additional software noted on the device

The supplied software information lists **OneUI Settings Hook** (Module Maker: HeheJuice), described as modifying the One UI Settings UI. Its presence and exact configuration should be verified before controlled testing, because it may affect observations of Settings-related behavior.

Repository reference: https://github.com/HeheJuice/OneUI-Settings-Patch

## Compatibility status

This exact firmware is the initial documentation and research target. It is **not yet certified compatible** with any Bluzz system-level modification.

Do not infer compatibility from the device name or One UI version alone. Record the exact software build before testing each prototype.

## Compatibility checklist

- [x] Confirm exact model number.
- [x] Record Android version.
- [x] Record One UI version.
- [x] Record full build number.
- [x] Record kernel and security patch.
- [ ] Identify whether each prototype is app-level or system-level.
- [ ] Test in a reversible, non-critical environment.
- [ ] Document failures as well as successful tests.

No system-level compatibility is currently claimed.
