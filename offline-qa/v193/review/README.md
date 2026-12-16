# Offline recording-review quality gate

Standalone QA module. No device, live screen, game integration, game code or predictive functionality. The example is a synthetic CSV of ordinary shape classifications. Use independently reviewed labels to distinguish correct, wrong and unknown observations. Repeated samples are not distinct events; evaluate sample-level accuracy only.

Run with Python 3 standard library:

```
cd offline-qa/v193/review
python3 -m unittest -v test_recording_review
python3 recording_review.py synthetic_review.csv
```

Metrics separate display status, coverage and observed-label accuracy. A missing ground-truth label must not be counted as correct or incorrect. Incorrect labels remain in the error-pair table. Missing or unstable readings stay unknown. No personal or external recording data is included. No Android, live overlay, network or CI changes are made.
