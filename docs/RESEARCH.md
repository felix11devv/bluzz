# Motion research

## Objective

Develop a coherent motion language for Bluzz, taking inspiration from the general qualities of polished mobile interfaces: continuity, clear acceleration and deceleration, and transitions that communicate hierarchy.

Bluzz should have its own measured and documented behavior. The initial values below are design starting points, not claims about ColorOS or Samsung's proprietary animation specifications.

## Initial motion tokens

| Token | Duration | Cubic Bézier |
|---|---:|---|
| Standard | 350 ms | (0.20, 0.00, 0.00, 1.00) |
| Emphasized | 500 ms | (0.20, 0.00, 0.00, 1.00) |
| Quick | 220 ms | (0.30, 0.00, 0.70, 1.00) |

These values are provisional and should be evaluated through prototypes and user testing.

## Questions to investigate

- Which transitions should use the standard versus emphasized curve?
- How should motion adapt to reduced-animation accessibility settings?
- Which effects can be prototyped safely at app level before investigating system integration?
- What measurable performance budget is appropriate for the target device?
